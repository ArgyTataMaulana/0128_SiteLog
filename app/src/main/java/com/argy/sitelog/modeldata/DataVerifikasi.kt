package com.argy.sitelog.modeldata

import com.google.gson.annotations.SerializedName

data class ReviewDecisionRequest(
    @SerializedName("review_status") val reviewStatus: String,
    @SerializedName("review_note") val reviewNote: String? = null
)

data class ReviewActionResult(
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
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("task_status") val taskStatus: String? = null,
    @SerializedName("project_progress_percent") val projectProgressPercent: Double? = null
)

data class ProjectReportSummary(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("client") val client: String? = null,
    @SerializedName("location") val location: String? = null,
    @SerializedName("start_date") val startDate: String = "",
    @SerializedName("target_end_date") val targetEndDate: String = "",
    @SerializedName("status") val status: String = "Planning",
    @SerializedName("progress_percent") val progressPercent: Double = 0.0,
    @SerializedName("total_tasks_count") val totalTasksCount: Int = 0,
    @SerializedName("completed_tasks_count") val completedTasksCount: Int = 0,
    @SerializedName("generated_at") val generatedAt: String = ""
)

data class ProjectReportRow(
    @SerializedName("project_name") val projectName: String = "",
    @SerializedName("task_id") val taskId: Int = 0,
    @SerializedName("task_title") val taskTitle: String = "",
    @SerializedName("category") val category: String = "",
    @SerializedName("task_status") val taskStatus: String = "Pending",
    @SerializedName("pic_name") val picName: String = "-",
    @SerializedName("pending_count") val pendingCount: Int = 0,
    @SerializedName("approved_count") val approvedCount: Int = 0,
    @SerializedName("rejected_count") val rejectedCount: Int = 0
)

data class ProjectReportData(
    @SerializedName("project") val project: ProjectReportSummary,
    @SerializedName("rows") val rows: List<ProjectReportRow> = emptyList()
)
