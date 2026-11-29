package com.v2ray.ang.handler

import com.v2ray.ang.dto.entities.ProfileItem
import com.v2ray.ang.enums.EConfigType
import com.v2ray.ang.util.Utils

internal object IpResolveSettings {
    const val SLOT_COUNT = 20

    fun supports(profile: ProfileItem?): Boolean =
        profile?.configType == EConfigType.VLESS && profile.network == "ws" && profile.security == "tls"

    fun slots(guid: String): List<String> {
        val saved = MmkvManager.decodeSettingsString(key(guid)).orEmpty().split('\n')
        return List(SLOT_COUNT) { index -> saved.getOrElse(index) { "" } }
    }

    fun save(guid: String, slots: List<String>): Boolean =
        MmkvManager.encodeSettings(key(guid), slots.joinToString("\n"))

    fun normalize(input: String): String? {
        val value = input.trim().removeSurrounding("[", "]").lowercase()
        if (value.isEmpty()) return ""
        if ('%' in value || !Utils.isPureIpAddress(value)) return null
        return value
    }

    private fun key(guid: String): String = "ilyng_ip_resolve_$guid"
}
