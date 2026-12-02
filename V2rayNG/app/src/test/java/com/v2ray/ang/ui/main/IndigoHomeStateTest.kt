package com.v2ray.ang.ui.main

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.GroupMapItem
import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.ui.mobile.main.component.ServerGroupUiState
import com.v2ray.ang.ui.mobile.main.component.ServerRowUiModel
import com.v2ray.ang.util.flagInServerName
import com.v2ray.ang.ui.mobile.main.component.indigoDelayIsSlow
import com.v2ray.ang.ui.mobile.main.component.projectIndigoHome
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class IndigoHomeStateTest {
    private val groups = listOf(GroupMapItem(AppConfig.DEFAULT_SUBSCRIPTION_ID, "Default"),
        GroupMapItem("first", "First"), GroupMapItem("second", "Second"))
    private fun row(guid: String, name: String) = ServerRowUiModel(guid, ProfileItem(configType = EConfigType.VLESS),
        name, "", "VLESS", 0L, "")
    private val first = row("a", "🇳🇱 Amsterdam")
    private val second = row("b", "Paris")
    private val blank = ServerGroupUiState(loaded = true)
    private val loaded = listOf(blank, blank.copy(rows = listOf(first)), blank.copy(rows = listOf(second)))

    @Test fun browsingAndSearchingNeverChangeTheActiveServer() {
        val result = projectIndigoHome(groups, loaded, "second", first.guid, " PAR ")
        assertEquals(listOf("first", "second"), result.groups.map { it.id })
        assertEquals("second", result.groupId)
        assertEquals(first, result.current)
        assertEquals(listOf(second), result.matches)
        val missing = projectIndigoHome(groups, loaded, "second", first.guid, "absent")
        assertTrue(missing.matches.isEmpty())
        assertEquals(first, missing.current)
        assertFalse(result.loading)
    }

    @Test fun deletedSelectionFallsBackOnlyAfterAllGroupsLoad() {
        val pending = projectIndigoHome(groups, loaded.dropLast(1) + ServerGroupUiState(), "unknown", "deleted", "")
        assertTrue(pending.loading)
        assertNull(pending.current)
        val restored = projectIndigoHome(groups, loaded, "unknown", "deleted", "")
        assertEquals("first", restored.groupId)
        assertEquals(first, restored.current)
        assertEquals(first, projectIndigoHome(groups, loaded, "first", null, "  ").current)
    }

    @Test fun emptyOfflineAndManualProfilesRemainReachable() {
        val empty = projectIndigoHome(groups, List(3) { blank }, "first", null, "")
        assertNull(empty.current)
        assertTrue(empty.matches.isEmpty())
        val manual = projectIndigoHome(groups, listOf(blank.copy(rows = listOf(second)), blank, blank),
            AppConfig.DEFAULT_SUBSCRIPTION_ID, null, "")
        assertEquals(second, manual.current)
        assertEquals(AppConfig.DEFAULT_SUBSCRIPTION_ID, manual.groupId)
    }

    @Test fun slowDelaysUseTheWarningColour() {
        assertFalse(indigoDelayIsSlow(356L))
        assertFalse(indigoDelayIsSlow(999L))
        assertTrue(indigoDelayIsSlow(1_000L))
        assertTrue(indigoDelayIsSlow(1_356L))
    }

    @Test fun usesSuppliedFlagOrKnownCountryOnly() {
        assertEquals("🇫🇷", flagInServerName("🇫🇷 Paris"))
        assertEquals("🇳🇱", flagInServerName("Нидерланды через РФ"))
        assertEquals("🇳🇱", flagInServerName("netherlands"))
        assertNull(flagInServerName("Private home"))
    }
}
