package com.v2ray.ang.dto.entities

import com.v2ray.ang.enums.EConfigType

data class ServersCache(
    val guid: String,
    val profile: ProfileItem,
    val testDelayMillis: Long = 0L,
    val protocol: EConfigType = profile.configType,
)
