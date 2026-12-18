package com.sqz.checklist.ui.common.unit

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Android 15 and above return true **/
val isApi35AndAbove = Build.VERSION.SDK_INT > Build.VERSION_CODES.UPSIDE_DOWN_CAKE

/** Android 10 and above return true **/
val isApi29AndAbove = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

/** Android 12 and above return true **/
val isApi31AndAbove = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** Android 13 and above return true **/
val isApi33AndAbove = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/**
 * Default task card height in (dp)
 */
const val CardHeight = 100

/** Two-line description height in a task card, scaled with current font scale. **/
@Composable
@ReadOnlyComposable
internal fun taskCardDescriptionHeight(): Dp =
    with(LocalDensity.current) { ((21.sp).toPx() * 2.5f).toDp() }

/** Bottom subtitle & action row height in a task card, scaled with current font scale. **/
@Composable
@ReadOnlyComposable
internal fun taskCardSubTitleRowHeight(): Dp = maxOf(
    CardHeight.dp * 0.38f,
    with(LocalDensity.current) { ((14.sp).toPx() * 2.5f).toDp() },
)

/** Estimated total height of a single task card (description + subtitle row + vertical chrome). **/
@Composable
@ReadOnlyComposable
internal fun estimatedTaskCardHeight(): Dp =
    taskCardDescriptionHeight() + taskCardSubTitleRowHeight() + 20.dp
