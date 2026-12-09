package dev.ell.pillora.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector,
) {
    object Home : Screen("home", "Home", Icons.Outlined.Home)
    object Medicines : Screen("medicines", "Medicines", Icons.Outlined.Medication)
    object Water : Screen("water", "Water", Icons.Outlined.WaterDrop)
    object History : Screen("history", "History", Icons.Outlined.History)
    object Reports : Screen("reports", "Reports", Icons.Outlined.BarChart)
    object Settings : Screen("settings", "Settings", Icons.Outlined.Settings)

    companion object {
        val bottomNavItems = listOf(Home, Medicines, Water, History, Reports, Settings)
    }
}
