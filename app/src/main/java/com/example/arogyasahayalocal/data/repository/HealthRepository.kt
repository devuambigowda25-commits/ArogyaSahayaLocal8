package com.example.arogyasahayalocal.data.repository

import com.example.arogyasahayalocal.data.local.HealthCampDao
import com.example.arogyasahayalocal.data.local.MedicineDao
import com.example.arogyasahayalocal.data.local.VitalDao
import com.example.arogyasahayalocal.data.model.*
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class HealthRepository(
    private val medicineDao: MedicineDao,
    private val vitalDao: VitalDao,
    private val healthCampDao: HealthCampDao
) {
    private val firestore = FirebaseFirestore.getInstance()

    val allMedicines: Flow<List<Medicine>> = medicineDao.getAllMedicines()
    val latestVitals: Flow<List<VitalLog>> = vitalDao.getLatestVitals()
    val allHealthCamps: Flow<List<HealthCamp>> = healthCampDao.getAllCamps()

    suspend fun insertHealthCamp(camp: HealthCamp) = healthCampDao.insertCamp(camp)

    // Firestore: Fetch ASHA Camps
    fun getAshaCamps(): Flow<List<AshaCampFirestore>> = callbackFlow {
        val subscription = firestore.collection("asha_camps")
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val camps = snapshot.toObjects(AshaCampFirestore::class.java)
                    trySend(camps)
                }
            }
        awaitClose { subscription.remove() }
    }

    suspend fun insertMedicine(medicine: Medicine) = medicineDao.insertMedicine(medicine)
    suspend fun updateMedicine(medicine: Medicine) = medicineDao.updateMedicine(medicine)
    suspend fun deleteMedicine(medicine: Medicine) = medicineDao.deleteMedicine(medicine)

    suspend fun insertVital(vitalLog: VitalLog) {
        // 1. Save to Local Room
        vitalDao.insertVital(vitalLog)

        // 2. Sync to Firestore
        val vitalFirestore = VitalFirestore(
            heartRate = vitalLog.heartRate,
            bloodPressure = vitalLog.bloodPressure,
            temperature = vitalLog.temperature,
            timestamp = vitalLog.timestamp
        )
        try {
            firestore.collection("vitals").add(vitalFirestore).await()
        } catch (e: Exception) {
            // Firestore handles offline internally, but we can log errors here
            e.printStackTrace()
        }
    }
}
