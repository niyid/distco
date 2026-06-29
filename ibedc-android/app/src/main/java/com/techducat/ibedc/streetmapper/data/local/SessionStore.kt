package com.techducat.ibedc.streetmapper.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ibedc_session")

@Singleton
class SessionStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        val KEY_TOKEN     = stringPreferencesKey("token")
        val KEY_USER_ID   = longPreferencesKey("user_id")
        val KEY_ROLE      = stringPreferencesKey("role")
        val KEY_DISTRICT  = stringPreferencesKey("district_id")
    }

    val token: Flow<String?>     = context.dataStore.data.map { it[KEY_TOKEN] }
    val userId: Flow<Long?>      = context.dataStore.data.map { it[KEY_USER_ID] }
    val role: Flow<String?>      = context.dataStore.data.map { it[KEY_ROLE] }
    val districtId: Flow<String?> = context.dataStore.data.map { it[KEY_DISTRICT] }

    suspend fun saveSession(token: String, userId: Long, role: String, districtId: String?) {
        context.dataStore.edit { prefs ->
            prefs[KEY_TOKEN]    = token
            prefs[KEY_USER_ID]  = userId
            prefs[KEY_ROLE]     = role
            if (districtId != null) prefs[KEY_DISTRICT] = districtId
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { it.clear() }
    }
}
