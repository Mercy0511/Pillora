package dev.ell.pillora.ui.screens.reports.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LinearProgressIndicator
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

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun AdherenceScoreCard(
    adherence: Float,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Text(
            text = "WEEKLY ADHERENCE SCORE",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = PrimaryGreen,
            letterSpacing = 1.sp,
        )

        Spacer(modifier = Modifier.height(6.dp))

        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "${(adherence * 100).toInt()}%",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Overall Health Progress",
                color = Color.Gray,
                fontSize = 12.sp,
                modifier = Modifier.padding(bottom = 4.dp),
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { adherence },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
            color = PrimaryGreen,
            trackColor = Color(0xFFE8EDF0),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun AdherenceScoreCardPreview() {
    PilloraTheme {
        AdherenceScoreCard(adherence = 0.85f)
    }
}
