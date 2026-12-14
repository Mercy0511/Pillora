package dev.ell.pillora.data

import kotlinx.coroutines.flow.Flow

class MedicineRepository(
    private val medicineDao: MedicineDao,
    private val doseRecordDao: DoseRecordDao,
    private val familyProfileDao: FamilyProfileDao,
) {

    val allMedicines: Flow<List<Medicine>> =
        medicineDao.getAllMedicines()

    val activeMedicines: Flow<List<Medicine>> =
        medicineDao.getActiveMedicines()

    val allProfiles: Flow<List<FamilyProfile>> =
        familyProfileDao.getAllProfiles()

    val allDoseRecords: Flow<List<DoseRecord>> =
        doseRecordDao.getAllRecords()

    fun getMedicinesByProfile(profileId: Int): Flow<List<Medicine>> {
        return medicineDao.getMedicinesByProfile(profileId)
    }

    fun getActiveMedicinesByProfile(profileId: Int): Flow<List<Medicine>> {
        return medicineDao.getActiveMedicinesByProfile(profileId)
    }

    fun getDoseRecordsByProfile(profileId: Int): Flow<List<DoseRecord>> {
        return doseRecordDao.getRecordsByProfile(profileId)
    }

    suspend fun addMedicine(medicine: Medicine): Long {
        return medicineDao.insertMedicine(medicine)
    }

    suspend fun updateMedicine(medicine: Medicine) {
        medicineDao.updateMedicine(medicine)
    }

    suspend fun deleteMedicine(medicine: Medicine) {
        medicineDao.deleteMedicine(medicine)
    }

    suspend fun getMedicine(id: Int): Medicine? {
        return medicineDao.getMedicineById(id)
    }

    suspend fun updateStatus(id: Int, active: Boolean) {
        medicineDao.updateMedicineStatus(id, active)
    }

    suspend fun refillStock(medicineId: Int, amount: Int) {
        medicineDao.refillStock(medicineId, amount)
    }

    suspend fun decrementStock(medicineId: Int, amount: Int = 1) {
        medicineDao.decrementStock(medicineId, amount)
    }

    suspend fun recordDose(record: DoseRecord): Long {
        return doseRecordDao.insertRecord(record)
    }

    suspend fun addFamilyProfile(profile: FamilyProfile): Long {
        return familyProfileDao.insertProfile(profile)
    }
}
