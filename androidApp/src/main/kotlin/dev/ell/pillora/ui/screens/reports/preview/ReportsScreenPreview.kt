package dev.ell.pillora.ui.screens.reports.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.ui.screens.reports.ReportsContent
import dev.ell.pillora.ui.theme.PilloraTheme

@Preview(name = "Reports Screen Preview", showBackground = true)
@Composable
private fun ReportsScreenPreview() {
    PilloraTheme {
        ReportsContent(
            activeMedicines = emptyList(),
            waterEntries = emptyList(),
            onExportPdf = {},
            onShareText = {},
        )
    }
}
