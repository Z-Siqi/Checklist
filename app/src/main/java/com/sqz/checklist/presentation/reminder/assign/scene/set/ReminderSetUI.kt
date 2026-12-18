package com.sqz.checklist.presentation.reminder.assign.scene.set

import android.content.Context
import android.content.pm.PackageManager
import android.view.View
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.sqz.checklist.R
import com.sqz.checklist.assembly.settings.SettingsAssembly
import com.sqz.checklist.notification.NotifyManager
import com.sqz.checklist.presentation.reminder.assign.ReminderAssignScope
import com.sqz.checklist.ui.common.dialog.TimeSelectDialog
import sqz.checklist.data.preferences.PreferencesInCache
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue

/** This method expected to be called only within this package and its sub-packages. **/
@Suppress("UnusedReceiverParameter")
@Composable
internal fun ReminderAssignScope.ReminderSetUI(
    allowDialogDismiss: Boolean,
    view: View,
    notifyManager: NotifyManager,
    onDismissRequest: () -> Unit,
    onConfirm: (remindAtMillis: Long) -> Unit,
) {
    val cachePreferences = PreferencesInCache(view.context)
    val settings by remember(view.context) {
        SettingsAssembly.get(view.context).settings.state
    }.collectAsState()
    LaunchedEffect(Unit) {
        if (!cachePreferences.checkBackgroundManageApp()) {
            if (!checkInstalledApp(view.context)) {
                return@LaunchedEffect
            }
            cachePreferences.checkBackgroundManageApp(true)
        }
    }
    TimeSelectDialog(
        onDismissRequest = onDismissRequest,
        onConfirmClick = { delayMillis ->
            val remindAtMillis = System.currentTimeMillis() + delayMillis
            if (!notifyManager.hasAlarmPermission(view.context) &&
                settings.reminder.showExactAlarmWarning
            ) {
                Toast.makeText(
                    view.context,
                    R.string.no_SCHEDULE_EXACT_ALARM_permission_explain,
                    Toast.LENGTH_SHORT,
                ).show()
            }
            onConfirm(remindAtMillis)
        },
        onFailed = onDismissRequest,
        view = view,
        allowDismissRequest = allowDialogDismiss,
    )
}

/** @return A Boolean value. `true` for detected, otherwise not. **/
@Suppress("SpellCheckingInspection")
private fun checkInstalledApp(context: Context): Boolean {
    var found = false
    val packageManager = context.packageManager
    try {
        packageManager.getPackageInfo("me.piebridge.brevent", 0)
        Toast.makeText(
            context,
            context.getString(R.string.note_brevent),
            Toast.LENGTH_LONG,
        ).show()
        found = true
    } catch (_: PackageManager.NameNotFoundException) {
    }
    try {
        packageManager.getPackageInfo("github.tornaco.android.thanos.pro", 0)
        Toast.makeText(
            context,
            context.getString(R.string.note_thanox),
            Toast.LENGTH_LONG,
        ).show()
        found = true
    } catch (_: PackageManager.NameNotFoundException) {
    }
    return found
}
