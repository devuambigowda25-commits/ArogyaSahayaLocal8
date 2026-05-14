package com.example.arogyasahayalocal.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_profile")

class ProfileDataStore(private val context: Context) {

    companion object {
        private val NAME_KEY = stringPreferencesKey("name")
        private val AGE_KEY = stringPreferencesKey("age")
        private val CONDITIONS_KEY = stringPreferencesKey("conditions")
        private val EMERGENCY_CONTACT_NAME_KEY = stringPreferencesKey("e_contact_name")
        private val EMERGENCY_CONTACT_PHONE_KEY = stringPreferencesKey("e_contact_phone")
    }

    val userProfileFlow: Flow<UserProfile> = context.dataStore.data.map { preferences ->
        UserProfile(
            name = preferences[NAME_KEY] ?: "User",
            age = preferences[AGE_KEY] ?: "",
            conditions = preferences[CONDITIONS_KEY] ?: "",
            emergencyContactName = preferences[EMERGENCY_CONTACT_NAME_KEY] ?: "",
            emergencyContactPhone = preferences[EMERGENCY_CONTACT_PHONE_KEY] ?: ""
        )
    }

    suspend fun saveProfile(profile: UserProfile) {
        context.dataStore.edit { preferences ->
            preferences[NAME_KEY] = profile.name
            preferences[AGE_KEY] = profile.age
            preferences[CONDITIONS_KEY] = profile.conditions
            preferences[EMERGENCY_CONTACT_NAME_KEY] = profile.emergencyContactName
            preferences[EMERGENCY_CONTACT_PHONE_KEY] = profile.emergencyContactPhone
        }
    }
}

data class UserProfile(
    val name: String,
    val age: String,
    val conditions: String,
    val emergencyContactName: String,
    val emergencyContactPhone: String
)
