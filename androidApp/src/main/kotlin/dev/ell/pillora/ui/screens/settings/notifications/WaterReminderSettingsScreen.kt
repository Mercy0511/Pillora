package dev.ell.pillora.ui.screens.settings.notifications

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.notifications.WaterReminderScheduler
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.theme.PilloraTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun WaterReminderSettingsScreen(
    onBack: (() -> Unit)? = null,
) {
    val context = LocalContext.current
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    var masterEnabled by remember {
        mutableStateOf(
            WaterReminderScheduler.isMasterEnabled(context),
        )
    }

    var reminders by remember {
        mutableStateOf(
            WaterReminderScheduler.getReminders(context),
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }

                Text(
                    text = "Water Reminder Settings",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Spacer(Modifier.height(14.dp))

            AppCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column {
                        Text("Daily Water Reminders", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            "Enable or disable all reminders",
                            fontSize = 11.sp,
                            color = androidx.compose.ui.graphics.Color.Gray,
                        )
                    }

                    Switch(
                        checked = masterEnabled,
                        onCheckedChange = { enabled ->
                            masterEnabled = enabled
                            WaterReminderScheduler.setMasterEnabled(
                                context,
                                enabled,
                            )
                        },
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            reminders.forEach { reminder ->

                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {

                        Column(
                            modifier = Modifier.weight(1f),
                        ) {
                            Text(
                                reminder.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                            )

                            val time = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, reminder.hour)
                                set(Calendar.MINUTE, reminder.minute)
                            }

                            val formattedTime = timeFormat.format(time.time)

                            Text(
                                formattedTime,
                                fontSize = 12.sp,
                                color = androidx.compose.ui.graphics.Color.Gray,
                            )

                            TextButton(
                                enabled = masterEnabled,
                                onClick = {
                                    TimePickerDialog(
                                        context,
                                        { _, hour, minute ->
                                            WaterReminderScheduler.updateReminder(
                                                context,
                                                reminder.id,
                                                hour,
                                                minute,
                                                reminder.enabled,
                                            )

                                            reminders =
                                                WaterReminderScheduler.getReminders(context)
                                        },
                                        reminder.hour,
                                        reminder.minute,
                                        false,
                                    ).show()
                                },
                            ) {
                                Text("Change Time", fontSize = 11.sp)
                            }
                        }

                        Switch(
                            checked = reminder.enabled,
                            enabled = masterEnabled,
                            onCheckedChange = { enabled ->

                                WaterReminderScheduler.updateReminder(
                                    context,
                                    reminder.id,
                                    reminder.hour,
                                    reminder.minute,
                                    enabled,
                                )

                                reminders =
                                    WaterReminderScheduler.getReminders(context)
                            },
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WaterReminderSettingsScreenPreview() {
    PilloraTheme {
        WaterReminderSettingsScreen(onBack = {})
    }
}
