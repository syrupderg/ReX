// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.profile

import app.reseam.patch.before
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import app.reseam.patches.x.featureswitches.featureSwitchOverrides
import app.reseam.patches.x.featureswitches.forceFeatureSwitch
import dev.syrup.rex.x.profile.bindings.ProfileSort
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val defaultProfileSort = patch(XPatchStrings.defaultProfileSort) {
    description(XPatchStrings.defaultProfileSortDescription)
    compatibleWith(X)
    dependsOn(featureSwitchOverrides)
    settings(xSettings, section(XSettingsPages.Profile, XStrings.sectionProfile, XSettings.defaultProfileSort))

    execute {
        // X's own sort menu, so the other order stays a tap away.
        forceFeatureSwitch("x_lite_profile_timeline_sorting_enabled", "true", XSettings.defaultProfileSort)
        profileTimeline.point {
            field { owner("java.lang.Boolean"); name("FALSE") }
            then { invokeStatic { params("java.lang.Object") } }
        }
            .captureArgumentAs("popular", 0, "java.lang.Boolean")
            .before { capture("popular").assign(ProfileSort.initial(capture("popular"))) }
    }
}

// Holds whether the profile shows popular posts first in a flow that starts as false.
private val profileTimeline = method("profileTimeline") {
    name("<init>")
    param(0, "java.util.List")
    param(1, profileSubTab.descriptor)
    accesses { owner("java.lang.Boolean"); name("FALSE") }
    custom { owner.startsWith("Lcom/x/profile/timeline/") }
}
