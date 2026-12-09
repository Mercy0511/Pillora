package dev.ell.pillora.ui.screens.history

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
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.ui.components.AppEmptyState
import dev.ell.pillora.ui.screens.history.components.HistoryCardItem
import dev.ell.pillora.ui.screens.history.components.HistoryItem
import dev.ell.pillora.ui.screens.history.components.HistoryStatus
import dev.ell.pillora.ui.screens.history.components.HistorySummaryRow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun HistoryScreen() {
    val today = LocalDate.now()

    var selectedDate by remember { mutableStateOf(today) }
    var selectedFilter by remember { mutableStateOf("All") }
    var searchQuery by remember { mutableStateOf("") }

    val sampleHistory = remember {
        listOf(
            HistoryItem(1, "Vitamin D", "1 Tablet", "08:00 AM", "08:05 AM", HistoryStatus.TAKEN, "Taken with breakfast"),
            HistoryItem(2, "Vitamin C", "1 Tablet", "02:00 PM", "02:30 PM", HistoryStatus.TAKEN, "Slight delay"),
            HistoryItem(3, "Calcium", "1 Tablet", "08:00 PM", "--", HistoryStatus.SKIPPED, "Felt unwell"),
            HistoryItem(4, "Paracetamol", "500 mg", "08:00 AM", "08:10 AM", HistoryStatus.TAKEN, "On time"),
            HistoryItem(5, "Cough Syrup", "10 ml", "10:00 PM", "--", HistoryStatus.MISSED, "Forgot dose"),
        )
    }

    HistoryContent(
        selectedDate = selectedDate,
        onPrevDate = { selectedDate = selectedDate.minusDays(1) },
        onNextDate = { if (selectedDate.isBefore(today)) selectedDate = selectedDate.plusDays(1) },
        isNextEnabled = selectedDate.isBefore(today),
        selectedFilter = selectedFilter,
        onFilterSelected = { selectedFilter = it },
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQuery = it },
        historyItems = sampleHistory,
    )
}

@Composable
fun HistoryContent(
    selectedDate: LocalDate,
    onPrevDate: () -> Unit,
    onNextDate: () -> Unit,
    isNextEnabled: Boolean,
    selectedFilter: String,
    onFilterSelected: (String) -> Unit,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    historyItems: List<HistoryItem>,
) {
    val today = LocalDate.now()

    val filteredRecords = historyItems.filter {
        val matchesFilter = if (selectedFilter == "All") {
            true
        } else {
            it.status.name.equals(selectedFilter, ignoreCase = true)
        }
        val matchesSearch = it.medicine.contains(searchQuery, ignoreCase = true)
        matchesFilter && matchesSearch
    }

    val taken = historyItems.count { it.status == HistoryStatus.TAKEN }
    val skipped = historyItems.count { it.status == HistoryStatus.SKIPPED }
    val missed = historyItems.count { it.status == HistoryStatus.MISSED }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp),
    ) {

        Text(
            text = "Dose History",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Historical records, skipped doses, and adherence logs",
            fontSize = 12.sp,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Button(
                onClick = onPrevDate,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("‹ Prev", color = Color.DarkGray, fontSize = 12.sp)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.CalendarToday,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (selectedDate == today) {
                        "Today (${selectedDate.format(DateTimeFormatter.ofPattern("dd MMM"))})"
                    } else {
                        selectedDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy"))
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }

            Button(
                onClick = onNextDate,
                enabled = isNextEnabled,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(10.dp),
            ) {
                Text("Next ›", color = Color.DarkGray, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        HistorySummaryRow(taken = taken, skipped = skipped, missed = missed)

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search logs...", fontSize = 13.sp) },
            leadingIcon = {
                Icon(
                    Icons.Outlined.Search,
                    contentDescription = null,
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            val filters = listOf("All", "Taken", "Skipped", "Missed")

            filters.forEach { filter ->
                val isSelected = selectedFilter == filter

                Button(
                    onClick = { onFilterSelected(filter) },
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isSelected) PrimaryGreen else MaterialTheme.colorScheme.surface,
                        contentColor = if (isSelected) Color.White else Color.DarkGray,
                    ),
                    modifier = Modifier.height(32.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Text(filter, fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredRecords.isEmpty()) {
            AppEmptyState(
                title = "No history records",
                subtitle = "No dose records match your selected date and filter.",
                modifier = Modifier.weight(1f),
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                items(filteredRecords) { item ->
                    HistoryCardItem(item)
                }
            }
        }
    }
}
