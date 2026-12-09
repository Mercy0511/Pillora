package dev.ell.pillora.ui.screens.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.data.PilloraDatabase
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.screens.reports.components.AdherenceScoreCard
import dev.ell.pillora.ui.screens.reports.components.DayReportData
import dev.ell.pillora.ui.screens.reports.components.WeeklyActivityChart
import dev.ell.pillora.utils.PdfReportGenerator
import dev.ell.pillora.utils.ReportExporter
import dev.ell.pillora.water.WaterEntry

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun ReportsScreen() {
    val context = LocalContext.current
    val database = remember(context) { PilloraDatabase.getDatabase(context) }
    val activeMedicines by database.medicineDao().getActiveMedicines().collectAsStateWithLifecycle(initialValue = emptyList())
    val waterEntries by database.waterDao().getAllWaterEntries().collectAsStateWithLifecycle(initialValue = emptyList())

    ReportsContent(
        activeMedicines = activeMedicines,
        waterEntries = waterEntries,
        onExportPdf = {
            PdfReportGenerator.generateAndSharePdf(context, activeMedicines, waterEntries)
        },
        onShareText = {
            ReportExporter.shareReport(context, activeMedicines, waterEntries)
        },
    )
}

@Composable
fun ReportsContent(
    activeMedicines: List<Medicine>,
    waterEntries: List<WaterEntry>,
    onExportPdf: () -> Unit,
    onShareText: () -> Unit,
) {
    val taken = 42
    val skipped = 5
    val pending = 3
    val missed = 4
    val total = taken + skipped + pending + missed

    val adherence = if ((total - pending) > 0) {
        taken.toFloat() / (total - pending)
    } else {
        0f
    }

    val weeklyData = listOf(
        DayReportData("Mon", 5, 6),
        DayReportData("Tue", 6, 6),
        DayReportData("Wed", 4, 5),
        DayReportData("Thu", 5, 6),
        DayReportData("Fri", 6, 6),
        DayReportData("Sat", 4, 6),
        DayReportData("Sun", 5, 5),
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {

        Text(
            text = "Analytics & Reports",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Text(
            text = "Adherence summary and dose history insights",
            fontSize = 12.sp,
            color = Color.Gray,
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Button(
                onClick = onExportPdf,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "PDF Report",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }

            OutlinedButton(
                onClick = onShareText,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
            ) {
                Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Share Text",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        AdherenceScoreCard(adherence = adherence)

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ReportStatCard("Taken", "$taken", Color(0xFFE2F6ED), Color(0xFF23845F), Modifier.weight(1f))
            ReportStatCard("Skipped", "$skipped", Color(0xFFFFF0DD), Color(0xFFB87822), Modifier.weight(1f))
            ReportStatCard("Missed", "$missed", Color(0xFFFFE6E8), Color(0xFFC74755), Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "Weekly Activity",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
        )

        Spacer(modifier = Modifier.height(8.dp))

        WeeklyActivityChart(weeklyData = weeklyData)

        Spacer(modifier = Modifier.height(14.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(24.dp),
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = "Recommendation",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "You take medicines more consistently in the morning (92%) compared to evening (78%). Setting an evening reminder alarm is recommended.",
                        fontSize = 12.sp,
                        color = Color.Gray,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReportStatCard(
    title: String,
    value: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        contentPadding = 10.dp,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(title, fontSize = 11.sp, color = textColor)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                value,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = textColor,
            )
        }
    }
}
