// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.timeline

import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.forceFlagWhen
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideAuthorActions = patch(XPatchStrings.hideAuthorActions) {
    description(XPatchStrings.hideAuthorActionsDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionTimeline, XSettings.hideAuthorActions))

    execute {
        // X draws no follow button for a post without a follow state, such as your own.
        val followState = focalPostState.method("toString")
            .point { string(", followButtonState=") }
            .next { field { owner(focalPostState.descriptor) } }
            .field("followButtonState")
        gate(XSettings.hideAuthorActions) {
            focalPostState.method("<init>").before { paramOfType(followState.type).assign(nullObject) }
        }
        forceFlagWhen(", showMessageButton=", XSettings.hideAuthorActions, false)
    }
}

private val focalPostState = klass("focalPostState") { strings("FocalPostState(timelinePostState=") }
