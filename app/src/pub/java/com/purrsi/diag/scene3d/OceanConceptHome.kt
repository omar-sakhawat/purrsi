package com.purrsi.diag.scene3d

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.purrsi.ui.skin.DexHomeActions
import com.purrsi.ui.skin.DexHomeState

/** Public build keeps the existing home until the prototype is approved. */
@Composable
fun OceanConceptHome(s: DexHomeState, a: DexHomeActions, sprite: @Composable (Dp) -> Unit, onPetCard: () -> Unit) = Unit
