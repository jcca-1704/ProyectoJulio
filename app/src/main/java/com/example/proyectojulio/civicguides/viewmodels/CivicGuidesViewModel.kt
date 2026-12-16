package com.example.proyectojulio.civicguides.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyectojulio.civicguides.entities.CivicVideoGuide
import com.example.proyectojulio.civicguides.repositories.CivicGuidesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CivicGuidesUiState(
    val guides: List<CivicVideoGuide> = emptyList(),
    val isLoading: Boolean = false
)

class CivicGuidesViewModel(
    private val repository: CivicGuidesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CivicGuidesUiState(isLoading = true))
    val uiState: StateFlow<CivicGuidesUiState> = _uiState.asStateFlow()

    init {
        refreshGuides()
    }

    fun refreshGuides() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val guides = repository.loadCivicGuides()
            _uiState.value = CivicGuidesUiState(guides = guides, isLoading = false)
        }
    }

    companion object {
        fun factory(repository: CivicGuidesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CivicGuidesViewModel(repository) as T
                }
            }
    }
}
