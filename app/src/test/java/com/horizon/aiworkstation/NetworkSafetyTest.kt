package com.horizon.aiworkstation

import java.net.InetAddress
import java.nio.charset.Charset
import org.junit.Assert.*
import org.junit.Test

class NetworkSafetyTest {
    private fun ip(value: String) = InetAddress.getByName(value)

    @Test fun blocksPrivateAndSpecialIpv4Addresses() {
        val blocked = listOf(
            "0.0.0.1", "10.1.2.3", "100.64.0.1", "127.0.0.1",
            "169.254.1.1", "172.16.0.1", "172.31.255.254",
            "192.0.0.1", "192.0.2.10", "192.168.1.1",
            "198.18.0.1", "198.19.255.255", "198.51.100.4",
            "203.0.113.8", "224.0.0.1", "240.0.0.1"
        )
        blocked.forEach { assertFalse("Expected $it to be rejected", isPublicNetworkAddress(ip(it))) }
    }

    @Test fun permitsPublicIpv4Addresses() {
        listOf("1.1.1.1", "8.8.8.8", "93.184.216.34").forEach {
            assertTrue("Expected $it to be public", isPublicNetworkAddress(ip(it)))
        }
    }

    @Test fun blocksSpecialIpv6AddressesAndAllowsGlobalUnicast() {
        listOf("::", "::1", "fc00::1", "fd12::1", "fe80::1",
            "2001:db8::1", "2002::1", "2001:0::1", "::ffff:127.0.0.1",
            "64:ff9b::a00:1"
        ).forEach { assertFalse("Expected $it to be rejected", isPublicNetworkAddress(ip(it))) }
        assertTrue(isPublicNetworkAddress(ip("2606:4700:4700::1111")))
    }

    @Test fun rejectsDnsNamesThatResolveToPrivateAddresses() {
        val resolver: (String) -> Array<InetAddress> = { arrayOf(ip("192.168.1.4")) }
        assertFalse(isPublicNetworkUrl("https://example.test/page", resolver))
    }

    @Test fun rejectsMixedPublicAndPrivateDnsAnswers() {
        val resolver: (String) -> Array<InetAddress> = {
            arrayOf(ip("93.184.216.34"), ip("10.0.0.8"))
        }
        assertFalse(isPublicNetworkUrl("https://example.test/", resolver))
    }

    @Test fun blocksNonHttpSchemesAndCredentials() {
        val resolver: (String) -> Array<InetAddress> = { arrayOf(ip("93.184.216.34")) }
        assertFalse(isPublicNetworkUrl("file:///etc/passwd", resolver))
        assertFalse(isPublicNetworkUrl("javascript:alert(1)", resolver))
        assertFalse(isPublicNetworkUrl("https://user:pass@example.test/", resolver))
    }

    @Test fun validatesRedirectTargetsBeforeUse() {
        val resolver: (String) -> Array<InetAddress> = { arrayOf(ip("93.184.216.34")) }
        assertEquals("https://example.test/next",
            safePublicRedirectTarget("https://example.test/a/page", "../next", resolver))
        assertNull(safePublicRedirectTarget("https://example.test/a",
            "http://127.0.0.1/admin", { arrayOf(ip("127.0.0.1")) }))
        assertNull(safePublicRedirectTarget("https://example.test/a", "file:///etc/passwd", resolver))
    }

    @Test fun decodesGbkFromHttpHeader() {
        val expected = "中文网页内容"
        val bytes = expected.toByteArray(Charset.forName("GBK"))
        assertEquals(expected, decodeWebResponse(bytes, "text/html; charset=GBK"))
    }

    @Test fun detectsGbkFromHtmlMetaTag() {
        val expected = "<html><head><meta charset=\"GBK\"></head><body>中文内容</body></html>"
        val bytes = expected.toByteArray(Charset.forName("GBK"))
        assertEquals(expected, decodeWebResponse(bytes, "text/html"))
    }

    @Test fun keepsFormTextAndRemovesScriptMarkup() {
        val html = "<form><label>账户姓名</label><input value='abc'></form><script>alert('x')</script>"
        val cleaned = removeUnsafeHtmlMarkup(html)
        assertTrue(cleaned.contains("账户姓名"))
        assertTrue(cleaned.contains("input value"))
        assertFalse(cleaned.contains("<script"))
    }
}
