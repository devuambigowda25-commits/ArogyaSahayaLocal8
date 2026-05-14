package com.example.arogyasahayalocal.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medicines")
data class Medicine(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val time: String, // e.g., "08:00 AM"
    val mealTiming: String = "", // e.g., "After Breakfast"
    val isTaken: Boolean = false
)

@Entity(tableName = "vital_logs")
data class VitalLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val heartRate: Int,
    val bloodPressure: String, // e.g., "120/80"
    val temperature: Float,
    val timestamp: Long = System.currentTimeMillis()
)

data class AshaWorker(
    val id: Int,
    val name: String,
    val phone: String,
    val area: String
)

@Entity(tableName = "health_camps")
data class HealthCamp(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val location: String,
    val date: String,
    val time: String
)
