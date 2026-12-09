package dev.ell.pillora.ui.screens.history.preview

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import dev.ell.pillora.ui.screens.history.HistoryContent
import dev.ell.pillora.ui.screens.history.components.HistoryItem
import dev.ell.pillora.ui.screens.history.components.HistoryStatus
import dev.ell.pillora.ui.theme.PilloraTheme
import java.time.LocalDate

@Preview(name = "History Screen Light", showBackground = true)
@Composable
private fun HistoryScreenPreview() {
    PilloraTheme {
        HistoryContent(
            selectedDate = LocalDate.now(),
            onPrevDate = {},
            onNextDate = {},
            isNextEnabled = false,
            selectedFilter = "All",
            onFilterSelected = {},
            searchQuery = "",
            onSearchQueryChange = {},
            historyItems = listOf(
                HistoryItem(1, "Vitamin D", "1 Tablet", "08:00 AM", "08:05 AM", HistoryStatus.TAKEN, "Taken with breakfast"),
                HistoryItem(2, "Vitamin C", "1 Tablet", "02:00 PM", "02:30 PM", HistoryStatus.TAKEN, "Slight delay"),
                HistoryItem(3, "Calcium", "1 Tablet", "08:00 PM", "--", HistoryStatus.SKIPPED, "Felt unwell"),
            ),
        )
    }
}
