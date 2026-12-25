package com.argy.sitelog.util

import android.content.Context
import android.net.Uri
import com.argy.sitelog.modeldata.ProjectReportData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import java.io.OutputStreamWriter
import java.util.Locale

object CsvExporter {

    private const val UTF8_BOM = "\uFEFF"

    fun buildSuggestedFileName(projectName: String): String {
        val slug = projectName
            .lowercase(Locale.ROOT)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .take(36)
            .ifBlank { "proyek" }
        val dateStamp = DateFormatter.todayIsoWib().replace("-", "")
        return "SiteLog_Rekap_${slug}_${dateStamp}.csv"
    }

    fun buildCsvContent(report: ProjectReportData): String {
        val sb = StringBuilder()
        sb.append(UTF8_BOM)

        // Header kolom sesuai REQ-FS-03
        sb.appendLine(
            listOf(
                "Nama Proyek",
                "Judul Task",
                "Kategori",
                "Status Task",
                "PIC",
                "Pending",
                "Approved",
                "Rejected"
            ).joinToString(",") { escapeCsv(it) }
        )

        var totalPending = 0
        var totalApproved = 0
        var totalRejected = 0

        report.rows.forEach { row ->
            totalPending += row.pendingCount
            totalApproved += row.approvedCount
            totalRejected += row.rejectedCount
            sb.appendLine(
                listOf(
                    row.projectName,
                    row.taskTitle,
                    row.category,
                    row.taskStatus,
                    row.picName.ifBlank { "-" },
                    row.pendingCount.toString(),
                    row.approvedCount.toString(),
                    row.rejectedCount.toString()
                ).joinToString(",") { escapeCsv(it) }
            )
        }

        // Baris pemisah kosong dan baris ringkasan persentase progres proyek (REQ-FS-03)
        sb.appendLine()
        val project = report.project
        val progressFormatted = DateFormatter.formatProgressPercent(project.progressPercent)
        val taskSummary = "${project.completedTasksCount}/${project.totalTasksCount} Task Completed"
        sb.appendLine(
            listOf(
                "RINGKASAN PROGRES PROYEK",
                project.name,
                project.status,
                progressFormatted,
                taskSummary,
                totalPending.toString(),
                totalApproved.toString(),
                totalRejected.toString()
            ).joinToString(",") { escapeCsv(it) }
        )

        return sb.toString()
    }

    suspend fun exportReportToUri(
        context: Context,
        uri: Uri,
        report: ProjectReportData
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val csvText = buildCsvContent(report)
            val stream = context.contentResolver.openOutputStream(uri)
                ?: return@withContext Result.failure(
                    IOException("Gagal membuka lokasi berkas tujuan untuk menyimpan CSV.")
                )
            stream.use { out ->
                OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                    writer.write(csvText)
                    writer.flush()
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun escapeCsv(raw: String): String {
        val needsQuotes = raw.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuotes) {
            "\"${raw.replace("\"", "\"\"")}\""
        } else {
            raw
        }
    }
}
