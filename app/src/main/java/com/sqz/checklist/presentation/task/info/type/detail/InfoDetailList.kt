package com.sqz.checklist.presentation.task.info.type.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ShapeDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.info.TaskInfoScope
import com.sqz.checklist.presentation.task.info.type.InfoDialogScaffold
import com.sqz.checklist.ui.common.unit.isUltraCompactWidth
import com.sqz.checklist.ui.common.unit.isUltraShortWindow
import com.sqz.checklist.ui.common.unit.pxToDp
import sqz.checklist.task.api.info.TaskInfo.DetailInfoState

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskInfoScope.InfoDetailList(
    details: List<DetailInfoState>,
    onSelected: (index: Int) -> Unit,
    onDismissRequest: () -> Unit,
    isSmallScreenSize: Boolean,
    modifier: Modifier = Modifier,
) {
    InfoDialogScaffold(
        onDismissRequest = onDismissRequest,
        onDialogBackgroundClick = {},
        isSmallScreenSize = isSmallScreenSize,
        modifier = modifier
    ) {
        ThisTitle()
        Spacer(modifier = Modifier.height(if (isSmallScreenSize) 10.dp else 18.dp))
        ListCard(isSmallScreenSize) {
            itemsIndexed(details) { index, item ->
                CardItem(
                    description = item.detailDescription,
                    type = item.detailType,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = (2.5).dp)
                ) {
                    onSelected(index)
                }
            }
        }
        Spacer(modifier = Modifier.height(if (isSmallScreenSize) 8.dp else 15.dp))
        CancelButton {
            onDismissRequest()
        }
    }
}

@Composable
private fun ColumnScope.CancelButton(onClick: () -> Unit) {
    TextButton(
        modifier = Modifier.align(Alignment.End),
        onClick = onClick
    ) {
        Text(
            text = stringResource(R.string.cancel),
            maxLines = 1,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@Composable
private fun CardItem(
    description: String?,
    type: DetailInfoState.DetailType,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val titleStyle = MaterialTheme.typography.titleMedium
    val labelStyle = MaterialTheme.typography.bodySmall
    val title: String = description ?: type.toLocalString()
    val label: String? = if (description == null) null else type.toLocalString()

    Card(
        modifier = modifier,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                Text(
                    text = title,
                    style = titleStyle,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                label?.let {
                    Text(
                        text = it,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.surfaceContainer,
                                RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        style = labelStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
            )
        }
    }
}

@Composable
@ReadOnlyComposable
private fun DetailInfoState.DetailType.toLocalString(): String {
    return when (this) {
        is DetailInfoState.DetailType.Text -> stringResource(R.string.text)
        is DetailInfoState.DetailType.URL -> stringResource(R.string.url)
        is DetailInfoState.DetailType.Application -> stringResource(R.string.application)
        is DetailInfoState.DetailType.Picture -> stringResource(R.string.picture)
        is DetailInfoState.DetailType.Video -> stringResource(R.string.video)
        is DetailInfoState.DetailType.Audio -> stringResource(R.string.audio)
    }
}

@Composable
private fun ListCard(isSmallScreenSize: Boolean, content: LazyListScope.() -> Unit) {
    val windowSize = LocalWindowInfo.current.containerSize
    val heightLimit = windowSize.height.pxToDp().let {
        when {
            isSmallScreenSize && it < 360.dp -> (it * 0.52f).coerceAtLeast(100.dp)
            isSmallScreenSize -> it
            else -> (it / 3f).let { dvd ->
                if (dvd < 200.dp) 210.dp else dvd
            }
        }
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = heightLimit),
        colors = CardDefaults.cardColors(
            MaterialTheme.colorScheme.surfaceContainer
        ),
        shape = ShapeDefaults.Medium,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 5.dp, vertical = 2.dp),
            content = content,
        )
    }
}

@Composable
private fun ThisTitle() {
    val baseStyle = if (isUltraCompactWidth() || isUltraShortWindow()) {
        MaterialTheme.typography.titleMedium
    } else {
        MaterialTheme.typography.headlineSmall
    }
    val titleStyle = baseStyle.copy(
        fontWeight = FontWeight.Bold
    )
    Text(
        text = stringResource(R.string.detail),
        style = titleStyle,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
}

@Preview
@Composable
private fun InfoDetailListPreview() = with(object : TaskInfoScope {}) {
    InfoDetailList(
        details = listOf(
            DetailInfoState(
                detailDescription = "Description Test",
                detailType = DetailInfoState.DetailType.Text("Test")
            )
        ),
        onSelected = {},
        onDismissRequest = {},
        isSmallScreenSize = false,
    )
}
