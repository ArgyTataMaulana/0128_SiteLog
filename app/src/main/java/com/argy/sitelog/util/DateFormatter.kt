package com.argy.sitelog.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateFormatter {
    private val wibZone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val isoDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")
    private val displayDateFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")
    private val sqlDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val displayDateTimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

    fun formatDateDisplay(isoDate: String?): String {
        if (isoDate.isNullOrBlank()) return "-"
        return try {
            val cleaned = isoDate.trim().take(10)
            LocalDate.parse(cleaned, isoDateFormatter).format(displayDateFormatter)
        } catch (_: Exception) {
            isoDate
        }
    }

    fun formatDateTimeDisplay(isoDateTime: String?): String {
        if (isoDateTime.isNullOrBlank()) return "-"
        return try {
            val cleaned = isoDateTime.trim().replace("T", " ").take(19)
            LocalDateTime.parse(cleaned, sqlDateTimeFormatter).format(displayDateTimeFormatter) + " WIB"
        } catch (_: Exception) {
            isoDateTime
        }
    }

    fun epochMillisToIsoDate(millis: Long): String {
        return Instant.ofEpochMilli(millis)
            .atZone(ZoneOffset.UTC)
            .toLocalDate()
            .format(isoDateFormatter)
    }

    fun isoDateToEpochMillis(isoDate: String?): Long? {
        if (isoDate.isNullOrBlank()) return null
        return try {
            val cleaned = isoDate.trim().take(10)
            LocalDate.parse(cleaned, isoDateFormatter)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        } catch (_: Exception) {
            null
        }
    }

    fun todayIsoWib(): String {
        return LocalDate.now(wibZone).format(isoDateFormatter)
    }

    fun formatProgressPercent(percent: Double): String {
        return String.format(Locale.US, "%.2f%%", percent.coerceIn(0.0, 100.0))
    }

    fun nowWibSqlTimestamp(): String {
        return ZonedDateTime.now(wibZone).format(sqlDateTimeFormatter)
    }

    fun nowWibWatermarkTimestamp(): String {
        return ZonedDateTime.now(wibZone).format(displayDateTimeFormatter)
    }
}
