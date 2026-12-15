package com.sqz.checklist.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

const val extraSmallInLargestEdgeSize = 380
const val extraSmallInSmallestEdgeSize = 270

const val smallInLargestEdgeSize = 470
const val smallInSmallestEdgeSize = 310

const val normalInLargestEdgeSize = 524
const val normalInSmallestEdgeSize = 385

/**
 * A Composable wrapper that applies a viewport-aware font scale ceiling on compact or extreme
 * small windows so UI controls remain usable without clipping, while leaving normal and large
 * screens unclamped to fully respect user accessibility font scale preferences.
 *
 * @param enabled Whether to apply viewport-aware font scale clamping.
 * @param content The Composable content to be displayed within this scope.
 */
@Composable
fun UISizeLimit(
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    val currentDensity = LocalDensity.current
    val containerSize = LocalWindowInfo.current.containerDpSize
    val minEdge = minOf(containerSize.width, containerSize.height)
    val maxEdge = maxOf(containerSize.width, containerSize.height)

    val maxAllowedFontScale = when {
        !enabled -> Float.MAX_VALUE
        minEdge >= normalInSmallestEdgeSize.dp && maxEdge >= normalInLargestEdgeSize.dp -> Float.MAX_VALUE
        minEdge < 245.dp || maxEdge < 300.dp -> 0.90f
        minEdge < extraSmallInSmallestEdgeSize.dp || maxEdge < extraSmallInLargestEdgeSize.dp -> 1.0f
        minEdge < smallInSmallestEdgeSize.dp || maxEdge < smallInLargestEdgeSize.dp -> 1.15f
        else -> 1.35f
    }

    val clampedFontScale = minOf(currentDensity.fontScale, maxAllowedFontScale)
    if (clampedFontScale == currentDensity.fontScale) {
        content()
    } else {
        CompositionLocalProvider(
            LocalDensity provides Density(
                density = currentDensity.density,
                fontScale = clampedFontScale,
            ),
            content = content,
        )
    }
}
