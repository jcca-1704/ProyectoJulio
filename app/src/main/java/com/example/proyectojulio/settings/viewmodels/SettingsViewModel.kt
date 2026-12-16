package com.example.proyectojulio.settings.viewmodels

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectojulio.core.network.NetworkModule
import com.example.proyectojulio.incidents.entities.ApiHealthDto
import com.example.proyectojulio.incidents.repositories.IncidentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val apiBaseUrl: String = "",
    val selectedLanguageTag: String = "",
    val isCheckingHealth: Boolean = false,
    val healthInfo: ApiHealthDto? = null,
    val healthError: String? = null,
    val lastSyncCount: Int? = null
)

class SettingsViewModel(
    private val networkModule: NetworkModule,
    private val incidentRepository: IncidentRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        SettingsUiState(
            apiBaseUrl = networkModule.getCurrentApiBaseUrl(),
            selectedLanguageTag = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        )
    )
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        checkCloudHealth()
    }

    fun updateApiUrl(rawUrl: String) {
        val normalized = networkModule.updateApiBaseUrl(rawUrl)
        _uiState.update { it.copy(apiBaseUrl = normalized) }
        checkCloudHealth()
    }

    fun checkCloudHealth() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCheckingHealth = true, healthError = null) }
            incidentRepository.checkCloudHealth()
                .onSuccess { health ->
                    _uiState.update {
                        it.copy(
                            isCheckingHealth = false,
                            healthInfo = health,
                            healthError = null
                        )
                    }
                }
                .onFailure { ex ->
                    _uiState.update {
                        it.copy(
                            isCheckingHealth = false,
                            healthInfo = null,
                            healthError = ex.localizedMessage ?: "Unreachable"
                        )
                    }
                }
        }
    }

    fun triggerManualSync() {
        viewModelScope.launch {
            val result = incidentRepository.syncWithCloud()
            _uiState.update {
                it.copy(
                    lastSyncCount = if (result.isOnline) result.syncedPendingCount else -1
                )
            }
            checkCloudHealth()
        }
    }

    fun setLanguage(languageTag: String) {
        val locales = if (languageTag.isBlank()) {
            LocaleListCompat.getEmptyLocaleList()
        } else {
            LocaleListCompat.forLanguageTags(languageTag)
        }
        AppCompatDelegate.setApplicationLocales(locales)
        _uiState.update { it.copy(selectedLanguageTag = languageTag) }
    }

    companion object {
        fun factory(
            networkModule: NetworkModule,
            incidentRepository: IncidentRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SettingsViewModel(networkModule, incidentRepository) as T
            }
        }
    }
}
