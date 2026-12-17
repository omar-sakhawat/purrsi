package com.purrsi.diag.scene3d

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.purrsi.ui.skin.DexHomeActions
import com.purrsi.ui.skin.DexHomeState

/** Public builds retain the current themed home while this prototype is tested. */
@Composable
fun ThemedConceptHome(theme: String, s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit, onPetCard: () -> Unit) = Unit
