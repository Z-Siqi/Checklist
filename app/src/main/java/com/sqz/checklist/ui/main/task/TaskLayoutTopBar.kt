package com.sqz.checklist.ui.main.task

import android.annotation.SuppressLint
import android.text.format.DateFormat
import android.util.Log
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.AlignmentLine
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.Measured
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.estimatedTaskCardHeight
import com.sqz.checklist.ui.common.unit.isLandscape
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.useNavigationRail
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar
import kotlin.time.Duration.Companion.milliseconds

/** TaskLayout Top App Bar **/
@SuppressLint("ComposableNaming")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskLayoutTopBar(
    scrollBehavior: TopAppBarScrollBehavior,
    topBarState: TopAppBarState,
    onMenuClick: @Composable (MutableState<Boolean>) -> Unit,
    modifier: Modifier = Modifier
): Boolean {
    val menu = remember { mutableStateOf(false) }

    val density = LocalDensity.current
    val screenHeightDp = LocalWindowInfo.current.containerDpSize.height
    val estimatedCardHeightDp = estimatedTaskCardHeight()
    val mediumBarTextBudgetDp =
        50.dp + with(density) { (21.sp.toPx() + 24.sp.toPx()).toDp() * 1.35f }
    val topBarForLowScreen =
        screenHeightDp <= estimatedCardHeightDp * 4.5f ||
            mediumBarTextBudgetDp > TopAppBarDefaults.MediumAppBarExpandedHeight

    val isLandscape = isLandscape()
    LaunchedEffect(Unit) {
        // Fix top bar UI broken when not expanded and rotate screen then rotate back
        if (!isLandscape && topBarState.collapsedFraction > 0f && topBarState.heightOffset != topBarState.heightOffsetLimit) {
            topBarState.heightOffset = topBarState.heightOffsetLimit
        }
    }

    val week = "EEEE"
    val yearText = topBarContent("yyyy")
    val topBarDatePattern = stringResource(R.string.top_bar_date)
    val timeFormatPattern = stringResource(R.string.time_format)
    val fullDateText = topBarContent(topBarDatePattern)
    val weekAndFullDateText = topBarContent("$week, $topBarDatePattern")
    val mediumCollapsedText = topBarContent(timeFormatPattern).trimEnd()
    val shortDateText = topBarContent(topBarDatePattern.replace("MMMM", "MMM"))
    val locale = LocalLocale.current.platformLocale
    val numericDatePattern = remember(locale) {
        DateFormat.getBestDateTimePattern(locale, "Md")
    }
    val numericDateText = topBarContent(numericDatePattern)
    var showYearOnly by rememberSaveable { mutableStateOf(false) }

    val title: @Composable () -> Unit = {
        val isCollapsedByOffset =
            !topBarForLowScreen && topBarState.heightOffset <= topBarState.heightOffsetLimit * 0.7f
        val preferredDateFontSize = if (isCollapsedByOffset || topBarForLowScreen) 22.sp else 24.sp
        val preferredGap = if (isCollapsedByOffset || topBarForLowScreen) 6.dp else 10.dp
        val isUltraCompact = isUltraCompactWidth()

        TopBarAdaptiveDateTitle(
            isCompactTopBar = topBarForLowScreen,
            isCollapsedByOffset = isCollapsedByOffset,
            isLandscape = isLandscape,
            isUltraCompact = isUltraCompact,
            weekAndFullDateText = weekAndFullDateText,
            fullDateText = fullDateText,
            mediumCollapsedText = mediumCollapsedText,
            shortDateText = shortDateText,
            numericDateText = numericDateText,
            yearText = yearText,
            preferredDateFontSize = preferredDateFontSize,
            preferredGap = preferredGap,
            showYearOnly = showYearOnly,
            onToggleYearOnly = { showYearOnly = !showYearOnly },
            modifier = modifier,
        )
    }

    val moreButton: @Composable (RowScope.() -> Unit) = {
        Box {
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
            if (menu.value) {
                // menu UI, disable this when menu.value not true (to fix a weird memory leak when top bar is disappear)
                onMenuClick(menu)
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

    val horizontalSides = if (useNavigationRail(288.dp)) WindowInsetsSides.Start else WindowInsetsSides.Horizontal
    val barWindowInsets = TopAppBarDefaults.windowInsets.only(
        WindowInsetsSides.Top + WindowInsetsSides.Bottom + horizontalSides
    )

    if (topBarForLowScreen) {
        val baseCompactHeight = if (isUltraShortWindow()) {
            48.dp
        } else {
            TopAppBarDefaults.TopAppBarExpandedHeight
        }
        val compactExpandedHeight = maxOf(
            baseCompactHeight,
            with(density) { 22.sp.toDp() * 1.35f + 16.dp },
        )
        TopAppBar(
            title = title,
            actions = moreButton,
            colors = topBarColors,
            scrollBehavior = scrollBehavior,
            expandedHeight = compactExpandedHeight,
            modifier = shadow,
            windowInsets = barWindowInsets,
        )
    } else {
        MediumTopAppBar(
            colors = topBarColors,
            title = title,
            actions = moreButton,
            scrollBehavior = scrollBehavior,
            windowInsets = barWindowInsets,
            modifier = if (topBarState.heightOffset == topBarState.heightOffsetLimit) shadow else modifier
        )
        val visible = topBarState.heightOffset >= topBarState.heightOffsetLimit * 0.58
        if (topBarState.heightOffset != topBarState.heightOffsetLimit) {
            AnimatedVisibility(
                visible = visible,
                modifier = Modifier.windowInsetsPadding(barWindowInsets),
                enter = expandHorizontally(
                    expandFrom = Alignment.CenterHorizontally
                ) + fadeIn(
                    initialAlpha = 0.3f
                ),
                exit = slideOutHorizontally() + fadeOut()
            ) {
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, start = 6.dp, end = 56.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Spacer(modifier = modifier.width(10.dp))
                    Text(
                        text = topBarContent(week),
                        maxLines = 1,
                        fontSize = 21.sp,
                        color = topBarColors.titleContentColor,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
    return !topBarForLowScreen // return if top bar no need to scroll
}

@Composable
private fun TopBarAdaptiveDateTitle(
    isCompactTopBar: Boolean,
    isCollapsedByOffset: Boolean,
    isLandscape: Boolean,
    isUltraCompact: Boolean,
    weekAndFullDateText: String,
    fullDateText: String,
    mediumCollapsedText: String,
    shortDateText: String,
    numericDateText: String,
    yearText: String,
    preferredDateFontSize: TextUnit,
    preferredGap: Dp,
    showYearOnly: Boolean,
    onToggleYearOnly: () -> Unit,
    modifier: Modifier = Modifier,
) = BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val maxWidthPx = constraints.maxWidth
    val yearFontSize = 15.sp
    val dateStyle = TextStyle(fontSize = preferredDateFontSize)
    val yearStyle = TextStyle(fontSize = yearFontSize)
    val compactGap = if (isUltraCompact) 4.dp else 6.dp

    fun measureSingleLineWidth(text: String, style: TextStyle): Int {
        return measurer.measure(text = text, style = style, maxLines = 1).size.width
    }

    val yearWidthPx = remember(yearText, yearStyle) {
        measureSingleLineWidth(yearText, yearStyle)
    }

    fun fitsWithYear(dateCandidate: String, gap: Dp, marginDp: Dp = 0.dp): Boolean {
        val gapPx = with(density) { (gap + marginDp).roundToPx() }
        val dateWidthPx = measureSingleLineWidth(dateCandidate, dateStyle)
        return dateWidthPx + gapPx + yearWidthPx <= maxWidthPx
    }

    val primaryDate = when {
        !isCompactTopBar && !isCollapsedByOffset -> fullDateText
        isCompactTopBar && isLandscape && fitsWithYear(weekAndFullDateText, 10.dp, marginDp = 24.dp) ->
            weekAndFullDateText
        else -> mediumCollapsedText
    }
    val primaryGap = if (!isCompactTopBar && !isCollapsedByOffset) {
        preferredGap
    } else if (primaryDate == weekAndFullDateText) {
        10.dp
    } else {
        preferredGap
    }

    val resolvedDateWithYear: Pair<String, Dp>? = when {
        fitsWithYear(primaryDate, primaryGap) -> primaryDate to primaryGap
        fitsWithYear(shortDateText, compactGap) -> shortDateText to compactGap
        fitsWithYear(numericDateText, compactGap) -> numericDateText to compactGap
        else -> null
    }

    if (resolvedDateWithYear != null) {
        val (dateText, gap) = resolvedDateWithYear
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = dateText,
                maxLines = 1,
                modifier = modifier
                    .weight(1f, fill = false)
                    .alignBy(opticalCenterAlignment),
                style = dateStyle,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.width(gap))
            Text(
                text = yearText,
                maxLines = 1,
                modifier = Modifier
                    .wrapContentSize(Alignment.Center)
                    .alignBy(opticalCenterAlignment),
                style = yearStyle,
                overflow = TextOverflow.Ellipsis,
            )
        }
    } else {
        val dateOnlyText = if (measureSingleLineWidth(shortDateText, dateStyle) <= maxWidthPx) {
            shortDateText
        } else {
            numericDateText
        }
        val toggleLabel = stringResource(R.string.top_bar_toggle_year)
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(
                    role = Role.Button,
                    onClickLabel = toggleLabel,
                    onClick = onToggleYearOnly,
                )
                .padding(horizontal = 4.dp, vertical = 2.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            AnimatedContent(
                targetState = if (showYearOnly) yearText else dateOnlyText,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "TopBarDateYearToggle",
            ) { displayedText ->
                Text(
                    text = displayedText,
                    maxLines = 1,
                    style = dateStyle,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = 12.sp,
                        maxFontSize = preferredDateFontSize,
                    ),
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun topBarContent(pattern: String): String {
    val locale = LocalLocale.current.platformLocale
    val formatter = remember(pattern, locale) { DateTimeFormatter.ofPattern(pattern, locale) }
    var dateTime by remember(pattern, locale) { mutableStateOf(LocalDate.now().format(formatter)) }
    LaunchedEffect(pattern, locale) { // Auto update date time when date change
        dateTime = LocalDate.now().format(formatter)
        while (true) {
            val calendar = Calendar.getInstance()
            calendar.add(Calendar.DAY_OF_YEAR, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)
            val setUpdateWaitingTime = (calendar.timeInMillis - System.currentTimeMillis()).coerceAtLeast(1000L)
            delay(setUpdateWaitingTime.milliseconds)
            dateTime = LocalDate.now().format(formatter)
            Log.d("TaskLayoutTopBar", "date time text is updated")
        }
    }
    return dateTime
}

private val opticalCenterAlignment: (Measured) -> Int = { measured ->
    val baseline = measured[FirstBaseline]
    val halfHeight = measured.measuredHeight / 2
    if (baseline != AlignmentLine.Unspecified) (halfHeight + baseline) / 2 else halfHeight
}
