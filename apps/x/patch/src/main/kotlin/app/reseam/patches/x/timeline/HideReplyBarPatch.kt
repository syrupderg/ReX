// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.timeline

import app.reseam.patch.after
import app.reseam.patch.dex.fieldRef
import app.reseam.patch.dex.methodRef
import app.reseam.patch.dex.parameterTypes
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.point
import app.reseam.patch.settings.gate
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.FUNCTION1
import app.reseam.patches.x.core.FUNCTION2
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val hideReplyBar = patch(XPatchStrings.hideReplyBar) {
    description(XPatchStrings.hideReplyBarDescription)
    compatibleWith(X)
    settings(xSettings, section(XSettingsPages.Home, XStrings.sectionTimeline, XSettings.hideReplyBar))

    execute {
        // The screens draw whatever their reply bar slot holds, so it only has to stay empty.
        val slot = postDetail.point { string(REPLY_BAR_SLOT) }
            .next { where { methodRef?.parameterTypes?.any { it.startsWith(SLOT_NAVIGATION) } == true } }
            .callee("childSlot").parameterTypes.single { it.startsWith(SLOT_NAVIGATION) }
        val openReplyBar = method("openReplyBar") {
            name("invokeSuspend")
            accesses { owner(postDetail.owner); type(slot) }
        }
        gate(XSettings.hideReplyBar) {
            openReplyBar.point { field { owner(postDetail.owner); type(slot) } }
                .next { invokeVirtual { owner(slot); params(FUNCTION1, FUNCTION2) } }
                .skip()

            // The media viewer only makes the slot when it was given a reply composer.
            mediaViewer.point { string(REPLY_BAR_SLOT) }
                .previous {
                    field { owner(mediaViewer.owner) }
                    where { fieldRef?.fieldType?.startsWith("Lcom/x/composer/") == true }
                }
                .captureAs("composer")
                .after { capture("composer").assign(nullObject) }
        }
    }
}

private const val REPLY_BAR_SLOT = "inline-composer-slot"
private const val SLOT_NAVIGATION = "Lcom/arkivanov/decompose/router/slot/"

private val postDetail = method("postDetail") {
    name("<init>")
    strings(REPLY_BAR_SLOT)
    custom { owner.startsWith("Lcom/x/postdetail/") }
}

private val mediaViewer = method("mediaViewer") {
    name("<init>")
    strings(REPLY_BAR_SLOT)
    custom { owner.startsWith("Lcom/x/media/") }
}
