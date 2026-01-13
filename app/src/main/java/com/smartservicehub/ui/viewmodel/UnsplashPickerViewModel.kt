package com.smartservicehub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartservicehub.data.api.UnsplashPhoto
import com.smartservicehub.data.repository.UnsplashRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class UnsplashPickerUiState(
    val query: String = "",
    val results: List<UnsplashPhoto> = emptyList(),
    val isLoading: Boolean = false,
    val isPaging: Boolean = false,
    val currentPage: Int = 1,
    val isEndReached: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class UnsplashPickerViewModel @Inject constructor(
    private val repository: UnsplashRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnsplashPickerUiState())
    val uiState: StateFlow<UnsplashPickerUiState> = _uiState.asStateFlow()

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        if (newQuery.length >= 3) {
            searchPhotos(newQuery)
        }
    }

    fun searchPhotos(query: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null, currentPage = 1, isEndReached = false) }
            repository.searchPhotos(query, page = 1)
                .onSuccess { photos ->
                    _uiState.update { it.copy(results = photos, isLoading = false) }
                }
                .onFailure { exception ->
                    _uiState.update { it.copy(isLoading = false, error = exception.message) }
                }
        }
    }

    fun loadNextPage() {
        val currentState = _uiState.value
        if (currentState.isLoading || currentState.isPaging || currentState.isEndReached || currentState.query.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isPaging = true) }
            val nextPage = currentState.currentPage + 1
            repository.searchPhotos(currentState.query, page = nextPage)
                .onSuccess { photos ->
                    if (photos.isEmpty()) {
                        _uiState.update { it.copy(isPaging = false, isEndReached = true) }
                    } else {
                        _uiState.update { it.copy(
                            results = currentState.results + photos,
                            currentPage = nextPage,
                            isPaging = false
                        )}
                    }
                }
                .onFailure { exception ->
                    _uiState.update { it.copy(isPaging = false, error = exception.message) }
                }
        }
    }
}
