package com.example.arogyasahayalocal.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "profile_table")
data class ProfileEntry(
    @PrimaryKey val id: Int = 1, // Fixed ID to ensure single profile logic
    val fullName: String,
    val age: String,
    val conditions: String,
    val emergencyName: String,
    val emergencyPhone: String
)
