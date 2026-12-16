// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package app.reseam.patches.x.logs

import app.reseam.patch.appEntry
import app.reseam.patch.patch
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.xApi
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.logs.bindings.ServerErrors
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val serverErrorLog = patch(XPatchStrings.serverErrorLog) {
    description(XPatchStrings.serverErrorLogDescription)
    compatibleWith(X)
    dependsOn(xApi)
    settings(xSettings, section(XSettingsPages.Advanced, XStrings.sectionDebugging, XSettings.logServerErrors, XSettings.copyServerErrors))

    execute {
        appEntry { ServerErrors.watch() }
        onAction(XSettings.copyServerErrors) { ServerErrors.copy(activity) }
    }
}
