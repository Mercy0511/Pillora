package dev.ell.pillora.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val dosage: String,
    val type: String,
    val reminderTime: String,
    val reminderTimes: String = "08:30 AM",
    val stock: Int = 0,
    val foodInstruction: String = "Anytime",
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),

    val shape: String = "Capsule",
    val colorHex: String = "#269B72",
    val isPRN: Boolean = false,
    val expiryDate: Long = 0L,
    val doctorName: String = "",
    val warningNotes: String = "",
    val profileId: Int = 1,
)
