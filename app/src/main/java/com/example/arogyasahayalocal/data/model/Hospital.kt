package com.example.arogyasahayalocal.data.model

import com.google.gson.annotations.SerializedName

data class PlacesResponse(
    @SerializedName("results") val results: List<PlaceResult>,
    @SerializedName("status") val status: String
)

data class PlaceResult(
    @SerializedName("place_id") val placeId: String,
    @SerializedName("name") val name: String,
    @SerializedName("vicinity") val address: String,
    @SerializedName("geometry") val geometry: Geometry,
    @SerializedName("rating") val rating: Double? = null
)

data class Geometry(
    @SerializedName("location") val location: Location
)

data class Location(
    @SerializedName("lat") val lat: Double,
    @SerializedName("lng") val lng: Double
)

data class Hospital(
    val id: String,
    val name: String,
    val address: String,
    val distance: String,
    val lat: Double,
    val lng: Double
)
