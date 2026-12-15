package com.sqz.checklist.ui.nav.group

import androidx.collection.intListOf
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sqz.checklist.R
import com.sqz.checklist.ui.common.TextTooltipBox
import com.sqz.checklist.ui.theme.UISizeLimit
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

/**
 * **This method expected to be called only within this package and its sub-packages.**
 *
 * Wraps a navigation button with optional long-press behavior.
 *
 * Supported modes:
 * - Plain button when both [tooltip] and [menu] are `null`
 * - Tooltip on long press when [tooltip] is not `null`
 * - Popup menu on long press when [menu] is not `null`
 *
 * [tooltip] and [menu] are mutually exclusive. Passing both throws an
 * [IllegalStateException].
 *
 * The [navButton] slot receives:
 * - [MutableInteractionSource] so the caller can connect press interactions to the button UI
 * - `longClicked` to reflect whether the menu-triggering long press is currently active
 *
 * Example with tooltip:
 * ```kotlin
 * NavButtonLongClickScaffold(
 *     tooltip = "Groups", navButton = { interactionSource, _ ->
 *         IconButton(
 *             onClick = onGroupsClick,
 *             interactionSource = interactionSource
 *         ) { Icon(Icons.Default.List, contentDescription = "Groups") }
 *     }
 * )
 * ```
 *
 * Example with menu:
 * ```kotlin
 * NavButtonLongClickScaffold(
 *     tooltip = null, menu = {
 *         DropdownMenuItem(
 *             text = { Text("Rename") }, onClick = {
 *                 onRenameClick()
 *                 true
 *             }
 *         )
 *         false
 *     }, navButton = { interactionSource, longClicked ->
 *         NavButton(
 *             interactionSource = interactionSource,
 *             selected = longClicked,
 *             onClick = onButtonClick
 *         )
 *     }
 * )
 * ```
 */
@Composable
internal fun NavButtonLongClickScaffold(
    tooltip: String? = null,
    menu: @Composable (() -> Boolean)? = null,
    navButton: @Composable (
        interactionSource: MutableInteractionSource, longClicked: Boolean
    ) -> Unit
) {
    if (tooltip != null && menu != null) {
        throw IllegalStateException("Long click cannot handle tooltip & menu at same time!")
    }
    val interactionSource = remember { MutableInteractionSource() }
    if (menu != null) {
        val viewConfiguration = LocalViewConfiguration.current
        var longClicked by remember { mutableStateOf(false) }
        LaunchedEffect(interactionSource) {
            val jobs = mutableMapOf<PressInteraction.Press, Job>()
            interactionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> {
                        longClicked = false
                        val job = this@LaunchedEffect.launch {
                            delay(viewConfiguration.longPressTimeoutMillis.milliseconds)
                            longClicked = true
                        }
                        jobs[interaction] = job
                    }

                    is PressInteraction.Release -> {
                        jobs.remove(interaction.press)?.cancel()
                    }

                    is PressInteraction.Cancel -> {
                        jobs.remove(interaction.press)?.cancel()
                    }
                }
            }
        }
        val moreOptionsLabel = stringResource(R.string.more_options)
        Box(
            modifier = Modifier.semantics {
                onLongClick(label = moreOptionsLabel) {
                    longClicked = true
                    true
                }
            }
        ) {
            navButton(interactionSource, longClicked)
            DropdownMenuPopup(
                expanded = longClicked,
                onDismissRequest = { longClicked = false },
                modifier = Modifier.pointerInput(Unit) {
                    detectTapGestures { longClicked = false }
                },
                popupPositionProvider = MenuDefaults.rememberDropdownMenuPopupPositionProvider(
                    dropdownMenuAnchorPosition = MenuAnchorPosition.Custom(
                        xCandidates = {
                            val centeredX =
                                this.anchorBounds.left + (this.anchorBounds.width - this.menuSize.width) / 2
                            val maximumX =
                                (this.windowSize.width - this.menuSize.width).coerceAtLeast(0)
                            intListOf(centeredX.coerceIn(0, maximumX))
                        },
                        yCandidates = {
                            val aboveAnchorY = this.anchorBounds.top - this.menuSize.height
                            val maximumY =
                                (this.windowSize.height - this.menuSize.height).coerceAtLeast(0)
                            intListOf(aboveAnchorY.coerceIn(0, maximumY))
                        }
                    ),
                ),
            ) {
                UISizeLimit {
                    menu().let { LaunchedEffect(it) { longClicked = it } }
                }
                Spacer(modifier = Modifier.size(1.dp))
            }
        }
    }
    if (tooltip != null) {
        TextTooltipBox(
            text = tooltip,
            content = { navButton(interactionSource, false) },
        )
    }
    if (menu == null && tooltip == null) {
        navButton(interactionSource, false)
    }
}
