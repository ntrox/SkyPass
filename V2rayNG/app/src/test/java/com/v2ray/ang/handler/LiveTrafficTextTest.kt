package com.v2ray.ang.handler

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.Locale

class LiveTrafficTextTest {
    @Test
    fun showsDownloadRateEvenWhenCountryIsUnknown() {
        assertEquals("🇩🇪 0B", liveStatusText("🇩🇪", 0L, Locale.US))
        assertEquals("250B", liveStatusText(null, 250L, Locale.US))
        assertEquals("🇩🇪 2.4M", liveStatusText("🇩🇪", 2_400_000L, Locale.US))
        assertEquals("12K", liveStatusText(null, 12_345L, Locale.US))
        assertEquals("1G", liveStatusText(null, 1_000_000_000L, Locale.US))
    }

    @Test
    fun localizesTheDecimalMarkAndDoesNotInventAMissingSample() {
        assertEquals("🇩🇪 2,4M", liveStatusText("🇩🇪", 2_400_000L, Locale.GERMANY))
        assertEquals("🇩🇪", liveStatusText("🇩🇪", null, Locale.US))
        assertNull(liveStatusText(null, null, Locale.US))
    }
}
