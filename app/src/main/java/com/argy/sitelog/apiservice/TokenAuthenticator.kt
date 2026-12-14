package com.argy.sitelog.apiservice

import com.argy.sitelog.modeldata.RefreshRequest
import com.argy.sitelog.repositori.TokenManager
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/**
 * Penanganan auto-refresh Access Token secara single-flight saat HTTP 401 (REQ-AUTH-07 & REQ-AUTH-12).
 */
class TokenAuthenticator(
    private val tokenManager: TokenManager,
    private val refreshApi: AuthRefreshApi
) : Authenticator {

    private val refreshLock = Any()

    override fun authenticate(route: Route?, response: Response): Request? {
        val failedRequest = response.request
        val path = failedRequest.url.encodedPath

        if (path.endsWith("/auth/login") ||
            path.endsWith("/auth/register") ||
            path.endsWith("/auth/refresh")
        ) {
            return null
        }

        // Batasi pengiriman ulang maksimal satu kali per permintaan (REQ-AUTH-12)
        if (failedRequest.header(HEADER_RETRY_AUTH) != null) {
            return null
        }

        val failedBearer = failedRequest.header("Authorization")
            ?.removePrefix("Bearer ")
            ?.trim()

        synchronized(refreshLock) {
            val latestAccessToken = tokenManager.getAccessTokenSync()

            // Jika thread lain sudah menyelesaikan refresh, langsung pakai token terbaru tanpa panggil /auth/refresh lagi
            if (!latestAccessToken.isNullOrBlank() && latestAccessToken != failedBearer) {
                return failedRequest.newBuilder()
                    .header("Authorization", "Bearer $latestAccessToken")
                    .header(HEADER_RETRY_AUTH, "1")
                    .build()
            }

            val refreshToken = tokenManager.getRefreshTokenSync()
            if (refreshToken.isNullOrBlank()) {
                tokenManager.clearSessionSync()
                tokenManager.notifySessionExpired()
                return null
            }

            return try {
                val refreshResponse = refreshApi.refreshTokenSync(
                    RefreshRequest(refreshToken = refreshToken)
                ).execute()

                val body = refreshResponse.body()
                val newAccess = body?.data?.accessToken.orEmpty()
                val newRefresh = body?.data?.refreshToken.orEmpty()

                if (refreshResponse.isSuccessful && newAccess.isNotBlank() && newRefresh.isNotBlank()) {
                    tokenManager.updateTokensSync(newAccess, newRefresh)
                    failedRequest.newBuilder()
                        .header("Authorization", "Bearer $newAccess")
                        .header(HEADER_RETRY_AUTH, "1")
                        .build()
                } else {
                    tokenManager.clearSessionSync()
                    tokenManager.notifySessionExpired()
                    null
                }
            } catch (_: Exception) {
                tokenManager.clearSessionSync()
                tokenManager.notifySessionExpired()
                null
            }
        }
    }

    companion object {
        private const val HEADER_RETRY_AUTH = "X-Retry-Auth"
    }
}
