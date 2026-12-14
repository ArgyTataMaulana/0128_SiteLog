package com.argy.sitelog.apiservice

import com.argy.sitelog.modeldata.ApiResponse
import com.argy.sitelog.modeldata.LoginData
import com.argy.sitelog.modeldata.LoginRequest
import com.argy.sitelog.modeldata.RefreshData
import com.argy.sitelog.modeldata.RefreshRequest
import com.argy.sitelog.modeldata.RegisterData
import com.argy.sitelog.modeldata.RegisterRequest
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthRefreshApi {
    @POST("auth/refresh")
    fun refreshTokenSync(@Body request: RefreshRequest): Call<ApiResponse<RefreshData>>
}

interface ServiceApiSiteLog {
    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<ApiResponse<RegisterData>>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<ApiResponse<LoginData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body request: RefreshRequest): Response<ApiResponse<RefreshData>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<Unit>>
}
