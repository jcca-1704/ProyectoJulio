package com.example.proyectojulio.analytics.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectojulio.analytics.entities.CityAnalytics
import com.example.proyectojulio.incidents.entities.IncidentStatus
import com.example.proyectojulio.incidents.entities.QueueEvent
import com.example.proyectojulio.incidents.repositories.IncidentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val analytics: CityAnalytics = CityAnalytics(),
    val queueEvents: List<QueueEvent> = emptyList(),
    val isLoadingQueue: Boolean = false,
    val queueConnected: Boolean = false
)

class AnalyticsViewModel(
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val queueEvents = MutableStateFlow<List<QueueEvent>>(emptyList())
    private val isLoadingQueue = MutableStateFlow(false)
    private val queueConnected = MutableStateFlow(false)

    val uiState: StateFlow<AnalyticsUiState> = combine(
        incidentRepository.observeIncidents(),
        queueEvents,
        isLoadingQueue,
        queueConnected
    ) { incidents, events, loading, connected ->
        val analytics = CityAnalytics(
            totalIncidents = incidents.size,
            reportedCount = incidents.count { it.status == IncidentStatus.REPORTED },
            inProgressCount = incidents.count { it.status == IncidentStatus.IN_PROGRESS },
            resolvedCount = incidents.count { it.status == IncidentStatus.RESOLVED },
            pendingSyncCount = incidents.count { it.pendingSync },
            totalUpvotes = incidents.sumOf { it.upvotes },
            categoryBreakdown = incidents.groupingBy { it.category }.eachCount()
        )
        AnalyticsUiState(
            analytics = analytics,
            queueEvents = events,
            isLoadingQueue = loading,
            queueConnected = connected
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = AnalyticsUiState(isLoadingQueue = true)
    )

    init {
        refreshQueueEvents()
    }

    fun refreshQueueEvents() {
        viewModelScope.launch {
            isLoadingQueue.value = true
            incidentRepository.fetchQueueEvents()
                .onSuccess { list ->
                    queueEvents.value = list
                    queueConnected.value = true
                }
                .onFailure {
                    queueConnected.value = false
                }
            isLoadingQueue.value = false
        }
    }

    companion object {
        fun factory(incidentRepository: IncidentRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return AnalyticsViewModel(incidentRepository) as T
                }
            }
    }
}
