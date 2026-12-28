package com.horizon.aiworkstation

import java.net.InetAddress
import java.net.URL
import java.nio.charset.Charset
import java.nio.charset.StandardCharsets

/**
 * Deterministic network-safety and response-decoding helpers.
 * DNS validation is a preflight check; HttpURLConnection resolves the hostname again
 * when connecting, so DNS rebinding is narrowed but not cryptographically prevented.
 */
internal fun isPublicNetworkUrl(
    value: String,
    resolveHost: (String) -> Array<InetAddress> = { host -> InetAddress.getAllByName(host) }
): Boolean {
    return try {
        if (value.length > 2048) return false
        val url = URL(value)
        val scheme = url.protocol.lowercase()
        val host = url.host.lowercase().trimEnd('.').removePrefix("[").removeSuffix("]")
        if (scheme != "http" && scheme != "https") return false
        if (host.isBlank() || url.userInfo != null || host.contains("%")) return false
        if (host == "localhost" || host.endsWith(".localhost") || host.endsWith(".local")) return false
        val addresses = resolveHost(host)
        addresses.isNotEmpty() && addresses.all { isPublicNetworkAddress(it) }
    } catch (_: Exception) {
        false
    }
}

internal fun safePublicRedirectTarget(
    baseUrl: String,
    location: String,
    resolveHost: (String) -> Array<InetAddress> = { host -> InetAddress.getAllByName(host) }
): String? {
    return try {
        if (location.isBlank() || location.length > 2048) return null
        val target = URL(URL(baseUrl), location)
        target.toExternalForm().takeIf { isPublicNetworkUrl(it, resolveHost) }
    } catch (_: Exception) {
        null
    }
}

/** Reject special-use destinations instead of relying only on textual host matching. */
internal fun isPublicNetworkAddress(address: InetAddress): Boolean {
    if (address.isAnyLocalAddress || address.isLoopbackAddress ||
        address.isLinkLocalAddress || address.isSiteLocalAddress ||
        address.isMulticastAddress
    ) return false
    val bytes = address.address
    if (bytes.size == 4) {
        val a = bytes[0].toInt() and 0xFF
        val b = bytes[1].toInt() and 0xFF
        val c = bytes[2].toInt() and 0xFF
        return when {
            a == 0 || a == 10 || a == 127 || a >= 224 -> false
            a == 100 && b in 64..127 -> false
            a == 169 && b == 254 -> false
            a == 172 && b in 16..31 -> false
            a == 192 && b == 0 -> false
            a == 192 && b == 2 -> false
            a == 192 && b == 88 && c == 99 -> false
            a == 192 && b == 168 -> false
            a == 198 && (b == 18 || b == 19) -> false
            a == 198 && b == 51 && c == 100 -> false
            a == 203 && b == 0 && c == 113 -> false
            else -> true
        }
    }
    if (bytes.size == 16) {
        val first = bytes[0].toInt() and 0xFF
        val second = bytes[1].toInt() and 0xFF
        if ((first and 0xE0) != 0x20) return false // only global-unicast 2000::/3
        if (first == 0x20 && second == 0x01 &&
            (bytes[2].toInt() and 0xFF) == 0x00 &&
            (bytes[3].toInt() and 0xFF) == 0x00
        ) return false // Teredo
        if (first == 0x20 && second == 0x01 &&
            (bytes[2].toInt() and 0xFF) == 0x0D &&
            (bytes[3].toInt() and 0xFF) == 0xB8
        ) return false // documentation
        if (first == 0x20 && second == 0x02) return false // 6to4
        if (first == 0x3F && second == 0xFF) return false // documentation
        if (first == 0x20 && second == 0x01 &&
            (bytes[2].toInt() and 0xFF) == 0x00 &&
            (bytes[3].toInt() and 0xFF) in 0x10..0x2F
        ) return false // ORCHID / benchmarking allocations
        return true
    }
    return false
}

internal fun decodeWebResponse(bytes: ByteArray, contentType: String): String {
    val sample = String(bytes, 0, minOf(bytes.size, 4096), StandardCharsets.ISO_8859_1)
    val headerCharset = Regex("(?i)charset\\s*=\\s*[\"']?([^;\"'\\s]+)")
        .find(contentType)?.groupValues?.getOrNull(1)
    val metaCharset = Regex("(?is)<meta[^>]+charset\\s*=\\s*[\"']?([^\\s\"'/>;]+)")
        .find(sample)?.groupValues?.getOrNull(1)
    val httpEquivCharset = Regex("(?is)<meta[^>]+content=[\"'][^\"']*charset\\s*=\\s*([^;\\s\"']+)")
        .find(sample)?.groupValues?.getOrNull(1)
    val charsetName = headerCharset ?: metaCharset ?: httpEquivCharset ?: "UTF-8"
    val charset = try { Charset.forName(charsetName) } catch (_: Exception) { StandardCharsets.UTF_8 }
    return String(bytes, charset)
}

internal fun removeUnsafeHtmlMarkup(source: String): String {
    return source
        .replace(Regex("(?is)<(script|style|noscript|svg|iframe)[^>]*>.*?</\\1>"), " ")
        .replace(Regex("(?is)</?form\\b[^>]*>"), " ")
        .replace(Regex("(?is)<!--.*?-->"), " ")
}
