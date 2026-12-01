package com.v2ray.ang.handler

import java.text.NumberFormat
import java.util.Locale

internal fun liveStatusText(flag: String?, bytesPerSecond: Long?, locale: Locale = Locale.getDefault()): String? {
    if (bytesPerSecond == null) return flag

    val speed = bytesPerSecond.coerceAtLeast(0)
    val (divisor, suffix) = when {
        speed >= 1_000_000_000 -> 1_000_000_000.0 to "G"
        speed >= 1_000_000 -> 1_000_000.0 to "M"
        speed >= 1_000 -> 1_000.0 to "K"
        else -> 1.0 to "B"
    }
    val number = NumberFormat.getNumberInstance(locale).apply {
        isGroupingUsed = false
        maximumFractionDigits = if (divisor > 1 && speed < divisor * 10) 1 else 0
    }.format(speed / divisor)
    return if (flag == null) "$number$suffix" else "$flag $number$suffix"
}
