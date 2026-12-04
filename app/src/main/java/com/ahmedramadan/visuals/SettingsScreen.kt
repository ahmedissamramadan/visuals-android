package com.ahmedramadan.visuals

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun SettingsScreen(
    pal: ArtPalette,
    language: AppLanguage,
    themeMode: ThemeMode,
    notificationsEnabled: Boolean,
    notificationsAllowed: Boolean,
    displayName: String,
    signedIn: Boolean,
    onLanguage: (AppLanguage) -> Unit,
    onThemeMode: (ThemeMode) -> Unit,
    onNotifications: (Boolean) -> Unit,
    onAllowNotifications: () -> Unit,
    onSignOut: () -> Unit,
    onMoreOptions: () -> Unit,
    onClose: () -> Unit
) {
    val text = SettingsStrings.of(language)

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(pal.bg)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text.title, color = pal.text, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                IconButton(onClick = onClose) {
                    Icon(
                        painter = painterResource(R.drawable.ic_art_settings),
                        contentDescription = text.close,
                        tint = pal.muted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Section(pal, text.languageSection) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = language == AppLanguage.AR,
                        onClick = { onLanguage(AppLanguage.AR) },
                        label = { Text(text.arabic) }
                    )
                    FilterChip(
                        selected = language == AppLanguage.EN,
                        onClick = { onLanguage(AppLanguage.EN) },
                        label = { Text(text.english) }
                    )
                }
            }

            Section(pal, text.themeSection) {
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = themeMode == ThemeMode.SYSTEM,
                        onClick = { onThemeMode(ThemeMode.SYSTEM) },
                        label = { Text(text.themeSystem) }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.LIGHT,
                        onClick = { onThemeMode(ThemeMode.LIGHT) },
                        label = { Text(text.themeLight) }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.DARK,
                        onClick = { onThemeMode(ThemeMode.DARK) },
                        label = { Text(text.themeDark) }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.ACID,
                        onClick = { onThemeMode(ThemeMode.ACID) },
                        label = { Text(text.themeAcid) }
                    )
                    FilterChip(
                        selected = themeMode == ThemeMode.COBALT,
                        onClick = { onThemeMode(ThemeMode.COBALT) },
                        label = { Text(text.themeCobalt) }
                    )
                }
            }

            Section(pal, text.notificationsSection) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.padding(end = 12.dp)) {
                        Text(text.notificationsSwitch, color = pal.text, fontSize = 14.sp)
                        Text(text.notificationsHint, color = pal.muted, fontSize = 11.sp)
                    }
                    Switch(checked = notificationsEnabled, onCheckedChange = onNotifications)
                }
                if (notificationsEnabled && !notificationsAllowed) {
                    TextButton(onClick = onAllowNotifications) {
                        Text(text.allowNotifications, color = pal.accent, fontSize = 13.sp)
                    }
                }
            }

            Section(pal, text.accountSection) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text.displayName, color = pal.muted, fontSize = 11.sp)
                        Text(
                            if (signedIn) displayName else text.guest,
                            color = pal.text,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (signedIn) {
                        TextButton(onClick = onSignOut) {
                            Text(text.signOut, color = DangerRed, fontSize = 13.sp)
                        }
                    }
                }
            }

            TextButton(onClick = onMoreOptions) {
                Text(text.moreOptions, color = pal.muted, fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun Section(pal: ArtPalette, title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(pal.surface, RoundedCornerShape(14.dp))
            .border(1.dp, pal.border, RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(title, color = pal.muted, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        content()
    }
}
