package com.argy.sitelog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.modeldata.ProjectDetail
import com.argy.sitelog.modeldata.ProjectItem
import com.argy.sitelog.modeldata.ProjectRequest
import com.argy.sitelog.modeldata.TaskItem
import com.argy.sitelog.repositori.DataResult
import com.argy.sitelog.repositori.RepositoryProyek
import com.argy.sitelog.repositori.RepositoryTask
import com.argy.sitelog.util.DateFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaftarProyekUiState(
    val projects: List<ProjectItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

class DaftarProyekViewModel(
    private val repositoryProyek: RepositoryProyek
) : ViewModel() {

    private val _uiState = MutableStateFlow(DaftarProyekUiState())
    val uiState: StateFlow<DaftarProyekUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadProjects()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadProjects(query)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadProjects("")
    }

    fun loadProjects(searchOverride: String? = null) {
        val query = searchOverride ?: _uiState.value.searchQuery
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repositoryProyek.getProjects(query)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            projects = result.data,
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
}

data class FormProyekUiState(
    val projectId: Int = -1,
    val name: String = "",
    val client: String = "",
    val location: String = "",
    val startDate: String = DateFormatter.todayIsoWib(),
    val targetEndDate: String = DateFormatter.todayIsoWib(),
    val status: String = "Planning",
    val nameError: String? = null,
    val clientError: String? = null,
    val locationError: String? = null,
    val startDateError: String? = null,
    val targetEndDateError: String? = null,
    val statusError: String? = null,
    val generalError: String? = null,
    val isLoadingInitial: Boolean = false,
    val isSaving: Boolean = false
) {
    val isEditMode: Boolean get() = projectId > 0
}

class FormProyekViewModel(
    private val repositoryProyek: RepositoryProyek
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormProyekUiState())
    val uiState: StateFlow<FormProyekUiState> = _uiState.asStateFlow()

    private var loadedProjectId: Int = Int.MIN_VALUE
    private var originalTargetEndDate: String = ""

    fun initForm(projectId: Int) {
        if (loadedProjectId == projectId) return
        loadedProjectId = projectId

        if (projectId <= 0) {
            val today = DateFormatter.todayIsoWib()
            originalTargetEndDate = ""
            _uiState.value = FormProyekUiState(
                projectId = -1,
                startDate = today,
                targetEndDate = today,
                status = "Planning"
            )
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    projectId = projectId,
                    isLoadingInitial = true,
                    generalError = null
                )
            }
            when (val result = repositoryProyek.getProjectDetail(projectId)) {
                is DataResult.Success -> {
                    val p = result.data
                    originalTargetEndDate = p.targetEndDate
                    _uiState.update {
                        it.copy(
                            projectId = p.id,
                            name = p.name,
                            client = p.client.orEmpty(),
                            location = p.location.orEmpty(),
                            startDate = p.startDate,
                            targetEndDate = p.targetEndDate,
                            status = p.status.ifBlank { "Planning" },
                            isLoadingInitial = false,
                            generalError = null
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingInitial = false,
                            generalError = result.message
                        )
                    }
                }
            }
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { it.copy(name = value, nameError = null, generalError = null) }
    }

    fun onClientChange(value: String) {
        _uiState.update { it.copy(client = value, clientError = null, generalError = null) }
    }

    fun onLocationChange(value: String) {
        _uiState.update { it.copy(location = value, locationError = null, generalError = null) }
    }

    fun onStartDateChange(isoDate: String) {
        _uiState.update {
            it.copy(
                startDate = isoDate,
                startDateError = null,
                targetEndDateError = null,
                generalError = null
            )
        }
    }

    fun onTargetEndDateChange(isoDate: String) {
        _uiState.update {
            it.copy(
                targetEndDate = isoDate,
                targetEndDateError = null,
                generalError = null
            )
        }
    }

    fun onStatusChange(status: String) {
        _uiState.update { it.copy(status = status, statusError = null, generalError = null) }
    }

    fun submit(onSuccess: (String) -> Unit) {
        val current = _uiState.value
        if (current.isSaving || current.isLoadingInitial) return

        val nameTrimmed = current.name.trim()
        val clientTrimmed = current.client.trim()
        val locationTrimmed = current.location.trim()
        val startTrimmed = current.startDate.trim()
        val endTrimmed = current.targetEndDate.trim()

        var nameErr: String? = null
        var clientErr: String? = null
        var locationErr: String? = null
        var startErr: String? = null
        var endErr: String? = null

        if (nameTrimmed.isEmpty()) {
            nameErr = "Nama proyek wajib diisi"
        } else if (nameTrimmed.length > 150) {
            nameErr = "Nama proyek maksimal 150 karakter"
        }

        if (clientTrimmed.length > 150) {
            clientErr = "Nama klien maksimal 150 karakter"
        }

        if (locationTrimmed.length > 200) {
            locationErr = "Lokasi maksimal 200 karakter"
        }

        if (startTrimmed.isEmpty()) {
            startErr = "Tanggal mulai wajib diisi"
        }

        val todayIso = DateFormatter.todayIsoWib()
        val enforceFutureEndDate = !current.isEditMode ||
            (current.status != "Completed" && endTrimmed != originalTargetEndDate)

        if (endTrimmed.isEmpty()) {
            endErr = "Tanggal target selesai wajib diisi"
        } else if (startTrimmed.isNotEmpty() && endTrimmed < startTrimmed) {
            endErr = "Tanggal target selesai tidak boleh sebelum tanggal mulai"
        } else if (enforceFutureEndDate && endTrimmed < todayIso) {
            endErr = "Tanggal target selesai tidak boleh sebelum hari ini"
        }

        if (nameErr != null || clientErr != null || locationErr != null || startErr != null || endErr != null) {
            _uiState.update {
                it.copy(
                    nameError = nameErr,
                    clientError = clientErr,
                    locationError = locationErr,
                    startDateError = startErr,
                    targetEndDateError = endErr
                )
            }
            return
        }

        val request = ProjectRequest(
            name = nameTrimmed,
            client = clientTrimmed,
            location = locationTrimmed,
            startDate = startTrimmed,
            targetEndDate = endTrimmed,
            status = current.status
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val result = if (current.isEditMode) {
                repositoryProyek.updateProject(current.projectId, request)
            } else {
                repositoryProyek.createProject(request)
            }
            when (result) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    val msg = result.message.ifBlank {
                        if (current.isEditMode) "Proyek berhasil diperbarui" else "Proyek berhasil ditambahkan"
                    }
                    onSuccess(msg)
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            nameError = result.fieldErrors["name"],
                            clientError = result.fieldErrors["client"],
                            locationError = result.fieldErrors["location"],
                            startDateError = result.fieldErrors["start_date"],
                            targetEndDateError = result.fieldErrors["target_end_date"],
                            statusError = result.fieldErrors["status"],
                            generalError = if (result.fieldErrors.isEmpty()) result.message else null
                        )
                    }
                }
            }
        }
    }
}

data class DetailProyekUiState(
    val projectId: Int = -1,
    val project: ProjectDetail? = null,
    val tasks: List<TaskItem> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = true,
    val isTasksLoading: Boolean = false,
    val isDeletingProject: Boolean = false,
    val deletingTaskId: Int? = null,
    val errorMessage: String? = null,
    val taskErrorMessage: String? = null
)

class DetailProyekViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryTask: RepositoryTask
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailProyekUiState())
    val uiState: StateFlow<DetailProyekUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    fun loadProject(projectId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    projectId = projectId,
                    isLoading = true,
                    errorMessage = null,
                    taskErrorMessage = null
                )
            }
            when (val detailResult = repositoryProyek.getProjectDetail(projectId)) {
                is DataResult.Success -> {
                    val detail = detailResult.data
                    val currentSearch = _uiState.value.searchQuery
                    val currentCategory = _uiState.value.selectedCategory
                    if (currentSearch.isBlank() && currentCategory == null) {
                        _uiState.update {
                            it.copy(
                                project = detail,
                                tasks = detail.tasks,
                                isLoading = false,
                                isTasksLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                project = detail,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                        loadFilteredTasks(projectId, currentSearch, currentCategory)
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = detailResult.message
                        )
                    }
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        val projectId = _uiState.value.projectId
        if (projectId <= 0) return
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadFilteredTasks(projectId, query, _uiState.value.selectedCategory)
        }
    }

    fun clearSearch() {
        val projectId = _uiState.value.projectId
        if (projectId <= 0) return
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadFilteredTasks(projectId, "", _uiState.value.selectedCategory)
    }

    fun onCategorySelected(category: String?) {
        val projectId = _uiState.value.projectId
        if (projectId <= 0) return
        _uiState.update { it.copy(selectedCategory = category) }
        loadFilteredTasks(projectId, _uiState.value.searchQuery, category)
    }

    fun loadFilteredTasks(
        projectId: Int = _uiState.value.projectId,
        search: String = _uiState.value.searchQuery,
        category: String? = _uiState.value.selectedCategory
    ) {
        if (projectId <= 0) return
        viewModelScope.launch {
            _uiState.update { it.copy(isTasksLoading = true, taskErrorMessage = null) }
            when (val result = repositoryTask.getTasksByProject(projectId, search, category)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            tasks = result.data,
                            isTasksLoading = false,
                            taskErrorMessage = null
                        )
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isTasksLoading = false,
                            taskErrorMessage = result.message
                        )
                    }
                }
            }
        }
    }

    fun deleteProject(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val projectId = _uiState.value.projectId
        if (projectId <= 0 || _uiState.value.isDeletingProject) return
        viewModelScope.launch {
            _uiState.update { it.copy(isDeletingProject = true) }
            when (val result = repositoryProyek.deleteProject(projectId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isDeletingProject = false) }
                    onSuccess(result.message.ifBlank { "Proyek berhasil dihapus" })
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isDeletingProject = false) }
                    onError(result.message)
                }
            }
        }
    }

    fun deleteTask(taskId: Int, onMessage: (String) -> Unit) {
        val projectId = _uiState.value.projectId
        if (projectId <= 0 || _uiState.value.deletingTaskId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deletingTaskId = taskId) }
            when (val result = repositoryTask.deleteTask(taskId)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(deletingTaskId = null) }
                    onMessage(result.message.ifBlank { "Task berhasil dihapus dan progres proyek diperbarui" })
                    loadProject(projectId)
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(deletingTaskId = null) }
                    onMessage(result.message)
                }
            }
        }
    }
}
