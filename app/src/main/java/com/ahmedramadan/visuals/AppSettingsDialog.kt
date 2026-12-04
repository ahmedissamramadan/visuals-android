package com.ahmedramadan.visuals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The classic "More options" dialog: display modes, a data refresh, the update check
 * and the way into the admin console. It holds no state of its own - the screen owns
 * every value and every effect.
 */
@Composable
internal fun AppSettingsDialog(
    pal: ArtPalette,
    language: AppLanguage,
    showcaseMode: Boolean,
    showMorningBrief: Boolean,
    calmMode: Boolean,
    updateStatus: String,
    updateDownloadUrl: String,
    onDismiss: () -> Unit,
    onShowcaseChange: (Boolean) -> Unit,
    onMorningBriefChange: (Boolean) -> Unit,
    onCalmChange: (Boolean) -> Unit,
    onRefreshAll: () -> Unit,
    onCheckUpdates: () -> Unit,
    onDownloadUpdate: () -> Unit,
    onToggleAdmin: () -> Unit
) {
    fun tr(key: Str, vararg args: Any?) = key.text(language, *args)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(tr(Str.APP_SETTINGS)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(Str.CLIENT_SHOWCASE_MODE))
                    Switch(checked = showcaseMode, onCheckedChange = onShowcaseChange)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(Str.SHOW_MORNING_BRIEF))
                    Switch(checked = showMorningBrief, onCheckedChange = onMorningBriefChange)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(tr(Str.CALM_SPACING_MODE))
                    Switch(checked = calmMode, onCheckedChange = onCalmChange)
                }
                Button(onClick = onRefreshAll, modifier = Modifier.fillMaxWidth()) {
                    Text(tr(Str.REFRESH_ALL_DATA))
                }
                OutlinedButton(onClick = onCheckUpdates, modifier = Modifier.fillMaxWidth()) {
                    Text(tr(Str.CHECK_FOR_APP_UPDATES))
                }
                if (updateStatus.isNotEmpty()) {
                    Text(updateStatus, fontSize = 12.sp, color = pal.muted)
                }
                if (updateDownloadUrl.isNotEmpty()) {
                    Button(onClick = onDownloadUpdate, modifier = Modifier.fillMaxWidth()) {
                        Text(tr(Str.DOWNLOAD_UPDATE_NOW))
                    }
                }
                TextButton(onClick = onToggleAdmin, modifier = Modifier.fillMaxWidth()) {
                    Text(tr(Str.OPEN_COMMAND_STUDIO_ADMIN))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(tr(Str.SETTINGS_CLOSE))
            }
        }
    )
}
