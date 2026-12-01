package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal data class IndigoLayout(
    val wide: Boolean,
    val sheetWidth: Dp,
    val brandInset: Dp,
    val artScale: Float,
)

internal fun indigoLayout(width: Dp, height: Dp): IndigoLayout {
    val wide = width >= 600.dp
    return IndigoLayout(
        wide = wide,
        sheetWidth = if (wide) minOf(601.dp, width - 48.dp) else width,
        brandInset = if (wide) 60.dp else 32.dp,
        artScale = minOf(1f, width / 375.dp, height / 812.dp),
    )
}
