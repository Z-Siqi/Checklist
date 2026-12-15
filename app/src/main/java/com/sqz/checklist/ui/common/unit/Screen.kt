package com.sqz.checklist.ui.common.unit

import android.provider.Settings
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.material3.NavigationRailDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sqz.checklist.ui.theme.smallInLargestEdgeSize
import com.sqz.checklist.ui.theme.smallInSmallestEdgeSize

@ReadOnlyComposable
@Composable
fun isLandscape(minWidthDp: Dp? = null): Boolean {
    val localConfig = LocalWindowInfo.current.containerDpSize
    val minWidthRequired: Boolean = if (minWidthDp == null) true else {
        localConfig.width > minWidthDp
    }
    return localConfig.width > localConfig.height * 1.1f && minWidthRequired
}

@ReadOnlyComposable
@Composable
fun isUltraCompactHeight(): Boolean {
    return LocalWindowInfo.current.containerDpSize.height < 360.dp
}

@ReadOnlyComposable
@Composable
fun isUltraCompactWidth(): Boolean {
    return LocalWindowInfo.current.containerDpSize.width < 280.dp
}

@ReadOnlyComposable
@Composable
fun isUltraShortWindow(): Boolean {
    return LocalWindowInfo.current.containerDpSize.height < 260.dp
}

@ReadOnlyComposable
@Composable
fun useNavigationRail(minLandscapeWidthDp: Dp? = null): Boolean {
    return isLandscape(minLandscapeWidthDp) || isUltraCompactHeight()
}

@ReadOnlyComposable
@Composable
fun isCompactNavigationRail(): Boolean {
    val size = LocalWindowInfo.current.containerDpSize
    return size.width < 320.dp || size.height < 280.dp
}

@ReadOnlyComposable
@Composable
fun screenIsWidthAndAPI34Above(): Boolean {
    return isApi35AndAbove && isLandscape()
}

/** if screenIsWidthAndAPI34Above return WindowInsets.navigationBars.getBottom dp **/
@Composable
fun navBarsBottomDp(defDp: Dp = 10.dp): Dp {
    return if (!screenIsWidthAndAPI34Above()) defDp else {
        (WindowInsets.navigationBars.getBottom(LocalDensity.current) / LocalDensity.current.density).dp
    }
}

@Composable
fun isGestureNavigationMode(
    isGestureHeight: (Boolean, Float) -> Unit = { _, _ -> },
    isGestureMode: (Boolean, Int) -> Unit = { _, _ -> }
): Boolean {
    // Get via surmise
    val insets = WindowInsets.navigationBars.asPaddingValues()
    val navCalibrate = with(LocalDensity.current) {
        val layoutDirection = LocalLayoutDirection.current
        val top = insets.calculateTopPadding().toSp()
        val bottom = insets.calculateBottomPadding().toSp()
        val left = insets.calculateLeftPadding(layoutDirection).toSp()
        val right = insets.calculateRightPadding(layoutDirection).toSp()
        top.toDp() + bottom.toDp() + left.toDp() + right.toDp()
    }
    val isGestureHeight: Boolean = navCalibrate.value < 36f
    // Get via navigation_mode
    val navMode =
        Settings.Secure.getInt(LocalContext.current.contentResolver, "navigation_mode", 0)
    val isGestureMode: Boolean = navMode == 2
    // Return result
    isGestureHeight(isGestureHeight, navCalibrate.value)
    isGestureMode(isGestureMode, navMode)
    return isGestureMode || isGestureHeight
}

@ReadOnlyComposable
@Composable
fun isSmallScreenSizeForDialog(): Boolean {
    val containerSize = LocalWindowInfo.current.containerDpSize
    val widthDp = containerSize.width
    val heightDp = containerSize.height
    // minimal height size for dialog on landscape
    if (isLandscape()) {
        return heightDp < smallInSmallestEdgeSize.dp
    }
    // minimal width or height size for dialog on portrait (handles narrow scaled displays & split-screen)
    val widthRequired = widthDp < smallInSmallestEdgeSize.dp
    val heightRequired = heightDp < smallInLargestEdgeSize.dp
    return widthRequired || heightRequired
}

@Suppress("UnusedReceiverParameter")
@Composable
fun NavigationRailDefaults.rightSideWindowInsets(): WindowInsets {
    return WindowInsets.systemBars
        .union(WindowInsets.displayCutout)
        .only(WindowInsetsSides.Vertical + WindowInsetsSides.End)
}
