package com.v2ray.ang.ui.main

import android.view.Surface
import com.v2ray.ang.dto.entities.SubscriptionItem
import com.v2ray.ang.dto.entities.SubscriptionUsageInfo
import com.v2ray.ang.ui.mobile.main.component.indigoSwipeCompleted
import com.v2ray.ang.ui.mobile.main.component.indigoTiltOffset
import com.v2ray.ang.util.JsonUtil
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IndigoInteractionTest {
    @Test
    fun importedSubscriptionTitleUsesProviderMetadataAndKeepsLocalNames() {
        val saved = """{"remarks":"import sub","url":"https://example.com/sub/opaque-id","usageInfo":{"title":"Provider title"}}"""
        val subscription = requireNotNull(JsonUtil.fromJson(saved, SubscriptionItem::class.java))
        assertEquals("Provider title", subscription.tabTitle())
        assertEquals("Renamed", subscription.copy(remarks = "Renamed").tabTitle())
        assertEquals("example.com", subscription.copy(usageInfo = SubscriptionUsageInfo()).tabTitle())
    }

    @Test
    fun swipeRequiresEnoughTravelInTheOpeningOrClosingDirection() {
        assertTrue(indigoSwipeCompleted(-65f, 64f, open = true))
        assertFalse(indigoSwipeCompleted(65f, 64f, open = true))
        assertTrue(indigoSwipeCompleted(65f, 64f, open = false))
        assertFalse(indigoSwipeCompleted(63f, 64f, open = false))
    }

    @Test
    fun parallaxProjectsOntoTheScreenAndClampsLargeTilts() {
        val neutral = floatArrayOf(1f, 0f, 0f, 0f, 1f, 0f, 0f, 0f, 1f)
        val tilted = floatArrayOf(.8f, 0f, .6f, 0f, 1f, 0f, -.6f, 0f, .8f)
        val portrait = indigoTiltOffset(neutral, tilted, Surface.ROTATION_0)
        val landscape = indigoTiltOffset(neutral, tilted, Surface.ROTATION_90)
        assertEquals(1f, portrait.x, .001f)
        assertEquals(0f, portrait.y, .001f)
        assertEquals(0f, landscape.x, .001f)
        assertEquals(1f, landscape.y, .001f)
    }
}
