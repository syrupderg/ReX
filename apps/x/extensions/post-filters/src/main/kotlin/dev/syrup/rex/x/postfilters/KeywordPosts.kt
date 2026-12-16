// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("KeywordPosts")

package dev.syrup.rex.x.postfilters

import app.reseam.runtime.Export
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import org.json.JSONObject

@Export
fun hideKeywordPosts() {
    register(KeywordPostFilter)
}

private object KeywordPostFilter : PostFilter() {
    override val isEnabled: Boolean
        get() = XSettings.hiddenKeywords.value.isNotBlank()

    override fun mayHide(response: GraphqlResponse) = response.isFeed

    override fun hides(result: JSONObject): Boolean {
        val keywords = XSettings.hiddenKeywords.value.lines().map { it.trim() }.filter { it.isNotEmpty() }
        val quoted = result.post.optJSONObject("quotedPostResults")?.optJSONObject("result")
        val texts = listOfNotNull(result.text, quoted?.text)
        return keywords.any { keyword -> texts.any { it.containsWord(keyword) } }
    }

    private val JSONObject.text: String?
        get() {
            val note = post.optJSONObject("note_tweet")?.optJSONObject("note_tweet_results")?.optJSONObject("result")
            return note?.optString("text")?.ifEmpty { null } ?: post.optJSONObject("details")?.optString("full_text")
        }
}

/** Whether [word] stands in the text on its own, in any case: "art" is in "Art!" but not in "start". */
internal fun String.containsWord(word: String): Boolean {
    var start = indexOf(word, ignoreCase = true)
    while (start >= 0) {
        val end = start + word.length
        if (!continues(start) && !continues(end)) return true
        start = indexOf(word, start + 1, ignoreCase = true)
    }
    return false
}

/** Whether one word runs across [index]. Scripts written without spaces have no such words. */
private fun String.continues(index: Int): Boolean =
    index in 1 until length && this[index - 1].isSpacedLetter() && this[index].isSpacedLetter()

private val UNSPACED_SCRIPTS =
    setOf(
        Character.UnicodeScript.HAN,
        Character.UnicodeScript.HIRAGANA,
        Character.UnicodeScript.KATAKANA,
        Character.UnicodeScript.HANGUL,
        Character.UnicodeScript.THAI,
        Character.UnicodeScript.LAO,
        Character.UnicodeScript.KHMER,
        Character.UnicodeScript.MYANMAR,
    )

private fun Char.isSpacedLetter() = isLetterOrDigit() && Character.UnicodeScript.of(code) !in UNSPACED_SCRIPTS
