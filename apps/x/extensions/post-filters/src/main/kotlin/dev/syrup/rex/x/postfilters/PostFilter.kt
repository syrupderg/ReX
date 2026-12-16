// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.postfilters

import dev.syrup.rex.bundle.descendants
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.GraphqlRewriter
import org.json.JSONArray
import org.json.JSONObject

private val LISTS = listOf("entries", "items")

/** Drops timeline entries and conversation items whose post [hides] picks, except the post a conversation opens on. */
internal abstract class PostFilter : GraphqlRewriter {
    /** Whether [response] can hold a post to hide. Runs before the response is parsed. */
    protected open fun mayHide(response: GraphqlResponse): Boolean = true

    /** [result] is the post an entry draws, as X returns it: a post with visibility results is wrapped, see [post]. */
    protected abstract fun hides(result: JSONObject): Boolean

    override fun rewrite(response: GraphqlResponse): Boolean {
        if (!mayHide(response)) return false
        val opened = response.variables?.optString("postId").orEmpty()
        val lists = response.json.descendants().flatMap { node -> LISTS.mapNotNull(node::optJSONArray) }.toList()
        return lists.map { it.removeHidden(opened) }.any { it }
    }

    private fun JSONArray.removeHidden(opened: String): Boolean {
        val hidden = (length() - 1 downTo 0).filter { index ->
            val result = optJSONObject(index)?.drawnResult() ?: return@filter false
            result.post.optString("rest_id") != opened && hides(result)
        }
        hidden.forEach(::remove)
        return hidden.isNotEmpty()
    }

    /** The result of the post an entry or item draws: a repost draws the reposted post. */
    private fun JSONObject.drawnResult(): JSONObject? {
        val content = optJSONObject("content")?.optJSONObject("content") ?: optJSONObject("item")?.optJSONObject("content")
        val result = content?.optJSONObject("tweet_results")?.optJSONObject("result") ?: return null
        return result.post.optJSONObject("legacy")?.optJSONObject("repostedStatusResults")?.optJSONObject("result") ?: result
    }
}

/** A post with visibility results is wrapped, under `tweet`. */
internal val JSONObject.post: JSONObject
    get() = optJSONObject("tweet") ?: this

internal val JSONObject.author: JSONObject?
    get() = post.optJSONObject("core")?.optJSONObject("user_results")?.optJSONObject("result")

/** A profile and the bookmarks are lists someone opened for what they hold, so filters by taste leave them whole. */
internal val GraphqlResponse.isFeed: Boolean
    get() = !operation.startsWith("UserProfile") && !operation.startsWith("Bookmark")
