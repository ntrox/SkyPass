package com.v2ray.ang.util

private val countryFlag = Regex("[\\x{1F1E6}-\\x{1F1FF}]{2}")

internal fun flagInServerName(name: String): String? = countryFlag.find(name)?.value ?: when {
    name.contains("Нидерланд", ignoreCase = true) || name.contains("Netherlands", ignoreCase = true) -> "🇳🇱"
    else -> null
}
