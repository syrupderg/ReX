// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("PostButtons")

package dev.syrup.rex.x.postactions

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings

private val ACTIONS =
    mapOf(
        XSettings.hideReplyButton to setOf("Reply"),
        XSettings.hideRepostButton to setOf("Retweet", "UndoRetweet"),
        XSettings.hideLikeButton to setOf("Favorite", "Unfavorite"),
        XSettings.hideDislikeButton to setOf("Dislike", "UndoDislike"),
        XSettings.hideBookmarkButton to setOf("AddToBookmarks", "RemoveFromBookmarks"),
        XSettings.hideShareButton to setOf("Share", "TwitterShare"),
    )

/** The buttons under a post that stay. Each is a data class, whose toString starts with its action. */
@Export
fun visible(buttons: Iterable<*>): Iterable<*> {
    val hidden = ACTIONS.hidden()
    return if (hidden.isEmpty()) buttons else buttons.filterNot { it.toString().substringAfter("actionType=").substringBefore(',') in hidden }
}
