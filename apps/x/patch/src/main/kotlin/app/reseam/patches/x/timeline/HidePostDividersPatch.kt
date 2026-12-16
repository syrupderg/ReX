// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.timeline

import app.reseam.patch.Type
import app.reseam.patch.before
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.parameterTypes
import app.reseam.patch.method
import app.reseam.patch.methods
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.points
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patch.types.MethodRef
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.COMPOSER
import app.reseam.patches.x.core.FUNCTION3
import app.reseam.patches.x.core.MODIFIER
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hidePostDividers = patch(XPatchStrings.hidePostDividers) {
    description(XPatchStrings.hidePostDividersDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionTimeline, XSettings.hidePostDividers))

    execute {
        gate(XSettings.hidePostDividers) {
            itemWithDivider.before { paramOfType(Type.Boolean).assign(bool(false)) }

            // Each conversation, such as a reply and its answers, ends with a line that is a list item of its own.
            val dividerItems = dividerContents.all.map { it.owner }
            conversationItems.points {
                where { methodRef?.let { it.name == "<init>" && it.definingClass in dividerItems && it.parameterTypes == listOf(Type.Object, "B") } == true }
                then(within = 8) { invokeStatic { hasParam(FUNCTION3) } }
            }.forEach { skip() }
            conversationItems.point { string("-divider") }.next { invokeStatic { hasParam(FUNCTION3) } }.skip()
        }
    }
}

// Draws a timeline item's content and, when its flag is set, the line under it.
private val itemWithDivider = method("itemWithDivider") {
    paramCount(6)
    hasParam(COMPOSER)
    hasParam(MODIFIER)
    hasParam(Type.Boolean)
    returns(Type.Void)
    custom { parameterTypes.any { it.startsWith("Landroidx/compose/runtime/internal/") } }
    callsMethod { isDivider }
}

private val dividerContents = methods("dividerContents") {
    name("invoke")
    paramCount(3)
    callsMethod { isDivider }
}

// Adds a conversation's header, posts, footer and dividers to the timeline's list.
private val conversationItems = method("conversationItems") {
    strings("-divider", "-header", "-footer")
    hasParam(FUNCTION3)
    returns(Type.Void)
}

private val MethodRef.isDivider
    get() = definingClass.startsWith("Landroidx/compose/material3/") &&
        parameterTypes.firstOrNull() == Type.Float && Type.Long in parameterTypes && MODIFIER in parameterTypes
