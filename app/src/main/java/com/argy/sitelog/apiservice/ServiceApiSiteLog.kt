package com.argy.sitelog.apiservice

import com.argy.sitelog.modeldata.ApiResponse
import com.argy.sitelog.modeldata.AssignPicRequest
import com.argy.sitelog.modeldata.CrewMemberItem
import com.argy.sitelog.modeldata.CrewSpecializationData
import com.argy.sitelog.modeldata.DocumentationItem
import com.argy.sitelog.modeldata.LoginData
import com.argy.sitelog.modeldata.LoginRequest
import com.argy.sitelog.modeldata.ProjectDetail
import com.argy.sitelog.modeldata.ProjectItem
import com.argy.sitelog.modeldata.ProjectReportData
import com.argy.sitelog.modeldata.ProjectRequest
import com.argy.sitelog.modeldata.RefreshData
import com.argy.sitelog.modeldata.RefreshRequest
import com.argy.sitelog.modeldata.RegisterData
import com.argy.sitelog.modeldata.RegisterRequest
import com.argy.sitelog.modeldata.ReviewActionResult
import com.argy.sitelog.modeldata.ReviewDecisionRequest
import com.argy.sitelog.modeldata.TaskAssigneeData
import com.argy.sitelog.modeldata.TaskCreateRequest
import com.argy.sitelog.modeldata.TaskDeleteData
import com.argy.sitelog.modeldata.TaskItem
import com.argy.sitelog.modeldata.TaskStatusUpdateRequest
import com.argy.sitelog.modeldata.TaskUpdateRequest
import com.argy.sitelog.modeldata.UpdateDocumentationRequest
import com.argy.sitelog.modeldata.UpdateSpecializationRequest
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface AuthRefreshApi {
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>
}

interface ServiceApiSiteLog {
    // Modul 1: Autentikasi (AUTH)
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>

    // Modul 2: Manajemen Proyek Konstruksi (PRJ - CRUDS 1)
    @GET("projects")
    suspend fun getProjects(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<ProjectItem>>>

    @GET("projects/{id}")
    suspend fun getProjectDetail(
        @Path("id") id: Int
    ): Response<ApiResponse<ProjectDetail>>

    @POST("projects")
    suspend fun createProject(
        @Body request: ProjectRequest
    ): Response<ApiResponse<ProjectItem>>

    @PUT("projects/{id}")
    suspend fun updateProject(
        @Path("id") id: Int,
        @Body request: ProjectRequest
    ): Response<ApiResponse<ProjectItem>>

    @DELETE("projects/{id}")
    suspend fun deleteProject(
        @Path("id") id: Int
    ): Response<ApiResponse<Unit>>

    // Modul 3: Manajemen Item Pekerjaan / WBS (WBS - CRUDS 2)
    @GET("projects/{id}/tasks")
    suspend fun getProjectTasks(
        @Path("id") projectId: Int,
        @Query("search") search: String? = null,
        @Query("category") category: String? = null
    ): Response<ApiResponse<List<TaskItem>>>

    @POST("projects/{id}/tasks")
    suspend fun createTask(
        @Path("id") projectId: Int,
        @Body request: TaskCreateRequest
    ): Response<ApiResponse<TaskItem>>

    @PUT("tasks/{id}")
    suspend fun updateTask(
        @Path("id") taskId: Int,
        @Body request: TaskUpdateRequest
    ): Response<ApiResponse<TaskItem>>

    @PUT("tasks/{id}")
    suspend fun updateTaskStatus(
        @Path("id") taskId: Int,
        @Body request: TaskStatusUpdateRequest
    ): Response<ApiResponse<TaskItem>>

    @DELETE("tasks/{id}")
    suspend fun deleteTask(
        @Path("id") taskId: Int
    ): Response<ApiResponse<TaskDeleteData>>

    // Modul 4: Penugasan dan Manajemen Tim Lapangan (ASG - CRUDS 3)
    @GET("crew")
    suspend fun getCrewList(
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<CrewMemberItem>>>

    @PUT("crew/{id}")
    suspend fun updateCrewSpecialization(
        @Path("id") crewId: Int,
        @Body request: UpdateSpecializationRequest
    ): Response<ApiResponse<CrewSpecializationData>>

    @PUT("tasks/{id}/assignee")
    suspend fun assignTaskPic(
        @Path("id") taskId: Int,
        @Body request: AssignPicRequest
    ): Response<ApiResponse<TaskAssigneeData>>

    @DELETE("tasks/{id}/assignee")
    suspend fun unassignTaskPic(
        @Path("id") taskId: Int
    ): Response<ApiResponse<TaskAssigneeData>>

    // Modul 5: Dokumentasi Foto dan Bukti Kerja Lapangan (DOC - CRUDS 4)
    @GET("tasks/{id}/documentations")
    suspend fun getTaskDocumentations(
        @Path("id") taskId: Int,
        @Query("search") search: String? = null,
        @Query("status") status: String? = null,
        @Query("incident") incident: String? = null
    ): Response<ApiResponse<List<DocumentationItem>>>

    @Multipart
    @POST("tasks/{id}/documentations")
    suspend fun uploadDocumentation(
        @Path("id") taskId: Int,
        @Part photo: MultipartBody.Part,
        @Part("caption") caption: RequestBody,
        @Part("captured_at") capturedAt: RequestBody,
        @Part("is_incident") isIncident: RequestBody,
        @Part("latitude") latitude: RequestBody? = null,
        @Part("longitude") longitude: RequestBody? = null
    ): Response<ApiResponse<DocumentationItem>>

    @PUT("documentations/{id}")
    suspend fun updateDocumentation(
        @Path("id") docId: Int,
        @Body request: UpdateDocumentationRequest
    ): Response<ApiResponse<DocumentationItem>>

    @DELETE("documentations/{id}")
    suspend fun deleteDocumentation(
        @Path("id") docId: Int
    ): Response<ApiResponse<Unit>>

    // Modul 6: Verifikasi Mutu & Rekap Laporan (APR - CRUDS 5)
    @GET("documentations")
    suspend fun getVerificationDocumentations(
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): Response<ApiResponse<List<DocumentationItem>>>

    @PUT("documentations/{id}/review")
    suspend fun reviewDocumentation(
        @Path("id") docId: Int,
        @Body request: ReviewDecisionRequest
    ): Response<ApiResponse<ReviewActionResult>>

    @DELETE("documentations/{id}/review")
    suspend fun deleteDocumentationReview(
        @Path("id") docId: Int
    ): Response<ApiResponse<ReviewActionResult>>

    @GET("projects/{id}/report")
    suspend fun getProjectReport(
        @Path("id") projectId: Int
    ): Response<ApiResponse<ProjectReportData>>
}
