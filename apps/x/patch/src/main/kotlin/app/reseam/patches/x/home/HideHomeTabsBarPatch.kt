// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.home

import app.reseam.patch.Type
import app.reseam.patch.alwaysReturn
import app.reseam.patch.dex.parameterTypes
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.COMPOSER
import app.reseam.patches.x.core.FUNCTION0
import app.reseam.patches.x.core.FUNCTION1
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideHomeTabsBar = patch(XPatchStrings.hideHomeTabsBar) {
    description(XPatchStrings.hideHomeTabsBarDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionHome, XSettings.hideHomeTabsBar))

    execute {
        gate(XSettings.hideHomeTabsBar) {
            homeTabsBars.forEach { alwaysReturn() }
        }
    }
}

// Home draws one bar that follows the pager and one that doesn't, each around X's shared tab row.
private val homeTabsBars = methods("homeTabsBars") {
    hasParam(FUNCTION0)
    hasParam(FUNCTION1)
    hasParam(COMPOSER)
    returns(Type.Void)
    custom { owner.startsWith("Lcom/x/home/tabbed/") }
    callsMethod { definingClass.startsWith("Lcom/x/ui/common/tabs/") && COMPOSER in parameterTypes }
}
