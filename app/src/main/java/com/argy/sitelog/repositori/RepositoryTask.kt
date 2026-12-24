package com.argy.sitelog.repositori

import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.CrewTaskWithProject
import com.argy.sitelog.modeldata.TaskCreateRequest
import com.argy.sitelog.modeldata.TaskDeleteData
import com.argy.sitelog.modeldata.TaskItem
import com.argy.sitelog.modeldata.TaskStatusUpdateRequest
import com.argy.sitelog.modeldata.TaskUpdateRequest

interface RepositoryTask {
    suspend fun getTasksByProject(
        projectId: Int,
        search: String? = null,
        category: String? = null
    ): DataResult<List<TaskItem>>

    suspend fun createTask(projectId: Int, request: TaskCreateRequest): DataResult<TaskItem>
    suspend fun updateTask(taskId: Int, request: TaskUpdateRequest): DataResult<TaskItem>
    suspend fun updateTaskStatus(taskId: Int, status: String): DataResult<TaskItem>
    suspend fun deleteTask(taskId: Int): DataResult<TaskDeleteData>
    suspend fun getCrewList(search: String? = null): DataResult<List<CrewMemberItem>>
    suspend fun getMyAssignedTasks(): DataResult<List<CrewTaskWithProject>>
}

class NetworkRepositoryTask(
    private val serviceApi: ServiceApiSiteLog
) : RepositoryTask {

    override suspend fun getTasksByProject(
        projectId: Int,
        search: String?,
        category: String?
    ): DataResult<List<TaskItem>> {
        val searchParam = search?.trim()?.takeIf { it.isNotEmpty() }
        val categoryParam = category?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal memuat daftar item pekerjaan") {
            serviceApi.getProjectTasks(
                projectId = projectId,
                search = searchParam,
                category = categoryParam
            )
        }
    }

    override suspend fun createTask(
        projectId: Int,
        request: TaskCreateRequest
    ): DataResult<TaskItem> {
        return safeApiCall("Gagal menambahkan item pekerjaan") {
            serviceApi.createTask(projectId = projectId, request = request)
        }
    }

    override suspend fun updateTask(
        taskId: Int,
        request: TaskUpdateRequest
    ): DataResult<TaskItem> {
        return safeApiCall("Gagal memperbarui item pekerjaan") {
            serviceApi.updateTask(taskId = taskId, request = request)
        }
    }

    override suspend fun updateTaskStatus(
        taskId: Int,
        status: String
    ): DataResult<TaskItem> {
        return safeApiCall("Gagal memperbarui status task") {
            serviceApi.updateTaskStatus(
                taskId = taskId,
                request = TaskStatusUpdateRequest(status = status)
            )
        }
    }

    override suspend fun deleteTask(taskId: Int): DataResult<TaskDeleteData> {
        return safeApiCall("Gagal menghapus item pekerjaan") {
            serviceApi.deleteTask(taskId = taskId)
        }
    }

    override suspend fun getCrewList(search: String?): DataResult<List<CrewMemberItem>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal memuat daftar Crew") {
            serviceApi.getCrewList(search = query)
        }
    }

    override suspend fun getMyAssignedTasks(): DataResult<List<CrewTaskWithProject>> {
        val projectsResult = safeApiCall("Gagal memuat proyek ditugaskan") {
            serviceApi.getProjects(search = null)
        }
        return when (projectsResult) {
            is DataResult.Error -> projectsResult
            is DataResult.Success -> {
                val combined = mutableListOf<CrewTaskWithProject>()
                for (project in projectsResult.data) {
                    val detailResult = safeApiCall("Gagal memuat task proyek") {
                        serviceApi.getProjectDetail(project.id)
                    }
                    if (detailResult is DataResult.Success) {
                        detailResult.data.tasks.forEach { task ->
                            combined.add(
                                CrewTaskWithProject(
                                    projectId = project.id,
                                    projectName = project.name,
                                    task = task
                                )
                            )
                        }
                    }
                }
                DataResult.Success(combined)
            }
        }
    }
}
