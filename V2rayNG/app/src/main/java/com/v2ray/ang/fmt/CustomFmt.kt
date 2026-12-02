package com.v2ray.ang.fmt

import com.google.gson.JsonObject
import com.v2ray.ang.dto.V2rayConfig
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.extension.isComplexType
import com.v2ray.ang.util.JsonUtil

object CustomFmt : FmtBase() {
    /** A configuration with more than one proxy protocol keeps its custom label. */
    internal fun resolveProtocol(raw: String, type: EConfigType): EConfigType? {
        val config = JsonUtil.fromJson(raw, JsonObject::class.java) ?: return null
        val outbounds = if (type == EConfigType.CUSTOM_OUTBOUND) {
            listOf(config)
        } else {
            config.get("outbounds")?.takeIf { it.isJsonArray }?.asJsonArray ?: return null
        }
        val protocols = outbounds.map { outbound ->
            val protocol = outbound.takeIf { it.isJsonObject }?.asJsonObject?.get("protocol")
            protocol?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                ?.asString?.lowercase() ?: return null
        }.distinct()
        val proxyProtocol = protocols.singleOrNull { it !in setOf("freedom", "blackhole", "dns") } ?: return null
        return EConfigType.entries.firstOrNull { !it.isComplexType() && it.name.equals(proxyProtocol, ignoreCase = true) }
    }

    /**
     * Parses a JSON string into a ProfileItem object.
     *
     * @param str the JSON string to parse
     * @return the parsed ProfileItem object, or null if parsing fails
     */
    fun parse(str: String): ProfileItem {
        val config = ProfileItem.create(EConfigType.CUSTOM)

        val fullConfig = JsonUtil.fromJson(str, V2rayConfig::class.java)
        val outbound = fullConfig?.getProxyOutbound()

        config.remarks = fullConfig?.remarks ?: System.currentTimeMillis().toString()
        config.server = outbound?.getServerAddress()
        config.serverPort = outbound?.getServerPort()?.toString()

        return config
    }
}
