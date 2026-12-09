package dev.ell.pillora.ui.screens.medicines.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Medication
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
fun MedicineCardItem(
    medicine: Medicine,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onRefill: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(modifier = modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {

            Box(
                modifier = Modifier
                    .background(Color(0xFFE8F5EC), MaterialTheme.shapes.small)
                    .padding(10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.Medication,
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
                    text = "${medicine.dosage} · ${medicine.type}",
                    color = Color.Gray,
                    fontSize = 12.sp,
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Time: ${medicine.reminderTime}",
                    color = PrimaryGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                )

                if (medicine.foodInstruction.isNotBlank()) {
                    Text(
                        text = "Instruction: ${medicine.foodInstruction}",
                        color = Color.Gray,
                        fontSize = 11.sp,
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (medicine.stock <= 3) "Low Stock: ${medicine.stock} left" else "Stock: ${medicine.stock}",
                        color = if (medicine.stock <= 3) Color.Red else Color.Gray,
                        fontSize = 11.sp,
                        fontWeight = if (medicine.stock <= 3) FontWeight.Bold else FontWeight.Normal,
                    )

                    if (medicine.stock <= 3) {
                        Spacer(modifier = Modifier.width(8.dp))
                        TextButton(onClick = onRefill, contentPadding = PaddingValues(0.dp)) {
                            Text("+ Refill (30)", fontSize = 11.sp, color = PrimaryGreen, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Column {
                IconButton(onClick = onEdit, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = "Edit",
                        tint = Color.Gray,
                        modifier = Modifier.size(18.dp),
                    )
                }

                IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                    Icon(
                        Icons.Outlined.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFE53935),
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MedicineCardItemPreview() {
    PilloraTheme {
        MedicineCardItem(
            medicine = Medicine(
                name = "Amoxicillin",
                dosage = "250 mg",
                type = "Capsule",
                reminderTime = "08:00 AM",
                stock = 2,
                foodInstruction = "Before Food",
            ),
            onEdit = {},
            onDelete = {},
            onRefill = {},
        )
    }
}
