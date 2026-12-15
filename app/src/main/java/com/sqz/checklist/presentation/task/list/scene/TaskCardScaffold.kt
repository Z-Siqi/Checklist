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
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.ShapeDefaults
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
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.common.unit.CardHeight
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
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

    @Stable
    internal data class SubTitleState(
        val text: String,
        val textTooltip: String = text,
        val tooltipEnabled: Boolean = false,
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
@Composable
internal fun TaskCardScaffold(
    titleState: TaskCardScaffold.TitleState,
    subTitleState: TaskCardScaffold.SubTitleState,
    backgroundColor: Color,
    backgroundBorder: BorderStroke,
    backgroundShape: TaskCardScaffold.BgShape,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    val bottomRowHeight = maxOf(
        CardHeight.dp * 0.38f,
        with(density) { ((14.sp).toPx() * 2.5f).toDp() },
    )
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
                text = subTitleState.text,
                tooltipText = subTitleState.textTooltip,
                enableTooltip = subTitleState.tooltipEnabled,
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
    val twoLinesHeightDp =
        with(LocalDensity.current) { ((21.sp).toPx() * 2.5f).toDp() }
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
                fontWeight = FontWeight.Normal, //FontWeight.Medium
            )
        }
    }
}

@Composable
private fun TaskSubDescription(
    text: String,
    tooltipText: String,
    enableTooltip: Boolean,
    maxHeightDp: Dp,
    modifier: Modifier,
) {
    val density = LocalDensity.current
    BoxWithConstraints(
        modifier = modifier.heightIn(max = maxHeightDp),
        contentAlignment = Alignment.BottomStart
    ) {
        val measurer = rememberTextMeasurer()
        val raw = text.replace(
            Regex("(\\d{1,2}) (\\p{Alpha}+) (\\d{4})"), "$1\u00A0$2\u00A0$3"
        )
        val normalStyle = TextStyle(
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            platformStyle = PlatformTextStyle(includeFontPadding = false)
        )
        val smallStyle = normalStyle.copy(
            fontSize = 12.sp / 1.8f,
            lineHeight = 14.sp / 1.8f
        )
        val maxW = constraints.maxWidth
        val maxH = min(constraints.maxHeight, with(density) { maxHeightDp.roundToPx() })
        val fitsNormal = remember(raw, maxW, maxH) {
            val result = measurer.measure(
                text = AnnotatedString(raw),
                style = normalStyle,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                constraints = Constraints(maxWidth = maxW, maxHeight = maxH)
            )
            !result.hasVisualOverflow
        }
        val finalText = if (fitsNormal) raw else raw.replace("\n", "")
        val finalStyle = if (fitsNormal) normalStyle else smallStyle
        TextTooltipBox(
            text = tooltipText,
            enable = enableTooltip
        ) {
            Text(
                text = finalText,
                style = finalStyle,
                maxLines = 2,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 5.sp,
                    maxFontSize = finalStyle.fontSize
                ),
                overflow = TextOverflow.Visible,
                modifier = Modifier.padding(start = 5.dp, bottom = 3.dp)
            )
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
