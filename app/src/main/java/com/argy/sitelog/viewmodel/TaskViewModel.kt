package com.argy.sitelog.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.CrewTaskWithProject
import com.argy.sitelog.modeldata.KonstantaTask
import com.argy.sitelog.modeldata.TaskCreateRequest
import com.argy.sitelog.modeldata.TaskItem
import com.argy.sitelog.modeldata.TaskUpdateRequest
import com.argy.sitelog.repositori.DataResult
import com.argy.sitelog.repositori.RepositoryProyek
import com.argy.sitelog.repositori.RepositoryTask
import com.argy.sitelog.util.DateFormatter
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FormTaskUiState(
    val projectId: Int = -1,
    val taskId: Int = -1,
    val projectName: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = KonstantaTask.PILIHAN_KATEGORI_TASK.first(),
    val dueDate: String = "",
    val assigneeId: Int? = null,
    val status: String = "Pending",
    val isCompletedLocked: Boolean = false,
    val crewList: List<CrewMemberItem> = emptyList(),
    val titleError: String? = null,
    val categoryError: String? = null,
    val dueDateError: String? = null,
    val assigneeError: String? = null,
    val statusError: String? = null,
    val generalError: String? = null,
    val isLoadingInitial: Boolean = false,
    val isSaving: Boolean = false
) {
    val isEditMode: Boolean get() = taskId > 0
}

class FormTaskViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryTask: RepositoryTask
) : ViewModel() {

    private val _uiState = MutableStateFlow(FormTaskUiState())
    val uiState: StateFlow<FormTaskUiState> = _uiState.asStateFlow()

    private var loadedKey: Pair<Int, Int>? = null
    private var originalDueDate: String = ""

    fun initForm(projectId: Int, taskId: Int) {
        val key = projectId to taskId
        if (loadedKey == key) return
        loadedKey = key
        originalDueDate = ""

        viewModelScope.launch {
            _uiState.value = FormTaskUiState(
                projectId = projectId,
                taskId = taskId,
                isLoadingInitial = true
            )

            val crewResult = repositoryTask.getCrewList()
            val crews = if (crewResult is DataResult.Success) crewResult.data else emptyList()

            when (val projectResult = repositoryProyek.getProjectDetail(projectId)) {
                is DataResult.Success -> {
                    val project = projectResult.data
                    if (taskId > 0) {
                        val existing = project.tasks.firstOrNull { it.id == taskId }
                        if (existing != null) {
                            originalDueDate = existing.dueDate.orEmpty()
                            _uiState.update {
                                it.copy(
                                    projectName = project.name,
                                    crewList = crews,
                                    title = existing.title,
                                    description = existing.description.orEmpty(),
                                    category = existing.category.ifBlank { KonstantaTask.PILIHAN_KATEGORI_TASK.first() },
                                    dueDate = existing.dueDate.orEmpty(),
                                    assigneeId = existing.assigneeId,
                                    status = existing.status,
                                    isCompletedLocked = existing.status.equals("Completed", ignoreCase = true),
                                    isLoadingInitial = false,
                                    generalError = null
                                )
                            }
                        } else {
                            _uiState.update {
                                it.copy(
                                    projectName = project.name,
                                    crewList = crews,
                                    isLoadingInitial = false,
                                    generalError = "Task tidak ditemukan pada proyek ini"
                                )
                            }
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                projectName = project.name,
                                crewList = crews,
                                status = "Pending",
                                isCompletedLocked = false,
                                isLoadingInitial = false,
                                generalError = null
                            )
                        }
                    }
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            crewList = crews,
                            isLoadingInitial = false,
                            generalError = projectResult.message
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(value: String) {
        _uiState.update { it.copy(title = value, titleError = null, generalError = null) }
    }

    fun onDescriptionChange(value: String) {
        _uiState.update { it.copy(description = value, generalError = null) }
    }

    fun onCategoryChange(value: String) {
        _uiState.update { it.copy(category = value, categoryError = null, generalError = null) }
    }

    fun onDueDateChange(isoDate: String) {
        _uiState.update { it.copy(dueDate = isoDate, dueDateError = null, generalError = null) }
    }

    fun onAssigneeChange(crewId: Int?) {
        _uiState.update { it.copy(assigneeId = crewId, assigneeError = null, generalError = null) }
    }

    fun onStatusChange(newStatus: String) {
        val current = _uiState.value
        if (current.isCompletedLocked) return
        if (newStatus !in KonstantaTask.PILIHAN_STATUS_MANUAL) return
        _uiState.update { it.copy(status = newStatus, statusError = null, generalError = null) }
    }

    fun submit(onSuccess: (String) -> Unit) {
        val current = _uiState.value
        if (current.isSaving || current.isLoadingInitial) return

        val titleTrimmed = current.title.trim()
        val descTrimmed = current.description.trim()
        val catTrimmed = current.category.trim()
        val dueTrimmed = current.dueDate.trim()

        var titleErr: String? = null
        var catErr: String? = null
        var dueErr: String? = null

        if (titleTrimmed.isEmpty()) {
            titleErr = "Judul task wajib diisi"
        } else if (titleTrimmed.length > 150) {
            titleErr = "Judul task maksimal 150 karakter"
        }

        if (catTrimmed !in KonstantaTask.PILIHAN_KATEGORI_TASK) {
            catErr = "Pilih kategori pekerjaan yang valid"
        }

        val todayIso = DateFormatter.todayIsoWib()
        val enforceFutureDue = !current.isEditMode || dueTrimmed != originalDueDate
        if (dueTrimmed.isNotEmpty() && enforceFutureDue && dueTrimmed < todayIso) {
            dueErr = "Tenggat penyelesaian tidak boleh sebelum hari ini"
        }

        if (titleErr != null || catErr != null || dueErr != null) {
            _uiState.update {
                it.copy(
                    titleError = titleErr,
                    categoryError = catErr,
                    dueDateError = dueErr
                )
            }
            return
        }

        val assigneeParam = current.assigneeId?.toString() ?: ""

        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, generalError = null) }
            val result = if (current.isEditMode) {
                repositoryTask.updateTask(
                    taskId = current.taskId,
                    request = TaskUpdateRequest(
                        title = titleTrimmed,
                        description = descTrimmed,
                        category = catTrimmed,
                        dueDate = dueTrimmed,
                        status = current.status,
                        assigneeId = assigneeParam
                    )
                )
            } else {
                repositoryTask.createTask(
                    projectId = current.projectId,
                    request = TaskCreateRequest(
                        title = titleTrimmed,
                        description = descTrimmed,
                        category = catTrimmed,
                        dueDate = dueTrimmed,
                        assigneeId = assigneeParam
                    )
                )
            }

            when (result) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSaving = false) }
                    val msg = result.message.ifBlank {
                        if (current.isEditMode) "Task berhasil diperbarui" else "Task berhasil ditambahkan"
                    }
                    onSuccess(msg)
                }
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isSaving = false,
                            titleError = result.fieldErrors["title"],
                            categoryError = result.fieldErrors["category"],
                            dueDateError = result.fieldErrors["due_date"],
                            assigneeError = result.fieldErrors["assignee_id"],
                            statusError = result.fieldErrors["status"],
                            generalError = if (result.fieldErrors.isEmpty()) result.message else null
                        )
                    }
                }
            }
        }
    }
}

data class DetailTaskUiState(
    val projectId: Int = -1,
    val taskId: Int = -1,
    val projectName: String = "",
    val task: TaskItem? = null,
    val selectedStatus: String = "Pending",
    val isLoading: Boolean = true,
    val isSavingStatus: Boolean = false,
    val isDeleting: Boolean = false,
    val errorMessage: String? = null
) {
    val isCompletedLocked: Boolean
        get() = task?.status.equals("Completed", ignoreCase = true)
}

class DetailTaskViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryTask: RepositoryTask
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailTaskUiState())
    val uiState: StateFlow<DetailTaskUiState> = _uiState.asStateFlow()

    fun loadTask(projectId: Int, taskId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    projectId = projectId,
                    taskId = taskId,
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = repositoryProyek.getProjectDetail(projectId)) {
                is DataResult.Success -> {
                    val project = result.data
                    val found = project.tasks.firstOrNull { it.id == taskId }
                    if (found != null) {
                        _uiState.update {
                            it.copy(
                                projectName = project.name,
                                task = found,
                                selectedStatus = found.status,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                projectName = project.name,
                                task = null,
                                isLoading = false,
                                errorMessage = "Item pekerjaan tidak ditemukan"
                            )
                        }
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

    fun onStatusSelected(status: String) {
        if (_uiState.value.isCompletedLocked) return
        if (status !in KonstantaTask.PILIHAN_STATUS_MANUAL) return
        _uiState.update { it.copy(selectedStatus = status) }
    }

    fun saveCrewStatus(onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        val current = _uiState.value
        val task = current.task ?: return
        if (current.isSavingStatus || current.isCompletedLocked) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSavingStatus = true) }
            when (val result = repositoryTask.updateTaskStatus(task.id, current.selectedStatus)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            task = result.data,
                            selectedStatus = result.data.status,
                            isSavingStatus = false
                        )
                    }
                    onSuccess(result.message.ifBlank { "Status task berhasil diperbarui" })
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSavingStatus = false) }
                    onError(result.message)
                }
            }
        }
    }

    fun deleteTask(onDeleted: (String) -> Unit, onError: (String) -> Unit) {
        val task = _uiState.value.task ?: return
        if (_uiState.value.isDeleting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isDeleting = true) }
            when (val result = repositoryTask.deleteTask(task.id)) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    onDeleted(result.message.ifBlank { "Task berhasil dihapus dan progres proyek diperbarui" })
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isDeleting = false) }
                    onError(result.message)
                }
            }
        }
    }
}

data class TugasCrewUiState(
    val allTasks: List<CrewTaskWithProject> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    val filteredTasks: List<CrewTaskWithProject>
        get() = allTasks.filter { item ->
            val matchQuery = searchQuery.isBlank() ||
                item.task.title.contains(searchQuery.trim(), ignoreCase = true) ||
                item.projectName.contains(searchQuery.trim(), ignoreCase = true)
            val matchCategory = selectedCategory == null || item.task.category == selectedCategory
            matchQuery && matchCategory
        }
}

class TugasCrewViewModel(
    private val repositoryTask: RepositoryTask
) : ViewModel() {

    private val _uiState = MutableStateFlow(TugasCrewUiState())
    val uiState: StateFlow<TugasCrewUiState> = _uiState.asStateFlow()

    init {
        loadAssignedTasks()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: String?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun loadAssignedTasks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = repositoryTask.getMyAssignedTasks()) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            allTasks = result.data,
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
