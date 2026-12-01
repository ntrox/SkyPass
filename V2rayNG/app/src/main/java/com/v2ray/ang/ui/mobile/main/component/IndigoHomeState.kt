package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.ui.graphics.ImageBitmap

import com.v2ray.ang.AppConfig
import com.v2ray.ang.dto.GroupMapItem

internal data class IndigoArtwork(
    val waveOff: ImageBitmap,
    val waveOn: ImageBitmap,
    val glassOff: ImageBitmap,
    val glassOn: ImageBitmap,
    val bolt: ImageBitmap,
    val dots: ImageBitmap,
)

internal fun GroupMapItem.indigoTabTitle(): String = remarks

internal data class IndigoHomeState(
    val groups: List<GroupMapItem> = emptyList(),
    val groupId: String? = null,
    val current: ServerRowUiModel? = null,
    val matches: List<ServerRowUiModel> = emptyList(),
    val loading: Boolean = true,
)

internal fun projectIndigoHome(
    groups: List<GroupMapItem>,
    contents: List<ServerGroupUiState>,
    selectedGroupId: String,
    selectedGuid: String?,
    query: String,
): IndigoHomeState {
    val byId = groups.map { it.id }.zip(contents).toMap()
    val tabs = groups.filter { group ->
        group.id.isNotEmpty() && (group.id != AppConfig.DEFAULT_SUBSCRIPTION_ID ||
            byId[group.id]?.rows?.isNotEmpty() == true)
    }
    val group = tabs.find { it.id == selectedGroupId } ?: tabs.firstOrNull()
    val visible = byId[group?.id]?.rows.orEmpty()
    val selected = selectedGuid?.let { guid ->
        contents.firstNotNullOfOrNull { state -> state.rows.find { it.guid == guid } }
    }
    val ready = contents.all { it.loaded }
    val current = selected ?: if (selectedGuid == null || ready) {
        visible.firstOrNull() ?: contents.firstNotNullOfOrNull { it.rows.firstOrNull() }
    } else null
    val term = query.trim()
    return IndigoHomeState(
        groups = tabs,
        groupId = group?.id,
        current = current,
        matches = if (term.isEmpty()) visible else visible.filter { it.remarks.contains(term, ignoreCase = true) },
        loading = !ready,
    )
}

private val countryFlag = Regex("[\\x{1F1E6}-\\x{1F1FF}]{2}")

internal fun flagInServerName(name: String): String? = countryFlag.find(name)?.value ?: when {
    name.contains("Нидерланд", ignoreCase = true) || name.contains("Netherlands", ignoreCase = true) -> "🇳🇱"
    else -> null
}
