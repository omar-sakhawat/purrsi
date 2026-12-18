package com.purrsi

import com.purrsi.audio.DexPetAudio
import com.purrsi.audio.FocusSoundscapeEngine
import com.purrsi.data.AmbientSoundscape
import com.purrsi.ui.HapticKind
import com.purrsi.ui.skin.DexSkin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], application = DexApplication::class)
class PurrsiAdvancedEnhancementsTest {

    @Test
    fun testDexPetAudioPurrBuffer() {
        val buf = ShortArray(100)
        DexPetAudio.fillPurrForTest(buf)
        var nonZeroCount = 0
        for (s in buf) {
            if (s != 0.toShort()) nonZeroCount++
        }
        assertTrue("Purr PCM buffer should contain synthesized audio waves", nonZeroCount > 0)
    }

    @Test
    fun testSoundscapeEngineKernels() {
        val modes = listOf(
            AmbientSoundscape.BROWN_NOISE,
            AmbientSoundscape.SOFT_RAIN,
            AmbientSoundscape.NIGHT_ZEN,
            AmbientSoundscape.HEARTH_CRACKLE,
            AmbientSoundscape.OCEAN_SURF,
            AmbientSoundscape.SYNTH_HUM
        )
        for (mode in modes) {
            val buf = ShortArray(256)
            FocusSoundscapeEngine.fillBufferForTest(buf, mode)
            var generated = false
            for (s in buf) {
                if (s != 0.toShort()) {
                    generated = true
                    break
                }
            }
            assertTrue("Soundscape kernel $mode should generate audio samples", generated)
        }
    }

    @Test
    fun testRecommendedSoundscapesForSkins() {
        assertEquals(AmbientSoundscape.HEARTH_CRACKLE, FocusSoundscapeEngine.recommendedForSkin(DexSkin.EMBER))
        assertEquals(AmbientSoundscape.OCEAN_SURF, FocusSoundscapeEngine.recommendedForSkin(DexSkin.OCEAN))
        assertEquals(AmbientSoundscape.SYNTH_HUM, FocusSoundscapeEngine.recommendedForSkin(DexSkin.CYBER))
        assertEquals(AmbientSoundscape.SOFT_RAIN, FocusSoundscapeEngine.recommendedForSkin(DexSkin.SAKURA))
        assertEquals(AmbientSoundscape.NIGHT_ZEN, FocusSoundscapeEngine.recommendedForSkin(DexSkin.NOIR))
        assertEquals(AmbientSoundscape.BROWN_NOISE, FocusSoundscapeEngine.recommendedForSkin(DexSkin.NOTHING))
    }

    @Test
    fun testHapticKindsExist() {
        val purrKind = HapticKind.PURR
        val feedKind = HapticKind.FEED
        val napKind = HapticKind.NAP
        assertEquals("PURR", purrKind.name)
        assertEquals("FEED", feedKind.name)
        assertEquals("NAP", napKind.name)
    }
}
