package dev.ell.pillora.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dose_records")
data class DoseRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val medicineId: Int,
    val medicineName: String,
    val dosage: String,
    val scheduledTime: String,
    val actionTime: Long = System.currentTimeMillis(),
    val status: String,
    val profileId: Int = 1,
    val note: String = "",
)
