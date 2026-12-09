package dev.ell.pillora.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface DoseRecordDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: DoseRecord): Long

    @Query("SELECT * FROM dose_records WHERE profileId = :profileId ORDER BY actionTime DESC")
    fun getRecordsByProfile(profileId: Int): Flow<List<DoseRecord>>

    @Query("SELECT * FROM dose_records ORDER BY actionTime DESC")
    fun getAllRecords(): Flow<List<DoseRecord>>

    @Query("DELETE FROM dose_records WHERE id = :id")
    suspend fun deleteRecord(id: Int): Int
}
