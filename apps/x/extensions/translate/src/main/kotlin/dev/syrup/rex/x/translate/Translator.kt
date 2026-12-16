// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.translate

import dev.syrup.rex.translate.GoogleTranslate
import dev.syrup.rex.translate.ReseamTranslate
import dev.syrup.rex.translate.TranslationService
import dev.syrup.rex.x.settings.XSettings

/** Who translates posts, as chosen in settings. Grok and None leave posts to X. */
internal enum class Translator(val key: String, val service: TranslationService?) {
    None("none", null),
    Grok("grok", null),
    Reseam("reseam", ReseamTranslate),
    Google("google", GoogleTranslate),
    ;

    companion object {
        val selected: Translator
            get() = entries.first { it.key == XSettings.postTranslator.value }
    }
}
