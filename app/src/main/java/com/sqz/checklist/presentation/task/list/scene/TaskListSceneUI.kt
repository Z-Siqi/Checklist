package com.sqz.checklist.presentation.task.list.scene

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sqz.checklist.R
import com.sqz.checklist.presentation.task.list.TaskListScope
import com.sqz.checklist.presentation.task.list.TaskListViewModel
import com.sqz.checklist.presentation.task.list.scene.item.TaskCardUI
import com.sqz.checklist.ui.common.unit.useNavigationRail
import kotlinx.coroutines.delay
import sqz.checklist.common.EffectFeedback
import sqz.checklist.task.api.list.TaskList
import kotlin.coroutines.cancellation.CancellationException
import kotlin.time.Duration.Companion.milliseconds

/** This method expected to be called only within this package and its sub-packages. **/
@Composable
internal fun TaskListScope.TaskListSceneUI(
    viewModel: TaskListViewModel,
    onSearchCancel: () -> Unit,
    view: android.view.View,
    feedback: EffectFeedback,
    lazyListState: LazyListState = rememberLazyListState(),
    listModifier: Modifier = Modifier,
) {
    val listInventory by viewModel.listInventory.collectAsState().also {
        if (it.value is TaskList.Inventory.Loading) {
            throw IllegalAccessException("Should not be loading state")
        }
    }

    Box(modifier = listModifier) {
        if (listInventory is TaskList.Inventory.Default) {
            DefaultList(
                scrollState = lazyListState,
                listData = listInventory as TaskList.Inventory.Default,
                view = view,
                feedback = feedback,
                viewModel = viewModel
            )
        }
        if (listInventory is TaskList.Inventory.Search) {
            SearchList(
                scrollState = lazyListState,
                listData = listInventory as TaskList.Inventory.Search,
                onSearchCancel = onSearchCancel,
                view = view,
                feedback = feedback,
                viewModel = viewModel
            )
        }
    }

    if (viewModel.undoState.collectAsState().value) {
        // close undo listener
        LocalWindowInfo.current.isWindowFocused.let {
            if (!it) {
                viewModel.setUndoBreakFactor(null)
            } else {
                LaunchedEffect(Unit) {
                    var maxLoop = 50
                    while (maxLoop > 1) {
                        delay(168.milliseconds)
                        viewModel.setUndoBreakFactor(lazyListState)
                        maxLoop--
                    }
                }
            }
        }
        // undo button
        UndoButton(
            view = view,
            onClick = viewModel::onUndoClick,
        )
    } else LaunchedEffect(Unit) {
        viewModel.resetUndoReminder()

        // run this once undo state false, then loop 1 min a time
        viewModel.removeRemindedInfoByTime(androidContext = view.context)
    }
}

private val listVerticalGap = 12.dp

@Composable
private fun TaskListScope.DefaultList(
    scrollState: LazyListState,
    listData: TaskList.Inventory.Default,
    view: android.view.View,
    feedback: EffectFeedback,
    viewModel: TaskListViewModel,
) {
    val remindedList by listData.remindedList.collectAsState(initial = listOf())
    val pinnedList by listData.pinnedList.collectAsState(initial = listOf())
    val primaryList by listData.primaryList.collectAsState(initial = listOf())

    val navBarsPaddingValues = WindowInsets.navigationBars.asPaddingValues().let {
        if (!useNavigationRail(288.dp)) return@let PaddingValues(0.dp)
        return@let it
    }

    LazyColumn(
        state = scrollState,
        contentPadding = navBarsPaddingValues
    ) {
        if (remindedList.isNotEmpty()) defaultListTitleItem(
            text = { stringResource(R.string.recently_reminded) },
            textColor = {
                lerp(
                    start = MaterialTheme.colorScheme.onTertiaryContainer,
                    stop = MaterialTheme.colorScheme.outline,
                    fraction = 0.35f
                )
            }
        )
        items(
            items = remindedList,
            key = { "${TaskList.ListType.Reminded}_${it.taskViewData.task.id}" }
        ) {
            Row(Modifier.animateItem()) {
                TaskCardUI(
                    task = viewModel.safeTaskItemModel(it),
                    listType = TaskList.ListType.Reminded,
                    onFinished = {
                        viewModel.onFinished(it, scrollState, view.context)
                    },
                    feedback = feedback,
                    fromList = remindedList,
                )
            }
        }
        if (pinnedList.isNotEmpty()) defaultListTitleItem(
            text = { stringResource(R.string.pinned_task) },
            textColor = {
                lerp(
                    start = MaterialTheme.colorScheme.onPrimaryContainer,
                    stop = MaterialTheme.colorScheme.outline,
                    fraction = 0.35f
                )
            }
        )
        items(
            items = pinnedList,
            key = { "${TaskList.ListType.Pinned}_${it.taskViewData.task.id}" }
        ) {
            Row(Modifier.animateItem()) {
                TaskCardUI(
                    task = viewModel.safeTaskItemModel(it),
                    listType = TaskList.ListType.Pinned,
                    onFinished = {
                        viewModel.onFinished(it, scrollState, view.context)
                    },
                    feedback = feedback,
                    fromList = pinnedList,
                )
            }
        }
        if (remindedList.isEmpty() && pinnedList.isEmpty()) item {
            Spacer(modifier = Modifier.height(listVerticalGap))
        } else defaultListTitleItem(
            text = { stringResource(R.string.todo_tasks) },
            textColor = { MaterialTheme.colorScheme.onSurfaceVariant }
        )
        items(
            items = primaryList,
            key = { "${TaskList.ListType.Primary}_${it.taskViewData.task.id}" }
        ) {
            Row(Modifier.animateItem()) {
                TaskCardUI(
                    task = viewModel.safeTaskItemModel(it),
                    listType = TaskList.ListType.Primary,
                    onFinished = {
                        viewModel.onFinished(it, scrollState, view.context)
                    },
                    feedback = feedback,
                )
            }
        }
        val listBottomGap = listVerticalGap.let {
            val navH = navBarsPaddingValues.calculateBottomPadding()
            if (it > navH) return@let it
            return@let navH - it
        }
        item { Spacer(modifier = Modifier.height(listBottomGap)) }
    }
}

private fun LazyListScope.defaultListTitleItem(
    text: @Composable () -> String, textColor: @Composable () -> Color
) = item {
    val backgroundModifier = Modifier
        .background(MaterialTheme.colorScheme.surfaceContainerLow, CircleShape)
        .padding(vertical = 3.dp, horizontal = 12.dp)
    Column(Modifier.animateItem()) {
        Spacer(modifier = Modifier.height(listVerticalGap + 4.dp))
        Text(
            text = text(),
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            color = textColor(),
            modifier = Modifier
                .padding(start = 18.dp)
                .semantics { heading() } then backgroundModifier,
        )
    }
}

@Composable
private fun TaskListScope.SearchList(
    scrollState: LazyListState,
    listData: TaskList.Inventory.Search,
    onSearchCancel: () -> Unit,
    view: android.view.View,
    feedback: EffectFeedback,
    viewModel: TaskListViewModel,
) {
    val searchQuery = listData.searchQuery
    val searchList by listData.inSearchList.collectAsState(initial = listOf())

    var foldHideProgress by remember { mutableFloatStateOf(0f) }

    PredictiveBackHandler { progressFlow ->
        try {
            progressFlow.collect { backEvent ->
                // Use backEvent.progress (0.0 to 1.0) to update your UI/animations
                foldHideProgress = backEvent.progress
            }
            // Gesture completed successfully (progress reaches 1.0)
            viewModel.setSearchState(false)
            onSearchCancel()
        } catch (_: CancellationException) {
            // Gesture was canceled by the user reversing the swipe
        }
    }

    val navBarsPaddingValues = WindowInsets.navigationBars.asPaddingValues().let {
        if (!useNavigationRail(288.dp)) return@let PaddingValues(bottom = listVerticalGap)
        return@let PaddingValues(
            start = it.calculateLeftPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
            end = it.calculateRightPadding(androidx.compose.ui.platform.LocalLayoutDirection.current),
            top = it.calculateTopPadding(),
            bottom = it.calculateBottomPadding() + listVerticalGap,
        )
    }

    val density = LocalDensity.current
    var measuredSearchBarHeightPx by remember { mutableIntStateOf(0) }
    val fallbackSearchBarHeight: Dp = 42.dp + with(density) { ((24.sp).toPx() * 1.5f).toDp() }
    val searchBarHeight: Dp = if (measuredSearchBarHeightPx > 0) {
        with(density) { measuredSearchBarHeightPx.toDp() } + listVerticalGap
    } else {
        fallbackSearchBarHeight
    }

    LazyColumn(
        state = scrollState,
        contentPadding = navBarsPaddingValues,
    ) {
        item {
            Spacer(
                modifier = Modifier.height(searchBarHeight - (searchBarHeight * foldHideProgress))
            )
        }
        items(
            items = searchList,
            key = { it.taskViewData.task.id }
        ) {
            Row(Modifier.animateItem()) {
                TaskCardUI(
                    task = viewModel.safeTaskItemModel(it),
                    listType = TaskList.ListType.Search,
                    onFinished = {
                        viewModel.onFinished(it, scrollState, view.context)
                    },
                    feedback = feedback,
                )
            }
        }
    }

    SlideUpDisappear(progress = foldHideProgress) {
        TaskSearchBar(
            searchQuery = searchQuery,
            onSearchQueryChange = viewModel::onSearchQueryChange,
            modifier = Modifier.onSizeChanged { measuredSearchBarHeightPx = it.height },
        )
    }
}

@Composable
private fun SlideUpDisappear(
    progress: Float, modifier: Modifier = Modifier, content: @Composable () -> Unit
) {
    Box(
        modifier = modifier.graphicsLayer {
            val p = progress.coerceIn(0f, 1f)
            translationY = -size.height * p
            alpha = 1f - p
        }
    ) { content() }
}
