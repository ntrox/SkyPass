package com.v2ray.ang.core

import java.io.File
import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir

class XudpKeyTest {
    @Test
    fun preservesValidKeysAndRepairsPartialWrites(@TempDir dir: File) {
        File(dir, "xudp.key").writeBytes(byteArrayOf(1, 2))
        val first = XudpKey.load(dir)
        assertEquals(32, first.size)
        assertArrayEquals(first, XudpKey.load(dir))
        val other = File(dir, "other").apply { mkdir() }
        assertFalse(first.contentEquals(XudpKey.load(other)))
    }
}
