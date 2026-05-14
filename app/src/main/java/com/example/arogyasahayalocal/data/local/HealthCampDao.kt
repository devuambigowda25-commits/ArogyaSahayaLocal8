package com.example.arogyasahayalocal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.arogyasahayalocal.data.model.HealthCamp
import kotlinx.coroutines.flow.Flow

@Dao
interface HealthCampDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCamp(camp: HealthCamp)

    @Query("SELECT * FROM health_camps ORDER BY id DESC")
    fun getAllCamps(): Flow<List<HealthCamp>>
}
