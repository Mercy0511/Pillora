package dev.ell.pillora.ui.screens.water

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.components.AppEmptyState
import dev.ell.pillora.ui.screens.water.components.WaterGauge
import dev.ell.pillora.water.WaterEntry
import dev.ell.pillora.water.WaterViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun WaterTrackerScreen(
    viewModel: WaterViewModel,
) {
    val intake by viewModel.todayWaterIntake.collectAsStateWithLifecycle()
    val entries by viewModel.todayWaterEntries.collectAsStateWithLifecycle()

    var showCustomDialog by remember { mutableStateOf(value = false) }
    var showFullHistoryScreen by remember { mutableStateOf(value = false) }

    val goal = viewModel.dailyGoal
    val progress = (intake.toFloat() / goal).coerceIn(0f, 1f)
    val remaining = (goal - intake).coerceAtLeast(0)

    if (showFullHistoryScreen) {
        WaterHistoryScreen(
            viewModel = viewModel,
            onBack = { showFullHistoryScreen = false },
        )
        return
    }

    WaterTrackerContent(
        intake = intake,
        goal = goal,
        progress = progress,
        remaining = remaining,
        entries = entries,
        onShowHistory = { showFullHistoryScreen = true },
        onShowCustomDialog = { showCustomDialog = true },
        onAddWater = { viewModel.addWater(it) },
        onDeleteWater = { viewModel.deleteWater(it) },
    )

    if (showCustomDialog) {
        CustomWaterDialog(
            onDismiss = { showCustomDialog = false },
            onAdd = { amount ->
                viewModel.addWater(amount)
                showCustomDialog = false
            },
        )
    }
}

@Composable
fun WaterTrackerContent(
    intake: Int,
    goal: Int,
    progress: Float,
    remaining: Int,
    entries: List<WaterEntry>,
    onShowHistory: () -> Unit,
    onShowCustomDialog: () -> Unit,
    onAddWater: (Int) -> Unit,
    onDeleteWater: (WaterEntry) -> Unit,
) {
    val timeFormat = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = "Water Tracker",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = "Daily hydration and intake monitoring",
                            fontSize = 12.sp,
                            color = Color.Gray,
                        )
                    }

                    IconButton(onClick = onShowHistory) {
                        Icon(
                            imageVector = Icons.Outlined.History,
                            contentDescription = "Full Water History",
                            tint = PrimaryGreen,
                        )
                    }
                }
            }

            item {
                WaterGauge(
                    intake = intake,
                    goal = goal,
                    progress = progress,
                    remaining = remaining,
                )
            }

            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Quick Add Intake",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                        )

                        TextButton(onClick = onShowCustomDialog) {
                            Text("+ Custom", color = PrimaryGreen, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(
                            150 to "Glass",
                            250 to "Cup",
                            350 to "Bottle",
                            500 to "Large",
                        ).forEach { (amount, label) ->
                            Button(
                                onClick = { onAddWater(amount) },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 8.dp, horizontal = 2.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                                shape = RoundedCornerShape(10.dp),
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(text = "+$amount ml", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    Text(text = label, fontSize = 10.sp, color = Color.White.copy(alpha = 0.85f), maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }

            item {
                AppCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Lightbulb,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(22.dp),
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Hydration Tip",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "Drinking a glass of water upon waking jumpstarts hydration and metabolism.",
                                fontSize = 12.sp,
                                color = Color.Gray,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Today's Log",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )

                    Text(
                        text = "${entries.size} entries",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )
                }
            }

            if (entries.isEmpty()) {
                item {
                    AppEmptyState(
                        title = "No water logged today",
                        subtitle = "Tap any quick add button above to log intake.",
                        icon = Icons.Outlined.WaterDrop,
                    )
                }
            } else {
                items(
                    items = entries,
                    key = { it.id },
                ) { entry ->
                    AppCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(Color(0xFFE8F5EC), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.WaterDrop,
                                        contentDescription = null,
                                        tint = PrimaryGreen,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Column {
                                    Text(
                                        text = "${entry.amountMl} ml",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = timeFormat.format(Date(entry.timestamp)),
                                        fontSize = 11.sp,
                                        color = Color.Gray,
                                    )
                                }
                            }

                            IconButton(
                                onClick = { onDeleteWater(entry) },
                                modifier = Modifier.size(28.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete entry",
                                    tint = Color(0xFFE53935),
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onAdd: (Int) -> Unit,
) {
    var amountText by remember { mutableStateOf("") }
    var error by remember { mutableStateOf(value = false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Custom Water Amount", fontWeight = FontWeight.Bold, fontSize = 16.sp) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        error = false
                    },
                    label = { Text("Amount in ml (e.g. 300)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth(),
                )

                if (error) {
                    Text("Enter a valid water amount in ml.", color = Color.Red, fontSize = 12.sp)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val amount = amountText.toIntOrNull()
                    if (amount == null || amount <= 0) {
                        error = true
                    } else {
                        onAdd(amount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            ) {
                Text("Add Water")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
    )
}
