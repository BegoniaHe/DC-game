package com.aistudio.nightpatrol.media

import android.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap

/**
 * Pure-Kotlin GIF87a/GIF89a decoder.
 *
 * Preserves frame order, exact frame delays (`delayCs * 10` ms, with `0` meaning the
 * spec-mandated 100 ms), transparency, interlacing and disposal methods on every API level.
 *
 * Decoding is bounded by [MAX_FRAME_COUNT] and [MAX_TOTAL_PIXELS] so a malicious or
 * pathological GIF cannot exhaust the heap; oversized input simply decodes to `null`.
 */
object GifDecoder {
    private const val HEADER_LENGTH = 6
    private const val MIN_DATA_SIZE = 14
    private const val MAX_LOGICAL_SIZE = 2048
    private const val MAX_FRAME_COUNT = 240
    private const val MAX_TOTAL_PIXELS = 16_000_000L
    private const val MAX_STACK_SIZE = 4096
    private const val TRAILER = 0x3B
    private const val EXTENSION_INTRODUCER = 0x21
    private const val IMAGE_DESCRIPTOR = 0x2C
    private const val GRAPHIC_CONTROL_LABEL = 0xF9
    private const val DEFAULT_FRAME_DELAY_MS = 100

    fun decode(bytes: ByteArray): DecodedGif? = runCatching { decodeInternal(bytes) }.getOrNull()

    private fun decodeInternal(data: ByteArray): DecodedGif? {
        if (data.size < MIN_DATA_SIZE) return null

        val header = String(data, 0, HEADER_LENGTH, Charsets.US_ASCII)
        if (header != "GIF87a" && header != "GIF89a") return null

        var pos = HEADER_LENGTH
        val logicalWidth = readU16(data, pos)
        pos += 2
        val logicalHeight = readU16(data, pos)
        pos += 2
        if (logicalWidth <= 0 ||
            logicalHeight <= 0 ||
            logicalWidth > MAX_LOGICAL_SIZE ||
            logicalHeight > MAX_LOGICAL_SIZE
        ) {
            return null
        }

        val packed = data[pos].toInt() and 0xFF
        pos++
        val globalColorTableFlag = (packed and 0x80) != 0
        val globalColorTableSize = 1 shl ((packed and 0x07) + 1)
        val backgroundIndex = data[pos].toInt() and 0xFF
        pos++
        pos++ // pixel aspect ratio

        var globalColorTable: IntArray? = null
        if (globalColorTableFlag) {
            if (pos + globalColorTableSize * 3 > data.size) return null
            globalColorTable = readColorTable(data, pos, globalColorTableSize)
            pos += globalColorTableSize * 3
        }

        val frames = mutableListOf<GifFrame>()
        var canvasPixels = IntArray(logicalWidth * logicalHeight)
        var previousPixels = IntArray(logicalWidth * logicalHeight)

        var disposal = 0
        var transparencyFlag = false
        var transparentIndex = 0
        var delayMs = DEFAULT_FRAME_DELAY_MS

        while (pos < data.size) {
            val blockId = data[pos].toInt() and 0xFF
            pos++
            when (blockId) {
                TRAILER -> {
                    break
                }

                EXTENSION_INTRODUCER -> {
                    if (pos >= data.size) break
                    val label = data[pos].toInt() and 0xFF
                    pos++
                    if (label == GRAPHIC_CONTROL_LABEL && pos + 5 < data.size) {
                        val blockSize = data[pos].toInt() and 0xFF
                        pos++
                        if (blockSize == 4) {
                            val gcePacked = data[pos].toInt() and 0xFF
                            disposal = (gcePacked and 0x1C) shr 2
                            transparencyFlag = (gcePacked and 0x01) != 0
                            val delayCentiseconds = readU16(data, pos + 1)
                            delayMs =
                                if (delayCentiseconds <= 0) {
                                    DEFAULT_FRAME_DELAY_MS
                                } else {
                                    delayCentiseconds * 10
                                }
                            transparentIndex = data[pos + 3].toInt() and 0xFF
                            pos += 4
                        }
                    }
                    pos = skipSubBlocks(data, pos)
                }

                IMAGE_DESCRIPTOR -> {
                    if (pos + 9 > data.size) break
                    val imageLeft = readU16(data, pos)
                    pos += 2
                    val imageTop = readU16(data, pos)
                    pos += 2
                    val imageWidth = readU16(data, pos)
                    pos += 2
                    val imageHeight = readU16(data, pos)
                    pos += 2
                    val imagePacked = data[pos].toInt() and 0xFF
                    pos++
                    val localColorTableFlag = (imagePacked and 0x80) != 0
                    val interlaced = (imagePacked and 0x40) != 0
                    val localColorTableSize = 1 shl ((imagePacked and 0x07) + 1)

                    var activeColorTable = globalColorTable
                    if (localColorTableFlag) {
                        if (pos + localColorTableSize * 3 > data.size) break
                        activeColorTable = readColorTable(data, pos, localColorTableSize)
                        pos += localColorTableSize * 3
                    }
                    if (activeColorTable == null || pos >= data.size) break

                    val minCodeSize = data[pos].toInt() and 0xFF
                    pos++
                    val (compressed, nextPos) = readSubBlocks(data, pos)
                    pos = nextPos

                    if (imageWidth > 0 && imageHeight > 0) {
                        if (disposal == DISPOSAL_RESTORE_PREVIOUS) {
                            previousPixels = canvasPixels.copyOf()
                        }

                        val colorIndices =
                            decodeLzw(
                                minCodeSize,
                                compressed,
                                imageWidth * imageHeight,
                            )
                        drawFramePixels(
                            canvasPixels = canvasPixels,
                            canvasWidth = logicalWidth,
                            canvasHeight = logicalHeight,
                            imageLeft = imageLeft,
                            imageTop = imageTop,
                            imageWidth = imageWidth,
                            imageHeight = imageHeight,
                            interlaced = interlaced,
                            indices = colorIndices,
                            colorTable = activeColorTable,
                            transparencyFlag = transparencyFlag,
                            transparentIndex = transparentIndex,
                        )

                        val bitmap = createBitmap(logicalWidth, logicalHeight)
                        bitmap.setPixels(
                            canvasPixels,
                            0,
                            logicalWidth,
                            0,
                            0,
                            logicalWidth,
                            logicalHeight,
                        )
                        frames.add(GifFrame(bitmap.asImageBitmap(), delayMs))

                        if (frames.size >= MAX_FRAME_COUNT) return null
                        val totalPixels = logicalWidth.toLong() * logicalHeight * (frames.size + 1)
                        if (totalPixels > MAX_TOTAL_PIXELS) return null

                        when (disposal) {
                            DISPOSAL_RESTORE_BACKGROUND -> {
                                clearRegion(
                                    canvasPixels = canvasPixels,
                                    canvasWidth = logicalWidth,
                                    canvasHeight = logicalHeight,
                                    imageLeft = imageLeft,
                                    imageTop = imageTop,
                                    imageWidth = imageWidth,
                                    imageHeight = imageHeight,
                                    background =
                                        resolveBackgroundColor(
                                            globalColorTable = globalColorTable,
                                            backgroundIndex = backgroundIndex,
                                            transparencyFlag = transparencyFlag,
                                            transparentIndex = transparentIndex,
                                        ),
                                )
                            }

                            DISPOSAL_RESTORE_PREVIOUS -> {
                                canvasPixels = previousPixels.copyOf()
                            }

                            else -> {
                                Unit
                            }
                        }
                    }

                    // The graphic control extension only applies to the next image block.
                    disposal = 0
                    transparencyFlag = false
                    transparentIndex = 0
                    delayMs = DEFAULT_FRAME_DELAY_MS
                }

                else -> {
                    break
                }
            }
        }

        if (frames.isEmpty()) return null
        val totalDurationMs = frames.sumOf { it.delayMs }
        return DecodedGif(logicalWidth, logicalHeight, frames, totalDurationMs)
    }

    /**
     * Disposal method 2 restores the frame rectangle to the background colour. When the
     * background index is the transparent index, or no global colour table exists, that
     * colour is transparent.
     */
    private fun resolveBackgroundColor(
        globalColorTable: IntArray?,
        backgroundIndex: Int,
        transparencyFlag: Boolean,
        transparentIndex: Int,
    ): Int {
        if (transparencyFlag && backgroundIndex == transparentIndex) return Color.TRANSPARENT
        if (globalColorTable == null || backgroundIndex >= globalColorTable.size) {
            return Color.TRANSPARENT
        }
        return globalColorTable[backgroundIndex]
    }

    private fun clearRegion(
        canvasPixels: IntArray,
        canvasWidth: Int,
        canvasHeight: Int,
        imageLeft: Int,
        imageTop: Int,
        imageWidth: Int,
        imageHeight: Int,
        background: Int,
    ) {
        val lastRow = minOf(imageTop + imageHeight, canvasHeight)
        val lastColumn = minOf(imageLeft + imageWidth, canvasWidth)
        for (row in imageTop until lastRow) {
            val rowStart = row * canvasWidth
            for (column in imageLeft until lastColumn) {
                canvasPixels[rowStart + column] = background
            }
        }
    }

    private fun readU16(
        data: ByteArray,
        pos: Int,
    ): Int = (data[pos].toInt() and 0xFF) or ((data[pos + 1].toInt() and 0xFF) shl 8)

    private fun readColorTable(
        data: ByteArray,
        pos: Int,
        count: Int,
    ): IntArray {
        val table = IntArray(count)
        for (index in 0 until count) {
            val base = pos + index * 3
            val red = data[base].toInt() and 0xFF
            val green = data[base + 1].toInt() and 0xFF
            val blue = data[base + 2].toInt() and 0xFF
            table[index] = Color.argb(255, red, green, blue)
        }
        return table
    }

    private fun skipSubBlocks(
        data: ByteArray,
        start: Int,
    ): Int {
        var pos = start
        while (pos < data.size) {
            val length = data[pos].toInt() and 0xFF
            pos++
            if (length == 0) break
            pos = minOf(pos + length, data.size)
        }
        return pos
    }

    private fun readSubBlocks(
        data: ByteArray,
        start: Int,
    ): Pair<ByteArray, Int> {
        var pos = start
        val chunks = mutableListOf<ByteArray>()
        var total = 0
        while (pos < data.size) {
            val length = data[pos].toInt() and 0xFF
            pos++
            if (length == 0) break
            val available = minOf(length, data.size - pos)
            if (available > 0) {
                chunks.add(data.copyOfRange(pos, pos + available))
                total += available
                pos += available
            }
        }
        val out = ByteArray(total)
        var offset = 0
        for (chunk in chunks) {
            System.arraycopy(chunk, 0, out, offset, chunk.size)
            offset += chunk.size
        }
        return out to pos
    }

    private fun decodeLzw(
        minCodeSize: Int,
        data: ByteArray,
        pixelCount: Int,
    ): ByteArray {
        val pixels = ByteArray(pixelCount)
        val clearCode = 1 shl minCodeSize
        val endCode = clearCode + 1
        var available = clearCode + 2
        var oldCode = -1
        var codeSize = minCodeSize + 1
        var codeMask = (1 shl codeSize) - 1

        val prefix = IntArray(MAX_STACK_SIZE)
        val suffix = ByteArray(MAX_STACK_SIZE)
        val pixelStack = ByteArray(MAX_STACK_SIZE + 1)

        for (code in 0 until clearCode) {
            prefix[code] = 0
            suffix[code] = code.toByte()
        }

        var datum = 0
        var bits = 0
        var dataIndex = 0
        var top = 0
        var first = 0
        var pixelIndex = 0

        while (pixelIndex < pixelCount) {
            if (top == 0) {
                if (bits < codeSize) {
                    if (dataIndex >= data.size) break
                    datum += (data[dataIndex].toInt() and 0xFF) shl bits
                    bits += 8
                    dataIndex++
                    continue
                }
                var code = datum and codeMask
                datum = datum ushr codeSize
                bits -= codeSize

                if (code > available || code == endCode) break
                if (code == clearCode) {
                    codeSize = minCodeSize + 1
                    codeMask = (1 shl codeSize) - 1
                    available = clearCode + 2
                    oldCode = -1
                    continue
                }
                if (oldCode == -1) {
                    pixelStack[top++] = suffix[code]
                    oldCode = code
                    first = code
                    continue
                }
                val inCode = code
                if (code == available) {
                    pixelStack[top++] = first.toByte()
                    code = oldCode
                }
                while (code > clearCode && top < MAX_STACK_SIZE) {
                    pixelStack[top++] = suffix[code]
                    code = prefix[code]
                }
                first = suffix[code].toInt() and 0xFF
                if (top < MAX_STACK_SIZE) {
                    pixelStack[top++] = first.toByte()
                }

                if (available < MAX_STACK_SIZE) {
                    prefix[available] = oldCode
                    suffix[available] = first.toByte()
                    available++
                    if ((available and codeMask) == 0 && available < MAX_STACK_SIZE) {
                        codeSize++
                        codeMask += available
                    }
                }
                oldCode = inCode
            }
            if (top == 0) break
            top--
            pixels[pixelIndex++] = pixelStack[top]
        }
        return pixels
    }

    private fun drawFramePixels(
        canvasPixels: IntArray,
        canvasWidth: Int,
        canvasHeight: Int,
        imageLeft: Int,
        imageTop: Int,
        imageWidth: Int,
        imageHeight: Int,
        interlaced: Boolean,
        indices: ByteArray,
        colorTable: IntArray,
        transparencyFlag: Boolean,
        transparentIndex: Int,
    ) {
        var pass = 1
        var increment = 8
        var interlaceLine = 0
        for (y in 0 until imageHeight) {
            var line = y
            if (interlaced) {
                if (interlaceLine >= imageHeight) {
                    pass++
                    when (pass) {
                        2 -> {
                            interlaceLine = 4
                        }

                        3 -> {
                            interlaceLine = 2
                            increment = 4
                        }

                        4 -> {
                            interlaceLine = 1
                            increment = 2
                        }
                    }
                }
                line = interlaceLine
                interlaceLine += increment
            }
            val destinationY = imageTop + line
            if (destinationY !in 0 until canvasHeight) continue
            val sourceRow = y * imageWidth
            val destinationRow = destinationY * canvasWidth
            for (x in 0 until imageWidth) {
                val destinationX = imageLeft + x
                if (destinationX !in 0 until canvasWidth) continue
                val colorIndex = indices[sourceRow + x].toInt() and 0xFF
                if (transparencyFlag && colorIndex == transparentIndex) continue
                if (colorIndex < colorTable.size) {
                    canvasPixels[destinationRow + destinationX] = colorTable[colorIndex]
                }
            }
        }
    }

    private const val DISPOSAL_RESTORE_BACKGROUND = 2
    private const val DISPOSAL_RESTORE_PREVIOUS = 3
}
