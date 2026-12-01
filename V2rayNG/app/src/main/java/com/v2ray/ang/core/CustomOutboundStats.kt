package com.v2ray.ang.core

import com.google.gson.JsonNull
import com.google.gson.JsonObject

internal fun enableCustomOutboundStats(config: JsonObject) {
    if (config.get("stats") == null || config.get("stats") == JsonNull.INSTANCE) {
        config.add("stats", JsonObject())
    }

    val policy = config.objectOrCreate("policy") ?: return
    val system = policy.objectOrCreate("system") ?: return
    system.addProperty("statsOutboundUplink", true)
    system.addProperty("statsOutboundDownlink", true)
}

private fun JsonObject.objectOrCreate(key: String): JsonObject? {
    val value = get(key)
    if (value == null || value.isJsonNull) return JsonObject().also { add(key, it) }
    return value.takeIf { it.isJsonObject }?.asJsonObject
}
