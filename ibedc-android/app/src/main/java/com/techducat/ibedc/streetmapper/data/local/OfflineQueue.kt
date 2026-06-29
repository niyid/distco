package com.techducat.ibedc.streetmapper.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.gson.Gson
import com.techducat.ibedc.streetmapper.data.model.SaveStreetMappingRequest
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.offlineStore by preferencesDataStore(name = "ibedc_offline")

/**
 * Persists failed SaveStreetMappingRequest payloads so they survive process death
 * and can be synced when connectivity is restored.
 *
 * Replaces the Bundle.putSerializable("params_xxx") pattern in the legacy
 * CommunicationHandler.post() offline branch.
 */
@Singleton
class OfflineQueue @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val KEY_QUEUE = stringPreferencesKey("pending_mappings")

    suspend fun enqueue(request: SaveStreetMappingRequest) {
        context.offlineStore.edit { prefs ->
            val existing = prefs[KEY_QUEUE] ?: "[]"
            val list = gson.fromJson(existing, Array<SaveStreetMappingRequest>::class.java)
                .toMutableList()
            list.add(request)
            prefs[KEY_QUEUE] = gson.toJson(list)
        }
    }

    suspend fun drainAll(): List<SaveStreetMappingRequest> {
        val raw = context.offlineStore.data
            .map { it[KEY_QUEUE] }
            .firstOrNull() ?: return emptyList()
        val items = gson.fromJson(raw, Array<SaveStreetMappingRequest>::class.java).toList()
        context.offlineStore.edit { it.remove(KEY_QUEUE) }
        return items
    }

    suspend fun isEmpty(): Boolean {
        val raw = context.offlineStore.data.map { it[KEY_QUEUE] }.firstOrNull()
        return raw.isNullOrEmpty() || raw == "[]"
    }
}
