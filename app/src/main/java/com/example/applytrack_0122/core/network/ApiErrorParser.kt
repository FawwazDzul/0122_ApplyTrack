package com.example.applytrack_0122.core.network

import com.google.gson.JsonParser
import retrofit2.Response
import java.io.IOException

data class ParsedApiError(
    val message: String,
    val fieldErrors: Map<String, String> = emptyMap()
)

object ApiErrorParser {

    fun parseErrorBody(rawBody: String?, fallbackMessage: String): ParsedApiError {
        if (rawBody.isNullOrBlank()) {
            return ParsedApiError(message = fallbackMessage)
        }
        return try {
            val root = JsonParser.parseString(rawBody).asJsonObject
            val topMessage = root.get("message")
                ?.takeIf { !it.isJsonNull }
                ?.asString
                ?.takeIf { it.isNotBlank() }
                ?: fallbackMessage

            val fieldErrors = mutableMapOf<String, String>()
            val errorsObj = root.getAsJsonObject("errors")
            if (errorsObj != null) {
                for ((field, element) in errorsObj.entrySet()) {
                    if (element.isJsonArray && element.asJsonArray.size() > 0) {
                        fieldErrors[field] = element.asJsonArray[0].asString
                    } else if (element.isJsonPrimitive) {
                        fieldErrors[field] = element.asString
                    }
                }
            }

            val resolvedMessage = fieldErrors.values.firstOrNull() ?: topMessage
            ParsedApiError(message = resolvedMessage, fieldErrors = fieldErrors)
        } catch (_: Exception) {
            ParsedApiError(message = fallbackMessage)
        }
    }

    fun extractMessage(response: Response<*>): String {
        val raw = runCatching { response.errorBody()?.string() }.getOrNull()
        val fallback = when (response.code()) {
            401 -> "Sesi autentikasi berakhir. Silakan login ulang."
            403 -> "Anda tidak memiliki otorisasi (HTTP 403 Forbidden)."
            404 -> "Data tidak ditemukan."
            409 -> "Data duplikat atau konflik dengan data yang sudah ada."
            else -> "Permintaan gagal (HTTP ${response.code()})."
        }
        return parseErrorBody(raw, fallback).message
    }

    fun fromThrowable(throwable: Throwable): ParsedApiError {
        return when (throwable) {
            is IOException -> ParsedApiError(
                message = "Tidak dapat terhubung ke server. Periksa koneksi internet atau pastikan server API berjalan."
            )
            else -> ParsedApiError(
                message = throwable.localizedMessage?.takeIf { it.isNotBlank() }
                    ?: "Terjadi kesalahan yang tidak terduga."
            )
        }
    }
}
