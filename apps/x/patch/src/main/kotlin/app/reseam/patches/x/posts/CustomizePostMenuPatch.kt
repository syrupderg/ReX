// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.posts

import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.postactions.bindings.PostMenu
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val customizePostMenu = patch(XPatchStrings.customizePostMenu) {
    description(XPatchStrings.customizePostMenuDescription)
    compatibleWith(X)
    settings(
        xSettings,
        section(
            XSettingsPages.Posts,
            XStrings.sectionPostMenu,
            XSettings.hideMenuNotInterested,
            XSettings.hideMenuFollow,
            XSettings.hideMenuLists,
            XSettings.hideMenuMute,
            XSettings.hideMenuMuteConversation,
            XSettings.hideMenuLeaveConversation,
            XSettings.hideMenuBlock,
            XSettings.hideMenuReport,
            XSettings.hideMenuInteractions,
            XSettings.hideMenuHiddenReplies,
            XSettings.hideMenuCommunityNote,
            XSettings.hideMenuGrok,
            XSettings.hideMenuPin,
            XSettings.hideMenuHighlight,
            XSettings.hideMenuReplyControl,
            XSettings.hideMenuDisclosure,
            XSettings.hideMenuBoost,
            XSettings.hideMenuEdit,
            XSettings.hideMenuDelete,
        ),
    )

    execute {
        klass("postMenuGroup") { strings("OptionGroup(postActions=") }
            .method("<init>").before { paramOfType(Type.List).assign(PostMenu.visibleActions(paramOfType(Type.List))) }
        klass("postMenuState") { strings("PostOptionsState(showOptionsDialog=") }
            .method("<init>").before { paramOfType(Type.List).assign(PostMenu.visibleGroups(paramOfType(Type.List))) }
    }
}
