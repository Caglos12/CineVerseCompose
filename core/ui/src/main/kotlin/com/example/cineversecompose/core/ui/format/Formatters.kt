package com.example.cineversecompose.core.ui.format

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/** 135 → "2 h 15 min" */
fun formatRuntime(minutes: Int): String {
    val hours = minutes / 60
    val rest = minutes % 60
    return when {
        hours == 0 -> "$rest min"
        rest == 0 -> "$hours h"
        else -> "$hours h $rest min"
    }
}

/** "1974-11-11" → "11 de noviembre de 1974" (según el idioma del dispositivo). */
fun formatIsoDate(isoDate: String?): String? = isoDate
    ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    ?.format(DateTimeFormatter.ofLocalizedDate(FormatStyle.LONG).withLocale(Locale.getDefault()))
