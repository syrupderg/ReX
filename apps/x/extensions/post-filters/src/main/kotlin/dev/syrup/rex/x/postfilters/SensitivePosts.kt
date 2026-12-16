// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("SensitivePosts")

package dev.syrup.rex.x.postfilters

import app.reseam.runtime.Export
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import org.json.JSONObject

@Export
fun hideSensitivePosts() {
    register(SensitivePostFilter)
}

private object SensitivePostFilter : PostFilter() {
    private const val SENSITIVE_PROFILE = "sensitive_media"
    private val MARKERS = listOf("\"possibly_sensitive\":true", "\"blurred_image_interstitial\"", "\"$SENSITIVE_PROFILE\"")

    override val isEnabled: Boolean
        get() = XSettings.hideSensitivePosts.value

    override fun mayHide(response: GraphqlResponse) = MARKERS.any { it in response.body }

    /** Media X blurs, a post its author marked, or an account whose profile X marks as sensitive. */
    override fun hides(result: JSONObject): Boolean {
        val blurred = result.optJSONObject("media_visibility_results")?.has("blurred_image_interstitial") == true
        return blurred ||
            result.post.optJSONObject("legacy")?.optBoolean("possibly_sensitive") == true ||
            result.author?.optJSONObject("legacy")?.optString("profile_interstitial_type") == SENSITIVE_PROFILE
    }
}
