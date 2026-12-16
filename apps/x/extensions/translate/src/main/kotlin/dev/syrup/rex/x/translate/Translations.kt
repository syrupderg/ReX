// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.translate

import dev.syrup.rex.translate.TranslationKey
import dev.syrup.rex.translate.TranslationService
import dev.syrup.rex.translate.requests
import dev.syrup.rex.translate.translate
import dev.syrup.rex.x.api.RemoteLookup

/** Translations from each service, cached and batched into as few requests as its limits allow. */
internal object Translations {
    private val lookups = Translator.entries.mapNotNull { it.service }.associateWith { service ->
        RemoteLookup(service.name, service::requests, service::translate)
    }

    fun get(service: TranslationService, keys: Set<TranslationKey>): Map<TranslationKey, String> =
        lookups.getValue(service).get(keys)
}
