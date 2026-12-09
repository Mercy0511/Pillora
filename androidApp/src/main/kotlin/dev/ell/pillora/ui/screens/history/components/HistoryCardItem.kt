package dev.ell.pillora.ui.screens.history.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cancel
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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

enum class HistoryStatus {
    TAKEN, SKIPPED, PENDING, MISSED
}

data class HistoryItem(
    val id: Int,
    val medicine: String,
    val dosage: String,
    val scheduledTime: String,
    val actionTime: String,
    val status: HistoryStatus,
    val note: String,
)

@Composable
fun HistoryCardItem(
    item: HistoryItem,
    modifier: Modifier = Modifier,
) {
    val statusColor = when (item.status) {
        HistoryStatus.TAKEN -> Color(0xFF269B72)
        HistoryStatus.SKIPPED -> Color(0xFFE29578)
        HistoryStatus.MISSED -> Color(0xFFE53935)
        HistoryStatus.PENDING -> Color.Gray
    }

    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Box(
                modifier = Modifier
                    .background(statusColor.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                    .padding(8.dp),
            ) {
                Icon(
                    imageVector = when (item.status) {
                        HistoryStatus.TAKEN -> Icons.Outlined.CheckCircle
                        HistoryStatus.SKIPPED -> Icons.Outlined.Cancel
                        HistoryStatus.MISSED -> Icons.Outlined.ErrorOutline
                        HistoryStatus.PENDING -> Icons.Outlined.History
                    },
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(18.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.medicine,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )

                Text(
                    text = "${item.dosage} · Scheduled: ${item.scheduledTime}",
                    color = Color.Gray,
                    fontSize = 12.sp,
                )

                if (item.note.isNotBlank()) {
                    Text(
                        text = "Note: ${item.note}",
                        color = Color.DarkGray,
                        fontSize = 11.sp,
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = item.status.name,
                    color = statusColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )

                Text(
                    text = item.actionTime,
                    color = Color.Gray,
                    fontSize = 11.sp,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HistoryCardItemPreview() {
    PilloraTheme {
        HistoryCardItem(
            item = HistoryItem(
                id = 1,
                medicine = "Paracetamol",
                dosage = "500 mg",
                scheduledTime = "08:00 AM",
                actionTime = "08:05 AM",
                status = HistoryStatus.TAKEN,
                note = "Taken after breakfast",
            ),
        )
    }
}
