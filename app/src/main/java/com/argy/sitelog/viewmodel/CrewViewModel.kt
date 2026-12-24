package com.argy.sitelog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.ProjectTaskOption
import com.argy.sitelog.repositori.DataResult
import com.argy.sitelog.repositori.RepositoryCrew
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimCrewUiState(
    val crews: List<CrewMemberItem> = emptyList(),
    val allTasks: List<ProjectTaskOption> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val isLoadingTasks: Boolean = false,
    val isSubmittingAction: Boolean = false,
    val errorMessage: String? = null
)

class TimCrewViewModel(
    private val repositoryCrew: RepositoryCrew
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimCrewUiState())
    val uiState: StateFlow<TimCrewUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadAll()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadCrews(query)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadCrews("")
    }

    fun loadAll() {
        loadCrews(_uiState.value.searchQuery)
        loadTasks()
    }

    fun loadCrews(searchOverride: String? = null) {
        val query = searchOverride ?: _uiState.value.searchQuery
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repositoryCrew.getCrewList(query)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            crews = result.data,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun loadTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingTasks = true) }
            when (val result = repositoryCrew.getAllTasksAcrossProjects()) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            allTasks = result.data,
                            isLoadingTasks = false
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isLoadingTasks = false) }
                }
            }
        }
    }

    fun updateSpecialization(
        crewId: Int,
        specialization: String,
        onResult: (String, Boolean) -> Unit
    ) {
        if (_uiState.value.isSubmittingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true) }
            when (val result = repositoryCrew.updateSpecialization(crewId, specialization)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    loadCrews()
                    onResult(
                        result.message.ifBlank { "Spesialisasi Crew berhasil diperbarui" },
                        true
                    )
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onResult(result.message, false)
                }
            }
        }
    }

    fun assignPic(
        taskId: Int,
        crewId: Int,
        onResult: (String, Boolean) -> Unit
    ) {
        if (_uiState.value.isSubmittingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true) }
            when (val result = repositoryCrew.assignPic(taskId, crewId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    loadAll()
                    onResult(
                        result.message.ifBlank { "PIC task berhasil ditetapkan" },
                        true
                    )
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onResult(result.message, false)
                }
            }
        }
    }

    fun unassignPic(
        taskId: Int,
        onResult: (String, Boolean) -> Unit
    ) {
        if (_uiState.value.isSubmittingAction) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true) }
            when (val result = repositoryCrew.unassignPic(taskId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    loadAll()
                    onResult(
                        result.message.ifBlank { "Penugasan PIC berhasil dicopot" },
                        true
                    )
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onResult(result.message, false)
                }
            }
        }
    }
}
