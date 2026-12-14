package com.argy.sitelog.repositori

import com.argy.sitelog.apiservice.ServiceApiSiteLog
import com.argy.sitelog.modeldata.LoginRequest
import com.argy.sitelog.modeldata.RegisterRequest
import com.argy.sitelog.modeldata.UserProfile
import com.argy.sitelog.modeldata.UserSession
import com.argy.sitelog.modeldata.parseApiError
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.withTimeoutOrNull
import java.io.IOException
import java.net.SocketTimeoutException

sealed class AuthResult<out T> {
    data class Success<T>(val data: T, val message: String = "") : AuthResult<T>()
    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap()
    ) : AuthResult<Nothing>()
}

interface RepositoryAuth {
    val sessionFlow: Flow<UserSession?>
    val sessionExpiredFlow: SharedFlow<Unit>

    suspend fun register(
        name: String,
        email: String,
        password: String,
        specialization: String
    ): AuthResult<UserProfile>

    suspend fun login(
        email: String,
        password: String
    ): AuthResult<UserProfile>

    suspend fun logout(): AuthResult<Unit>
}

class NetworkRepositoryAuth(
    private val serviceApi: ServiceApiSiteLog,
    private val tokenManager: TokenManager
) : RepositoryAuth {

    override val sessionFlow: Flow<UserSession?> = tokenManager.sessionFlow
    override val sessionExpiredFlow: SharedFlow<Unit> = tokenManager.sessionExpiredFlow

    override suspend fun register(
        name: String,
        email: String,
        password: String,
        specialization: String
    ): AuthResult<UserProfile> {
        return try {
            val response = serviceApi.register(
                RegisterRequest(
                    name = name.trim(),
                    email = email.trim(),
                    password = password,
                    specialization = specialization
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val user = body?.data?.user
                if (body?.success == true && user != null) {
                    AuthResult.Success(
                        data = user,
                        message = body.message.ifBlank { "Registrasi berhasil, silakan masuk" }
                    )
                } else {
                    AuthResult.Error(body?.message?.ifBlank { "Registrasi gagal" } ?: "Registrasi gagal")
                }
            } else {
                val parsed = parseApiError(
                    response.errorBody()?.string(),
                    "Registrasi gagal (HTTP ${response.code()})"
                )
                AuthResult.Error(message = parsed.message, fieldErrors = parsed.fieldErrors)
            }
        } catch (_: SocketTimeoutException) {
            AuthResult.Error("Waktu koneksi habis (timeout 30 detik). Pastikan server aktif dan coba lagi.")
        } catch (_: IOException) {
            AuthResult.Error("Tidak dapat terhubung ke server. Periksa jaringan dan server PHP lokal.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat registrasi")
        }
    }

    override suspend fun login(
        email: String,
        password: String
    ): AuthResult<UserProfile> {
        return try {
            val response = serviceApi.login(
                LoginRequest(
                    email = email.trim(),
                    password = password
                )
            )
            if (response.isSuccessful) {
                val body = response.body()
                val data = body?.data
                val user = data?.user
                if (body?.success == true &&
                    data != null &&
                    user != null &&
                    data.accessToken.isNotBlank() &&
                    data.refreshToken.isNotBlank()
                ) {
                    tokenManager.saveSession(
                        accessToken = data.accessToken,
                        refreshToken = data.refreshToken,
                        user = user
                    )
                    AuthResult.Success(
                        data = user,
                        message = body.message.ifBlank { "Login berhasil" }
                    )
                } else {
                    AuthResult.Error(body?.message?.ifBlank { "Login gagal" } ?: "Login gagal")
                }
            } else {
                val parsed = parseApiError(
                    response.errorBody()?.string(),
                    "Email atau kata sandi salah"
                )
                AuthResult.Error(message = parsed.message, fieldErrors = parsed.fieldErrors)
            }
        } catch (_: SocketTimeoutException) {
            AuthResult.Error("Waktu koneksi habis (timeout 30 detik). Pastikan server aktif dan coba lagi.")
        } catch (_: IOException) {
            AuthResult.Error("Tidak dapat terhubung ke server. Periksa jaringan dan server PHP lokal.")
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Terjadi kesalahan saat login")
        }
    }

    override suspend fun logout(): AuthResult<Unit> {
        return try {
            val result = withTimeoutOrNull(5_000L) {
                serviceApi.logout()
            }
            if (result != null) {
                AuthResult.Success(Unit, "Logout berhasil")
            } else {
                AuthResult.Success(Unit, "Sesi lokal telah dihapus")
            }
        } catch (_: Exception) {
            // Sesi lokal tetap dibersihkan agar pengguna tidak terjebak jika server sedang offline
            AuthResult.Success(Unit, "Sesi lokal telah dihapus")
        } finally {
            tokenManager.clearSession()
        }
    }
}
