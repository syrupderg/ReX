// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.navigation

import app.reseam.patch.patch
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import app.reseam.patches.x.featureswitches.disableFeatureSwitches
import app.reseam.patches.x.featureswitches.featureSwitchOverrides
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideNavigationBarOnScroll = patch(XPatchStrings.hideNavigationBarOnScroll) {
    description(XPatchStrings.hideNavigationBarOnScrollDescription)
    compatibleWith(X)
    dependsOn(featureSwitchOverrides)
    settings(xSettings, section(XSettingsPages.Navigation, XStrings.sectionNavigation, XSettings.hideNavigationBarOnScroll))

    execute {
        disableFeatureSwitches(XSettings.hideNavigationBarOnScroll, "android_x_lite_persistent_bottom_nav_enabled")
    }
}
