// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.home

import app.reseam.patch.Type
import app.reseam.patch.after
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
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.home.bindings.PinnedTab
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val reopenPinnedTab = patch(XPatchStrings.reopenPinnedTab) {
    description(XPatchStrings.reopenPinnedTabDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionHome, XSettings.reopenPinnedTab))

    execute {
        PinnedTab.key.implement {
            val type = param(0).cast(homeTab.descriptor).fieldOfType(initialHomeTab.returnType)
            whenInstanceOf(type, pinnedHomeTab.descriptor) {
                returnValue(type.cast(pinnedHomeTab.descriptor).fieldOfType(pinnedTimelineId.owner).call(pinnedTimelineId))
            }
            returnNull()
        }
        gate(XSettings.reopenPinnedTab) {
            selectTab.before { PinnedTab.changing(param(0), param(1)) }
            selectTab.point { type(homeTab.descriptor) }
                .captureAs("tab", homeTab.descriptor)
                .after { PinnedTab.opened(capture("tab")) }
            // X ignores an index outside its tabs, and treats equal indices as a move nobody made.
            pinnedTabsLoaded.before {
                val index = PinnedTab.toReopen(param(0))
                thisObject.call(selectTab, index, index)
            }
        }
    }
}

private val pinnedHomeTab = klass("pinnedHomeTab") {
    strings("Generic(pinnedTimeline=")
    extends(initialHomeTab.returnType)
}

private val pinnedTimelineId = method("pinnedTimelineId") {
    strings("c_", "l_", "g_", "t_")
    paramCount(0)
    returns(Type.String)
}

private val selectTab = method("selectTab") {
    inClass(klass(homeTabbed.owner))
    params(Type.Int, Type.Int)
    returns(Type.Void)
}

private val pinnedTabsLoaded = method("pinnedTabsLoaded") {
    inClass(klass(homeTabbed.owner))
    params(Type.List)
    returns(Type.Void)
}
