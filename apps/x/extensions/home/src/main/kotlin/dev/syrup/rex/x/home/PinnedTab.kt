// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("PinnedTab")

package dev.syrup.rex.x.home

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings

/** X's own ID of a pinned list, topic or community tab, or null for another tab. */
@Export external fun key(tab: Any): String?

// Pinned tabs load after Home opens, so the last one waits here until it arrives or another tab is picked.
private var pending: String? = XSettings.lastPinnedTab.value.ifEmpty { null }

/** The place of the tab to reopen among the [tabs] X just loaded, or -1. */
@Export
fun toReopen(tabs: List<*>): Int {
    val wanted = pending ?: return -1
    val index = tabs.indexOfFirst { it != null && key(it) == wanted }
    if (index >= 0) pending = null
    return index
}

@Export
fun changing(index: Int, current: Int) {
    if (index != current) pending = null
}

@Export
fun opened(tab: Any) {
    if (pending != null) return
    val key = key(tab).orEmpty()
    if (XSettings.lastPinnedTab.value != key) XSettings.lastPinnedTab.value = key
}
