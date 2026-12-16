// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("VerifiedPosts")

package dev.syrup.rex.x.postfilters

import app.reseam.runtime.Export
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import org.json.JSONObject

@Export
fun hideVerifiedPosts() {
    register(VerifiedPostFilter)
}

private object VerifiedPostFilter : PostFilter() {
    private val SEPARATORS = Regex("[\\s,]+")

    override val isEnabled: Boolean
        get() = XSettings.hidePremiumPosts.value || XSettings.hideBusinessPosts.value || XSettings.hideGovernmentPosts.value

    override fun mayHide(response: GraphqlResponse) = response.isFeed

    override fun hides(result: JSONObject): Boolean {
        val author = result.author ?: return false
        val verification = author.optJSONObject("verification") ?: return false
        val hidden = when (verification.optString("verified_type")) {
            "Business" -> XSettings.hideBusinessPosts.value
            "Government" -> XSettings.hideGovernmentPosts.value
            else -> verification.optBoolean("is_blue_verified") && XSettings.hidePremiumPosts.value
        }
        return hidden && !isKept(author.optJSONObject("core")?.optString("screen_name").orEmpty())
    }

    private fun isKept(username: String): Boolean =
        XSettings.verifiedAccountsToKeep.value.split(SEPARATORS).any { it.removePrefix("@").equals(username, ignoreCase = true) }
}
