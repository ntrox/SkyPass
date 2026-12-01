package com.v2ray.ang.core

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class CustomOutboundStatsTest {
    @Test
    fun enablesCountersWithoutReplacingAnExistingPolicyOrRouting() {
        val config = JsonParser.parseString(
            """{"policy":{"levels":{"0":{"handshake":7}},"system":{"statsInboundDownlink":true}},"routing":{"rules":[]}}"""
        ).asJsonObject

        enableCustomOutboundStats(config)

        val policy = config.getAsJsonObject("policy")
        val system = policy.getAsJsonObject("system")
        assertTrue(config.get("stats").isJsonObject)
        assertTrue(system.get("statsOutboundUplink").asBoolean)
        assertTrue(system.get("statsOutboundDownlink").asBoolean)
        assertTrue(system.get("statsInboundDownlink").asBoolean)
        assertEquals(7, policy.getAsJsonObject("levels").getAsJsonObject("0").get("handshake").asInt)
        assertTrue(config.getAsJsonObject("routing").getAsJsonArray("rules").isEmpty)
    }

    @Test
    fun createsMissingStatsAndPolicy() {
        val config = JsonObject()
        enableCustomOutboundStats(config)
        val system = config.getAsJsonObject("policy").getAsJsonObject("system")
        assertTrue(config.get("stats").isJsonObject)
        assertTrue(system.get("statsOutboundDownlink").asBoolean)
    }
}
