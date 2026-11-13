package com.sqz.checklist.ui.main.task

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import android.view.View
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipAnchorPosition
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.isLandscape
import com.sqz.checklist.ui.common.unit.pxToDpInt
import com.sqz.checklist.ui.theme.smallInSmallestEdgeSize
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import androidx.compose.ui.platform.LocalLocale
import com.sqz.checklist.ui.common.unit.CardHeight

/** TaskLayout Top App Bar **/
@SuppressLint("ComposableNaming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskLayoutTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    topBarState: TopAppBarState,
    onMenuClick: @Composable (MutableState<Boolean>) -> Unit,
    view: View,
    modifier: Modifier = Modifier
): Boolean {
    val menu = remember { mutableStateOf(false) }
    if (menu.value) {
        // menu UI, disable this when menu.value not true (to fix a weird memory leak when top bar is disappear)
        onMenuClick(menu)
    }

    val localConfig = LocalWindowInfo.current.containerSize
    val screenHeight = localConfig.height.pxToDpInt()
    val topBarForLowScreen = screenHeight <= CardHeight * 5
    val screenWidth = localConfig.width.pxToDpInt()
    val topBarForLowAndWidthScreen = screenWidth > 800 && topBarForLowScreen

    val left = WindowInsets.displayCutout.asPaddingValues()
        .calculateLeftPadding(LocalLayoutDirection.current)
    val safePaddingForFullscreen = if (
        Build.VERSION.SDK_INT > Build.VERSION_CODES.UPSIDE_DOWN_CAKE && isLandscape()
    ) modifier.padding(start = left - if (left > 8.dp) 5.dp else 0.dp) else modifier

    val topAppBarTitle = stringResource(R.string.time_format)
    val year = "YYYY"
    val week = "EEEE"

    val isLandscape = isLandscape()
    LaunchedEffect(Unit) {
        // Fix top bar UI broken when not expanded and rotate screen then rotate back
        if (!isLandscape && topBarState.collapsedFraction > 0f && topBarState.heightOffset != topBarState.heightOffsetLimit) {
            topBarState.heightOffset = topBarState.heightOffsetLimit
        }
    }

    val title = @Composable {
        val showByOffset: Boolean = topBarState.heightOffset <= topBarState.heightOffsetLimit * 0.7
        val showByLimit: Boolean = screenWidth < smallInSmallestEdgeSize && LocalDensity.current.fontScale > 1.25f
        if (showByOffset && !topBarForLowScreen || showByLimit) {
            Row(
                modifier = safePaddingForFullscreen,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = if (showByLimit) {
                        topBarContent(stringResource(R.string.top_bar_date).replace("MMMM", "MMM, "))
                    } else topBarContent(topAppBarTitle),
                    maxLines = 1,
                    modifier = modifier.padding(bottom = 1.dp),
                    overflow = TextOverflow.Visible,
                )
                Column {
                    Text(
                        text = topBarContent(year),
                        maxLines = 1,
                        modifier = Modifier.wrapContentSize(Alignment.Center),
                        style = TextStyle(fontSize = 15.sp),
                        autoSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = 15.sp),
                        overflow = TextOverflow.Visible,
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                }
            }
        } else {
            Row(
                modifier = safePaddingForFullscreen
                    .requiredHeight(30.dp)
                    .requiredWidth(IntrinsicSize.Max),
                verticalAlignment = Alignment.Bottom
            ) {
                val formatWithSize = if (topBarForLowScreen) {
                    if (topBarForLowAndWidthScreen) {
                        topBarContent(week + ", " + stringResource(R.string.top_bar_date))
                    } else {
                        topBarContent(topAppBarTitle)
                    }
                } else topBarContent(stringResource(R.string.top_bar_date))
                Text(
                    text = formatWithSize,
                    maxLines = 1,
                    fontSize = 24.sp,
                    overflow = TextOverflow.Visible,
                )
                Spacer(modifier = modifier.width(10.dp))
                Text(
                    text = topBarContent(year),
                    modifier = Modifier.padding(bottom = 5.dp),
                    maxLines = 1,
                    style = TextStyle(fontSize = 15.sp),
                    autoSize = TextAutoSize.StepBased(minFontSize = 5.sp, maxFontSize = 15.sp),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

    val moreButton: @Composable (RowScope.() -> Unit) = {
        TextTooltipBox(
            text = stringResource(R.string.more_options),
            extraPadding = PaddingValues(end = 20.dp),
            positioning = TooltipAnchorPosition.Below
        ) {
            IconButton(onClick = {
                menu.value = true
            }) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = stringResource(R.string.more_options)
                )
            }
        }
    }

    val shadow = modifier.shadow(
        elevation = 1.dp,
        ambientColor = MaterialTheme.colorScheme.primaryContainer
    )

    val topBarColors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        titleContentColor = MaterialTheme.colorScheme.secondary,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )

    if (topBarForLowScreen) TopAppBar(
        title = title,
        actions = moreButton,
        colors = topBarColors,
        scrollBehavior = scrollBehavior,
        modifier = shadow,
        windowInsets = WindowInsets(),
    ) else {
        MediumTopAppBar(
            colors = topBarColors,
            title = title,
            actions = moreButton,
            scrollBehavior = scrollBehavior,
            windowInsets = WindowInsets(),
            modifier = if (topBarState.heightOffset == topBarState.heightOffsetLimit) shadow else modifier
        )
        val visible = topBarState.heightOffset >= topBarState.heightOffsetLimit * 0.58
        if (topBarState.heightOffset != topBarState.heightOffsetLimit) {
            AnimatedVisibility(
                visible = visible,
                enter = expandHorizontally(
                    expandFrom = Alignment.CenterHorizontally
                ) + fadeIn(
                    initialAlpha = 0.3f
                ),
                exit = slideOutHorizontally() + fadeOut()
            ) {
                Row(
                    modifier = modifier.padding(
                        top = 22.dp,
                        start = 6.dp
                    ) then safePaddingForFullscreen,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Spacer(modifier = modifier.width(10.dp))
                    Text(
                        text = topBarContent(week),
                        maxLines = 1,
                        fontSize = 22.sp,
                        color = topBarColors.titleContentColor,
                        overflow = TextOverflow.Visible
                    )
                }
            }
        }
    }
    return !topBarForLowScreen // return if top bar no need to scroll
}

@Composable
private fun topBarContent(pattern: String): String {
    val formatter = DateTimeFormatter.ofPattern(pattern, LocalLocale.current.platformLocale)
    var dateTime by remember { mutableStateOf(LocalDate.now().format(formatter)) }
    LaunchedEffect(Unit) { // Auto update date time when date change
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        val setUpdateWaitingTime = calendar.timeInMillis - System.currentTimeMillis()
        while (true) {
            delay(setUpdateWaitingTime)
            dateTime = LocalDate.now().format(formatter)
            Log.d("TaskLayoutTopBar", "date time text is updated")
        }
    }
    return dateTime
}
