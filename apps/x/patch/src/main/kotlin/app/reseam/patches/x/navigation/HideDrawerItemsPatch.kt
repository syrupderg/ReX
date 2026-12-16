// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.navigation

import app.reseam.patch.after
import app.reseam.patch.patch
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.drawerItems
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.navigation.bindings.Drawer
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideDrawerItems = patch(XPatchStrings.hideDrawerItems) {
    description(XPatchStrings.hideDrawerItemsDescription)
    compatibleWith(X)
    settings(
        xSettings,
        section(
            XSettingsPages.Navigation,
            XStrings.sectionDrawer,
            XSettings.hideDrawerPremium,
            XSettings.hideDrawerMoney,
            XSettings.hideDrawerCommunities,
            XSettings.hideDrawerSports,
            XSettings.hideDrawerBookmarks,
            XSettings.hideDrawerCommunityNotes,
            XSettings.hideDrawerOffline,
            XSettings.hideDrawerLists,
            XSettings.hideDrawerBoost,
            XSettings.hideDrawerSpaces,
            XSettings.hideDrawerMonetization,
            XSettings.hideDrawerCreatorStudio,
            XSettings.hideDrawerAnalytics,
            XSettings.hideDrawerHelpCenter,
            XSettings.hideDrawerFeedback,
        ),
    )

    execute {
        drawerItems.after { returnValue(Drawer.visible(result)) }
    }
}
