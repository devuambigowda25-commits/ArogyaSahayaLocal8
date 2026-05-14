package com.example.arogyasahayalocal.data.local

import androidx.room.*
import com.example.arogyasahayalocal.data.model.Medicine
import com.example.arogyasahayalocal.data.model.VitalLog
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicineDao {
    @Query("SELECT * FROM medicines")
    fun getAllMedicines(): Flow<List<Medicine>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMedicine(medicine: Medicine)

    @Delete
    suspend fun deleteMedicine(medicine: Medicine)

    @Update
    suspend fun updateMedicine(medicine: Medicine)
}

@Dao
interface VitalDao {
    @Query("SELECT * FROM vital_logs ORDER BY timestamp DESC LIMIT 7")
    fun getLatestVitals(): Flow<List<VitalLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVital(vitalLog: VitalLog)
}
