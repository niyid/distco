package com.techducat.ibedc.streetmapper.data.repository

import android.util.Log
import com.google.gson.Gson
import com.techducat.ibedc.streetmapper.data.api.IbedcApiService
import com.techducat.ibedc.streetmapper.data.local.OfflineQueue
import com.techducat.ibedc.streetmapper.data.local.SessionStore
import com.techducat.ibedc.streetmapper.data.model.*
import kotlinx.coroutines.flow.firstOrNull
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String, val code: Int = -1) : Result<Nothing>()
}

@Singleton
class AgentRepository @Inject constructor(
    private val api: IbedcApiService,
    private val sessionStore: SessionStore,
    private val offlineQueue: OfflineQueue,
    private val gson: Gson
) {
    companion object {
        private const val TAG = "AgentRepository"
    }

    // ── Auth ──────────────────────────────────────────────────────────────────

    suspend fun login(username: String, password: String): Result<AuthResponse> = runCatching {
        val resp = api.login(LoginRequest(username, password))
        if (resp.isSuccessful) {
            val body = resp.body()!!
            sessionStore.saveSession(body.token, body.userId, body.role, body.districtId)
            Result.Success(body)
        } else {
            Result.Error("Login failed: ${resp.code()}", resp.code())
        }
    }.getOrElse {
        Log.e(TAG, "login error", it)
        Result.Error(it.message ?: "Network error")
    }

    // ── Schedule ──────────────────────────────────────────────────────────────

    suspend fun fetchTodaySchedule(agentId: Long): Result<Long?> = runCatching {
        val resp = api.fetchTodaySchedule(agentId)
        if (resp.isSuccessful) Result.Success(resp.body())
        else if (resp.code() == 204) Result.Success(null)
        else Result.Error("Error ${resp.code()}", resp.code())
    }.getOrElse {
        Log.e(TAG, "fetchTodaySchedule error", it)
        Result.Error(it.message ?: "Network error")
    }

    suspend fun listScheduleItems(scheduleId: Long, agentId: Long): Result<List<StreetScheduleItem>> =
        runCatching {
            val resp = api.listScheduleItems(scheduleId, agentId)
            if (resp.isSuccessful) Result.Success(resp.body() ?: emptyList())
            else Result.Error("Error ${resp.code()}", resp.code())
        }.getOrElse {
            Log.e(TAG, "listScheduleItems error", it)
            Result.Error(it.message ?: "Network error")
        }

    // ── Street mapping ────────────────────────────────────────────────────────

    /**
     * Attempts to POST the mapping; on network failure enqueues it for later sync.
     * Replaces CommunicationHandler.savePoints() which just dropped data on error.
     */
    suspend fun saveStreetMapping(
        request: SaveStreetMappingRequest,
        photoBytes: List<ByteArray> = emptyList()
    ): Result<Boolean> = runCatching {
        val jsonBody = gson.toJson(request)
            .toRequestBody("application/json".toMediaType())

        val parts = photoBytes.mapIndexed { i, bytes ->
            MultipartBody.Part.createFormData(
                "photos",
                "photo_$i.jpg",
                bytes.toRequestBody("image/jpeg".toMediaType())
            )
        }

        val resp = api.saveStreetMapping(jsonBody, parts)
        if (resp.isSuccessful) {
            Result.Success(resp.body() ?: true)
        } else {
            offlineQueue.enqueue(request)
            Result.Error("Saved offline – will sync when connected", resp.code())
        }
    }.getOrElse {
        Log.w(TAG, "saveStreetMapping network error – queuing offline", it)
        offlineQueue.enqueue(request)
        Result.Error("Queued offline: ${it.message}")
    }

    suspend fun skipItem(request: SkipItemRequest): Result<Boolean> = runCatching {
        val resp = api.skipItem(request)
        if (resp.isSuccessful) Result.Success(resp.body() ?: true)
        else Result.Error("Error ${resp.code()}", resp.code())
    }.getOrElse {
        Log.e(TAG, "skipItem error", it)
        Result.Error(it.message ?: "Network error")
    }

    // ── Offline sync ──────────────────────────────────────────────────────────

    /**
     * Called by the connectivity listener (NetworkStateReceiver replacement)
     * when the device comes back online.
     */
    suspend fun syncOfflineQueue(): Int {
        val pending = offlineQueue.drainAll()
        var synced = 0
        for (req in pending) {
            when (saveStreetMapping(req)) {
                is Result.Success -> synced++
                is Result.Error -> {
                    // re-enqueue on failure
                    offlineQueue.enqueue(req)
                }
            }
        }
        Log.i(TAG, "Offline sync: $synced/${pending.size} items uploaded")
        return synced
    }

    // ── Session helpers ───────────────────────────────────────────────────────

    suspend fun getCurrentUserId(): Long? = sessionStore.userId.firstOrNull()
    suspend fun isLoggedIn(): Boolean = !sessionStore.token.firstOrNull().isNullOrBlank()
    suspend fun logout() = sessionStore.clearSession()
}
