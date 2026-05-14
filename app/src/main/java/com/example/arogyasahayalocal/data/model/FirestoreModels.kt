package com.example.arogyasahayalocal.data.model

data class AshaCampFirestore(
    val name: String = "",
    val date: String = "",
    val location: String = ""
)

data class VitalFirestore(
    val heartRate: Int = 0,
    val bloodPressure: String = "",
    val temperature: Float = 0f,
    val timestamp: Long = 0
)
