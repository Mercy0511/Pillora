package dev.ell.pillora.ui.screens.water.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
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

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun WaterGauge(
    intake: Int,
    goal: Int,
    progress: Float,
    remaining: Int,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "TODAY'S HYDRATION",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
                letterSpacing = 1.sp,
            )

            Spacer(modifier = Modifier.height(14.dp))

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(150.dp),
            ) {
                CircularProgressIndicator(
                    progress = { 1f },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 12.dp,
                    color = Color(0xFFE8F5EC),
                )

                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 12.dp,
                    color = PrimaryGreen,
                    trackColor = Color.Transparent,
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = "$intake ml",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Text(
                        text = "Goal: $goal ml",
                        color = Color.Gray,
                        fontSize = 12.sp,
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "${(progress * 100).toInt()}%",
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (remaining == 0) {
                    "Daily goal completed"
                } else {
                    "$remaining ml remaining today"
                },
                color = PrimaryGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun WaterGaugePreview() {
    PilloraTheme {
        WaterGauge(intake = 1500, goal = 2000, progress = 0.75f, remaining = 500)
    }
}
