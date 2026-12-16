// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.profile

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.appEntry
import app.reseam.patch.before
import app.reseam.patch.classTarget
import app.reseam.patch.dex.ref
import app.reseam.patch.fieldTarget
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.COMPOSER
import app.reseam.patches.x.core.FUNCTION0
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.authorIdType
import app.reseam.patches.x.core.authorIdValue
import app.reseam.patches.x.core.xApi
import app.reseam.patches.x.core.xIcon
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.postfilters.bindings.MediaReplies
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideMediaReplies = patch(XPatchStrings.hideMediaReplies) {
    description(XPatchStrings.hideMediaRepliesDescription)
    compatibleWith(X)
    dependsOn(xApi)
    settings(xSettings, section(XSettingsPages.Profile, XStrings.sectionProfile, XSettings.hideMediaReplies))

    execute {
        appEntry { MediaReplies.hideMediaReplies() }

        // The row sends one of X's own menu events, with a mark in place of the username.
        val icon = resources.id("drawable", "ic_vector_reply_stroke")?.toInt() ?: error("drawable/ic_vector_reply_stroke missing")
        MediaReplies.menuRow.implement {
            val event = newInstance(listsEvent.descriptor, "($authorIdType${Type.String})V", param(1).cast(authorIdType), param(0))
            val row = profileMenuItem.method("<init>")
            returnValue(
                newInstance(
                    row.owner, row.proto, param(0), newInstance(xIcon.descriptor, "(IZ)V", int(icon), bool(false)), event, nullObject,
                ),
            )
        }
        profileMenu.point { calls(addToListsItem) }
            .captureArgumentAs("user", 1)
            .next { invokeStatic { name("listOfNotNull") } }
            .captureArgumentAs("rows", 0)
            .before {
                val id = capture("user").field(profileUserId)
                capture("rows").assign(
                    MediaReplies.withRepliesRow(capture("rows"), id, id.field(authorIdValue)).cast("[${profileMenuItem.descriptor}"),
                )
            }
        menuList.point { field { owner(menuRow.descriptor); type(Type.String) } }.captureAs("label").after {
            capture("label").assign(MediaReplies.rowLabel(capture("label")))
        }
        profileEvents.before {
            whenInstanceOf(param(0), listsEvent.descriptor) {
                whenTrue(MediaReplies.tapped(param(0).cast(listsEvent.descriptor).fieldOfType(Type.String))) { returnVoid() }
            }
        }

        combinedSubTab.after {
            MediaReplies.opened(result, param(0), thisObject.field(timelineUser).field(authorIdValue))
        }
        MediaReplies.reload.implement {
            val list = combinedSubTab.returnType
            val send = klass(list).classDef.methods.single { it.parameterTypes == reloadList.classDef.interfaces }
            param(0).cast(list).callInterface(list, send.name, send.proto, staticField(reloadInstance))
            returnVoid()
        }
    }
}

private val profileMenuItem = klass("profileMenuItem") { strings("ProfileMenuItem(text=") }
private val listsEvent = klass("profileListsEvent") { strings("ListsOwnedByUserMenuItemClicked(userId=") }
private val profileUser = klass("profileUser") { strings("ProfileUser(id=") }
private val profileUserId = fieldTarget("profileUserId") {
    profileUser.classDef.instanceFields.single { it.fieldType == authorIdType }.ref
}

// Puts the whole menu of a profile together.
private val profileMenu = method("profileMenu") {
    strings("subscriptions_upsells_verified_profile_visitor_upsell_enabled")
    calls(addToListsItem)
}
private val addToListsItem = method("addToListsItem") {
    params(profileUser.descriptor)
    returns(profileMenuItem.descriptor)
    calls { owner(profileMenuItem.descriptor); name("<init>") }
    first()
}

private val menuRow = classTarget("menuRow") {
    klass(menuRowMaker.returnType).classDef
}
private val menuRowMaker = method("menuRowMaker") {
    params(profileMenuItem.descriptor, "Lkotlin/jvm/functions/Function1;")
    accesses { owner(profileMenuItem.descriptor); type(Type.String) }
    custom { returnType.startsWith("Lcom/x/ui/") }
}
private val menuList = method("menuList") {
    accesses { owner(menuRow.descriptor); type(Type.String) }
    param(1, FUNCTION0)
    param(2, COMPOSER)
    paramCount(4)
}

private val profileEvents = method("profileEvents") {
    params(listsEvent.classDef.interfaces.single())
    returns(Type.Void)
    strings("mute_dialog")
}

private val timelineUser = combinedSubTab.point { field { type(authorIdType) } }.field("timelineUser")
private val reloadList = klass("reloadList") { strings("ClearAndRefreshTimeline") }
private val reloadInstance = fieldTarget("reloadListInstance") { reloadList.classDef.staticFields.single().ref }
