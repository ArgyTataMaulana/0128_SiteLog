package com.argy.sitelog.repositori

import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.modeldata.ProjectReportData
import com.argy.sitelog.modeldata.ReviewActionResult
import com.argy.sitelog.modeldata.ReviewDecisionRequest

interface RepositoryVerifikasi {
    suspend fun getVerificationQueue(
        status: String? = null,
        search: String? = null
    ): DataResult<List<DocumentationItem>>

    suspend fun submitReview(
        docId: Int,
        reviewStatus: String,
        reviewNote: String?
    ): DataResult<ReviewActionResult>

    suspend fun deleteReview(docId: Int): DataResult<ReviewActionResult>

    suspend fun getProjectReport(projectId: Int): DataResult<ProjectReportData>
}

class NetworkRepositoryVerifikasi(
    private val serviceApi: ServiceApiSiteLog
) : RepositoryVerifikasi {

    override suspend fun getVerificationQueue(
        status: String?,
        search: String?
    ): DataResult<List<DocumentationItem>> {
        val statusParam = status?.trim()?.takeIf { it.isNotEmpty() }
        val searchParam = search?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal memuat daftar verifikasi dokumentasi") {
            serviceApi.getVerificationDocumentations(
                status = statusParam,
                search = searchParam
            )
        }
    }

    override suspend fun submitReview(
        docId: Int,
        reviewStatus: String,
        reviewNote: String?
    ): DataResult<ReviewActionResult> {
        val cleanNote = reviewNote?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal menyimpan keputusan verifikasi") {
            serviceApi.reviewDocumentation(
                docId = docId,
                request = ReviewDecisionRequest(
                    reviewStatus = reviewStatus,
                    reviewNote = cleanNote
                )
            )
        }
    }

    override suspend fun deleteReview(docId: Int): DataResult<ReviewActionResult> {
        return safeApiCall("Gagal menghapus catatan evaluasi") {
            serviceApi.deleteDocumentationReview(docId = docId)
        }
    }

    override suspend fun getProjectReport(projectId: Int): DataResult<ProjectReportData> {
        return safeApiCall("Gagal memuat rekap laporan proyek") {
            serviceApi.getProjectReport(projectId = projectId)
        }
    }
}
