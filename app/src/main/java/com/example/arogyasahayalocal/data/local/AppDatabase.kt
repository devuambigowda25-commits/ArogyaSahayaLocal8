package com.example.arogyasahayalocal.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.arogyasahayalocal.data.model.HealthCamp
import com.example.arogyasahayalocal.data.model.Medicine
import com.example.arogyasahayalocal.data.model.VitalLog

@Database(entities = [Medicine::class, VitalLog::class, ProfileEntry::class, HealthCamp::class], version = 5, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun medicineDao(): MedicineDao
    abstract fun vitalDao(): VitalDao
    abstract fun profileDao(): ProfileDao
    abstract fun healthCampDao(): HealthCampDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "arogya_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
