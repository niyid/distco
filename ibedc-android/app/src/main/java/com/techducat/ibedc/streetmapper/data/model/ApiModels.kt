package com.techducat.ibedc.streetmapper.data.model

import com.google.gson.annotations.SerializedName

data class AuthResponse(
    val userId: Long,
    val token: String,
    val role: String,
    val districtId: String?
)

data class LoginRequest(
    val username: String,
    val password: String
)

data class StreetScheduleItem(
    val itemId: Long,
    val streetId: Long,
    val streetDescription: String,
    val communityDescription: String,
    val status: String?
)

data class SaveStreetMappingRequest(
    val scheduleItemId: Long,
    val agentId: Long,
    val points: String,
    val distanceKms: Double,
    val maxHouseNumber: Int?,
    val firstPoleId: String?,
    val firstPoleLat: Double?,
    val firstPoleLon: Double?,
    val lastPoleId: String?,
    val lastPoleLat: Double?,
    val lastPoleLon: Double?,
    val firstTransformerId: String?,
    val firstTransformerLat: Double?,
    val firstTransformerLon: Double?,
    val lastTransformerId: String?,
    val lastTransformerLat: Double?,
    val lastTransformerLon: Double?,
    val capturedAt: String?          // ISO-8601 datetime
)

data class SkipItemRequest(
    val itemId: Long,
    val reason: String,
    val capturedAt: String?
)

data class ApiError(
    val status: Int,
    val title: String,
    val detail: String
)
