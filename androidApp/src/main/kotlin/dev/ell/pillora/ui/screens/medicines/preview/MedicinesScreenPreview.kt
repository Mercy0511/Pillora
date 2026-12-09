package dev.ell.pillora.ui.screens.medicines.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.ui.screens.medicines.MedicinesContent
import dev.ell.pillora.ui.theme.PilloraTheme

@Preview(name = "Medicines Screen Preview", showBackground = true)
@Composable
private fun MedicinesScreenPreview() {
    PilloraTheme {
        MedicinesContent(
            medicines = listOf(
                Medicine(id = 1, name = "Paracetamol", dosage = "500 mg", type = "Tablet", reminderTime = "08:00 AM", stock = 12),
                Medicine(id = 2, name = "Amoxicillin", dosage = "250 mg", type = "Capsule", reminderTime = "02:00 PM", stock = 2),
                Medicine(id = 3, name = "Cough Syrup", dosage = "10 ml", type = "Syrup", reminderTime = "08:00 PM", stock = 5),
            ),
            onAddMedicine = {},
            onUpdateMedicine = {},
            onDeleteMedicine = {},
            onRefillStock = {},
        )
    }
}
