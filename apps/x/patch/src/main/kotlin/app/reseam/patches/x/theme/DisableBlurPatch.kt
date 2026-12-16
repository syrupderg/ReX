// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.theme

import app.reseam.patch.patch
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.forceFlagWhen
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val disableBlur = patch(XPatchStrings.disableBlur) {
    description(XPatchStrings.disableBlurDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Appearance, XStrings.sectionTheme, XSettings.disableBlur))

    execute {
        // Haze resolves every blurred surface's style into this class. Without blur it draws the style's
        // fallback tint instead.
        forceFlagWhen("ResolvedHazeBlurStyle(blurEnabled=", XSettings.disableBlur, false)
    }
}
