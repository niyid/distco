package com.techducat.ibedc.streetmapper.ui.screens.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techducat.ibedc.streetmapper.data.model.StreetScheduleItem
import com.techducat.ibedc.streetmapper.data.repository.AgentRepository
import com.techducat.ibedc.streetmapper.data.repository.Result
import com.techducat.ibedc.streetmapper.domain.usecase.ConnectivityObserver
import com.techducat.ibedc.streetmapper.domain.usecase.NetworkStatus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScheduleUiState(
    val isLoading: Boolean = false,
    val scheduleId: Long? = null,
    val items: List<StreetScheduleItem> = emptyList(),
    val isOnline: Boolean = true,
    val error: String? = null,
    val syncedCount: Int = 0
)

/**
 * Replaces:
 *  - ResponseHandlerFetchSchedule (legacy AsyncTask response)
 *  - ResponseHandlerListSchedule
 *  - NetworkStateReceiver reconnect-and-sync logic
 */
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: AgentRepository,
    private val connectivity: ConnectivityObserver
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState

    init {
        observeConnectivity()
    }

    private fun observeConnectivity() {
        connectivity.networkStatus
            .onEach { status ->
                val online = status == NetworkStatus.AVAILABLE
                _uiState.value = _uiState.value.copy(isOnline = online)
                if (online) syncOfflineQueue()
            }
            .launchIn(viewModelScope)
    }

    fun loadSchedule(agentId: Long) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)

            when (val result = repository.fetchTodaySchedule(agentId)) {
                is Result.Success -> {
                    val scheduleId = result.data
                    if (scheduleId != null) {
                        _uiState.value = _uiState.value.copy(scheduleId = scheduleId)
                        loadItems(scheduleId, agentId)
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "No schedule assigned for today"
                        )
                    }
                }
                is Result.Error -> _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = result.message
                )
            }
        }
    }

    private suspend fun loadItems(scheduleId: Long, agentId: Long) {
        when (val result = repository.listScheduleItems(scheduleId, agentId)) {
            is Result.Success -> _uiState.value = _uiState.value.copy(
                isLoading = false,
                items = result.data
            )
            is Result.Error -> _uiState.value = _uiState.value.copy(
                isLoading = false,
                error = result.message
            )
        }
    }

    private fun syncOfflineQueue() {
        viewModelScope.launch {
            val count = repository.syncOfflineQueue()
            if (count > 0) {
                _uiState.value = _uiState.value.copy(syncedCount = count)
            }
        }
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
}
