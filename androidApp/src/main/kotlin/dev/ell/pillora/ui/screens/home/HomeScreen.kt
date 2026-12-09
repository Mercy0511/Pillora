package dev.ell.pillora.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.data.MedicineRepository
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.home.components.HomeAdherenceCard
import dev.ell.pillora.ui.screens.home.components.HomeNextDoseCard
import dev.ell.pillora.ui.theme.PilloraTheme
import dev.ell.pillora.viewmodel.MedicineViewModel
import java.util.Calendar

private val PrimaryGreen = Color(0xFF005640)
private val LightGreenBg = Color(0xFFE8F5EC)

enum class DoseStatus {
    PENDING, TAKEN, SKIPPED
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current
    val database = remember(context) { PilloraDatabase.getDatabase(context) }
    val repository = remember(database) { MedicineRepository(database.medicineDao(), database.doseRecordDao(), database.familyProfileDao()) }
    val viewModel: MedicineViewModel = viewModel(factory = MedicineViewModel.Factory(repository))

    val savedMedicines by viewModel.activeMedicines.collectAsStateWithLifecycle()
    val doseStatusMap = remember { mutableStateMapOf<Int, DoseStatus>() }

    HomeContent(
        savedMedicines = savedMedicines,
        doseStatusMap = doseStatusMap,
        onRecordDose = { medicine, status ->
            doseStatusMap[medicine.id] = status
            viewModel.recordDoseAction(medicine, medicine.reminderTime, status.name)
        },
    )
}

@Composable
fun HomeContent(
    savedMedicines: List<Medicine>,
    doseStatusMap: Map<Int, DoseStatus>,
    onRecordDose: (Medicine, DoseStatus) -> Unit,
) {
    fun getGreeting(): String {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    val total = savedMedicines.size
    val taken = savedMedicines.count { doseStatusMap[it.id] == DoseStatus.TAKEN }
    val progress = if (total > 0) taken.toFloat() / total else 0f

    val nextMedicine = savedMedicines.firstOrNull { doseStatusMap[it.id] != DoseStatus.TAKEN }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {

        Text(
            text = "PILLORA",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen,
            letterSpacing = 1.5.sp,
        )

        Spacer(modifier = Modifier.height(2.dp))

        Text(
            text = getGreeting(),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Daily medication schedule and adherence tracking",
            fontSize = 12.sp,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(12.dp))

        HomeAdherenceCard(
            taken = taken,
            total = total,
            progress = progress,
        )

        Spacer(modifier = Modifier.height(14.dp))

        if (nextMedicine != null) {
            Text(
                text = "Next Dose",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Spacer(modifier = Modifier.height(6.dp))

            HomeNextDoseCard(medicine = nextMedicine)

            Spacer(modifier = Modifier.height(14.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Today's Schedule",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )

            Text(
                text = "$total Medicines",
                fontSize = 12.sp,
                color = Color.Gray,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (savedMedicines.isEmpty()) {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Medication,
                        contentDescription = null,
                        tint = Color.Gray,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "No active medicines scheduled",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.DarkGray,
                    )
                    Text(
                        text = "Add medicines in the Medicines tab.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )
                }
            }
        } else {
            savedMedicines.forEach { medicine ->
                val currentStatus = doseStatusMap[medicine.id] ?: DoseStatus.PENDING

                AppCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    when (currentStatus) {
                                        DoseStatus.TAKEN -> LightGreenBg
                                        DoseStatus.SKIPPED -> Color(0xFFFFF0F0)
                                        DoseStatus.PENDING -> Color(0xFFF0F4F8)
                                    },
                                    RoundedCornerShape(10.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Medication,
                                contentDescription = null,
                                tint = PrimaryGreen,
                                modifier = Modifier.size(18.dp),
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = medicine.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "${medicine.dosage} · ${medicine.reminderTime}",
                                color = Color.Gray,
                                fontSize = 12.sp,
                            )
                        }

                        when (currentStatus) {
                            DoseStatus.PENDING -> {
                                Row {
                                    IconButton(
                                        onClick = { onRecordDose(medicine, DoseStatus.TAKEN) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Check,
                                            contentDescription = "Take",
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }

                                    IconButton(
                                        onClick = { onRecordDose(medicine, DoseStatus.SKIPPED) },
                                        modifier = Modifier.size(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = "Skip",
                                            tint = Color.Red,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }

                            DoseStatus.TAKEN -> {
                                Text(
                                    text = "Taken",
                                    color = PrimaryGreen,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                            }

                            DoseStatus.SKIPPED -> {
                                Text(
                                    text = "Skipped",
                                    color = Color.Red,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    PilloraTheme {
        HomeContent(
            savedMedicines = listOf(
                Medicine(id = 1, name = "Paracetamol", dosage = "500 mg", type = "Tablet", reminderTime = "08:00 AM"),
                Medicine(id = 2, name = "Amoxicillin", dosage = "250 mg", type = "Capsule", reminderTime = "02:00 PM"),
            ),
            doseStatusMap = mapOf(1 to DoseStatus.TAKEN),
            onRecordDose = { _, _ -> },
        )
    }
}
