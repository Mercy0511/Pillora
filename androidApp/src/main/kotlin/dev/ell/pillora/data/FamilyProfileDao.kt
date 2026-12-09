package dev.ell.pillora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyProfileDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: FamilyProfile): Long

    @Query("SELECT * FROM family_profiles ORDER BY id ASC")
    fun getAllProfiles(): Flow<List<FamilyProfile>>

    @Query("SELECT * FROM family_profiles WHERE id = :id")
    suspend fun getProfileById(id: Int): FamilyProfile?
}
