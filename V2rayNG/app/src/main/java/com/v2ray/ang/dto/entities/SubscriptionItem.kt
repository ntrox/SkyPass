package com.v2ray.ang.dto.entities

import java.net.URI

internal const val UnnamedImportedSubscription = "import sub"

data class SubscriptionItem(
    var remarks: String = "",
    var url: String = "",
    var enabled: Boolean = true,
    val addedTime: Long = System.currentTimeMillis(),
    var lastUpdated: Long = -1,
    var autoUpdate: Boolean = false,
    var updateInterval: Long = 1440, // in minutes, default to 24 hours
    var prevProfile: String? = null,
    var nextProfile: String? = null,
    var filter: String? = null,
    var allowInsecureUrl: Boolean = false,
    var userAgent: String? = null,
    var requestHeaders: String? = null,
    var usageInfo: SubscriptionUsageInfo? = null,
) {
    /** A local name takes precedence over the title advertised by the subscription. */
    internal fun tabTitle(): String? = remarks.trim().takeIf { it.isNotEmpty() && it != UnnamedImportedSubscription }
        ?: usageInfo?.title?.trim()?.takeIf { it.isNotEmpty() }
        ?: runCatching { URI(url).host }.getOrNull()?.takeIf { it.isNotEmpty() }
}

