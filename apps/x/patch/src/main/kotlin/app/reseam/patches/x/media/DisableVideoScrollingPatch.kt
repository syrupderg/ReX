// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.media

import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.MODIFIER
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.pagerState
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val disableVideoScrolling = patch(XPatchStrings.disableVideoScrolling) {
    description(XPatchStrings.disableVideoScrollingDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Media, XStrings.sectionVideo, XSettings.disableVideoScrolling))

    execute {
        // The video player is the only screen with a vertical pager. The pager resolves its default
        // arguments before this call, so userScrollEnabled is final here.
        val pager = verticalPager.point { invokeStatic { hasParam(MODIFIER); hasParam(pagerState.descriptor); hasParam(Type.Boolean) } }
        gate(XSettings.disableVideoScrolling) {
            pager.captureArgumentAs("userScrollEnabled", pager.callee("pager").parameterTypes.indexOf(Type.Boolean))
                .before { capture("userScrollEnabled").assign(bool(false)) }
        }
    }
}

private val verticalPager = method("verticalPager") {
    param(0, pagerState.descriptor)
    hasParam(MODIFIER)
    hasParam(Type.Boolean)
    accesses { name("Vertical") }
}
