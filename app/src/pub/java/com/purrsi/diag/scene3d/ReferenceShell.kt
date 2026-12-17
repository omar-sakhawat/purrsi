package com.purrsi.diag.scene3d

import androidx.compose.runtime.Composable

/** Public builds keep the existing shell while the illustrated QA design is incomplete. */
@Composable fun ReferenceBackdrop(theme: String) = Unit
@Composable fun ReferenceHeader(theme: String, isFa: Boolean, hasKey: Boolean, onSettings: () -> Unit, onStudio: () -> Unit,
    onSearch: () -> Unit, onClipboard: () -> Unit, onIsland: () -> Unit, onFloating: () -> Unit) = Unit
@Composable fun ReferenceDock(theme: String, isFa: Boolean, voiceRunning: Boolean,
    onHome: () -> Unit, onChat: () -> Unit, onMic: () -> Unit, onCare: () -> Unit, onStudio: () -> Unit) = Unit
