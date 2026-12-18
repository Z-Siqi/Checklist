package com.sqz.checklist.presentation.task.list.scene

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.formatTaskCreateDateText
import com.sqz.checklist.ui.common.unit.formatTaskRemindedDescription
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.taskCardDescriptionHeight
import com.sqz.checklist.ui.common.unit.taskCardSubTitleRowHeight
import kotlinx.datetime.LocalDate
import java.util.Calendar
import kotlin.math.min

/** This method expected to be called only within this package and its sub-packages. **/
internal object TaskCardScaffold {

    @Stable
    internal data class TitleState(
        val text: String,
        val onOverflowedClick: () -> Unit,
        val onLongClick: () -> Unit,
        val titleEndRowButton: @Composable () -> Unit,
    )

    @Immutable
    internal enum class SubTitleKind {
        CreateDate,
        Reminded,
    }

    @Immutable
    internal data class CompactFallback(
        val label: String,
        val tooltip: String,
    )

    @Stable
    internal data class SubTitleState(
        val text: String,
        val kind: SubTitleKind = SubTitleKind.CreateDate,
        val textTooltip: String = text,
        val tooltipEnabled: Boolean = false,
        val compactFallback: CompactFallback? = null,
        val subTitleEndRowButtons: @Composable () -> Unit,
    )

    @Immutable
    internal enum class BgShape(val shape: Shape) {
        Whole(ShapeDefaults.ExtraLarge),
        TopWhole(ShapeDefaults.let {
            val corner = it.Medium
            it.ExtraLarge.copy(bottomStart = corner.bottomStart, bottomEnd = corner.bottomEnd)
        }),
        CenterWhole(ShapeDefaults.Large),
        BottomWhole(ShapeDefaults.let {
            val corner = it.Medium
            it.ExtraLarge.copy(topStart = corner.topStart, topEnd = corner.topEnd)
        }),
    }
}

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun TaskListScope.TaskCardScaffold(
    titleState: TaskCardScaffold.TitleState,
    subTitleState: TaskCardScaffold.SubTitleState,
    backgroundColor: Color,
    backgroundBorder: BorderStroke,
    backgroundShape: TaskCardScaffold.BgShape,
    modifier: Modifier,
) {
    val bottomRowHeight = taskCardSubTitleRowHeight()
    TaskCardBackground(
        color = backgroundColor,
        border = backgroundBorder,
        shape = backgroundShape.shape,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.Top,
        ) {
            TaskDescription(
                description = titleState.text,
                onOverflowedClick = titleState.onOverflowedClick,
                onLongClick = titleState.onLongClick,
                modifier = Modifier.weight(1f),
            )
            titleState.titleEndRowButton()
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(bottomRowHeight),
            verticalAlignment = Alignment.Bottom
        ) {
            TaskSubDescription(
                subTitleState = subTitleState,
                maxHeightDp = bottomRowHeight,
                modifier = Modifier.weight(1f)
            )
            subTitleState.subTitleEndRowButtons()
        }
    }
}

@Composable
private fun TaskDescription(
    description: String,
    onOverflowedClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val twoLinesHeightDp = taskCardDescriptionHeight()
    Card(
        modifier = modifier.padding(top = 8.dp),
        colors = CardDefaults.cardColors(Color.Transparent),
    ) {
        var overflowState by remember { mutableStateOf(false) }
        val interactionSource = remember { MutableInteractionSource() }
        val clickableModifier = Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = if (overflowState) LocalIndication.current else null,
            onLongClick = onLongClick,
            onClick = {
                if (overflowState) onOverflowedClick()
            },
        )
        Box(
            modifier = clickableModifier
                .fillMaxWidth()
                .height(twoLinesHeightDp)
        ) {
            Text(
                text = description,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(start = 5.dp),
                fontSize = 21.sp,
                lineHeight = 24.sp,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { overflowState = it.hasVisualOverflow },
                maxLines = 2,
                fontWeight = FontWeight.Normal,
            )
        }
    }
}

private val nonBreakingDateRegex = Regex("(\\d{1,2}) (\\p{Alpha}+) (\\d{4})")
private val canonicalSampleDate = LocalDate(2026, 8, 28)

private fun normalizeTaskDateLineBreaks(text: String): String =
    text.replace(nonBreakingDateRegex, "$1\u00A0$2\u00A0$3")

@Composable
private fun taskCardSubTitleStyle(): TextStyle = TextStyle(
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
    lineHeight = 14.sp,
    color = MaterialTheme.colorScheme.onSurfaceVariant,
    platformStyle = PlatformTextStyle(includeFontPadding = false),
)

@Composable
private fun canonicalSubTitleSample(kind: TaskCardScaffold.SubTitleKind): String = when (kind) {
    TaskCardScaffold.SubTitleKind.CreateDate -> formatTaskCreateDateText(canonicalSampleDate)
    TaskCardScaffold.SubTitleKind.Reminded -> {
        val sampleMillis = remember {
            Calendar.getInstance().apply {
                set(2026, Calendar.AUGUST, 28, 22, 30, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        formatTaskRemindedDescription(sampleMillis)
            ?: formatTaskCreateDateText(canonicalSampleDate)
    }
}

@Composable
private fun doesCanonicalTaskDateFit(
    canonicalText: String,
    maxWidthPx: Int,
    maxHeightPx: Int,
): Boolean {
    if (maxWidthPx <= 0 || maxHeightPx <= 0) return false
    val measurer = rememberTextMeasurer()
    val style = taskCardSubTitleStyle()
    val normalized = remember(canonicalText) { normalizeTaskDateLineBreaks(canonicalText) }
    return remember(normalized, style, maxWidthPx, maxHeightPx) {
        val result = measurer.measure(
            text = AnnotatedString(normalized),
            style = style,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            constraints = Constraints(maxWidth = maxWidthPx, maxHeight = maxHeightPx),
        )
        !result.hasVisualOverflow
    }
}

@Composable
private fun TaskSubDescription(
    subTitleState: TaskCardScaffold.SubTitleState,
    maxHeightDp: Dp,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier.heightIn(max = maxHeightDp),
        contentAlignment = Alignment.BottomStart
    ) {
        val normalStyle = taskCardSubTitleStyle()
        val raw = remember(subTitleState.text) {
            normalizeTaskDateLineBreaks(subTitleState.text)
        }
        val availableWidthPx = (constraints.maxWidth - with(density) { 11.dp.roundToPx() })
            .coerceAtLeast(0)
        val availableHeightPx = (
            min(constraints.maxHeight, with(density) { maxHeightDp.roundToPx() }) -
                with(density) { 3.dp.roundToPx() }
            ).coerceAtLeast(0)
        val fitsNormal = doesCanonicalTaskDateFit(
            canonicalText = canonicalSubTitleSample(subTitleState.kind),
            maxWidthPx = availableWidthPx,
            maxHeightPx = availableHeightPx,
        )
        if (fitsNormal) {
            TextTooltipBox(
                text = subTitleState.textTooltip,
                enable = subTitleState.tooltipEnabled
            ) {
                Text(
                    text = raw,
                    style = normalStyle,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 5.dp, end = 6.dp, bottom = 3.dp)
                )
            }
        } else if (subTitleState.compactFallback != null) {
            TextTooltipBox(
                text = subTitleState.compactFallback.tooltip,
                enable = true,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.padding(start = 5.dp, end = 6.dp, bottom = 3.dp),
                ) {
                    Text(
                        text = subTitleState.compactFallback.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                        ),
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(
                            minFontSize = 9.sp,
                            maxFontSize = 12.sp,
                        ),
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskCardBackground(
    color: Color,
    border: BorderStroke,
    shape: Shape,
    modifier: Modifier,
    content: @Composable (ColumnScope.() -> Unit),
) {
    val horizontalPadding = if (isUltraCompactWidth()) 8.dp else 12.dp
    OutlinedCard(
        modifier = modifier,
        colors = CardDefaults.cardColors(color),
        border = border,
        shape = shape
    ) {
        Column(
            modifier = Modifier.padding(
                bottom = 7.dp,
                top = 5.dp,
                start = horizontalPadding,
                end = horizontalPadding,
            ),
            verticalArrangement = Arrangement.Center,
            content = content,
        )
    }
}
