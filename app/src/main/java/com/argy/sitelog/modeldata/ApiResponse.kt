package com.argy.sitelog.modeldata

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success") val success: Boolean = false,
    @SerializedName("message") val message: String = "",
    @SerializedName("data") val data: T? = null,
    @SerializedName("errors") val errors: Map<String, String>? = null
)

data class ParsedApiError(
    val message: String,
    val fieldErrors: Map<String, String> = emptyMap()
)

private val apiErrorGson = Gson()

fun parseApiError(errorBody: String?, fallback: String): ParsedApiError {
    if (errorBody.isNullOrBlank()) {
        return ParsedApiError(message = fallback)
    }
    return try {
        val parsed = apiErrorGson.fromJson(errorBody, ApiResponse::class.java)
        val fieldMap = parsed?.errors
            ?.mapNotNull { (k, v) -> if (k.isNotBlank() && v.isNotBlank()) k to v else null }
            ?.toMap()
            ?: emptyMap()
        val msg = parsed?.message?.takeIf { it.isNotBlank() }
            ?: fieldMap.values.firstOrNull()
            ?: fallback
        ParsedApiError(message = msg, fieldErrors = fieldMap)
    } catch (_: Exception) {
        ParsedApiError(message = fallback)
    }
}
