package com.argy.sitelog.repositori

import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.AssignPicRequest
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.CrewSpecializationData
import com.argy.sitelog.modeldata.ProjectTaskOption
import com.argy.sitelog.modeldata.TaskAssigneeData
import com.argy.sitelog.modeldata.UpdateSpecializationRequest

interface RepositoryCrew {
    suspend fun getCrewList(search: String? = null): DataResult<List<CrewMemberItem>>
    suspend fun updateSpecialization(crewId: Int, specialization: String): DataResult<CrewSpecializationData>
    suspend fun assignPic(taskId: Int, crewId: Int): DataResult<TaskAssigneeData>
    suspend fun unassignPic(taskId: Int): DataResult<TaskAssigneeData>
    suspend fun getAllTasksAcrossProjects(): DataResult<List<ProjectTaskOption>>
}

class NetworkRepositoryCrew(
    private val serviceApi: ServiceApiSiteLog
) : RepositoryCrew {

    override suspend fun getCrewList(search: String?): DataResult<List<CrewMemberItem>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal memuat daftar Crew") {
            serviceApi.getCrewList(search = query)
        }
    }

    override suspend fun updateSpecialization(
        crewId: Int,
        specialization: String
    ): DataResult<CrewSpecializationData> {
        return safeApiCall("Gagal memperbarui spesialisasi Crew") {
            serviceApi.updateCrewSpecialization(
                crewId = crewId,
                request = UpdateSpecializationRequest(specialization = specialization)
            )
        }
    }

    override suspend fun assignPic(
        taskId: Int,
        crewId: Int
    ): DataResult<TaskAssigneeData> {
        return safeApiCall("Gagal menetapkan PIC pada task") {
            serviceApi.assignTaskPic(
                taskId = taskId,
                request = AssignPicRequest(assigneeId = crewId)
            )
        }
    }

    override suspend fun unassignPic(taskId: Int): DataResult<TaskAssigneeData> {
        return safeApiCall("Gagal mencopot penugasan PIC") {
            serviceApi.unassignTaskPic(taskId = taskId)
        }
    }

    override suspend fun getAllTasksAcrossProjects(): DataResult<List<ProjectTaskOption>> {
        val projectsResult = safeApiCall("Gagal memuat proyek untuk penugasan PIC") {
            serviceApi.getProjects(search = null)
        }
        return when (projectsResult) {
            is DataResult.Error -> projectsResult
            is DataResult.Success -> {
                val options = mutableListOf<ProjectTaskOption>()
                for (project in projectsResult.data) {
                    val detailResult = safeApiCall("Gagal memuat daftar task proyek") {
                        serviceApi.getProjectDetail(project.id)
                    }
                    if (detailResult is DataResult.Success) {
                        detailResult.data.tasks.forEach { task ->
                            options.add(
                                ProjectTaskOption(
                                    projectId = project.id,
                                    projectName = project.name,
                                    task = task
                                )
                            )
                        }
                    }
                }
                DataResult.Success(options)
            }
        }
    }
}
