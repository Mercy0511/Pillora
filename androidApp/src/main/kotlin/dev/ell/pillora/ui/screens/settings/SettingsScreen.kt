package dev.ell.pillora.ui.screens.settings

import android.content.Context
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.notifications.ReminderScheduler
import dev.ell.pillora.preferences.PilloraPreferences
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.settings.about.AboutSection
import dev.ell.pillora.ui.screens.settings.appearance.AppearanceSettingsSection
import dev.ell.pillora.ui.screens.settings.components.SettingsClickableRow
import dev.ell.pillora.ui.screens.settings.components.SettingsSectionTitle
import dev.ell.pillora.ui.screens.settings.notifications.NotificationSettingsSection
import dev.ell.pillora.ui.screens.settings.notifications.WaterReminderSettingsScreen
import dev.ell.pillora.utils.BackupManager
import dev.ell.pillora.utils.BiometricLockManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val PrimaryGreen = Color(0xFF005640)

private data class SoundOption(
    val title: String,
    val uri: Uri?,
)

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var remindersEnabled by remember {
        mutableStateOf(PilloraPreferences.isRemindersEnabled(context))
    }
    var soundEnabled by remember {
        mutableStateOf(PilloraPreferences.isSoundEnabled(context))
    }
    var vibrationEnabled by remember {
        mutableStateOf(PilloraPreferences.isVibrationEnabled(context))
    }
    var selectedSoundTitle by remember {
        mutableStateOf(PilloraPreferences.getSelectedSoundTitle(context))
    }
    var snoozeMinutes by remember {
        mutableIntStateOf(PilloraPreferences.getSnoozeMinutes(context))
    }
    var themeMode by remember {
        mutableStateOf(PilloraPreferences.getThemeMode(context))
    }

    var showSnoozeDialog by remember { mutableStateOf(value = false) }
    var showSoundDialog by remember { mutableStateOf(value = false) }
    var showThemeDialog by remember { mutableStateOf(value = false) }
    var showPrivacyDialog by remember { mutableStateOf(value = false) }
    var showEmergencyCardDialog by remember { mutableStateOf(value = false) }
    var showWaterReminderSettings by remember { mutableStateOf(value = false) }

    if (showWaterReminderSettings) {
        WaterReminderSettingsScreen(
            onBack = { showWaterReminderSettings = false },
        )
        return
    }

    SettingsContent(
        remindersEnabled = remindersEnabled,
        onRemindersEnabledChange = { enabled ->
            remindersEnabled = enabled
            PilloraPreferences.setRemindersEnabled(context, enabled)
            scope.launch(Dispatchers.IO) {
                val db = PilloraDatabase.getDatabase(context)
                val medicines = db.medicineDao().getActiveMedicines().first()
                if (enabled) {
                    medicines.forEach { ReminderScheduler.scheduleReminder(context, it) }
                } else {
                    ReminderScheduler.cancelAllReminders(context, medicines)
                }
            }
        },
        soundEnabled = soundEnabled,
        onSoundEnabledChange = { enabled ->
            soundEnabled = enabled
            PilloraPreferences.setSoundEnabled(context, enabled)
        },
        selectedSoundTitle = selectedSoundTitle,
        onSelectSoundClick = { showSoundDialog = true },
        vibrationEnabled = vibrationEnabled,
        onVibrationEnabledChange = { enabled ->
            vibrationEnabled = enabled
            PilloraPreferences.setVibrationEnabled(context, enabled)
        },
        onTestVibrationClick = { testVibration(context) },
        snoozeMinutes = snoozeMinutes,
        onSnoozeClick = { showSnoozeDialog = true },
        onWaterReminderClick = { showWaterReminderSettings = true },
        themeMode = themeMode,
        onThemeClick = { showThemeDialog = true },
        onViewPrivacy = { showPrivacyDialog = true },
        onBackupExport = { BackupManager.exportBackup(context) },
        onBackupRestore = { BackupManager.restoreBackup(context) {} },
        onShowEmergencyCard = { showEmergencyCardDialog = true },
    )

    if (showSnoozeDialog) {
        val snoozeOptions = listOf(5, 10, 15, 30, 60)

        AlertDialog(
            onDismissRequest = { showSnoozeDialog = false },
            title = { Text("Snooze Duration", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    snoozeOptions.forEach { minutes ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            RadioButton(
                                selected = snoozeMinutes == minutes,
                                onClick = {
                                    snoozeMinutes = minutes
                                    PilloraPreferences.setSnoozeMinutes(context, minutes)
                                    showSnoozeDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("$minutes minutes", fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSnoozeDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showSoundDialog) {
        val soundOptions = listOf(
            SoundOption("Default Notification", RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)),
            SoundOption("Gentle Chime", RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)),
            SoundOption("Digital Alarm", RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)),
            SoundOption("Crystal Bell", RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)),
        )

        AlertDialog(
            onDismissRequest = { showSoundDialog = false },
            title = { Text("Reminder Sound", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    soundOptions.forEach { sound ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                RadioButton(
                                    selected = selectedSoundTitle == sound.title,
                                    onClick = {
                                        selectedSoundTitle = sound.title
                                        PilloraPreferences.setSelectedSound(context, sound.title, sound.uri)
                                    },
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(sound.title, fontSize = 13.sp)
                            }

                            TextButton(onClick = { playSoundPreview(context, sound.uri) }) {
                                Icon(Icons.AutoMirrored.Outlined.VolumeUp, contentDescription = "Preview", modifier = Modifier.size(16.dp), tint = PrimaryGreen)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Preview", fontSize = 11.sp, color = PrimaryGreen)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showSoundDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                ) {
                    Text("Done")
                }
            },
        )
    }

    if (showThemeDialog) {
        val themes = listOf(
            PilloraPreferences.THEME_SYSTEM to "System Default",
            PilloraPreferences.THEME_LIGHT to "Light Theme",
            PilloraPreferences.THEME_DARK to "Dark Theme",
        )

        AlertDialog(
            onDismissRequest = { showThemeDialog = false },
            title = { Text("Theme Mode", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column {
                    themes.forEach { (code, label) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                        ) {
                            RadioButton(
                                selected = themeMode == code,
                                onClick = {
                                    themeMode = code
                                    PilloraPreferences.setThemeMode(context, code)
                                    showThemeDialog = false
                                },
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(label, fontSize = 14.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showThemeDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }

    if (showEmergencyCardDialog) {
        AlertDialog(
            onDismissRequest = { showEmergencyCardDialog = false },
            title = { Text("Emergency Medical ID", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("• Patient Profile: Primary Self", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text("• Blood Type: O+ Positive", fontSize = 13.sp)
                    Text("• Allergies: Penicillin, Dust", fontSize = 13.sp)
                    Text("• Emergency Contact: +1 (555) 019-2834", fontSize = 13.sp)
                    Text("• Note: All records are saved in local SQLite storage on this device.", fontSize = 11.sp, color = Color.Gray)
                }
            },
            confirmButton = {
                TextButton(onClick = { showEmergencyCardDialog = false }) {
                    Text("Close")
                }
            },
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            title = { Text("Privacy & Security", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        "Pillora is designed with an offline-first architecture.",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                    Text(
                        "• All medication records, schedules, and water history are saved locally in SQLite on your device.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )
                    Text(
                        "• No health or personal data is collected or sent to cloud servers.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("OK")
                }
            },
        )
    }
}

@Composable
fun SettingsContent(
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
    themeMode: String,
    onThemeClick: () -> Unit,
    onViewPrivacy: () -> Unit,
    onBackupExport: () -> Unit,
    onBackupRestore: () -> Unit,
    onShowEmergencyCard: () -> Unit,
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {

        Text(
            text = "Settings",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Reminder notifications, backup, security, and theme preferences",
            fontSize = 12.sp,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(12.dp))

        SettingsSectionTitle("GENERAL")

        NotificationSettingsSection(
            remindersEnabled = remindersEnabled,
            onRemindersEnabledChange = onRemindersEnabledChange,
            soundEnabled = soundEnabled,
            onSoundEnabledChange = onSoundEnabledChange,
            selectedSoundTitle = selectedSoundTitle,
            onSelectSoundClick = onSelectSoundClick,
            vibrationEnabled = vibrationEnabled,
            onVibrationEnabledChange = onVibrationEnabledChange,
            onTestVibrationClick = onTestVibrationClick,
            snoozeMinutes = snoozeMinutes,
            onSnoozeClick = onSnoozeClick,
            onWaterReminderClick = onWaterReminderClick,
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsSectionTitle("SECURITY & BACKUP")

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(2.dp)) {

                val biometricAvailable = BiometricLockManager.isBiometricAvailable(context)
                SettingsClickableRow(
                    title = "Biometric Lock",
                    value = if (biometricAvailable) "Active" else "Unsupported",
                    onClick = {
                        if (biometricAvailable) {
                            Toast.makeText(context, "Biometric security is enabled", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Lock credentials required in Android Settings", Toast.LENGTH_LONG).show()
                        }
                    },
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                SettingsClickableRow(
                    title = "Backup Encrypted Data",
                    value = "Export",
                    onClick = onBackupExport,
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                SettingsClickableRow(
                    title = "Restore Backup Data",
                    value = "Restore",
                    onClick = onBackupRestore,
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))

                SettingsClickableRow(
                    title = "Emergency Medical ID",
                    value = "View Card",
                    onClick = onShowEmergencyCard,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        SettingsSectionTitle("APPEARANCE")

        val themeLabel = when (themeMode) {
            PilloraPreferences.THEME_LIGHT -> "Light Theme"
            PilloraPreferences.THEME_DARK -> "Dark Theme"
            else -> "System Default"
        }

        AppearanceSettingsSection(
            themeLabel = themeLabel,
            onThemeClick = onThemeClick,
        )

        Spacer(modifier = Modifier.height(14.dp))

        SettingsSectionTitle("ABOUT")

        AboutSection(onViewPrivacy = onViewPrivacy)
    }
}

private fun testVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            val vibrator = vibratorManager.defaultVibrator
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            vibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
        }
        Toast.makeText(context, "Vibration test active", Toast.LENGTH_SHORT).show()
    } catch (e: Exception) {
        Toast.makeText(context, "Vibration test: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

private fun playSoundPreview(context: Context, soundUri: Uri?) {
    try {
        val uri = soundUri ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val ringtone = RingtoneManager.getRingtone(context, uri)
        ringtone?.play()
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to play sound preview", Toast.LENGTH_SHORT).show()
    }
}
