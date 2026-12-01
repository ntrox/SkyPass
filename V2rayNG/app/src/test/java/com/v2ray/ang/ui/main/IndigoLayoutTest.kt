package com.v2ray.ang.ui.main

import androidx.compose.ui.unit.dp
import com.v2ray.ang.ui.mobile.main.component.indigoLayout
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IndigoLayoutTest {
    @Test
    fun compactAndFoldLayoutsMatchTheirReferenceFrames() {
        val compact = indigoLayout(375.dp, 812.dp)
        assertFalse(compact.wide)
        assertEquals(375.dp, compact.sheetWidth)
        assertEquals(32.dp, compact.brandInset)
        assertEquals(1f, compact.artScale)

        val fold = indigoLayout(813.dp, 812.dp)
        assertTrue(fold.wide)
        assertEquals(601.dp, fold.sheetWidth)
        assertEquals(60.dp, fold.brandInset)
        assertEquals(1f, fold.artScale)
    }

    @Test
    fun resizedWindowsKeepThePanelOnScreenAndTheButtonProportional() {
        assertFalse(indigoLayout(599.dp, 812.dp).wide)
        assertEquals(552.dp, indigoLayout(600.dp, 812.dp).sheetWidth)
        assertEquals(.5f, indigoLayout(700.dp, 406.dp).artScale)
        assertTrue(indigoLayout(280.dp, 812.dp).artScale < 1f)
    }
}
