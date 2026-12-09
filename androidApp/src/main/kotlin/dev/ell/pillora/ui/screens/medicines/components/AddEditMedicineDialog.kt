package dev.ell.pillora.ui.screens.medicines.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessTime
import androidx.compose.material.icons.outlined.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.ui.theme.PilloraTheme

private val PrimaryGreen = Color(0xFF005640)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicineDialog(
    medicine: Medicine?,
    onDismiss: () -> Unit,
    onSave: (name: String, dosage: String, selectedType: String, time: String, stockNumber: Int, instructions: String) -> Unit,
) {
    val medicineTypes = listOf("Tablet", "Capsule", "Syrup", "Drops", "Injection", "Cream", "Other")

    var name by remember { mutableStateOf(medicine?.name ?: "") }
    var selectedType by remember { mutableStateOf(medicine?.type ?: "Tablet") }
    var selectedDosageOption by remember { mutableStateOf(medicine?.dosage ?: "500 mg") }
    var customDosageInput by remember { mutableStateOf("") }
    var reminderTimeText by remember { mutableStateOf(medicine?.reminderTime ?: "08:30 AM") }
    var stockText by remember { mutableStateOf(medicine?.stock?.toString() ?: "10") }
    var foodInstruction by remember { mutableStateOf(medicine?.foodInstruction ?: "After Food") }

    var expandedTypeDropdown by remember { mutableStateOf(value = false) }
    var expandedDosageDropdown by remember { mutableStateOf(value = false) }
    var expandedFoodDropdown by remember { mutableStateOf(value = false) }
    var showTimePickerDialog by remember { mutableStateOf(value = false) }

    var error by remember { mutableStateOf(value = false) }

    val dosageOptions = remember(selectedType) {
        when (selectedType) {
            "Tablet", "Capsule" -> listOf("1 tablet", "2 tablets", "100 mg", "250 mg", "500 mg", "650 mg", "1000 mg", "Custom")
            "Syrup", "Drops" -> listOf("2.5 ml", "5 ml", "10 ml", "15 ml", "20 ml", "5 drops", "10 drops", "Custom")
            else -> listOf("1 dose", "2 doses", "100 mg", "250 mg", "500 mg", "5 ml", "Custom")
        }
    }

    val isCustomDosage = selectedDosageOption == "Custom" || (!dosageOptions.contains(selectedDosageOption) && selectedDosageOption.isNotBlank())

    val foodOptions = listOf("Before Food", "After Food", "With Food", "Anytime")

    if (showTimePickerDialog) {
        TimePickerDialogComponent(
            initialTime = reminderTimeText,
            onDismiss = { showTimePickerDialog = false },
            onTimeSelected = { selectedTime ->
                reminderTimeText = selectedTime
                showTimePickerDialog = false
                error = false
            },
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (medicine == null) "Add Medicine" else "Edit Medicine",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.heightIn(max = 480.dp),
            ) {

                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            error = false
                        },
                        label = { Text("Medicine Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandedTypeDropdown,
                        onExpandedChange = { expandedTypeDropdown = !expandedTypeDropdown },
                    ) {
                        OutlinedTextField(
                            value = selectedType,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Medicine Type *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTypeDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )

                        ExposedDropdownMenu(
                            expanded = expandedTypeDropdown,
                            onDismissRequest = { expandedTypeDropdown = false },
                        ) {
                            medicineTypes.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        selectedType = item
                                        expandedTypeDropdown = false
                                        selectedDosageOption = when (item) {
                                            "Tablet", "Capsule" -> "500 mg"
                                            "Syrup", "Drops" -> "5 ml"
                                            else -> "1 dose"
                                        }
                                    },
                                )
                            }
                        }
                    }

                    ExposedDropdownMenuBox(
                        expanded = expandedDosageDropdown,
                        onExpandedChange = { expandedDosageDropdown = !expandedDosageDropdown },
                    ) {
                        OutlinedTextField(
                            value = if (isCustomDosage) "Custom" else selectedDosageOption,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Dosage *") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDosageDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )

                        ExposedDropdownMenu(
                            expanded = expandedDosageDropdown,
                            onDismissRequest = { expandedDosageDropdown = false },
                        ) {
                            dosageOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        selectedDosageOption = option
                                        if (option != "Custom") {
                                            customDosageInput = ""
                                        }
                                        expandedDosageDropdown = false
                                        error = false
                                    },
                                )
                            }
                        }
                    }

                    if (isCustomDosage) {
                        OutlinedTextField(
                            value = if (customDosageInput.isNotBlank()) customDosageInput else if (selectedDosageOption != "Custom") selectedDosageOption else "",
                            onValueChange = {
                                customDosageInput = it
                                error = false
                            },
                            label = { Text("Enter Custom Dosage *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                    OutlinedTextField(
                        value = reminderTimeText,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Reminder Time *") },
                        leadingIcon = { Icon(Icons.Outlined.AccessTime, contentDescription = "Time") },
                        trailingIcon = { Icon(Icons.Outlined.ArrowDropDown, contentDescription = "Select Time") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showTimePickerDialog = true },
                        enabled = false,
                        colors = OutlinedTextFieldDefaults.colors(
                            disabledTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledLeadingIconColor = PrimaryGreen,
                            disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            disabledBorderColor = MaterialTheme.colorScheme.outline,
                        ),
                    )

                    OutlinedTextField(
                        value = stockText,
                        onValueChange = {
                            stockText = it
                            error = false
                        },
                        label = { Text("Stock Quantity *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    ExposedDropdownMenuBox(
                        expanded = expandedFoodDropdown,
                        onExpandedChange = { expandedFoodDropdown = !expandedFoodDropdown },
                    ) {
                        OutlinedTextField(
                            value = foodInstruction,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Food Instruction") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedFoodDropdown) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )

                        ExposedDropdownMenu(
                            expanded = expandedFoodDropdown,
                            onDismissRequest = { expandedFoodDropdown = false },
                        ) {
                            foodOptions.forEach { item ->
                                DropdownMenuItem(
                                    text = { Text(item) },
                                    onClick = {
                                        foodInstruction = item
                                        expandedFoodDropdown = false
                                    },
                                )
                            }
                        }
                    }

                    if (error) {
                        Text(
                            text = "Please enter a valid medicine name, dosage, and time.",
                            color = Color.Red,
                            fontSize = 12.sp,
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalDosage = if (isCustomDosage) customDosageInput.trim() else selectedDosageOption
                    val stockNumber = stockText.toIntOrNull()

                    if (
                        name.isBlank() ||
                        finalDosage.isBlank() ||
                        stockNumber == null ||
                        stockNumber < 0 ||
                        reminderTimeText.isBlank()
                    ) {
                        error = true
                    } else {
                        onSave(
                            name.trim(),
                            finalDosage,
                            selectedType,
                            reminderTimeText.trim(),
                            stockNumber,
                            foodInstruction,
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            ) {
                Text("Save Medicine")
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
private fun AddEditMedicineDialogPreview() {
    PilloraTheme {
        AddEditMedicineDialog(
            medicine = null,
            onDismiss = {},
            onSave = { _, _, _, _, _, _ -> },
        )
    }
}
