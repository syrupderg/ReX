// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.share

import app.reseam.patch.Type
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
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import dev.syrup.rex.x.share.bindings.ShareLinks

val shareLinks = patch(XPatchStrings.shareLinks) {
    description(XPatchStrings.shareLinksDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Links, XStrings.sectionSharing, XSettings.removeShareTracking, XSettings.permanentLinks, XSettings.shareLinkProvider))

    execute {
        // Every share intent, whether from the action bar, the share sheet's app row or its
        // "Share via" chooser, is built from the link in the first parameter.
        shareIntent.before { param(0).assign(ShareLinks.rewrite(param(0))) }

        // The share sheet's "Copy link" puts the link on the clipboard without building an intent.
        copyShareLink.before { param(0).assign(ShareLinks.rewrite(param(0))) }

        // A profile's link only has its username, so the permanent one is made where the account is known.
        val userId = profileUser.method("toString")
            .point { string("ProfileUser(id=") }
            .next { field { owner(profileUser.descriptor) } }
            .field("profileUserId")
        profileShareUrl.before {
            val permanent = ShareLinks.permanentProfile(thisObject.fieldOfType(profileUser.descriptor).field(userId))
            whenNotNull(permanent) { returnValue(permanent) }
        }
    }
}

private val shareIntent = method("shareIntent") {
    strings("android.intent.action.SEND", "text/plain", "android.intent.extra.TEXT")
    params(Type.String, Type.String)
    returns("android.content.Intent")
}

private val copyShareLink = method("copyShareLink") {
    strings("link", "copy_link")
    params(Type.String)
    returns(Type.Void)
}

private val profileUser = klass("profileUser") { strings("ProfileUser(id=") }

private val shareProfile = klass("shareProfile") { strings("ShareProfile(user=") }

private val profileShareUrl = method("profileShareUrl") {
    inClass(shareProfile)
    strings("https://x.com/")
    paramCount(0)
    returns(Type.String)
}
