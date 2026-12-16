// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.translate

import dev.syrup.rex.bundle.descendants
import dev.syrup.rex.translate.TranslationKey
import dev.syrup.rex.translate.engineLanguage
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.GraphqlRewriter
import java.util.Locale

/** Fills each post in another language with a translation, the way X fills in Grok's as you scroll. */
internal object PostTranslator : GraphqlRewriter {
    private const val TRANSLATION_FIELD = "grok_translated_post_with_availability"
    private val POST_LANGUAGE = Regex(""""lang":"([^"]+)"""")

    override val isEnabled: Boolean
        get() = Translator.selected.service != null

    override fun rewrite(response: GraphqlResponse): Boolean {
        val service = Translator.selected.service ?: return false
        val target = engineLanguage(Locale.getDefault())
        val tags = POST_LANGUAGE.findAll(response.body).map { it.groupValues[1] }
        if (tags.none { engineLanguage(Locale.forLanguageTag(it)) != target }) return false
        val languages = service.languages() ?: return false
        if (target !in languages) return false
        val posts = response.json.descendants().mapNotNull { it.toSourcePost() }
            .filter { it.content.language != target && it.content.language in languages }
            .onEach { SeenPosts.remember(it.id, it.content) }
            .toList()
        val keys = posts.associateWith { TranslationKey(it.content.language, target, it.content.text) }
        val found = Translations.get(service, keys.values.toSet())
        val translated = keys.mapNotNull { (post, key) -> found[key]?.let { post to it } }
        translated.forEach { (post, text) ->
            post.tweet.put(TRANSLATION_FIELD, TranslationShapes.automatic(text, post.content.entities))
        }
        return translated.isNotEmpty()
    }
}
