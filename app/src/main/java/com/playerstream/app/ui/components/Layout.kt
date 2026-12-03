package com.playerstream.app.ui.components

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/** True on phone-sized screens (landscape phone ~900x410 dp); false on tablets and head units (~1280x720 dp). */
val LocalCompact = staticCompositionLocalOf { false }

fun isCompact(width: Dp, height: Dp): Boolean = width < 1000.dp || height < 560.dp
