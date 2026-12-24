package com.argy.sitelog.modeldata

import com.google.gson.annotations.SerializedName

data class TaskItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("project_id") val projectId: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("description") val description: String? = null,
    @SerializedName("category") val category: String = "",
    @SerializedName("due_date") val dueDate: String? = null,
    @SerializedName("status") val status: String = "Pending",
    @SerializedName("assignee_id") val assigneeId: Int? = null,
    @SerializedName("assignee_name") val assigneeName: String? = null,
    @SerializedName("assignee_specialization") val assigneeSpecialization: String? = null,
    @SerializedName("documentation_count") val documentationCount: Int = 0,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("project_progress_percent") val projectProgressPercent: Double? = null
)

data class TaskCreateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("due_date") val dueDate: String,
    @SerializedName("assignee_id") val assigneeId: String
)

data class TaskUpdateRequest(
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("category") val category: String,
    @SerializedName("due_date") val dueDate: String,
    @SerializedName("status") val status: String,
    @SerializedName("assignee_id") val assigneeId: String
)

data class TaskStatusUpdateRequest(
    @SerializedName("status") val status: String
)

data class TaskDeleteData(
    @SerializedName("project_id") val projectId: Int = 0,
    @SerializedName("project_progress_percent") val projectProgressPercent: Double = 0.0
)

data class CrewMemberItem(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String = "CREW",
    @SerializedName("specialization") val specialization: String = "",
    @SerializedName("active_task_count") val activeTaskCount: Int = 0,
    @SerializedName("created_at") val createdAt: String = ""
)

data class CrewTaskWithProject(
    val projectId: Int,
    val projectName: String,
    val task: TaskItem
)

object KonstantaTask {
    val PILIHAN_KATEGORI_TASK: List<String> = listOf(
        "Struktur Fisik",
        "K3 Safety",
        "Umum/Logistik"
    )

    val PILIHAN_STATUS_MANUAL: List<String> = listOf(
        "Pending",
        "In Progress"
    )
}
