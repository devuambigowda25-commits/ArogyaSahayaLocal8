package com.example.arogyasahayalocal.data.network

import com.example.arogyasahayalocal.data.model.PlacesResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface PlacesApiService {
    @GET("maps/api/place/nearbysearch/json")
    suspend fun getNearbyHospitals(
        @Query("location") location: String,
        @Query("radius") radius: Int = 5000,
        @Query("type") type: String = "hospital",
        @Query("key") apiKey: String
    ): PlacesResponse
}
