package com.purrsi.lite.ui

import androidx.lifecycle.ViewModel

/** The picker's only state: which theme is current. A pick replaces it; the Activity persists it. */
class SkinViewModel(initial: Skin) : ViewModel() {
    var current: Skin = initial
        private set

    fun pick(next: Skin) {
        current = next
    }
}
