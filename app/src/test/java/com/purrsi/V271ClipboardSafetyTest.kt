package com.purrsi

import com.purrsi.feature.clipboard.DexClipboardSafety
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V271ClipboardSafetyTest {
    @Test
    fun filtersCredentialCodesAndCardNumbers() {
        assertTrue(DexClipboardSafety.isSensitiveText("123456"))
        assertTrue(DexClipboardSafety.isSensitiveText("Verification code: 123456"))
        assertTrue(DexClipboardSafety.isSensitiveText("password is hunter2"))
        assertTrue(DexClipboardSafety.isSensitiveText("Bearer abcdefghijklmnopqrstuvwxyz"))
        assertTrue(DexClipboardSafety.isSensitiveText("4111 1111 1111 1111"))
        assertTrue(DexClipboardSafety.isSensitiveText("Card number: 4111 1111 1111 1111"))
        assertFalse(DexClipboardSafety.isSensitiveText("A copied paragraph with useful text."))
        assertFalse(DexClipboardSafety.isSensitiveText("123 Main Street"))
        assertFalse(DexClipboardSafety.isSensitiveText(""))
    }
}
