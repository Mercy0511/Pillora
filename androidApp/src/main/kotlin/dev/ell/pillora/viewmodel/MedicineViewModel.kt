package dev.ell.pillora.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import dev.ell.pillora.data.DoseRecord
import dev.ell.pillora.data.FamilyProfile
import dev.ell.pillora.data.Medicine
import dev.ell.pillora.data.MedicineRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MedicineViewModel(
    private val repository: MedicineRepository,
) : ViewModel() {

    val selectedProfileId = MutableStateFlow(1)

    val allMedicines: StateFlow<List<Medicine>> =
        repository.allMedicines
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    val activeMedicines: StateFlow<List<Medicine>> =
        repository.activeMedicines
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    val familyProfiles: StateFlow<List<FamilyProfile>> =
        repository.allProfiles
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = listOf(FamilyProfile(id = 1, name = "Self", relation = "Primary")),
            )

    val allDoseRecords: StateFlow<List<DoseRecord>> =
        repository.allDoseRecords
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList(),
            )

    fun setSelectedProfile(profileId: Int) {
        selectedProfileId.value = profileId
    }

    fun addMedicine(medicine: Medicine, onComplete: ((Long) -> Unit)? = null) {
        viewModelScope.launch {
            val generatedId = repository.addMedicine(medicine.copy(profileId = selectedProfileId.value))
            onComplete?.invoke(generatedId)
        }
    }

    fun updateMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.updateMedicine(medicine)
        }
    }

    fun deleteMedicine(medicine: Medicine) {
        viewModelScope.launch {
            repository.deleteMedicine(medicine)
        }
    }

    fun refillStock(medicineId: Int, amount: Int) {
        viewModelScope.launch {
            repository.refillStock(medicineId, amount)
        }
    }

    fun recordDoseAction(medicine: Medicine, scheduledTime: String, status: String, note: String = "") {
        viewModelScope.launch {
            repository.recordDose(
                DoseRecord(
                    medicineId = medicine.id,
                    medicineName = medicine.name,
                    dosage = medicine.dosage,
                    scheduledTime = scheduledTime,
                    actionTime = System.currentTimeMillis(),
                    status = status,
                    profileId = medicine.profileId,
                    note = note,
                )
            )
            if (status == "TAKEN" && medicine.stock > 0) {
                repository.decrementStock(medicine.id, 1)
            }
        }
    }

    fun addFamilyProfile(name: String, relation: String) {
        viewModelScope.launch {
            repository.addFamilyProfile(FamilyProfile(name = name, relation = relation))
        }
    }

    class Factory(
        private val repository: MedicineRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(MedicineViewModel::class.java)) {
                return MedicineViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
