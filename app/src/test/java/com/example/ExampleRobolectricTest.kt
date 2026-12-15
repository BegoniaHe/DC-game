package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("夜巡模拟器", appName)
  }

  @Test
  fun `decode minimal 2 frame animated gif`() {
    // Minimal 2x2 2-frame GIF89a with delays 120ms and 250ms
    val gifBytes = byteArrayOf(
      'G'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), '8'.code.toByte(), '9'.code.toByte(), 'a'.code.toByte(),
      0x02, 0x00, 0x02, 0x00, 0x80.toByte(), 0x00, 0x00,
      0x00, 0x00, 0x00, 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(),
      // Frame 1 GCE (delay 12cs = 120ms)
      0x21, 0xF9.toByte(), 0x04, 0x00, 0x0C, 0x00, 0x00, 0x00,
      // Frame 1 Image
      0x2C, 0x00, 0x00, 0x00, 0x00, 0x02, 0x00, 0x02, 0x00, 0x00,
      0x02, 0x02, 0x44, 0x01, 0x00,
      // Frame 2 GCE (delay 25cs = 250ms)
      0x21, 0xF9.toByte(), 0x04, 0x00, 0x19, 0x00, 0x00, 0x00,
      // Frame 2 Image
      0x2C, 0x00, 0x00, 0x00, 0x00, 0x02, 0x00, 0x02, 0x00, 0x00,
      0x02, 0x02, 0x4C, 0x01, 0x00,
      0x3B
    )
    val decoded = com.example.media.GifDecoder.decode(gifBytes)!!
    assertEquals(2, decoded.width)
    assertEquals(2, decoded.height)
    assertEquals(2, decoded.frames.size)
    assertEquals(120, decoded.frames[0].delayMs)
    assertEquals(250, decoded.frames[1].delayMs)
    assertEquals(370, decoded.totalDurationMs)
  }
}
