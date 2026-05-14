package com.example.arogyasahayalocal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.local.AppDatabase
import com.example.arogyasahayalocal.data.model.HealthCamp
import com.example.arogyasahayalocal.data.model.Medicine
import com.example.arogyasahayalocal.data.model.VitalLog
import com.example.arogyasahayalocal.data.repository.HealthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HealthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HealthRepository

    val allMedicines: StateFlow<List<Medicine>>
    val latestVitals: StateFlow<List<VitalLog>>
    val ashaCamps: StateFlow<List<HealthCamp>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = HealthRepository(database.medicineDao(), database.vitalDao(), database.healthCampDao())
        
        allMedicines = repository.allMedicines.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        latestVitals = repository.latestVitals.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        ashaCamps = repository.allHealthCamps.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        
        seedDummyCamps()
    }

    private fun seedDummyCamps() {
        viewModelScope.launch {
            // Check if empty and add dummy data if needed
            // For now, let's just provide a way to add them
        }
    }

    fun addDummyCamp() = viewModelScope.launch {
        repository.insertHealthCamp(
            HealthCamp(
                title = "General Health Camp",
                location = "Primary Health Center",
                date = "MAY 14",
                time = "9 AM onwards"
            )
        )
    }

    fun addMedicine(name: String, time: String, mealTiming: String) = viewModelScope.launch {
        repository.insertMedicine(Medicine(name = name, time = time, mealTiming = mealTiming))
    }

    fun updateMedicine(medicine: Medicine) = viewModelScope.launch {
        repository.updateMedicine(medicine)
    }

    fun deleteMedicine(medicine: Medicine) = viewModelScope.launch {
        repository.deleteMedicine(medicine)
    }

    fun addVital(heartRate: Int, bp: String, temp: Float) = viewModelScope.launch {
        repository.insertVital(VitalLog(heartRate = heartRate, bloodPressure = bp, temperature = temp))
    }
}
