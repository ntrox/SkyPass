package com.v2ray.ang.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class ShareLinkLinesTest {
    @Test
    fun acceptsJsoncArraysWithoutDamagingUrls() {
        val links = listOf("vless://example#A", "ss://example#B")
        val body = """/* profiles */ ["vless://example#A", // second profile
            "ss://example#B"]"""
        assertEquals(links, AngConfigManager.shareLinkLines(body))
        assertEquals(links, AngConfigManager.shareLinkLines("  vless://example#A\r\n ss://example#B "))
    }

    @Test
    fun keepsNonLinkFormatsForTheirOwnParsers() {
        for (body in listOf("[Interface]", """[{"protocol":"vless"}]""", "[broken", "")) {
            assertEquals(listOf(body), AngConfigManager.shareLinkLines(body))
        }
        assertEquals(emptyList<String>(), AngConfigManager.shareLinkLines("[]"))
    }
}
