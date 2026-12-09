package dev.ell.pillora.ui.screens.water.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.ui.screens.water.WaterTrackerContent
import dev.ell.pillora.ui.theme.PilloraTheme
import dev.ell.pillora.water.WaterEntry

@Preview(name = "Water Tracker Screen Preview", showBackground = true)
@Composable
private fun WaterTrackerScreenPreview() {
    PilloraTheme {
        WaterTrackerContent(
            intake = 1250,
            goal = 2000,
            progress = 0.625f,
            remaining = 750,
            entries = listOf(
                WaterEntry(id = 1, amountMl = 250, dateKey = "2026-03-30", timestamp = System.currentTimeMillis()),
                WaterEntry(id = 2, amountMl = 500, dateKey = "2026-03-30", timestamp = System.currentTimeMillis() - 3600000),
            ),
            onShowHistory = {},
            onShowCustomDialog = {},
            onAddWater = {},
            onDeleteWater = {},
        )
    }
}
