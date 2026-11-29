package com.v2ray.ang.core

import com.v2ray.ang.dto.V2rayConfig.OutboundBean

internal object IpResolveOutbounds {
    const val TAG_PREFIX = "ilyng-ip-resolve-"

    fun build(original: OutboundBean, addresses: List<String>): List<OutboundBean> {
        val stream = original.streamSettings ?: return emptyList()
        val tls = stream.tlsSettings ?: return emptyList()
        val ws = stream.wsSettings ?: return emptyList()
        val destination = original.settings ?: return emptyList()
        val originalAddress = destination.address as? String ?: return emptyList()
        return addresses.mapIndexed { index, address ->
            original.copy(
                tag = "$TAG_PREFIX${index + 1}",
                settings = destination.copy(address = address),
                streamSettings = stream.copy(
                    tlsSettings = tls.copy(serverName = tls.serverName?.takeUnless { it.isBlank() } ?: originalAddress),
                    wsSettings = ws.copy(host = ws.host?.takeUnless { it.isBlank() } ?: originalAddress),
                ),
                mux = original.mux?.copy(enabled = false),
            )
        }
    }
}
