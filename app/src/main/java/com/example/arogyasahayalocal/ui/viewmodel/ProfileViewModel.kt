package com.example.arogyasahayalocal.ui.viewmodel

import android.app.Application
import androidx.lifecycle.*
import com.example.arogyasahayalocal.data.local.AppDatabase
import com.example.arogyasahayalocal.data.local.ProfileDao
import com.example.arogyasahayalocal.data.local.ProfileEntry
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val profileDao: ProfileDao = AppDatabase.getDatabase(application).profileDao()
    val userProfile: LiveData<ProfileEntry?> = profileDao.getProfile().asLiveData()

    fun saveProfile(name: String, age: String, conditions: String, emgName: String, emgPhone: String) {
        viewModelScope.launch {
            val profile = ProfileEntry(
                fullName = name,
                age = age,
                conditions = conditions,
                emergencyName = emgName,
                emergencyPhone = emgPhone
            )
            profileDao.saveProfile(profile)
        }
    }
}
