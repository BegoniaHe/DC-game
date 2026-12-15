package com.aistudio.nightpatrol

import androidx.test.core.app.ApplicationProvider
import com.aistudio.nightpatrol.media.AssetValidator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AssetValidatorRatioTest {
    @Test
    fun `a square image formats as one to one`() {
        assertEquals("1:1", validator().formatRatio(256, 256))
    }

    @Test
    fun `background dimensions are reduced by the greatest common divisor`() {
        assertEquals("9:8", validator().formatRatio(2160, 1920))
    }

    @Test
    fun `a tall image keeps width first and stays reduced`() {
        assertEquals("1:2", validator().formatRatio(128, 256))
    }

    @Test
    fun `non positive dimensions have no ratio`() {
        assertNull(validator().formatRatio(0, 100))
        assertNull(validator().formatRatio(100, -1))
        assertNull(validator().formatRatio(0, 0))
    }

    private fun validator(): AssetValidator =
        AssetValidator(ApplicationProvider.getApplicationContext())
}
