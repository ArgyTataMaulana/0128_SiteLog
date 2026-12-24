package com.argy.sitelog.modeldata

import com.google.gson.annotations.SerializedName

data class ProjectItem(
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
    @SerializedName("created_by") val createdBy: Int = 0,
    @SerializedName("created_by_name") val createdByName: String? = null,
    @SerializedName("created_at") val createdAt: String = ""
)

data class ProjectDetail(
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
    @SerializedName("created_by") val createdBy: Int = 0,
    @SerializedName("created_by_name") val createdByName: String? = null,
    @SerializedName("created_at") val createdAt: String = "",
    @SerializedName("tasks") val tasks: List<TaskItem> = emptyList()
)

data class ProjectRequest(
    @SerializedName("name") val name: String,
    @SerializedName("client") val client: String,
    @SerializedName("location") val location: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("target_end_date") val targetEndDate: String,
    @SerializedName("status") val status: String
) {
    companion object {
        val PILIHAN_STATUS_PROYEK: List<String> = listOf(
            "Planning",
            "Ongoing",
            "Completed"
        )
    }
}
