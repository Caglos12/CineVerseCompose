package com.example.cineversecompose.feature.person

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.example.cineversecompose.core.common.result.DataError
import com.example.cineversecompose.core.common.result.fold
import com.example.cineversecompose.core.domain.connectivity.NetworkMonitor
import com.example.cineversecompose.core.domain.usecase.GetPersonDetailUseCase
import com.example.cineversecompose.core.model.PersonDetail
import com.example.cineversecompose.feature.person.navigation.PersonRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface PersonUiState {
    data object Loading : PersonUiState
    data class Success(val person: PersonDetail) : PersonUiState
    data class Error(val error: DataError) : PersonUiState
}

data class PersonHeaderArgs(
    val id: Int,
    val name: String,
    val profilePath: String?,
)

@HiltViewModel
class PersonViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getPersonDetail: GetPersonDetailUseCase,
    networkMonitor: NetworkMonitor,
) : ViewModel() {

    private val route = savedStateHandle.toRoute<PersonRoute>()
    val header = PersonHeaderArgs(id = route.id, name = route.name, profilePath = route.profilePath)

    private val _uiState = MutableStateFlow<PersonUiState>(PersonUiState.Loading)
    val uiState: StateFlow<PersonUiState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
        // Al volver la conexión: reintenta si hubo error o refresca si se mostraba la caché.
        viewModelScope.launch {
            networkMonitor.isOnline
                .distinctUntilChanged()
                .drop(1)
                .filter { online -> online }
                .collect {
                    when (val state = _uiState.value) {
                        is PersonUiState.Error -> load()
                        is PersonUiState.Success -> if (state.person.fromCache) load(showLoading = false)
                        PersonUiState.Loading -> Unit
                    }
                }
        }
    }

    fun retry() = load()

    private fun load(showLoading: Boolean = true) {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            if (showLoading) _uiState.value = PersonUiState.Loading
            val result = getPersonDetail(header.id)
            _uiState.update { current ->
                result.fold(
                    onSuccess = { person -> PersonUiState.Success(person) },
                    onError = { error ->
                        if (!showLoading && current is PersonUiState.Success) current else PersonUiState.Error(error)
                    },
                )
            }
        }
    }
}
