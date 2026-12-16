// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.posts

import app.reseam.patch.before
import app.reseam.patch.patch
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.heldPostButtons
import app.reseam.patches.x.core.postButtonEvent
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.postactions.bindings.BookmarkFolders
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val bookmarkFolders = patch(XPatchStrings.bookmarkFolders) {
    description(XPatchStrings.bookmarkFoldersDescription)
    compatibleWith(X)
    dependsOn(heldPostButtons)
    settings(xSettings, section(XSettingsPages.Posts, XStrings.sectionBookmarkFolders, XSettings.bookmarkFolders, XSettings.openBookmarkFolders))

    execute {
        onAction(XSettings.openBookmarkFolders) { BookmarkFolders.open(activity) }
        gate(XSettings.bookmarkFolders) {
            postButtonEvent.before {
                whenTrue(BookmarkFolders.choose(param(0), param(postButtonEvent.parameterTypes.lastIndex))) { returnVoid() }
            }
        }
    }
}
