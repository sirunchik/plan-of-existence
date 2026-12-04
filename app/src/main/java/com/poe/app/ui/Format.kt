package com.poe.app.ui

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun formatRub(value: Double): String {
    val v = value.roundToInt()
    val grouped = "%,d".format(Locale("ru", "RU"), v).replace(',', ' ')
    return "$grouped ₽"
}

fun formatDate(iso: String): String = try {
    val parts = iso.split("-")
    "${parts[2]}.${parts[1]}.${parts[0]}"
} catch (e: Exception) {
    iso
}

fun formatDayHeader(iso: String): String {
    val locale = Locale("ru", "RU")
    return try {
        val date = java.time.LocalDate.parse(iso)
        val dow = date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, locale)
            .replaceFirstChar { it.uppercase() }
        val month = date.month.getDisplayName(java.time.format.TextStyle.SHORT, locale)
        "$dow, ${date.dayOfMonth} $month"
    } catch (e: Exception) {
        iso
    }
}

fun formatTimestamp(millis: Long): String =
    SimpleDateFormat("dd.MM.yyyy HH:mm", Locale("ru", "RU")).format(Date(millis))

fun formatGrams(g: Double): String =
    if (g >= 1000) "%.1f кг".format(Locale("ru", "RU"), g / 1000).replace(".0 ", " ")
    else "${g.roundToInt()} г"
