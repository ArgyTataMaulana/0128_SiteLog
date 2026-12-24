package com.argy.sitelog.repositori

import com.argy.sitelog.modeldata.ApiResponse
import com.argy.sitelog.modeldata.parseApiError
import retrofit2.Response
import java.io.IOException
import java.net.SocketTimeoutException

sealed class DataResult<out T> {
    data class Success<T>(
        val data: T,
        val message: String = ""
    ) : DataResult<T>()

    data class Error(
        val message: String,
        val fieldErrors: Map<String, String> = emptyMap(),
        val httpCode: Int? = null
    ) : DataResult<Nothing>()
}

suspend fun <T> safeApiCall(
    defaultErrorMessage: String,
    call: suspend () -> Response<ApiResponse<T>>
): DataResult<T> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true && body.data != null) {
                DataResult.Success(
                    data = body.data,
                    message = body.message
                )
            } else {
                DataResult.Error(
                    message = body?.message?.ifBlank { defaultErrorMessage } ?: defaultErrorMessage,
                    httpCode = response.code()
                )
            }
        } else {
            val parsed = parseApiError(
                response.errorBody()?.string(),
                "$defaultErrorMessage (HTTP ${response.code()})"
            )
            DataResult.Error(
                message = parsed.message,
                fieldErrors = parsed.fieldErrors,
                httpCode = response.code()
            )
        }
    } catch (_: SocketTimeoutException) {
        DataResult.Error("Waktu koneksi habis (timeout 30 detik). Pastikan server aktif dan coba lagi.")
    } catch (_: IOException) {
        DataResult.Error("Tidak dapat terhubung ke server. Periksa jaringan dan server PHP lokal.")
    } catch (e: Exception) {
        DataResult.Error(e.localizedMessage ?: defaultErrorMessage)
    }
}

suspend fun safeApiUnitCall(
    defaultErrorMessage: String,
    call: suspend () -> Response<ApiResponse<Unit>>
): DataResult<Unit> {
    return try {
        val response = call()
        if (response.isSuccessful) {
            val body = response.body()
            if (body?.success == true) {
                DataResult.Success(
                    data = Unit,
                    message = body.message
                )
            } else {
                DataResult.Error(
                    message = body?.message?.ifBlank { defaultErrorMessage } ?: defaultErrorMessage,
                    httpCode = response.code()
                )
            }
        } else {
            val parsed = parseApiError(
                response.errorBody()?.string(),
                "$defaultErrorMessage (HTTP ${response.code()})"
            )
            DataResult.Error(
                message = parsed.message,
                fieldErrors = parsed.fieldErrors,
                httpCode = response.code()
            )
        }
    } catch (_: SocketTimeoutException) {
        DataResult.Error("Waktu koneksi habis (timeout 30 detik). Pastikan server aktif dan coba lagi.")
    } catch (_: IOException) {
        DataResult.Error("Tidak dapat terhubung ke server. Periksa jaringan dan server PHP lokal.")
    } catch (e: Exception) {
        DataResult.Error(e.localizedMessage ?: defaultErrorMessage)
    }
}
