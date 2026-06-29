package com.techducat.ibedc.streetmapper.data.api

import com.techducat.ibedc.streetmapper.data.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface IbedcApiService {

    // ── Auth ──────────────────────────────────────────────────────────────────
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    // ── Schedule ──────────────────────────────────────────────────────────────
    /**
     * Replaces: fetchStreetSchedule.jspx
     * Returns today's scheduleId (Long), or 204 if none.
     */
    @GET("mobile/schedule")
    suspend fun fetchTodaySchedule(
        @Query("agentId") agentId: Long,
        @Query("captureType") captureType: String = "STREET"
    ): Response<Long>

    /**
     * Replaces: listStreetSchedule.jspx
     */
    @GET("mobile/schedule/{scheduleId}/items")
    suspend fun listScheduleItems(
        @Path("scheduleId") scheduleId: Long,
        @Query("agentId") agentId: Long
    ): Response<List<StreetScheduleItem>>

    // ── Street mapping ────────────────────────────────────────────────────────
    /**
     * Replaces: saveStreetMapping.jspx
     * JSON part + optional photo files as multipart.
     */
    @Multipart
    @POST("mobile/street-mapping")
    suspend fun saveStreetMapping(
        @Part("data") data: RequestBody,
        @Part photos: List<MultipartBody.Part>
    ): Response<Boolean>

    /**
     * Replaces: skipItem.jspx
     */
    @POST("mobile/schedule/skip")
    suspend fun skipItem(@Body request: SkipItemRequest): Response<Boolean>

    // ── Geo lookups ───────────────────────────────────────────────────────────
    @GET("mobile/geo/streets")
    suspend fun listStreets(@Query("communityId") communityId: Long): Response<List<Map<String, Any>>>

    @GET("mobile/geo/addresses")
    suspend fun listAddresses(@Query("streetId") streetId: Long): Response<List<Map<String, Any>>>
}
