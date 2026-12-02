package com.v2ray.ang.dto

data class GroupMapItem(
    var id: String,
    var remarks: String,
    val canRefresh: Boolean = false,
)
