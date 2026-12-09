package dev.ell.pillora.ui.screens.home.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.ui.screens.home.DoseStatus
import dev.ell.pillora.ui.screens.home.HomeContent
import dev.ell.pillora.ui.theme.PilloraTheme

@Preview(name = "Home Screen Light", showBackground = true)
@Composable
private fun HomeScreenLightPreview() {
    PilloraTheme {
        HomeContent(
            savedMedicines = listOf(
                Medicine(id = 1, name = "Paracetamol", dosage = "500 mg", type = "Tablet", reminderTime = "08:00 AM", foodInstruction = "After Food"),
                Medicine(id = 2, name = "Vitamin D3", dosage = "1000 IU", type = "Capsule", reminderTime = "01:00 PM", foodInstruction = "With Food"),
                Medicine(id = 3, name = "Cough Syrup", dosage = "10 ml", type = "Syrup", reminderTime = "08:00 PM", foodInstruction = "Before Food"),
            ),
            doseStatusMap = mapOf(1 to DoseStatus.TAKEN),
            onRecordDose = { _, _ -> },
        )
    }
}
