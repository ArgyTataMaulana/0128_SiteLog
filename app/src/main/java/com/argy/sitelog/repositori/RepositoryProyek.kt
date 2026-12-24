package com.argy.sitelog.repositori

import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.ProjectDetail
import com.argy.sitelog.modeldata.ProjectItem
import com.argy.sitelog.modeldata.ProjectRequest

interface RepositoryProyek {
    suspend fun getProjects(search: String? = null): DataResult<List<ProjectItem>>
    suspend fun getProjectDetail(id: Int): DataResult<ProjectDetail>
    suspend fun createProject(request: ProjectRequest): DataResult<ProjectItem>
    suspend fun updateProject(id: Int, request: ProjectRequest): DataResult<ProjectItem>
    suspend fun deleteProject(id: Int): DataResult<Unit>
}

class NetworkRepositoryProyek(
    private val serviceApi: ServiceApiSiteLog
) : RepositoryProyek {

    override suspend fun getProjects(search: String?): DataResult<List<ProjectItem>> {
        val query = search?.trim()?.takeIf { it.isNotEmpty() }
        return safeApiCall("Gagal memuat daftar proyek") {
            serviceApi.getProjects(search = query)
        }
    }

    override suspend fun getProjectDetail(id: Int): DataResult<ProjectDetail> {
        return safeApiCall("Gagal memuat detail proyek") {
            serviceApi.getProjectDetail(id = id)
        }
    }

    override suspend fun createProject(request: ProjectRequest): DataResult<ProjectItem> {
        return safeApiCall("Gagal menambahkan proyek") {
            serviceApi.createProject(request)
        }
    }

    override suspend fun updateProject(id: Int, request: ProjectRequest): DataResult<ProjectItem> {
        return safeApiCall("Gagal memperbarui proyek") {
            serviceApi.updateProject(id = id, request = request)
        }
    }

    override suspend fun deleteProject(id: Int): DataResult<Unit> {
        return safeApiUnitCall("Gagal menghapus proyek") {
            serviceApi.deleteProject(id = id)
        }
    }
}
