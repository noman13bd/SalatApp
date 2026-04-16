package com.salat.app.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.salat.app.data.SalatRepository
import com.salat.app.data.model.SalatData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class SalatUiState {
    object Loading : SalatUiState()
    data class Success(val data: SalatData, val fromCache: Boolean = false) : SalatUiState()
    data class Error(val message: String) : SalatUiState()
}

class SalatViewModel(private val repository: SalatRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<SalatUiState>(SalatUiState.Loading)
    val uiState: StateFlow<SalatUiState> = _uiState

    init {
        load()
    }

    fun load(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _uiState.value = SalatUiState.Loading
            repository.getSalatData(forceRefresh)
                .onSuccess { data ->
                    _uiState.value = SalatUiState.Success(data)
                }
                .onFailure { e ->
                    _uiState.value = SalatUiState.Error(e.message ?: "Unknown error")
                }
        }
    }
}
