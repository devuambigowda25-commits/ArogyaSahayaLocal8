package com.example.arogyasahayalocal.data.repository

import com.example.arogyasahayalocal.data.model.PlaceResult
import com.example.arogyasahayalocal.data.network.PlacesApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PlacesRepository {
    private val retrofit = Retrofit.Builder()
        .baseUrl("https://maps.googleapis.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val service = retrofit.create(PlacesApiService::class.java)

    suspend fun getNearbyHospitals(location: String, apiKey: String): List<PlaceResult> {
        return try {
            val response = service.getNearbyHospitals(location = location, apiKey = apiKey)
            if (response.status == "OK") {
                response.results
            } else {
                emptyList()
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
}
