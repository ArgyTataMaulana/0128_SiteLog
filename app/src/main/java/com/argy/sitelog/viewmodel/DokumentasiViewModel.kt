package com.argy.sitelog.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.modeldata.CrewTaskWithProject
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.repositori.DataResult
import com.argy.sitelog.repositori.RepositoryDokumentasi
import com.argy.sitelog.repositori.RepositoryProyek
import com.argy.sitelog.repositori.RepositoryTask
import com.argy.sitelog.util.ImageProcessor
import com.argy.sitelog.util.LocalFileManager
import com.argy.sitelog.util.LocationHelper
import com.argy.sitelog.util.PhotoProcessOutcome
import com.argy.sitelog.util.ProcessedPhotoResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File

data class GaleriDokumentasiUiState(
    val projectId: Int = -1,
    val taskId: Int = -1,
    val projectName: String = "",
    val taskTitle: String = "",
    val docs: List<DocumentationItem> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: String = FILTER_ALL,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    companion object {
        const val FILTER_ALL = "ALL"
        const val FILTER_PENDING = "Pending"
        const val FILTER_APPROVED = "Approved"
        const val FILTER_REJECTED = "Rejected"
        const val FILTER_INCIDENT = "INCIDENT"
    }
}

class GaleriDokumentasiViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryDokumentasi: RepositoryDokumentasi
) : ViewModel() {

    private val _uiState = MutableStateFlow(GaleriDokumentasiUiState())
    val uiState: StateFlow<GaleriDokumentasiUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null
    private var initializedKey: Pair<Int, Int>? = null

    fun initGallery(projectId: Int, taskId: Int) {
        val key = projectId to taskId
        if (initializedKey == key) return
        initializedKey = key

        _uiState.update {
            it.copy(
                projectId = projectId,
                taskId = taskId,
                projectName = "",
                taskTitle = ""
            )
        }

        if (projectId > 0 && taskId > 0) {
            loadTaskHeader(projectId, taskId)
        }
        loadDocs(projectId = projectId, taskId = taskId)
    }

    private fun loadTaskHeader(projectId: Int, taskId: Int) {
        viewModelScope.launch {
            val detailRes = repositoryProyek.getProjectDetail(projectId)
            if (detailRes is DataResult.Success) {
                val taskTitle = detailRes.data.tasks.firstOrNull { it.id == taskId }?.title.orEmpty()
                _uiState.update {
                    it.copy(
                        projectName = detailRes.data.name,
                        taskTitle = taskTitle
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadDocs(searchOverride = query)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadDocs(searchOverride = "")
    }

    fun onFilterSelected(filter: String) {
        _uiState.update { it.copy(selectedFilter = filter) }
        loadDocs(filterOverride = filter)
    }

    fun loadDocs(
        projectId: Int = _uiState.value.projectId,
        taskId: Int = _uiState.value.taskId,
        searchOverride: String? = null,
        filterOverride: String? = null
    ) {
        val query = searchOverride ?: _uiState.value.searchQuery
        val filter = filterOverride ?: _uiState.value.selectedFilter
        val statusParam = when (filter) {
            GaleriDokumentasiUiState.FILTER_PENDING,
            GaleriDokumentasiUiState.FILTER_APPROVED,
            GaleriDokumentasiUiState.FILTER_REJECTED -> filter
            else -> null
        }
        val incidentOnly = filter == GaleriDokumentasiUiState.FILTER_INCIDENT

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (taskId > 0) {
                repositoryDokumentasi.getTaskDocumentations(
                    taskId = taskId,
                    search = query,
                    status = statusParam,
                    incidentOnly = incidentOnly
                )
            } else {
                repositoryDokumentasi.getAllCrewDocumentations(
                    search = query,
                    status = statusParam,
                    incidentOnly = incidentOnly
                )
            }

            when (result) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            projectId = projectId,
                            taskId = taskId,
                            docs = result.data,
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

data class UnggahDokumentasiUiState(
    val initialTaskId: Int = -1,
    val assignedTasks: List<CrewTaskWithProject> = emptyList(),
    val selectedProjectId: Int = -1,
    val selectedProjectName: String = "",
    val selectedTaskId: Int = -1,
    val selectedTaskTitle: String = "",
    val processedPhoto: ProcessedPhotoResult? = null,
    val caption: String = "",
    val isIncident: Boolean = false,
    val captionError: String? = null,
    val taskError: String? = null,
    val photoError: String? = null,
    val processError: String? = null,
    val uploadError: String? = null,
    val isLoadingTasks: Boolean = false,
    val isProcessingImage: Boolean = false,
    val isUploading: Boolean = false,
    val pendingAutoLaunch: String? = null
)

class UnggahDokumentasiViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryTask: RepositoryTask,
    private val repositoryDokumentasi: RepositoryDokumentasi
) : ViewModel() {

    private val _uiState = MutableStateFlow(UnggahDokumentasiUiState())
    val uiState: StateFlow<UnggahDokumentasiUiState> = _uiState.asStateFlow()

    private var initializedKey: Triple<Int, Int, String>? = null

    fun initUploadScreen(projectId: Int, taskId: Int, initialMode: String) {
        val key = Triple(projectId, taskId, initialMode)
        if (initializedKey == key) return
        initializedKey = key

        val autoLaunch = when (initialMode) {
            "camera", "gallery" -> initialMode
            else -> null
        }

        _uiState.value = UnggahDokumentasiUiState(
            initialTaskId = taskId,
            selectedProjectId = projectId,
            selectedTaskId = taskId,
            isIncident = initialMode == "incident",
            isLoadingTasks = true,
            pendingAutoLaunch = autoLaunch
        )

        viewModelScope.launch {
            if (projectId > 0 && taskId > 0) {
                when (val detailRes = repositoryProyek.getProjectDetail(projectId)) {
                    is DataResult.Success -> {
                        val project = detailRes.data
                        val task = project.tasks.firstOrNull { it.id == taskId }
                        _uiState.update {
                            it.copy(
                                selectedProjectId = project.id,
                                selectedProjectName = project.name,
                                selectedTaskId = taskId,
                                selectedTaskTitle = task?.title.orEmpty(),
                                isLoadingTasks = false
                            )
                        }
                    }
                    is DataResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoadingTasks = false,
                                uploadError = detailRes.message
                            )
                        }
                    }
                }
            } else {
                when (val assignedRes = repositoryTask.getMyAssignedTasks()) {
                    is DataResult.Success -> {
                        val list = assignedRes.data
                        val preferred = list.firstOrNull { !it.task.status.equals("Completed", ignoreCase = true) }
                            ?: list.firstOrNull()
                        _uiState.update {
                            it.copy(
                                assignedTasks = list,
                                selectedProjectId = preferred?.projectId ?: -1,
                                selectedProjectName = preferred?.projectName.orEmpty(),
                                selectedTaskId = preferred?.task?.id ?: -1,
                                selectedTaskTitle = preferred?.task?.title.orEmpty(),
                                isLoadingTasks = false
                            )
                        }
                    }
                    is DataResult.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoadingTasks = false,
                                uploadError = assignedRes.message
                            )
                        }
                    }
                }
            }
        }
    }

    fun consumeAutoLaunch() {
        _uiState.update { it.copy(pendingAutoLaunch = null) }
    }

    fun onSelectAssignedTask(option: CrewTaskWithProject) {
        _uiState.update {
            it.copy(
                selectedProjectId = option.projectId,
                selectedProjectName = option.projectName,
                selectedTaskId = option.task.id,
                selectedTaskTitle = option.task.title,
                taskError = null,
                uploadError = null
            )
        }
    }

    fun onCaptionChange(value: String) {
        _uiState.update {
            it.copy(
                caption = value,
                captionError = null,
                uploadError = null
            )
        }
    }

    fun onIncidentToggle(enabled: Boolean) {
        _uiState.update { it.copy(isIncident = enabled, uploadError = null) }
    }

    fun processPickedImage(
        context: Context,
        sourceUri: Uri,
        rawCameraFile: File? = null
    ) {
        if (_uiState.value.isProcessingImage || _uiState.value.isUploading) return

        val appContext = context.applicationContext
        val projectName = _uiState.value.selectedProjectName.ifBlank { "Proyek SiteLog" }
        val previousProcessedFile = _uiState.value.processedPhoto?.file

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isProcessingImage = true,
                    processError = null,
                    photoError = null,
                    uploadError = null
                )
            }

            val location = LocationHelper.fetchCurrentLocationOrNull(appContext)
            when (
                val outcome = ImageProcessor.processAndWatermarkPhoto(
                    context = appContext,
                    sourceUri = sourceUri,
                    projectName = projectName,
                    location = location,
                    rawCameraFileToClean = rawCameraFile
                )
            ) {
                is PhotoProcessOutcome.Success -> {
                    // Hapus cache foto sebelumnya bila user mengambil/memilih foto pengganti
                    if (previousProcessedFile != null && previousProcessedFile != outcome.data.file) {
                        LocalFileManager.deleteFileSafely(previousProcessedFile)
                    }
                    _uiState.update {
                        it.copy(
                            processedPhoto = outcome.data,
                            isProcessingImage = false,
                            processError = null,
                            photoError = null,
                            uploadError = null
                        )
                    }
                }
                is PhotoProcessOutcome.Error -> {
                    LocalFileManager.deleteFileSafely(rawCameraFile)
                    _uiState.update {
                        it.copy(
                            isProcessingImage = false,
                            processError = outcome.message
                        )
                    }
                }
            }
        }
    }

    fun upload(onSuccess: (Int, Int, String) -> Unit) {
        val current = _uiState.value
        if (current.isUploading || current.isProcessingImage) return

        val captionTrimmed = current.caption.trim()
        var taskErr: String? = null
        var photoErr: String? = null
        var captionErr: String? = null

        if (current.selectedTaskId <= 0) {
            taskErr = "Pilih item pekerjaan (task) terlebih dahulu"
        }
        if (current.processedPhoto == null) {
            photoErr = "Ambil atau pilih foto bukti terlebih dahulu"
        }
        if (captionTrimmed.isEmpty()) {
            captionErr = "Caption / keterangan lapangan wajib diisi"
        } else if (captionTrimmed.length > 500) {
            captionErr = "Caption maksimal 500 karakter"
        }

        if (taskErr != null || photoErr != null || captionErr != null) {
            _uiState.update {
                it.copy(
                    taskError = taskErr,
                    photoError = photoErr,
                    captionError = captionErr
                )
            }
            return
        }

        val processed = current.processedPhoto!!

        viewModelScope.launch {
            _uiState.update { it.copy(isUploading = true, uploadError = null) }
            when (
                val result = repositoryDokumentasi.uploadDocumentation(
                    taskId = current.selectedTaskId,
                    photoFile = processed.file,
                    caption = captionTrimmed,
                    capturedAtSql = processed.capturedAtSql,
                    isIncident = current.isIncident,
                    latitude = processed.latitude,
                    longitude = processed.longitude
                )
            ) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            processedPhoto = null,
                            isUploading = false,
                            uploadError = null
                        )
                    }
                    onSuccess(
                        current.selectedProjectId,
                        current.selectedTaskId,
                        result.message.ifBlank { "Dokumentasi berhasil diunggah" }
                    )
                }
                is DataResult.Error -> {
                    // Pertahankan processedPhoto agar tombol Coba Lagi langsung mengunggah ulang cache lokal (UC-28)
                    _uiState.update {
                        it.copy(
                            isUploading = false,
                            captionError = result.fieldErrors["caption"],
                            photoError = result.fieldErrors["photo"],
                            uploadError = result.message
                        )
                    }
                }
            }
        }
    }
}

data class DetailDokumentasiUiState(
    val taskId: Int = -1,
    val docId: Int = -1,
    val doc: DocumentationItem? = null,
    val isLoading: Boolean = true,
    val isSubmittingAction: Boolean = false,
    val errorMessage: String? = null
)

class DetailDokumentasiViewModel(
    private val repositoryDokumentasi: RepositoryDokumentasi
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetailDokumentasiUiState())
    val uiState: StateFlow<DetailDokumentasiUiState> = _uiState.asStateFlow()

    fun loadDetail(taskId: Int, docId: Int) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    taskId = taskId,
                    docId = docId,
                    isLoading = true,
                    errorMessage = null
                )
            }
            when (val result = repositoryDokumentasi.getTaskDocumentations(taskId = taskId)) {
                is DataResult.Success -> {
                    val found = result.data.firstOrNull { it.id == docId }
                    if (found != null) {
                        _uiState.update {
                            it.copy(
                                doc = found,
                                isLoading = false,
                                errorMessage = null
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                doc = null,
                                isLoading = false,
                                errorMessage = "Dokumentasi tidak ditemukan"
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

    fun updateCaption(
        caption: String,
        isIncident: Boolean,
        onResult: (String, Boolean) -> Unit
    ) {
        val currentDoc = _uiState.value.doc ?: return
        if (_uiState.value.isSubmittingAction) return

        val trimmed = caption.trim()
        if (trimmed.isEmpty()) {
            onResult("Caption / keterangan lapangan wajib diisi", false)
            return
        }
        if (trimmed.length > 500) {
            onResult("Caption maksimal 500 karakter", false)
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true) }
            when (
                val result = repositoryDokumentasi.updateDocumentation(
                    docId = currentDoc.id,
                    caption = trimmed,
                    isIncident = isIncident
                )
            ) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            doc = result.data,
                            isSubmittingAction = false
                        )
                    }
                    onResult(
                        result.message.ifBlank { "Caption dokumentasi berhasil diperbarui" },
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

    fun deleteDoc(
        context: Context,
        onDeleted: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentDoc = _uiState.value.doc ?: return
        if (_uiState.value.isSubmittingAction) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmittingAction = true) }
            when (
                val result = repositoryDokumentasi.deleteDocumentation(
                    context = context.applicationContext,
                    docId = currentDoc.id
                )
            ) {
                is DataResult.Success -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onDeleted(result.message.ifBlank { "Dokumentasi berhasil dihapus" })
                }
                is DataResult.Error -> {
                    _uiState.update { it.copy(isSubmittingAction = false) }
                    onError(result.message)
                }
            }
        }
    }
}
