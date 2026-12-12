package com.example.cineversecompose.sandbox

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.fold
import com.example.cineversecompose.core.model.MediaType
import com.example.cineversecompose.core.network.TmdbNetworkDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface TmdbSandboxUiState {
    data object Loading : TmdbSandboxUiState
    data class Success(val titles: List<String>) : TmdbSandboxUiState
    data class Error(val error: DataError.Network) : TmdbSandboxUiState
}

@HiltViewModel
class TmdbSandboxViewModel @Inject constructor(
    private val networkDataSource: TmdbNetworkDataSource,
) : ViewModel() {

    private val _uiState = MutableStateFlow<TmdbSandboxUiState>(TmdbSandboxUiState.Loading)
    val uiState: StateFlow<TmdbSandboxUiState> = _uiState.asStateFlow()

    init {
        loadPopularMovies()
    }

    fun loadPopularMovies() {
        _uiState.value = TmdbSandboxUiState.Loading
        viewModelScope.launch {
            _uiState.value = networkDataSource
                .mediaList(type = MediaType.MOVIE, listPath = "popular", page = 1)
                .fold(
                    onSuccess = { page ->
                        TmdbSandboxUiState.Success(
                            titles = page.results.map { it.title ?: it.name.orEmpty() },
                        )
                    },
                    onError = { error -> TmdbSandboxUiState.Error(error) },
                )
        }
    }
}