package com.argy.sitelog.repositori

import android.content.Context
import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.modeldata.UpdateDocumentationRequest
import com.argy.sitelog.util.LocalFileManager
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File
import java.util.Locale

interface RepositoryDokumentasi {
    suspend fun getTaskDocumentations(
        taskId: Int,
        search: String? = null,
        status: String? = null,
        incidentOnly: Boolean = false
    ): DataResult<List<DocumentationItem>>

    suspend fun uploadDocumentation(
        taskId: Int,
        photoFile: File,
        caption: String,
        capturedAtSql: String,
        isIncident: Boolean,
        latitude: Double?,
        longitude: Double?
    ): DataResult<DocumentationItem>

    suspend fun updateDocumentation(
        docId: Int,
        caption: String,
        isIncident: Boolean
    ): DataResult<DocumentationItem>

    suspend fun deleteDocumentation(
        context: Context,
        docId: Int
    ): DataResult<Unit>

    suspend fun getAllCrewDocumentations(
        search: String? = null,
        status: String? = null,
        incidentOnly: Boolean = false
    ): DataResult<List<DocumentationItem>>
}

class NetworkRepositoryDokumentasi(
    private val serviceApi: ServiceApiSiteLog
) : RepositoryDokumentasi {

    private val plainMediaType = "text/plain".toMediaType()
    private val jpegMediaType = "image/jpeg".toMediaType()

    override suspend fun getTaskDocumentations(
        taskId: Int,
        search: String?,
        status: String?,
        incidentOnly: Boolean
    ): DataResult<List<DocumentationItem>> {
        val searchParam = search?.trim()?.takeIf { it.isNotEmpty() }
        val statusParam = status?.trim()?.takeIf { it.isNotEmpty() }
        val incidentParam = if (incidentOnly) "1" else null

        return safeApiCall("Gagal memuat galeri dokumentasi") {
            serviceApi.getTaskDocumentations(
                taskId = taskId,
                search = searchParam,
                status = statusParam,
                incident = incidentParam
            )
        }
    }

    override suspend fun uploadDocumentation(
        taskId: Int,
        photoFile: File,
        caption: String,
        capturedAtSql: String,
        isIncident: Boolean,
        latitude: Double?,
        longitude: Double?
    ): DataResult<DocumentationItem> {
        if (!photoFile.exists() || photoFile.length() <= 0L) {
            return DataResult.Error("Berkas foto lokal tidak ditemukan. Ambil atau pilih ulang foto.")
        }

        val photoPart = MultipartBody.Part.createFormData(
            name = "photo",
            filename = photoFile.name,
            body = photoFile.asRequestBody(jpegMediaType)
        )
        val captionBody = caption.trim().toRequestBody(plainMediaType)
        val capturedAtBody = capturedAtSql.toRequestBody(plainMediaType)
        val incidentBody = (if (isIncident) "1" else "0").toRequestBody(plainMediaType)
        val latBody = latitude?.let { String.format(Locale.US, "%.7f", it).toRequestBody(plainMediaType) }
        val lngBody = longitude?.let { String.format(Locale.US, "%.7f", it).toRequestBody(plainMediaType) }

        val result = safeApiCall("Gagal mengunggah dokumentasi foto") {
            serviceApi.uploadDocumentation(
                taskId = taskId,
                photo = photoPart,
                caption = captionBody,
                capturedAt = capturedAtBody,
                isIncident = incidentBody,
                latitude = latBody,
                longitude = lngBody
            )
        }

        return when (result) {
            is DataResult.Success -> {
                // Bersihkan file cache lokal setelah unggahan berhasil (REQ-FS-01)
                LocalFileManager.deleteFileSafely(photoFile)
                result
            }
            is DataResult.Error -> {
                // Pertahankan file lokal bila gagal unggah agar pengguna bisa Coba Lagi (NFR-SAF-01)
                if (result.httpCode == 413) {
                    result.copy(
                        message = "Ukuran berkas foto melebihi batas maksimal 5 MB di server (HTTP 413)."
                    )
                } else {
                    result
                }
            }
        }
    }

    override suspend fun updateDocumentation(
        docId: Int,
        caption: String,
        isIncident: Boolean
    ): DataResult<DocumentationItem> {
        return safeApiCall("Gagal memperbarui caption dokumentasi") {
            serviceApi.updateDocumentation(
                docId = docId,
                request = UpdateDocumentationRequest(
                    caption = caption.trim(),
                    isIncident = isIncident
                )
            )
        }
    }

    override suspend fun deleteDocumentation(
        context: Context,
        docId: Int
    ): DataResult<Unit> {
        val result = safeApiUnitCall("Gagal menghapus dokumentasi") {
            serviceApi.deleteDocumentation(docId = docId)
        }
        if (result is DataResult.Success) {
            LocalFileManager.cleanupRawCameraFiles(context)
        }
        return result
    }

    override suspend fun getAllCrewDocumentations(
        search: String?,
        status: String?,
        incidentOnly: Boolean
    ): DataResult<List<DocumentationItem>> {
        val projectsResult = safeApiCall("Gagal memuat proyek dokumentasi") {
            serviceApi.getProjects(search = null)
        }
        return when (projectsResult) {
            is DataResult.Error -> projectsResult
            is DataResult.Success -> {
                val allDocs = mutableListOf<DocumentationItem>()
                for (project in projectsResult.data) {
                    val detailResult = safeApiCall("Gagal memuat daftar task") {
                        serviceApi.getProjectDetail(project.id)
                    }
                    if (detailResult is DataResult.Success) {
                        for (task in detailResult.data.tasks) {
                            val docsResult = getTaskDocumentations(
                                taskId = task.id,
                                search = search,
                                status = status,
                                incidentOnly = incidentOnly
                            )
                            if (docsResult is DataResult.Success) {
                                allDocs.addAll(docsResult.data)
                            }
                        }
                    }
                }
                DataResult.Success(allDocs.sortedByDescending { it.id })
            }
        }
    }
}
