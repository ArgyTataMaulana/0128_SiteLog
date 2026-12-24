package com.argy.sitelog.modeldata

import com.google.gson.annotations.SerializedName

data class UpdateSpecializationRequest(
    @SerializedName("specialization") val specialization: String
)

data class AssignPicRequest(
    @SerializedName("assignee_id") val assigneeId: Int
)

data class CrewSpecializationData(
    @SerializedName("id") val id: Int = 0,
    @SerializedName("name") val name: String = "",
    @SerializedName("email") val email: String = "",
    @SerializedName("role") val role: String = "CREW",
    @SerializedName("specialization") val specialization: String = ""
)

data class TaskAssigneeData(
    @SerializedName("task_id") val taskId: Int = 0,
    @SerializedName("project_id") val projectId: Int = 0,
    @SerializedName("title") val title: String = "",
    @SerializedName("assignee_id") val assigneeId: Int? = null,
    @SerializedName("assignee_name") val assigneeName: String? = null,
    @SerializedName("assignee_specialization") val assigneeSpecialization: String? = null
)

data class ProjectTaskOption(
    val projectId: Int,
    val projectName: String,
    val task: TaskItem
)
