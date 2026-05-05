package com.productsave.mobile.ui.common

import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

object Formatters {

    fun timestamp(raw: String?): String {
        if (raw.isNullOrBlank()) return "—"
        return runCatching {
            val instant = Instant.parse(raw)
            val ldt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            "%02d.%02d.%04d %02d:%02d".format(
                ldt.dayOfMonth, ldt.monthNumber, ldt.year,
                ldt.hour, ldt.minute
            )
        }.getOrDefault(raw)
    }

    fun date(raw: String?): String {
        if (raw.isNullOrBlank()) return "—"
        return runCatching {
            val instant = Instant.parse(raw)
            val ldt = instant.toLocalDateTime(TimeZone.currentSystemDefault())
            "%02d.%02d.%04d".format(ldt.dayOfMonth, ldt.monthNumber, ldt.year)
        }.getOrDefault(raw)
    }

    fun temperature(value: Double?): String =
        value?.let { "%.1f °C".format(it) } ?: "—"

    fun humidity(value: Double?): String =
        value?.let { "%.1f %%".format(it) } ?: "—"

    fun light(value: Boolean?): String = when (value) {
        true -> "Увімкнено"
        false -> "Вимкнено"
        null -> "—"
    }
}
