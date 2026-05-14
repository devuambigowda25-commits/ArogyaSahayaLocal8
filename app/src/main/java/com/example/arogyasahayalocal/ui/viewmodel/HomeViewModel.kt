package com.example.arogyasahayalocal.ui.viewmodel

import android.location.Location
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.arogyasahayalocal.data.model.PlaceResult
import com.example.arogyasahayalocal.data.repository.PlacesRepository
import kotlinx.coroutines.launch

class HomeViewModel : ViewModel() {
    private val repository = PlacesRepository()

    private val _hospitals = mutableStateOf<List<PlaceResult>>(emptyList())
    val hospitals: State<List<PlaceResult>> = _hospitals

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    // Replace with your actual Google Places API Key
    private val API_KEY = "YOUR_GOOGLE_PLACES_API_KEY"

    fun fetchNearbyHospitals(location: Location) {
        if (API_KEY == "YOUR_GOOGLE_PLACES_API_KEY") {
            _error.value = "Location services unavailable"
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                val locationString = "${location.latitude},${location.longitude}"
                val results = repository.getNearbyHospitals(locationString, API_KEY)
                _hospitals.value = results
                if (results.isEmpty()) {
                    _error.value = "No hospitals found nearby."
                }
            } catch (e: Exception) {
                _error.value = "Error fetching hospitals: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
