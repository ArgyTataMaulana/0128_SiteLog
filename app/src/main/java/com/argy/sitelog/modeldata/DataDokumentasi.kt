package com.argy.sitelog.modeldata

import com.google.gson.annotations.SerializedName

data class DocumentationItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("task_id") val taskId: Int = 0,
    @SerializedName("task_title") val taskTitle: String? = null,
    @SerializedName("task_category") val taskCategory: String? = null,
    @SerializedName("project_id") val projectId: Int? = null,
    @SerializedName("project_name") val projectName: String? = null,
    @SerializedName("uploaded_by") val uploadedBy: Int = 0,
    @SerializedName("uploaded_by_name") val uploadedByName: String? = null,
    @SerializedName("photo_path") val photoPath: String = "",
    @SerializedName("photo_url") val photoUrl: String = "",
    @SerializedName("caption") val caption: String? = null,
    @SerializedName("latitude") val latitude: Double? = null,
    @SerializedName("longitude") val longitude: Double? = null,
    @SerializedName("captured_at") val capturedAt: String = "",
    @SerializedName("is_incident") val isIncident: Boolean = false,
    @SerializedName("review_status") val reviewStatus: String = "Pending",
    @SerializedName("review_note") val reviewNote: String? = null,
    @SerializedName("reviewed_by") val reviewedBy: Int? = null,
    @SerializedName("reviewed_by_name") val reviewedByName: String? = null,
    @SerializedName("reviewed_at") val reviewedAt: String? = null,
    @SerializedName("created_at") val createdAt: String = ""
) {
    fun resolveFullPhotoUrl(baseApiUrl: String): String {
        val filename = photoPath.substringAfterLast('/')
            .ifBlank { photoUrl.substringAfterLast('/') }
        return "${baseApiUrl.trimEnd('/')}/uploads/$filename"
    }
}

data class UpdateDocumentationRequest(
    @SerializedName("caption") val caption: String,
    @SerializedName("is_incident") val isIncident: Boolean
)

object KonstantaDokumentasi {
    val PILIHAN_STATUS_VERIFIKASI: List<String> = listOf(
        "Pending",
        "Approved",
        "Rejected"
    )
}
