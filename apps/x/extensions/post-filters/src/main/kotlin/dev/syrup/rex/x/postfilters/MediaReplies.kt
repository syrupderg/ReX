// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("MediaReplies")

package dev.syrup.rex.x.postfilters

import app.reseam.runtime.Export
import dev.syrup.rex.bundle.descendants
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import java.lang.ref.WeakReference
import org.json.JSONArray
import org.json.JSONObject

@Export
fun hideMediaReplies() {
    register(MediaReplyFilter)
}

private object MediaReplyFilter : PostFilter() {
    private const val MAX_PAGES = 8
    private val LISTS = setOf("UserProfileMediaTimelineQuery", "UserProfilePhotosTimelineQuery", "UserProfileVideosTimelineQuery")

    override val isEnabled: Boolean
        get() = XSettings.hideMediaReplies.value != "off"

    override fun mayHide(response: GraphqlResponse) = response.operation in LISTS

    /** X takes a page without posts for the end of the list, so a page that was all replies gives way to the next one. */
    override fun rewrite(response: GraphqlResponse): Boolean {
        if (!super.rewrite(response)) return false
        repeat(MAX_PAGES) {
            val entries = response.entries ?: return true
            if (entries.objects().any { it.isDrawn }) return true
            val bottom = entries.objects().firstOrNull { it.cursorType == "Bottom" } ?: return true
            val next = response.page(bottom.getJSONObject("content").getString("value")) ?: return true
            val removed = super.rewrite(next)
            val added = next.entries?.objects()?.filter { it.cursorType != "Top" } ?: return true
            (entries.length() - 1 downTo 0).filter { entries.opt(it) === bottom }.forEach(entries::remove)
            added.forEach(entries::put)
            if (!removed) return true
        }
        return true
    }

    private val GraphqlResponse.entries: JSONArray?
        get() = json.descendants().firstNotNullOfOrNull { it.optJSONArray("entries") }

    private fun JSONArray.objects(): List<JSONObject> = (0 until length()).mapNotNull(::optJSONObject)

    private val JSONObject.cursorType: String?
        get() = optJSONObject("content")?.optString("cursor_type")?.ifEmpty { null }

    /** X leaves out cursors, and deleted posts, which come without a result. */
    private val JSONObject.isDrawn: Boolean
        get() {
            val post = optJSONObject("content")?.optJSONObject("content")?.optJSONObject("tweet_results")
            return cursorType == null && (post == null || post.has("result"))
        }

    /**
     * Only a reply names the post it answers: a post that merely starts with a mention has just the account.
     * A reply whose account X no longer names counts as one to someone else.
     */
    override fun hides(result: JSONObject): Boolean {
        val post = result.post
        if (post.optJSONObject("reply_to_results") == null) return false
        val author = result.author?.optString("rest_id").orEmpty()
        if (author in accountsWithReplies) return false
        return XSettings.hideMediaReplies.value == "all" || post.repliedTo != author
    }

    private val JSONObject.repliedTo: String?
        get() = optJSONObject("reply_to_user_results")?.let { user ->
            user.optJSONObject("result")?.optString("rest_id")?.ifEmpty { null } ?: user.optString("rest_id")
        }
}

private var accountsWithReplies: Set<String>
    get() = XSettings.accountsWithMediaReplies.value.split(',').filterTo(mutableSetOf()) { it.isNotEmpty() }
    set(accounts) {
        XSettings.accountsWithMediaReplies.value = accounts.joinToString(",")
    }

// Marks the profile menu's row, followed by the account's id. The label is looked up as the menu is drawn.
private const val ROW = "reseam:media-replies:"

// The rows X ends the menu with: mute, block and report.
private const val LAST_ROWS = 3

@Export external fun menuRow(mark: String, user: Any): Any

@Export external fun reload(list: Any)

@Export
fun withRepliesRow(rows: Array<Any?>, user: Any, userId: Long): Array<Any?> {
    if (!MediaReplyFilter.isEnabled) return rows
    val at = (rows.size - LAST_ROWS).coerceAtLeast(0)
    // Grown as a copy, since X's own array type has to stay.
    return rows.copyOf(rows.size + 1).also {
        rows.copyInto(it, at + 1, at)
        it[at] = menuRow(ROW + userId, user)
    }
}

@Export
fun rowLabel(text: String): String =
    when {
        !text.startsWith(ROW) -> text
        text.removePrefix(ROW) in accountsWithReplies -> XStrings.mediaRepliesHide
        else -> XStrings.mediaRepliesShow
    }

/** Switches the account [mark] names and loads its media again. Returns whether the tapped row was Reseam's. */
@Export
fun tapped(mark: String): Boolean {
    if (!mark.startsWith(ROW)) return false
    val user = mark.removePrefix(ROW)
    accountsWithReplies = accountsWithReplies.let { if (user in it) it - user else it + user }
    mediaLists.filter { it.user == user }.mapNotNull { it.list.get() }.forEach(::reload)
    return true
}

private class MediaList(val user: String, val list: WeakReference<Any>)

private val mediaTabs = setOf("Media", "Photos", "Videos")
private val mediaLists = mutableListOf<MediaList>()

/** Remembers a profile's loaded media list, so a tap in the menu can load it again. */
@Export
fun opened(list: Any, subTab: Enum<*>, userId: Long) {
    mediaLists.removeAll { it.list.get() == null }
    if (subTab.name in mediaTabs && mediaLists.none { it.list.get() === list }) {
        mediaLists += MediaList(userId.toString(), WeakReference(list))
    }
}
