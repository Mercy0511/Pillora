package dev.ell.pillora.water

import androidx.compose.runtime.Composable
import dev.ell.pillora.ui.screens.water.WaterTrackerScreen as NewWaterTrackerScreen

@Composable
fun WaterTrackerScreen(viewModel: WaterViewModel) = NewWaterTrackerScreen(viewModel = viewModel)
