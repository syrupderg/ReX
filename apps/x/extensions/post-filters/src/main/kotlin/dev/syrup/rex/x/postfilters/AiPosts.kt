// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("AiPosts")

package dev.syrup.rex.x.postfilters

import app.reseam.runtime.Export
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import org.json.JSONObject

@Export
fun hideAiPosts() {
    register(AiPostFilter)
}

private object AiPostFilter : PostFilter() {
    private const val MARKER = "\"has_ai_generated_media\":true"
    private const val DECLARED_BY_AUTHOR = "UserDeclared"

    override val isEnabled: Boolean
        get() = XSettings.hideDeclaredAiPosts.value || XSettings.hideDetectedAiPosts.value

    override fun mayHide(response: GraphqlResponse) = response.isFeed && MARKER in response.body

    override fun hides(result: JSONObject): Boolean {
        val disclosure = result.post.optJSONObject("content_disclosure")?.optJSONObject("ai_generated_disclosure")
        if (disclosure?.optBoolean("has_ai_generated_media") != true) return false
        val declared = disclosure.optString("ai_generated_detection_source") == DECLARED_BY_AUTHOR
        return if (declared) XSettings.hideDeclaredAiPosts.value else XSettings.hideDetectedAiPosts.value
    }
}
