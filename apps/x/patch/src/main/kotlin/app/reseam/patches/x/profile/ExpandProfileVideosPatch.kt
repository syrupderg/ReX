// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.profile

import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val expandProfileVideos = patch(XPatchStrings.expandProfileVideos) {
    description(XPatchStrings.expandProfileVideosDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Profile, XStrings.sectionProfile, XSettings.expandProfileVideos))

    execute {
        // Only the Videos list has a layout of its own. A list without one shows ordinary posts.
        gate(XSettings.expandProfileVideos) { videoRowLayout.before { returnNull() } }
    }
}

// The profile timeline is handed the maker of its thumbnail and title rows.
private val videoRows = classTarget("videoRows") {
    combinedTimeline.parameterTypes.filter { it.startsWith("Lcom/x/profile/timeline/") }.map { klass(it).classDef }
        .single { type -> type.methods.any { it.parameterTypes.size == 2 && it.returnType.startsWith("Lcom/x/") } }
}

private val videoRowLayout = method("videoRowLayout") {
    inClass(videoRows)
    paramCount(2)
}
