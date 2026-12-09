package dev.ell.pillora.ui.screens.settings.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.ui.screens.settings.SettingsContent
import dev.ell.pillora.ui.theme.PilloraTheme

@Preview(name = "Settings Screen Preview", showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    PilloraTheme {
        SettingsContent(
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
            themeMode = "SYSTEM",
            onThemeClick = {},
            onViewPrivacy = {},
            onBackupExport = {},
            onBackupRestore = {},
            onShowEmergencyCard = {},
        )
    }
}
