package dev.ell.pillora.ui.screens.medicines

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.data.MedicineRepository
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.notifications.ReminderScheduler
import dev.ell.pillora.ui.components.AppEmptyState
import dev.ell.pillora.ui.screens.medicines.components.AddEditMedicineDialog
import dev.ell.pillora.ui.screens.medicines.components.MedicineCardItem
import dev.ell.pillora.viewmodel.MedicineViewModel

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun MedicinesScreen() {
    val context = LocalContext.current
    val database = remember(context) { PilloraDatabase.getDatabase(context) }
    val repository = remember(database) { MedicineRepository(database.medicineDao(), database.doseRecordDao(), database.familyProfileDao()) }
    val viewModel: MedicineViewModel = viewModel(factory = MedicineViewModel.Factory(repository))

    val medicines by viewModel.allMedicines.collectAsStateWithLifecycle()

    MedicinesContent(
        medicines = medicines,
        onAddMedicine = { medicine ->
            viewModel.addMedicine(medicine) { generatedId ->
                ReminderScheduler.scheduleReminder(
                    context,
                    medicine.copy(id = generatedId.toInt()),
                )
            }
            Toast.makeText(context, "Medicine added successfully", Toast.LENGTH_SHORT).show()
        },
        onUpdateMedicine = { medicine ->
            viewModel.updateMedicine(medicine)
            ReminderScheduler.scheduleReminder(context, medicine)
            Toast.makeText(context, "Medicine updated", Toast.LENGTH_SHORT).show()
        },
        onDeleteMedicine = { medicine ->
            viewModel.deleteMedicine(medicine)
            ReminderScheduler.cancelReminder(context, medicine.id)
            Toast.makeText(context, "Medicine deleted", Toast.LENGTH_SHORT).show()
        },
        onRefillStock = { medicineId ->
            viewModel.refillStock(medicineId, 30)
            Toast.makeText(context, "Stock refilled (+30)", Toast.LENGTH_SHORT).show()
        },
    )
}

@Composable
fun MedicinesContent(
    medicines: List<Medicine>,
    onAddMedicine: (Medicine) -> Unit,
    onUpdateMedicine: (Medicine) -> Unit,
    onDeleteMedicine: (Medicine) -> Unit,
    onRefillStock: (Int) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    var showDialog by remember { mutableStateOf(value = false) }
    var editingMedicine by remember { mutableStateOf<Medicine?>(null) }
    var deleteMedicineTarget by remember { mutableStateOf<Medicine?>(null) }

    val categories = listOf("All", "Tablet", "Capsule", "Syrup", "Drops", "Injection", "Cream", "Other")

    val filteredMedicines = medicines.filter {
        val matchesSearch = it.name.contains(searchQuery, ignoreCase = true) ||
            it.dosage.contains(searchQuery, ignoreCase = true)

        val matchesCategory = if (selectedCategory == "All") {
            true
        } else {
            it.type.equals(selectedCategory, ignoreCase = true)
        }

        matchesSearch && matchesCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {

        Text(
            text = "My Medicines",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Active medicine inventory and schedule management",
            fontSize = 12.sp,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                editingMedicine = null
                showDialog = true
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add", modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Add New Medicine", fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search medicine...", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = "Search",
                    modifier = Modifier.size(18.dp),
                )
            },
            shape = RoundedCornerShape(10.dp),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
        )

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category

                        Button(
                            onClick = { selectedCategory = category },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.surface,
                                contentColor = if (isSelected) Color.White else Color.DarkGray,
                            ),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp),
                        ) {
                            Text(category, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredMedicines.isEmpty()) {
            AppEmptyState(
                title = "No medicine found",
                subtitle = "Try searching or adding a new medicine.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filteredMedicines, key = { it.id }) { medicine ->
                    MedicineCardItem(
                        medicine = medicine,
                        onEdit = {
                            editingMedicine = medicine
                            showDialog = true
                        },
                        onDelete = {
                            deleteMedicineTarget = medicine
                        },
                        onRefill = {
                            onRefillStock(medicine.id)
                        },
                    )
                }
            }
        }
    }

    if (showDialog) {
        AddEditMedicineDialog(
            medicine = editingMedicine,
            onDismiss = { showDialog = false },
            onSave = { name, dosage, selectedType, time, stockNumber, instructions ->
                if (editingMedicine == null) {
                    val newMedicine = Medicine(
                        name = name,
                        dosage = dosage,
                        type = selectedType,
                        reminderTime = time,
                        stock = stockNumber,
                        foodInstruction = instructions,
                    )
                    onAddMedicine(newMedicine)
                } else {
                    val updated = editingMedicine!!.copy(
                        name = name,
                        dosage = dosage,
                        type = selectedType,
                        reminderTime = time,
                        stock = stockNumber,
                        foodInstruction = instructions,
                    )
                    onUpdateMedicine(updated)
                }
                showDialog = false
            },
        )
    }

    deleteMedicineTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteMedicineTarget = null },
            title = { Text("Delete Medicine", fontSize = 16.sp, fontWeight = FontWeight.Bold) },
            text = { Text("Are you sure you want to delete ${target.name}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteMedicine(target)
                        deleteMedicineTarget = null
                    },
                ) {
                    Text("Delete", color = Color.Red, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteMedicineTarget = null }) {
                    Text("Cancel")
                }
            },
        )
    }
}
