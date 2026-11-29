package com.v2ray.ang.core

import com.v2ray.ang.dto.V2rayConfig.OutboundBean
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class IpResolveOutboundsTest {
    @Test
    fun changesOnlyDialAddressAndMux() {
        val original = OutboundBean(
            protocol = "vless",
            settings = OutboundBean.OutSettingsBean(address = "entry.example", port = 2083, id = "test-id"),
            streamSettings = OutboundBean.StreamSettingsBean(
                network = "ws",
                security = "tls",
                wsSettings = OutboundBean.StreamSettingsBean.WsSettingsBean(path = "/ws", host = "origin.example"),
                tlsSettings = OutboundBean.StreamSettingsBean.TlsSettingsBean(serverName = "origin.example"),
            ),
            mux = OutboundBean.MuxBean(true),
        )

        val paths = IpResolveOutbounds.build(original, listOf("192.0.2.1", "2001:db8::1"))

        assertEquals(listOf("192.0.2.1", "2001:db8::1"), paths.map { it.settings?.address })
        assertEquals("entry.example", original.settings?.address)
        assertTrue(original.mux!!.enabled)
        for (path in paths) {
            assertEquals(2083, path.settings?.port)
            assertEquals("test-id", path.settings?.id)
            assertEquals("origin.example", path.streamSettings?.tlsSettings?.serverName)
            assertEquals("origin.example", path.streamSettings?.wsSettings?.host)
            assertEquals("/ws", path.streamSettings?.wsSettings?.path)
            assertFalse(path.mux!!.enabled)
        }
    }
}
