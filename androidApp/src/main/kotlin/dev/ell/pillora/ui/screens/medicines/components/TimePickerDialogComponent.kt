package dev.ell.pillora.ui.screens.medicines.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.ui.theme.PilloraTheme
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun TimePickerDialogComponent(
    initialTime: String,
    onDismiss: () -> Unit,
    onTimeSelected: (String) -> Unit,
) {
    var initialHour = 8
    var initialMinute = 30
    var initialIsAm = true

    try {
        val format12 = SimpleDateFormat("hh:mm a", Locale.US)
        format12.isLenient = false
        val date = format12.parse(initialTime.trim())
        if (date != null) {
            val cal = Calendar.getInstance().apply { time = date }
            var h = cal.get(Calendar.HOUR)
            if (h == 0) h = 12
            initialHour = h
            initialMinute = cal.get(Calendar.MINUTE)
            initialIsAm = cal.get(Calendar.AM_PM) == Calendar.AM
        }
    } catch (_: Exception) {
        // Defaults
    }

    var selectedHour by remember { mutableIntStateOf(initialHour) }
    var selectedMinute by remember { mutableIntStateOf(initialMinute) }
    var isAm by remember { mutableStateOf(initialIsAm) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Select Reminder Time", fontWeight = FontWeight.Bold, fontSize = 16.sp)
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                val formattedStr = String.format(
                    Locale.US,
                    "%02d:%02d %s",
                    selectedHour,
                    selectedMinute,
                    if (isAm) "AM" else "PM",
                )

                Text(
                    text = formattedStr,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGreen,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                ) {
                    Button(
                        onClick = { isAm = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isAm) PrimaryGreen else Color.LightGray,
                            contentColor = if (isAm) Color.White else Color.DarkGray,
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp),
                    ) {
                        Text("AM", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = { isAm = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isAm) PrimaryGreen else Color.LightGray,
                            contentColor = if (!isAm) Color.White else Color.DarkGray,
                        ),
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp),
                    ) {
                        Text("PM", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Hour", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                selectedHour = if (selectedHour == 1) 12 else selectedHour - 1
                            }) {
                                Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = String.format(Locale.US, "%02d", selectedHour),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )

                            IconButton(onClick = {
                                selectedHour = if (selectedHour == 12) 1 else selectedHour + 1
                            }) {
                                Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Text(":", fontSize = 22.sp, fontWeight = FontWeight.Bold)

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Minute", fontSize = 11.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = {
                                selectedMinute = if (selectedMinute == 0) 55 else selectedMinute - 5
                            }) {
                                Text("‹", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }

                            Text(
                                text = String.format(Locale.US, "%02d", selectedMinute),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                            )

                            IconButton(onClick = {
                                selectedMinute = (selectedMinute + 5) % 60
                            }) {
                                Text("›", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalStr = String.format(
                        Locale.US,
                        "%02d:%02d %s",
                        selectedHour,
                        selectedMinute,
                        if (isAm) "AM" else "PM",
                    )
                    onTimeSelected(finalStr)
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            ) {
                Text("Set Time")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}

@Preview(showBackground = true)
@Composable
private fun TimePickerDialogComponentPreview() {
    PilloraTheme {
        TimePickerDialogComponent(
            initialTime = "08:30 AM",
            onDismiss = {},
            onTimeSelected = {},
        )
    }
}
