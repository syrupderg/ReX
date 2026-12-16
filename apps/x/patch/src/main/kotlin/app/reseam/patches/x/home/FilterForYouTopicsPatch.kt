// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.home

import app.reseam.patch.Type
import app.reseam.patch.appEntry
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xApi
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.home.bindings.ForYouTopics
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val filterForYouTopics = patch(XPatchStrings.filterForYouTopics) {
    description(XPatchStrings.filterForYouTopicsDescription)
    compatibleWith(X)
    dependsOn(xApi)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionHome, XSettings.forYouTopics))

    execute {
        appEntry { ForYouTopics.learnTopics() }
        onAction(XSettings.forYouTopics) { ForYouTopics.open(activity) }
        // The query takes two lists: the posts already seen, then the topics.
        val query = klass("homeTimelineQuery") { strings("HomeTimelineQuery(count=") }.method("<init>")
        val topics = query.parameterTypes.withIndex().filter { it.value == Type.List }.last().index
        query.before { param(topics).assign(ForYouTopics.wanted(param(topics))) }
    }
}
