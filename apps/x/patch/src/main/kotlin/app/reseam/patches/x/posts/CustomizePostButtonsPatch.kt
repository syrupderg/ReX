// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.posts

import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.postactions.bindings.PostButtons
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val customizePostButtons = patch(XPatchStrings.customizePostButtons) {
    description(XPatchStrings.customizePostButtonsDescription)
    compatibleWith(X)
    settings(
        xSettings,
        section(
            XSettingsPages.Posts,
            XStrings.sectionPostButtons,
            XSettings.hideReplyButton,
            XSettings.hideRepostButton,
            XSettings.hideLikeButton,
            XSettings.hideDislikeButton,
            XSettings.hideBookmarkButton,
            XSettings.hideShareButton,
        ),
    )

    execute {
        // The presenter collects a post's actions, then freezes them into the bar's immutable list.
        method("postButtons") { returns(klass("postButtonsState") { strings("InlineActionBarState(entries=") }.descriptor); paramCount(2) }
            .point { invokeStatic { params("java.lang.Iterable") } }
            .captureArgumentAs("buttons", 0)
            .before { capture("buttons").assign(PostButtons.visible(capture("buttons"))) }
    }
}
