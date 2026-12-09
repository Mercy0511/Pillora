package dev.ell.pillora.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "family_profiles")
data class FamilyProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val relation: String,
    val avatarColorHex: String = "#269B72",
)
