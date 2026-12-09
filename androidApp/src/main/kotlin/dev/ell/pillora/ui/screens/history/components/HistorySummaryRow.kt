package dev.ell.pillora.ui.screens.history.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.theme.PilloraTheme

@Composable
fun HistorySummaryRow(
    taken: Int,
    skipped: Int,
    missed: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HistorySummaryCard("Taken", taken, Color(0xFF269B72), Modifier.weight(1f))
        HistorySummaryCard("Skipped", skipped, Color(0xFFE29578), Modifier.weight(1f))
        HistorySummaryCard("Missed", missed, Color(0xFFE53935), Modifier.weight(1f))
    }
}

@Composable
private fun HistorySummaryCard(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, fontSize = 11.sp, color = Color.Gray)
            Text(
                text = count.toString(),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistorySummaryRowPreview() {
    PilloraTheme {
        HistorySummaryRow(taken = 4, skipped = 1, missed = 0)
    }
}
