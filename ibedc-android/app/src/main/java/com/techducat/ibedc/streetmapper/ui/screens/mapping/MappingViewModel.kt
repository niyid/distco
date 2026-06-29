package com.techducat.ibedc.streetmapper.ui.screens.mapping

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techducat.ibedc.streetmapper.data.model.SaveStreetMappingRequest
import com.techducat.ibedc.streetmapper.data.model.SkipItemRequest
import com.techducat.ibedc.streetmapper.data.repository.AgentRepository
import com.techducat.ibedc.streetmapper.data.repository.Result
import com.techducat.ibedc.streetmapper.domain.usecase.GpsPoint
import com.techducat.ibedc.streetmapper.domain.usecase.LocationEvent
import com.techducat.ibedc.streetmapper.domain.usecase.LocationTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class PoleInfo(
    val poleId: String = "",
    val lat: Double? = null,
    val lon: Double? = null
)

data class TransformerInfo(
    val transformerId: String = "",
    val lat: Double? = null,
    val lon: Double? = null
)

data class MappingUiState(
    val isRecording: Boolean = false,
    val isSaving: Boolean = false,
    val points: List<GpsPoint> = emptyList(),
    val distanceKm: Double = 0.0,
    val maxHouseNumber: Int? = null,
    val firstPole: PoleInfo = PoleInfo(),
    val lastPole: PoleInfo = PoleInfo(),
    val firstTransformer: TransformerInfo = TransformerInfo(),
    val lastTransformer: TransformerInfo = TransformerInfo(),
    val speedExceeded: Boolean = false,
    val saved: Boolean = false,
    val skipped: Boolean = false,
    val error: String? = null
)

/**
 * Replaces legacy MainActivity.java entirely.
 *
 * Legacy responsibilities mapped to coroutine/flow equivalents:
 *  - LocationListener.onLocationChanged()  → LocationTracker.recordingFlow()
 *  - isRecording boolean flag              → MappingUiState.isRecording
 *  - savedPoints StringBuilder             → MappingUiState.points list
 *  - distanceTraveled double               → MappingUiState.distanceKm
 *  - terminate() on speed breach           → LocationEvent.SpeedExceeded
 *  - AsyncTask post to saveStreetMapping   → repository.saveStreetMapping()
 *  - skipItem AsyncTask                    → repository.skipItem()
 */
@HiltViewModel
class MappingViewModel @Inject constructor(
    private val repository: AgentRepository,
    private val locationTracker: LocationTracker
) : ViewModel() {

    private val _uiState = MutableStateFlow(MappingUiState())
    val uiState: StateFlow<MappingUiState> = _uiState

    private var recordingJob: Job? = null

    // ── Recording control ──────────────────────────────────────────────────

    fun startRecording() {
        if (_uiState.value.isRecording) return
        _uiState.value = MappingUiState(isRecording = true)

        recordingJob = locationTracker.recordingFlow()
            .onEach { event -> handleLocationEvent(event) }
            .launchIn(viewModelScope)
    }

    fun stopRecording() {
        recordingJob?.cancel()
        recordingJob = null
        _uiState.value = _uiState.value.copy(isRecording = false)
    }

    private fun handleLocationEvent(event: LocationEvent) {
        when (event) {
            is LocationEvent.Point -> {
                val current = _uiState.value
                val newPoints = current.points + event.point
                val newDist = if (current.points.isEmpty()) 0.0
                    else current.distanceKm + haversineKm(
                        current.points.last(), event.point
                    )
                _uiState.value = current.copy(
                    points = newPoints,
                    distanceKm = newDist
                )
            }
            is LocationEvent.SpeedExceeded -> {
                stopRecording()
                _uiState.value = _uiState.value.copy(speedExceeded = true)
            }
            is LocationEvent.ProviderDisabled ->
                _uiState.value = _uiState.value.copy(
                    error = "GPS signal lost – please move to open area"
                )
            is LocationEvent.ProviderEnabled ->
                _uiState.value = _uiState.value.copy(error = null)
        }
    }

    // ── Field updates ──────────────────────────────────────────────────────

    fun setMaxHouseNumber(number: Int?) {
        _uiState.value = _uiState.value.copy(maxHouseNumber = number)
    }

    fun setFirstPole(poleId: String, lat: Double?, lon: Double?) {
        _uiState.value = _uiState.value.copy(
            firstPole = PoleInfo(poleId, lat, lon)
        )
    }

    fun setLastPole(poleId: String, lat: Double?, lon: Double?) {
        _uiState.value = _uiState.value.copy(
            lastPole = PoleInfo(poleId, lat, lon)
        )
    }

    fun setFirstTransformer(id: String, lat: Double?, lon: Double?) {
        _uiState.value = _uiState.value.copy(
            firstTransformer = TransformerInfo(id, lat, lon)
        )
    }

    fun setLastTransformer(id: String, lat: Double?, lon: Double?) {
        _uiState.value = _uiState.value.copy(
            lastTransformer = TransformerInfo(id, lat, lon)
        )
    }

    // ── Save / Skip ────────────────────────────────────────────────────────

    fun saveMapping(scheduleItemId: Long, agentId: Long) {
        val state = _uiState.value
        if (state.points.isEmpty()) {
            _uiState.value = state.copy(error = "No GPS points recorded")
            return
        }

        val pointsStr = state.points.joinToString("_") { "${it.latitude},${it.longitude}" }
        val now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

        val request = SaveStreetMappingRequest(
            scheduleItemId = scheduleItemId,
            agentId = agentId,
            points = pointsStr,
            distanceKms = state.distanceKm,
            maxHouseNumber = state.maxHouseNumber,
            firstPoleId = state.firstPole.poleId.ifBlank { null },
            firstPoleLat = state.firstPole.lat,
            firstPoleLon = state.firstPole.lon,
            lastPoleId = state.lastPole.poleId.ifBlank { null },
            lastPoleLat = state.lastPole.lat,
            lastPoleLon = state.lastPole.lon,
            firstTransformerId = state.firstTransformer.transformerId.ifBlank { null },
            firstTransformerLat = state.firstTransformer.lat,
            firstTransformerLon = state.firstTransformer.lon,
            lastTransformerId = state.lastTransformer.transformerId.ifBlank { null },
            lastTransformerLat = state.lastTransformer.lat,
            lastTransformerLon = state.lastTransformer.lon,
            capturedAt = now
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, error = null)
            when (val result = repository.saveStreetMapping(request)) {
                is Result.Success -> _uiState.value = _uiState.value.copy(
                    isSaving = false, saved = true
                )
                is Result.Error -> _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    // offline-queue message – not a fatal error
                    error = if (result.message.contains("offline", ignoreCase = true))
                        result.message else result.message
                )
            }
        }
    }

    fun skipItem(itemId: Long, reason: String) {
        if (reason.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Reason required to skip")
            return
        }
        val now = LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true)
            when (val result = repository.skipItem(SkipItemRequest(itemId, reason, now))) {
                is Result.Success -> _uiState.value = _uiState.value.copy(
                    isSaving = false, skipped = true
                )
                is Result.Error -> _uiState.value = _uiState.value.copy(
                    isSaving = false, error = result.message
                )
            }
        }
    }

    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }

    override fun onCleared() {
        super.onCleared()
        stopRecording()
    }

    // ── Utility ────────────────────────────────────────────────────────────

    private fun haversineKm(a: GpsPoint, b: GpsPoint): Double {
        val r = 6371.0
        val dLat = Math.toRadians(b.latitude - a.latitude)
        val dLon = Math.toRadians(b.longitude - a.longitude)
        val h = Math.sin(dLat / 2).let { it * it } +
                Math.cos(Math.toRadians(a.latitude)) *
                Math.cos(Math.toRadians(b.latitude)) *
                Math.sin(dLon / 2).let { it * it }
        return r * 2 * Math.atan2(Math.sqrt(h), Math.sqrt(1 - h))
    }
}
