package dev.ell.pillora.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.ui.components.AppBottomBar
import dev.ell.pillora.ui.screens.history.HistoryScreen
import dev.ell.pillora.ui.screens.home.HomeScreen
import dev.ell.pillora.ui.screens.medicines.MedicinesScreen
import dev.ell.pillora.ui.screens.reports.ReportsScreen
import dev.ell.pillora.ui.screens.settings.SettingsScreen
import dev.ell.pillora.ui.screens.water.WaterTrackerScreen
import dev.ell.pillora.water.WaterRepository
import dev.ell.pillora.water.WaterViewModel

@Composable
fun AppNavigation() {
    var selectedTab by remember { mutableIntStateOf(0) }

    val context = LocalContext.current
    val waterViewModel = remember(context) {
        val database = PilloraDatabase.getDatabase(context)
        val repository = WaterRepository(database.waterDao())
        WaterViewModel(repository)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            AppBottomBar(
                selectedIndex = selectedTab,
                onItemSelected = { selectedTab = it },
            )
        },
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (selectedTab) {
                0 -> HomeScreen()
                1 -> MedicinesScreen()
                2 -> WaterTrackerScreen(viewModel = waterViewModel)
                3 -> HistoryScreen()
                4 -> ReportsScreen()
                else -> SettingsScreen()
            }
        }
    }
}
