package com.v2ray.ang.fmt

import com.v2ray.ang.enums.EConfigType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class CustomProtocolTest {
    @Test
    fun identifiesSingleProxyProtocolAlongsideDirectAndBlockOutbounds() {
        val raw = """{"outbounds":[{"protocol":"freedom"},{"protocol":"vless"},{"protocol":"VLESS"},{"protocol":"blackhole"}]}"""
        assertEquals(EConfigType.VLESS, CustomFmt.resolveProtocol(raw, EConfigType.CUSTOM))
    }

    @Test
    fun preservesFallbackForMixedOrUnrecognizedProxyProtocols() {
        val mixed = """{"outbounds":[{"protocol":"vless"},{"protocol":"trojan"}]}"""
        val unknown = """{"outbounds":[{"protocol":"unrecognized"}]}"""
        val invalidShape = """{"outbounds":[{"protocol":42}]}"""
        assertNull(CustomFmt.resolveProtocol(mixed, EConfigType.CUSTOM))
        assertNull(CustomFmt.resolveProtocol(unknown, EConfigType.CUSTOM))
        assertNull(CustomFmt.resolveProtocol(invalidShape, EConfigType.CUSTOM))
    }

    @Test
    fun identifiesProtocolInStandaloneOutbound() {
        val raw = """{"protocol":"shadowsocks"}"""
        assertEquals(EConfigType.SHADOWSOCKS, CustomFmt.resolveProtocol(raw, EConfigType.CUSTOM_OUTBOUND))
    }
}
