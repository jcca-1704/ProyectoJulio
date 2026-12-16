package com.example.proyectojulio.incidents.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectojulio.incidents.entities.Incident
import com.example.proyectojulio.incidents.entities.IncidentCategory
import com.example.proyectojulio.incidents.entities.IncidentSeverity
import com.example.proyectojulio.incidents.entities.IncidentStatus
import com.example.proyectojulio.incidents.repositories.IncidentRepository
import com.example.proyectojulio.weather.entities.WeatherCondition
import com.example.proyectojulio.weather.repositories.WeatherAndLocationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class IncidentsUiState(
    val incidents: List<Incident> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: IncidentCategory? = null,
    val selectedStatus: IncidentStatus? = null,
    val weather: WeatherCondition? = null,
    val isRefreshing: Boolean = false,
    val isCloudOnline: Boolean = false,
    val pendingSyncCount: Int = 0,
    val isGeocodingAddress: Boolean = false,
    val resolvedAddressSuggestion: String? = null,
    val feedbackMessage: String? = null
)

class IncidentsViewModel(
    private val incidentRepository: IncidentRepository,
    private val weatherRepository: WeatherAndLocationRepository
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow<IncidentCategory?>(null)
    private val selectedStatus = MutableStateFlow<IncidentStatus?>(null)
    private val weatherState = MutableStateFlow<WeatherCondition?>(null)
    private val metaState = MutableStateFlow(MetaState())

    private data class MetaState(
        val isRefreshing: Boolean = false,
        val isCloudOnline: Boolean = false,
        val isGeocodingAddress: Boolean = false,
        val resolvedAddressSuggestion: String? = null,
        val feedbackMessage: String? = null
    )

    val uiState: StateFlow<IncidentsUiState> = combine(
        incidentRepository.observeIncidents(),
        searchQuery,
        selectedCategory,
        selectedStatus,
        weatherState,
        metaState
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val allIncidents = values[0] as List<Incident>
        val query = values[1] as String
        val category = values[2] as IncidentCategory?
        val status = values[3] as IncidentStatus?
        val weather = values[4] as WeatherCondition?
        val meta = values[5] as MetaState

        val filtered = allIncidents.filter { incident ->
            val matchesQuery = query.isBlank() ||
                incident.title.contains(query, ignoreCase = true) ||
                incident.address.contains(query, ignoreCase = true) ||
                incident.description.contains(query, ignoreCase = true)
            val matchesCategory = category == null || incident.category == category
            val matchesStatus = status == null || incident.status == status
            matchesQuery && matchesCategory && matchesStatus
        }

        IncidentsUiState(
            incidents = filtered,
            searchQuery = query,
            selectedCategory = category,
            selectedStatus = status,
            weather = weather,
            isRefreshing = meta.isRefreshing,
            isCloudOnline = meta.isCloudOnline,
            pendingSyncCount = allIncidents.count { it.pendingSync },
            isGeocodingAddress = meta.isGeocodingAddress,
            resolvedAddressSuggestion = meta.resolvedAddressSuggestion,
            feedbackMessage = meta.feedbackMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = IncidentsUiState(isRefreshing = true)
    )

    init {
        refreshAll()
    }

    fun observeIncident(id: String) = incidentRepository.observeIncident(id)

    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategorySelected(category: IncidentCategory?) {
        selectedCategory.value = if (selectedCategory.value == category) null else category
    }

    fun onStatusSelected(status: IncidentStatus?) {
        selectedStatus.value = if (selectedStatus.value == status) null else status
    }

    fun refreshAll() {
        viewModelScope.launch {
            metaState.update { it.copy(isRefreshing = true) }
            val sync = incidentRepository.ensureSeededAndRefresh()
            weatherRepository.getCityWeather().onSuccess { condition ->
                weatherState.value = condition
            }
            metaState.update {
                it.copy(
                    isRefreshing = false,
                    isCloudOnline = sync.isOnline
                )
            }
        }
    }

    fun resolveAddressFromCoordinates(latitude: Double, longitude: Double) {
        viewModelScope.launch {
            metaState.update { it.copy(isGeocodingAddress = true) }
            val result = weatherRepository.reverseGeocode(latitude, longitude)
            metaState.update {
                it.copy(
                    isGeocodingAddress = false,
                    resolvedAddressSuggestion = result.getOrNull()
                )
            }
        }
    }

    fun clearResolvedAddressSuggestion() {
        metaState.update { it.copy(resolvedAddressSuggestion = null) }
    }

    fun createIncident(
        title: String,
        description: String,
        category: IncidentCategory,
        severity: IncidentSeverity,
        address: String,
        latitude: Double,
        longitude: Double,
        reporterName: String,
        onCreated: (Incident) -> Unit
    ) {
        viewModelScope.launch {
            val result = incidentRepository.createIncident(
                title = title.trim(),
                description = description.trim(),
                category = category,
                severity = severity,
                address = address.trim(),
                latitude = latitude,
                longitude = longitude,
                reporterName = reporterName.trim().ifBlank { "Ciudadano" }
            )
            result.onSuccess { created ->
                metaState.update {
                    it.copy(
                        isCloudOnline = !created.pendingSync,
                        feedbackMessage = if (created.pendingSync) "OFFLINE_SAVED" else "CLOUD_SAVED"
                    )
                }
                onCreated(created)
            }
        }
    }

    fun upvoteIncident(id: String) {
        viewModelScope.launch {
            incidentRepository.upvoteIncident(id)
        }
    }

    fun advanceStatus(incident: Incident) {
        viewModelScope.launch {
            incidentRepository.advanceStatus(incident.id, incident.status.next())
        }
    }

    fun deleteIncident(id: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            incidentRepository.deleteIncident(id)
            onDeleted()
        }
    }

    fun consumeFeedback() {
        metaState.update { it.copy(feedbackMessage = null) }
    }

    companion object {
        fun factory(
            incidentRepository: IncidentRepository,
            weatherRepository: WeatherAndLocationRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return IncidentsViewModel(incidentRepository, weatherRepository) as T
            }
        }
    }
}
