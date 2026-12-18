package com.sqz.checklist.ui.common.dialog

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.verticalColumnScrollbar

/**
 * Adaptive dialog container that renders as a rounded floating card on regular windows and
 * expands to a safe-drawing full-screen surface on compact or short screens.
 */
@Composable
internal fun AdaptiveDialogSurface(
    isFullScreen: Boolean,
    modifier: Modifier = Modifier,
    onBackgroundTap: () -> Unit = {},
    content: @Composable (ColumnScope.() -> Unit),
) {
    val currentOnBackgroundTap by rememberUpdatedState(onBackgroundTap)
    val surfaceModifier = if (!isFullScreen) {
        Modifier
            .widthIn(max = 520.dp)
            .fillMaxWidth(0.92f)
            .wrapContentHeight()
    } else {
        Modifier.fillMaxSize()
    }
    val surfaceShape = if (isFullScreen) RectangleShape else MaterialTheme.shapes.extraLarge
    val scrollState = rememberScrollState()
    val isUltraCompact = isUltraCompactWidth() || isUltraShortWindow()
    val contentModifier = Modifier
        .let { if (isFullScreen) it.safeDrawingPadding() else it }
        .verticalColumnScrollbar(
            scrollState = scrollState,
            scrollBarCornerRadius = 12f,
            scrollBarTrackColor = MaterialTheme.colorScheme.outlineVariant,
            scrollBarColor = MaterialTheme.colorScheme.outline,
            showScrollBar = scrollState.canScrollBackward || scrollState.canScrollForward,
        )
        .verticalScroll(scrollState)
        .let {
            when {
                isUltraCompact -> it.padding(horizontal = 12.dp, vertical = 8.dp)
                isFullScreen -> it.padding(horizontal = 16.dp, vertical = 12.dp)
                else -> it.padding(24.dp)
            }
        }
    Surface(
        modifier = surfaceModifier then modifier,
        shape = surfaceShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(
            modifier = contentModifier.pointerInput(Unit) {
                detectTapGestures { currentOnBackgroundTap() }
            },
            content = content,
        )
    }
}
