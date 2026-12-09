package dev.ell.pillora.ui.screens.reports.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.theme.PilloraTheme

private val AccentPurple = Color(0xFF6750A4)

data class DayReportData(
    val day: String,
    val taken: Int,
    val total: Int,
)

@Composable
fun WeeklyActivityChart(
    weeklyData: List<DayReportData>,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            weeklyData.forEach { item ->
                val barHeight = if (item.total > 0) {
                    (item.taken.toFloat() / item.total * 90).dp
                } else {
                    0.dp
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${item.taken}",
                        fontSize = 10.sp,
                        color = Color.Gray,
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(95.dp)
                            .background(
                                Color(0xFFE8EDF0),
                                RoundedCornerShape(6.dp),
                            ),
                        contentAlignment = Alignment.BottomCenter,
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(barHeight)
                                .background(
                                    AccentPurple,
                                    RoundedCornerShape(6.dp),
                                ),
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = item.day,
                        fontSize = 10.sp,
                        color = Color.DarkGray,
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WeeklyActivityChartPreview() {
    PilloraTheme {
        WeeklyActivityChart(
            weeklyData = listOf(
                DayReportData("Mon", 5, 6),
                DayReportData("Tue", 6, 6),
                DayReportData("Wed", 4, 5),
                DayReportData("Thu", 5, 6),
                DayReportData("Fri", 6, 6),
                DayReportData("Sat", 4, 6),
                DayReportData("Sun", 5, 5),
            ),
        )
    }
}
