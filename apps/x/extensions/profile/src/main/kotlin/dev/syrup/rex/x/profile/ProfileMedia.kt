// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("ProfileMedia")

package dev.syrup.rex.x.profile

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings

@Export
fun initialSubTab(subTabs: List<Enum<*>>, initial: Enum<*>): Enum<*> {
    val chosen = XSettings.defaultMediaTab.value
    return subTabs.firstOrNull { it.name.equals(chosen, ignoreCase = true) } ?: initial
}

private const val MEDIA = "Media"

// The profile list that loads photos and videos together (USER_PROFILE_MEDIA) in X 12.48.1.
private const val MEDIA_LIST: Byte = 0x15

private fun Enum<*>.sibling(name: String): Enum<*> = javaClass.enumConstants!!.first { it.name == name }

/** X's own pair: the Videos tab with Photos grouped under it. A tab that only shows Live is left alone. */
private fun isMediaTab(type: Enum<*>, grouped: List<Any?>): Boolean =
    XSettings.combineMediaTab.value && type.name == "Videos" && grouped.singleOrNull() == type.sibling("Photos")

@Export
fun grouped(type: Enum<*>, grouped: List<Any?>): List<Any?> =
    if (isMediaTab(type, grouped)) listOf(type.sibling("Photos"), type) else grouped

/** Runs after [grouped], which leaves the Videos tab holding itself. */
@Export
fun mainType(type: Enum<*>, grouped: List<Any?>): Enum<*> =
    if (type.name == "Videos" && type in grouped) type.sibling(MEDIA) else type

@Export
fun cases(cases: IntArray, type: Enum<*>): IntArray =
    if (type.name != MEDIA) cases else cases.copyOf().also { it[type.ordinal] = it[type.sibling("Live").ordinal] }

@Export
fun listKind(kind: Byte, type: Enum<*>): Byte = if (type.name == MEDIA) MEDIA_LIST else kind

// Stands in for the label of the row that would show both. It is never drawn.
private const val HIDDEN_ROW = "reseam:media"

private val pair = setOf("Photos", "Videos")
private val pairLabels = mutableSetOf<String>()

@Export
fun rowLabel(type: Enum<*>, label: String): String {
    if (type.name in pair) pairLabels += label
    return if (type.name == MEDIA) HIDDEN_ROW else label
}

@Export
fun hidden(label: String?): Boolean = label == HIDDEN_ROW

/** Media is always the first row, so both its halves are ticked while that row is the selected one. */
@Export
fun ticked(label: String?, selected: Int, ticked: Boolean): Boolean =
    ticked || (selected == 0 && XSettings.combineMediaTab.value && label in pairLabels)

/** Ticks or unticks [tapped]. The last tick stays, as there would be nothing left to show. */
@Export
fun chosen(tapped: Enum<*>, shown: Enum<*>): Enum<*> {
    if (!XSettings.combineMediaTab.value || tapped.name !in pair) return tapped
    val other = tapped.sibling((pair - tapped.name).single())
    return when (shown.name) {
        MEDIA -> other
        other.name -> tapped.sibling(MEDIA)
        else -> tapped
    }
}
