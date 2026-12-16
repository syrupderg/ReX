// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.profile

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.before
import app.reseam.patch.klass
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.reserveLocal
import app.reseam.patch.settings.section
import app.reseam.patch.skipWhen
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.profile.bindings.ProfileMedia
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val combineMediaTab = patch(XPatchStrings.combineMediaTab) {
    description(XPatchStrings.combineMediaTabDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Profile, XStrings.sectionProfile, XSettings.combineMediaTab))

    execute {
        // X groups Photos under Videos. Grouping both under Media puts all three in the tab's own menu,
        // and the tab opens on its main type.
        profileTab.method("<init>") {
            param(0, profileSubTab.descriptor)
            param(2, Type.List)
            param(3, Type.Boolean)
        }.before {
            val type = param(0)
            val grouped = param(2)
            grouped.assign(ProfileMedia.grouped(type, grouped))
            type.assign(ProfileMedia.mainType(type, grouped).cast(profileSubTab.descriptor))
        }

        // The combined timeline has no case for Media. Live is loaded by the same class, so Media takes
        // that case and only the timeline it asks for changes.
        combinedSubTab.point { field { type("[I") } }.captureAs("cases").after {
            capture("cases").assign(ProfileMedia.cases(capture("cases"), param(0)))
        }
        combinedSubTab.point { calls(profileList) }.captureArgumentAs("kind", 3, Type.Byte).before {
            capture("kind").assign(ProfileMedia.listKind(capture("kind"), param(0)))
        }

        // The menu shows Photos and Videos as two ticks instead of a third entry for both.
        tabGroups.point { calls(menuTitle) }
            .captureArgumentAs("type", 0)
            .next { invokeDirect { owner(tabMenuRow.descriptor); name("<init>") } }
            .captureArgumentAs("label", 2)
            .before { capture("label").assign(ProfileMedia.rowLabel(capture("type"), capture("label"))) }
        tabMenus.forEach {
            val selected = reserveLocal("selectedRow", Type.Int)
            val label = point { field { owner(tabMenuRow.descriptor); type(Type.String) } }.captureAs("label")
            val selectedRow = label.next { field { owner(tabGroup.descriptor); type(Type.Int) } }.captureAs("selected")
            selectedRow.after { local(selected).assign(capture("selected")) }
            val tick = selectedRow.next { invokeStatic { params(Type.Long, Type.Boolean) } }.captureArgumentAs("ticked", 1)
            tick.before { capture("ticked").assign(ProfileMedia.ticked(capture("label"), local(selected), capture("ticked"))) }
            tick.next { invokeStatic { hasParam(Type.String); returns(Type.Void) } }
                .captureArgumentAs("row", 0)
                .skipWhen { ProfileMedia.hidden(capture("row")) }
        }
        chooseSubTab.before {
            val shown = thisObject.field(shownSubTab).callVirtual(shownSubTab.type, "getValue", "()${Type.Object}")
            param(0).assign(ProfileMedia.chosen(param(0), shown.cast(profileSubTab.descriptor)).cast(profileSubTab.descriptor))
        }
    }
}

internal val combinedSubTab = method("combinedSubTab") {
    param(0, profileSubTab.descriptor)
    strings("Unsupported sub-tab type for combined tab: ")
}

// Loads one of several user timelines, chosen by its last parameter.
private val profileList = method("profileList") {
    name("<init>")
    param(2, Type.Byte)
    accesses { name("USER_PROFILE_LIVE") }
    accesses { name("USER_PROFILE_MEDIA") }
}

private val tabGroup = klass("tabGroup") { strings("RichTabGroup must contain at least two entries") }
private val tabMenuRow = klass("tabMenuRow") { strings("RichTabGroupEntry(descriptor=") }
private val menuTitle = profileSubTab.method("getMenuTitleResId")

// Builds the menus of a profile's tabs from their sub-tabs.
private val tabGroups = method("profileTabGroups") {
    calls(menuTitle)
    calls { owner(tabGroup.descriptor); name("<init>") }
}

// X draws a menu with and without sorting options in separate places.
private val tabMenus = methods("tabMenus") {
    accesses { owner(tabMenuRow.descriptor); type(Type.String) }
    accesses { owner(tabGroup.descriptor); type(Type.Int) }
    calls { params(Type.Long, Type.Boolean) }
}

private val showSubTab = method("showSubTab") {
    inClass(klass(combinedSubTab.owner))
    params(profileSubTab.descriptor)
    returns(Type.Void)
    calls { owner(Type.List); name("contains") }
}

// Only the menu chooses a sub-tab through this one.
private val chooseSubTab = method("chooseSubTab") {
    inClass(klass(combinedSubTab.owner))
    params(profileSubTab.descriptor)
    returns(Type.Void)
    calls(showSubTab)
}

private val shownSubTab = showSubTab.point { checkCast(profileSubTab.descriptor) }
    .previous { field { owner(combinedSubTab.owner) } }
    .field("shownSubTab")
