package com.argy.sitelog.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.modeldata.ProjectItem
import com.argy.sitelog.modeldata.ProjectReportData
import com.argy.sitelog.repositori.DataResult
import com.argy.sitelog.repositori.RepositoryProyek
import com.argy.sitelog.repositori.RepositoryVerifikasi
import com.argy.sitelog.util.CsvExporter
import com.argy.sitelog.util.DateFormatter
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class VerifikasiUiState(
    val items: List<DocumentationItem> = emptyList(),
    val searchQuery: String = "",
    val selectedStatus: String? = STATUS_PENDING,
    val pendingCount: Int = 0,
    val approvedCount: Int = 0,
    val rejectedCount: Int = 0,
    val totalCount: Int = 0,
    val draftDecisions: Map<Int, String> = emptyMap(),
    val draftNotes: Map<Int, String> = emptyMap(),
    val noteErrors: Map<Int, String> = emptyMap(),
    val submittingDocId: Int? = null,
    val resettingDocId: Int? = null,
    val isLoading: Boolean = true,
    val errorMessage: String? = null
) {
    companion object {
        const val STATUS_PENDING = "Pending"
        const val STATUS_APPROVED = "Approved"
        const val STATUS_REJECTED = "Rejected"
    }
}

class VerifikasiViewModel(
    private val repositoryVerifikasi: RepositoryVerifikasi
) : ViewModel() {

    private val _uiState = MutableStateFlow(VerifikasiUiState())
    val uiState: StateFlow<VerifikasiUiState> = _uiState.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadQueue()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(300L)
            loadQueue(searchOverride = query)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadQueue(searchOverride = "")
    }

    fun onStatusSelected(status: String?) {
        _uiState.update { it.copy(selectedStatus = status) }
        loadQueue(statusOverride = status)
    }

    fun onSelectDecision(docId: Int, decision: String) {
        _uiState.update { state ->
            val updatedErrors = if (decision == VerifikasiUiState.STATUS_APPROVED) {
                state.noteErrors - docId
            } else {
                state.noteErrors
            }
            state.copy(
                draftDecisions = state.draftDecisions + (docId to decision),
                noteErrors = updatedErrors
            )
        }
    }

    fun onNoteChange(docId: Int, note: String) {
        _uiState.update { state ->
            state.copy(
                draftNotes = state.draftNotes + (docId to note),
                noteErrors = state.noteErrors - docId
            )
        }
    }

    fun loadQueue(
        statusOverride: String? = _uiState.value.selectedStatus,
        searchOverride: String? = null
    ) {
        val query = searchOverride ?: _uiState.value.searchQuery
        val targetStatus = statusOverride

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val allResult = repositoryVerifikasi.getVerificationQueue(
                status = null,
                search = query
            )

            val filteredResult = if (targetStatus != null) {
                repositoryVerifikasi.getVerificationQueue(
                    status = targetStatus,
                    search = query
                )
            } else {
                allResult
            }

            when (filteredResult) {
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = filteredResult.message
                        )
                    }
                }

                is DataResult.Success -> {
                    val allDocs = if (allResult is DataResult.Success) {
                        allResult.data
                    } else {
                        filteredResult.data
                    }
                    val displayedDocs = filteredResult.data

                    val pendingCount = allDocs.count {
                        it.reviewStatus.equals(VerifikasiUiState.STATUS_PENDING, ignoreCase = true)
                    }
                    val approvedCount = allDocs.count {
                        it.reviewStatus.equals(VerifikasiUiState.STATUS_APPROVED, ignoreCase = true)
                    }
                    val rejectedCount = allDocs.count {
                        it.reviewStatus.equals(VerifikasiUiState.STATUS_REJECTED, ignoreCase = true)
                    }

                    _uiState.update { state ->
                        val nextDecisions = state.draftDecisions.toMutableMap()
                        val nextNotes = state.draftNotes.toMutableMap()

                        displayedDocs.forEach { doc ->
                            if (!nextDecisions.containsKey(doc.id)) {
                                nextDecisions[doc.id] = when (doc.reviewStatus) {
                                    VerifikasiUiState.STATUS_APPROVED,
                                    VerifikasiUiState.STATUS_REJECTED -> doc.reviewStatus
                                    else -> VerifikasiUiState.STATUS_APPROVED
                                }
                            }
                            if (!nextNotes.containsKey(doc.id)) {
                                nextNotes[doc.id] = doc.reviewNote.orEmpty()
                            }
                        }

                        state.copy(
                            items = displayedDocs,
                            pendingCount = pendingCount,
                            approvedCount = approvedCount,
                            rejectedCount = rejectedCount,
                            totalCount = allDocs.size,
                            draftDecisions = nextDecisions,
                            draftNotes = nextNotes,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            }
        }
    }

    fun submitReview(
        docId: Int,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val state = _uiState.value
        if (state.submittingDocId != null || state.resettingDocId != null) return

        val doc = state.items.firstOrNull { it.id == docId }
        val decision = state.draftDecisions[docId]
            ?: when (doc?.reviewStatus) {
                VerifikasiUiState.STATUS_APPROVED,
                VerifikasiUiState.STATUS_REJECTED -> doc.reviewStatus
                else -> VerifikasiUiState.STATUS_APPROVED
            }
        val note = (state.draftNotes[docId] ?: doc?.reviewNote.orEmpty()).trim()

        if (decision == VerifikasiUiState.STATUS_REJECTED && note.isEmpty()) {
            _uiState.update {
                it.copy(
                    noteErrors = it.noteErrors + (
                        docId to "Catatan evaluasi wajib diisi untuk keputusan Rejected."
                        )
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    submittingDocId = docId,
                    noteErrors = it.noteErrors - docId
                )
            }

            when (
                val res = repositoryVerifikasi.submitReview(
                    docId = docId,
                    reviewStatus = decision,
                    reviewNote = note.ifBlank { null }
                )
            ) {
                is DataResult.Success -> {
                    val data = res.data
                    _uiState.update { s ->
                        s.copy(
                            submittingDocId = null,
                            draftDecisions = s.draftDecisions - docId,
                            draftNotes = s.draftNotes - docId,
                            noteErrors = s.noteErrors - docId
                        )
                    }
                    loadQueue()

                    val parts = mutableListOf("Keputusan ${data.reviewStatus} berhasil disimpan")
                    if (!data.taskStatus.isNullOrBlank()) {
                        parts.add("Task ${data.taskStatus}")
                    }
                    if (data.projectProgressPercent != null) {
                        parts.add("Progres ${DateFormatter.formatProgressPercent(data.projectProgressPercent)}")
                    }
                    onSuccess(parts.joinToString(" · "))
                }

                is DataResult.Error -> {
                    val noteFieldError = res.fieldErrors["review_note"]
                    _uiState.update { s ->
                        s.copy(
                            submittingDocId = null,
                            noteErrors = if (noteFieldError != null) {
                                s.noteErrors + (docId to noteFieldError)
                            } else {
                                s.noteErrors
                            }
                        )
                    }
                    onError(noteFieldError ?: res.message)
                }
            }
        }
    }

    fun resetReview(
        docId: Int,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val state = _uiState.value
        if (state.submittingDocId != null || state.resettingDocId != null) return

        viewModelScope.launch {
            _uiState.update { it.copy(resettingDocId = docId) }

            when (val res = repositoryVerifikasi.deleteReview(docId)) {
                is DataResult.Success -> {
                    val data = res.data
                    _uiState.update { s ->
                        s.copy(
                            resettingDocId = null,
                            draftDecisions = s.draftDecisions - docId,
                            draftNotes = s.draftNotes - docId,
                            noteErrors = s.noteErrors - docId
                        )
                    }
                    loadQueue()

                    val parts = mutableListOf("Catatan dihapus, status kembali Pending")
                    if (!data.taskStatus.isNullOrBlank()) {
                        parts.add("Task ${data.taskStatus}")
                    }
                    if (data.projectProgressPercent != null) {
                        parts.add("Progres ${DateFormatter.formatProgressPercent(data.projectProgressPercent)}")
                    }
                    onSuccess(parts.joinToString(" · "))
                }

                is DataResult.Error -> {
                    _uiState.update { it.copy(resettingDocId = null) }
                    onError(res.message)
                }
            }
        }
    }
}

data class LaporanUiState(
    val projects: List<ProjectItem> = emptyList(),
    val selectedProjectId: Int? = null,
    val report: ProjectReportData? = null,
    val isLoadingProjects: Boolean = true,
    val isLoadingReport: Boolean = false,
    val isExporting: Boolean = false,
    val errorMessage: String? = null,
    val lastExportedFileName: String? = null
) {
    val totalTasksCount: Int
        get() = report?.project?.totalTasksCount ?: 0

    val completedCount: Int
        get() = report?.project?.completedTasksCount ?: 0

    val inProgressCount: Int
        get() = report?.rows?.count { it.taskStatus.equals("In Progress", ignoreCase = true) } ?: 0

    val pendingCount: Int
        get() = report?.rows?.count { it.taskStatus.equals("Pending", ignoreCase = true) } ?: 0
}

class LaporanViewModel(
    private val repositoryProyek: RepositoryProyek,
    private val repositoryVerifikasi: RepositoryVerifikasi
) : ViewModel() {

    private val _uiState = MutableStateFlow(LaporanUiState())
    val uiState: StateFlow<LaporanUiState> = _uiState.asStateFlow()

    fun initialize(preferredProjectId: Int = -1) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingProjects = true, errorMessage = null) }

            when (val projectsRes = repositoryProyek.getProjects(search = null)) {
                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingProjects = false,
                            isLoadingReport = false,
                            errorMessage = projectsRes.message
                        )
                    }
                }

                is DataResult.Success -> {
                    val list = projectsRes.data
                    val currentSelected = _uiState.value.selectedProjectId
                    val targetId = when {
                        preferredProjectId > 0 && list.any { it.id == preferredProjectId } -> preferredProjectId
                        currentSelected != null && list.any { it.id == currentSelected } -> currentSelected
                        else -> list.firstOrNull()?.id
                    }

                    _uiState.update {
                        it.copy(
                            projects = list,
                            selectedProjectId = targetId,
                            isLoadingProjects = false,
                            errorMessage = null
                        )
                    }

                    if (targetId != null) {
                        loadReport(targetId)
                    } else {
                        _uiState.update { it.copy(report = null, isLoadingReport = false) }
                    }
                }
            }
        }
    }

    fun selectProject(projectId: Int) {
        if (_uiState.value.selectedProjectId == projectId && _uiState.value.report != null) return
        _uiState.update {
            it.copy(
                selectedProjectId = projectId,
                lastExportedFileName = null
            )
        }
        loadReport(projectId)
    }

    fun refresh() {
        val currentId = _uiState.value.selectedProjectId ?: -1
        initialize(preferredProjectId = currentId)
    }

    private fun loadReport(projectId: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingReport = true, errorMessage = null) }
            when (val res = repositoryVerifikasi.getProjectReport(projectId)) {
                is DataResult.Success -> {
                    _uiState.update {
                        it.copy(
                            report = res.data,
                            isLoadingReport = false,
                            errorMessage = null
                        )
                    }
                }

                is DataResult.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoadingReport = false,
                            errorMessage = res.message
                        )
                    }
                }
            }
        }
    }

    fun exportCsv(
        context: Context,
        uri: Uri,
        suggestedFileName: String,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        val currentReport = _uiState.value.report
        if (currentReport == null) {
            onError("Data rekap proyek belum tersedia untuk diekspor.")
            return
        }
        if (_uiState.value.isExporting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            val result = CsvExporter.exportReportToUri(
                context = context,
                uri = uri,
                report = currentReport
            )
            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isExporting = false,
                            lastExportedFileName = suggestedFileName
                        )
                    }
                    onSuccess("Rekap CSV berhasil disimpan ($suggestedFileName)")
                },
                onFailure = { err ->
                    _uiState.update { it.copy(isExporting = false) }
                    onError(err.localizedMessage ?: "Gagal menyimpan berkas CSV ke perangkat.")
                }
            )
        }
    }
}
