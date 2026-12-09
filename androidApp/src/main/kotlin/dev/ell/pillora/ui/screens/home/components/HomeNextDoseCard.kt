package dev.ell.pillora.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Schedule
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
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.ui.components.AppCard
import dev.ell.pillora.ui.theme.PilloraTheme

private val PrimaryGreen = Color(0xFF005640)

@Composable
fun HomeNextDoseCard(
    medicine: Medicine,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier) {
        Row(
            modifier = Modifier.padding(2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(Color(0xFFE8F5EC), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Schedule,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(20.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = medicine.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${medicine.dosage} · ${medicine.foodInstruction}",
                    color = Color.Gray,
                    fontSize = 12.sp,
                )
            }

            Text(
                text = medicine.reminderTime,
                fontWeight = FontWeight.Bold,
                color = PrimaryGreen,
                fontSize = 13.sp,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeNextDoseCardPreview() {
    PilloraTheme {
        HomeNextDoseCard(
            medicine = Medicine(
                name = "Vitamin C",
                dosage = "500 mg",
                type = "Tablet",
                reminderTime = "02:00 PM",
                foodInstruction = "After Food",
            ),
        )
    }
}
