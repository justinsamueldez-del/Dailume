package com.dailume.app.data

import android.content.Context
import android.net.Uri
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.text.DateFormat
import java.util.Date

const val PRESENT = "PRESENT"
const val ABSENT = "ABSENT"

data class DayRecord(
    val date: LocalDate,
    val status: String,
    val note: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

data class DailumeSettings(
    val theme: String = "DARK",
    val accent: String = "MINT",
    val customAccentHex: String = "#9CE6D0",
    val navStyle: String = "MORPH",
    val navPosition: String = "FLOATING",
    val indicatorScale: Float = 1f,
    val glassEnabled: Boolean = true,
    val refraction: Float = 0.18f,
    val blur: Float = 2.5f,
    val glassTint: Float = 0.10f,
    val surfaceOpacity: Float = 0.84f,
    val radius: Int = 28,
    val motion: String = "SPRING",
    val haptics: Boolean = true
)

class DailumeRepository(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("daymark_local", Context.MODE_PRIVATE)

    fun records(): List<DayRecord> = prefs.all.mapNotNull { (key, raw) ->
        if (!key.startsWith(ENTRY_PREFIX) || raw !is String) return@mapNotNull null
        runCatching {
            val date = LocalDate.parse(key.removePrefix(ENTRY_PREFIX))
            val json = JSONObject(raw)
            val status = json.optString("status", "")
            if (status != PRESENT && status != ABSENT) return@runCatching null
            DayRecord(date, status, json.optString("note", ""), json.optLong("updatedAt", 0L))
        }.getOrNull()
    }.sortedByDescending { it.date }

    fun record(date: LocalDate): DayRecord? {
        val raw = prefs.getString(ENTRY_PREFIX + date, null) ?: return null
        return runCatching {
            val json = JSONObject(raw)
            val status = json.optString("status", "")
            if (status != PRESENT && status != ABSENT) null
            else DayRecord(date, status, json.optString("note", ""), json.optLong("updatedAt", 0L))
        }.getOrNull()
    }

    fun save(record: DayRecord) {
        val json = JSONObject().apply {
            put("status", record.status)
            put("note", record.note)
            put("updatedAt", record.updatedAt)
        }
        prefs.edit().putString(ENTRY_PREFIX + record.date, json.toString()).apply()
    }

    fun remove(date: LocalDate) {
        prefs.edit().remove(ENTRY_PREFIX + date).apply()
    }

    fun settings(): DailumeSettings = DailumeSettings(
        theme = prefs.getString("setting_theme", "DARK") ?: "DARK",
        accent = prefs.getString("setting_accent", "MINT") ?: "MINT",
        customAccentHex = prefs.getString("setting_custom_accent", "#9CE6D0") ?: "#9CE6D0",
        navStyle = prefs.getString("setting_nav", "MORPH") ?: "MORPH",
        navPosition = prefs.getString("setting_nav_position", "FLOATING") ?: "FLOATING",
        indicatorScale = prefs.getFloat("setting_indicator_scale", 1f),
        glassEnabled = prefs.getBoolean("setting_glass", true),
        refraction = prefs.getFloat("setting_refraction", 0.18f),
        blur = prefs.getFloat("setting_blur", 2.5f),
        glassTint = prefs.getFloat("setting_glass_tint", 0.10f),
        surfaceOpacity = prefs.getFloat("setting_surface_opacity", 0.84f),
        radius = prefs.getInt("setting_radius", 28),
        motion = prefs.getString("setting_motion", "SPRING") ?: "SPRING",
        haptics = prefs.getBoolean("setting_haptics", true)
    )

    fun saveSettings(settings: DailumeSettings) {
        prefs.edit()
            .putString("setting_theme", settings.theme)
            .putString("setting_accent", settings.accent)
            .putString("setting_custom_accent", settings.customAccentHex)
            .putString("setting_nav", settings.navStyle)
            .putString("setting_nav_position", settings.navPosition)
            .putFloat("setting_indicator_scale", settings.indicatorScale)
            .putBoolean("setting_glass", settings.glassEnabled)
            .putFloat("setting_refraction", settings.refraction)
            .putFloat("setting_blur", settings.blur)
            .putFloat("setting_glass_tint", settings.glassTint)
            .putFloat("setting_surface_opacity", settings.surfaceOpacity)
            .putInt("setting_radius", settings.radius)
            .putString("setting_motion", settings.motion)
            .putBoolean("setting_haptics", settings.haptics)
            .apply()
    }

    fun resetAll() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val ENTRY_PREFIX = "entry_"
    }
}

object DailumeExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM yyyy")

    fun writeCsv(context: Context, uri: Uri, records: List<DayRecord>): Boolean = runCatching {
        context.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
            writer.write("\uFEFF")
            writer.appendLine("Date,Attendance,Last updated,Training notes")
            records.sortedBy { it.date }.forEach { record ->
                val updated = if (record.updatedAt > 0L) DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(record.updatedAt)) else ""
                writer.append(csv(record.date.format(dateFormatter)))
                    .append(',').append(csv(if (record.status == PRESENT) "Present" else "Absent"))
                    .append(',').append(csv(updated))
                    .append(',').append(csv(record.note))
                    .appendLine()
            }
        } ?: error("Unable to open the selected file")
        true
    }.getOrDefault(false)

    fun writePdf(context: Context, uri: Uri, records: List<DayRecord>): Boolean = runCatching {
        val document = PdfDocument()
        try {
            val sorted = records.sortedBy { it.date }
            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(20, 45, 51)
                textSize = 22f
                typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(95, 112, 119)
                textSize = 10f
            }
            val headPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(20, 45, 51)
                textSize = 10f
                typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
            }
            val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = android.graphics.Color.rgb(41, 54, 60)
                textSize = 9f
            }

            var pageNumber = 1
            fun openPage(number: Int): PdfDocument.Page {
                val info = PdfDocument.PageInfo.Builder(595, 842, number).create()
                val page = document.startPage(info)
                val canvas = page.canvas
                canvas.drawColor(android.graphics.Color.rgb(249, 251, 250))
                canvas.drawText("DAILUME", 42f, 56f, titlePaint)
                canvas.drawText("INDUSTRIAL TRAINING ATTENDANCE LOGBOOK", 42f, 75f, subPaint)
                canvas.drawText("Generated ${LocalDate.now().format(dateFormatter)}", 42f, 93f, subPaint)
                canvas.drawLine(42f, 108f, 553f, 108f, subPaint)
                canvas.drawText("DATE", 42f, 132f, headPaint)
                canvas.drawText("STATUS", 190f, 132f, headPaint)
                canvas.drawText("TRAINING NOTES", 275f, 132f, headPaint)
                return page
            }

            var page = openPage(pageNumber)
            var canvas = page.canvas
            var y = 155f
            var rowsOnPage = 0

            if (sorted.isEmpty()) {
                canvas.drawText("No attendance records yet.", 42f, y, bodyPaint)
            } else {
                sorted.forEach { row ->
                    val noteLines = wrapText(row.note, bodyPaint, 268f)
                    val rowHeight = maxOf(24f, noteLines.size * 12f + 10f)
                    if (y + rowHeight > 785f && rowsOnPage > 0) {
                        canvas.drawText("Page $pageNumber", 500f, 810f, subPaint)
                        document.finishPage(page)
                        pageNumber++
                        page = openPage(pageNumber)
                        canvas = page.canvas
                        y = 155f
                        rowsOnPage = 0
                    }

                    canvas.drawLine(42f, y - 11f, 553f, y - 11f, subPaint)
                    canvas.drawText(row.date.format(dateFormatter), 42f, y + 3f, bodyPaint)
                    canvas.drawText(if (row.status == PRESENT) "Present" else "Absent", 190f, y + 3f, bodyPaint)
                    noteLines.forEachIndexed { lineIndex, line ->
                        canvas.drawText(line, 275f, y + 3f + lineIndex * 12f, bodyPaint)
                    }
                    y += rowHeight
                    rowsOnPage++
                }
            }

            canvas.drawText("Page $pageNumber", 500f, 810f, subPaint)
            document.finishPage(page)
            context.contentResolver.openOutputStream(uri)?.use { document.writeTo(it) }
                ?: error("Unable to open the selected file")
            true
        } finally {
            document.close()
        }
    }.getOrDefault(false)

    private fun wrapText(value: String, paint: Paint, maxWidth: Float): List<String> {
        if (value.isBlank()) return listOf("—")
        val result = mutableListOf<String>()
        var line = StringBuilder()
        value.replace('\n', ' ').trim().split(Regex("\\s+")).forEach { word ->
            val candidate = if (line.isEmpty()) word else "$line $word"
            if (paint.measureText(candidate) <= maxWidth || line.isEmpty()) {
                line = StringBuilder(candidate)
            } else {
                result.add(line.toString())
                line = StringBuilder(word)
            }
        }
        if (line.isNotEmpty()) result.add(line.toString())
        return result
    }

    private fun csv(value: String): String = "\"${value.replace("\"", "\"\"")}\""
}
