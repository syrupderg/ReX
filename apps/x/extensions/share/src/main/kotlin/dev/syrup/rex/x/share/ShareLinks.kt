// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ShareLinks")

package dev.syrup.rex.x.share

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings
import java.net.URI
import java.net.URISyntaxException
import java.util.Locale

private val xHosts =
    setOf("x.com", "www.x.com", "twitter.com", "www.twitter.com", "mobile.twitter.com")

private val postPath = Regex("^/[^/]+(/status/\\d+.*)$")

@Export
fun rewrite(link: String?): String? {
    if (link == null) return null
    val uri =
        try {
            URI(link.trim())
        } catch (_: URISyntaxException) {
            return link
        }
    val scheme = uri.scheme ?: return link
    val host = uri.host ?: return link
    val sharedPath = uri.rawPath ?: return link
    val isHttp = listOf("https", "http").any { scheme.equals(it, ignoreCase = true) }
    if (!isHttp || host.lowercase(Locale.ROOT) !in xHosts) return link
    // X finds a post by its ID alone, whatever the name before it.
    val path = if (XSettings.permanentLinks.value) sharedPath.replace(postPath, "/i$1") else sharedPath
    val provider = XSettings.shareLinkProvider.value.takeIf { it != "off" && "/status/" in path }
    // Shared trends are searches, whose query is the search itself.
    val clean = XSettings.removeShareTracking.value && path != "/search"
    return buildString {
        append(if (provider != null) "https://$provider" else "${uri.scheme}://${uri.rawAuthority}")
        append(path)
        if (!clean) {
            uri.rawQuery?.let { append('?').append(it) }
            uri.rawFragment?.let { append('#').append(it) }
        }
    }
}

/** The profile link that survives a username change, or null to keep X's own. */
@Export
fun permanentProfile(userId: Any?): String? {
    if (!XSettings.permanentLinks.value) return null
    val id = userId?.toString()?.takeIf { it.isNotEmpty() && it.all(Char::isDigit) } ?: return null
    return "https://x.com/i/user/$id"
}
