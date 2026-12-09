package dev.ell.pillora.ui.screens.settings.notifications

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.settings.components.SettingsClickableRow
import dev.ell.pillora.ui.screens.settings.components.SettingsSwitchRow
import dev.ell.pillora.ui.theme.PilloraTheme

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun NotificationSettingsSection(
    remindersEnabled: Boolean,
    onRemindersEnabledChange: (Boolean) -> Unit,
    soundEnabled: Boolean,
    onSoundEnabledChange: (Boolean) -> Unit,
    selectedSoundTitle: String,
    onSelectSoundClick: () -> Unit,
    vibrationEnabled: Boolean,
    onVibrationEnabledChange: (Boolean) -> Unit,
    onTestVibrationClick: () -> Unit,
    snoozeMinutes: Int,
    onSnoozeClick: () -> Unit,
    onWaterReminderClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Column(modifier = Modifier.padding(2.dp)) {

            SettingsSwitchRow(
                title = "Enable Reminders",
                subtitle = "Master switch for medicine alarms",
                checked = remindersEnabled,
                onCheckedChange = onRemindersEnabledChange,
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            SettingsSwitchRow(
                title = "Reminder Sound",
                subtitle = "Play audio sound for notifications",
                checked = soundEnabled,
                onCheckedChange = onSoundEnabledChange,
                enabled = remindersEnabled,
            )

            if (soundEnabled && remindersEnabled) {
                Spacer(modifier = Modifier.padding(top = 6.dp))
                SettingsClickableRow(
                    title = "Selected Sound",
                    value = selectedSoundTitle,
                    onClick = onSelectSoundClick,
                    enabled = remindersEnabled,
                )
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Vibration",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (remindersEnabled) MaterialTheme.colorScheme.onBackground else Color.Gray,
                    )
                    Text(
                        text = "Vibrate device for medicine alerts",
                        fontSize = 11.sp,
                        color = Color.Gray,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (vibrationEnabled && remindersEnabled) {
                        TextButton(onClick = onTestVibrationClick) {
                            Text("Test", fontSize = 11.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                    }

                    Switch(
                        checked = vibrationEnabled,
                        onCheckedChange = onVibrationEnabledChange,
                        enabled = remindersEnabled,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = PrimaryGreen,
                        ),
                    )
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            SettingsClickableRow(
                title = "Snooze Duration",
                value = "$snoozeMinutes min",
                onClick = onSnoozeClick,
                enabled = remindersEnabled,
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

            SettingsClickableRow(
                title = "Water Reminder Alarms",
                value = "Configure",
                onClick = onWaterReminderClick,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun NotificationSettingsSectionPreview() {
    PilloraTheme {
        NotificationSettingsSection(
            remindersEnabled = true,
            onRemindersEnabledChange = {},
            soundEnabled = true,
            onSoundEnabledChange = {},
            selectedSoundTitle = "Default Notification",
            onSelectSoundClick = {},
            vibrationEnabled = true,
            onVibrationEnabledChange = {},
            onTestVibrationClick = {},
            snoozeMinutes = 10,
            onSnoozeClick = {},
            onWaterReminderClick = {},
        )
    }
}
