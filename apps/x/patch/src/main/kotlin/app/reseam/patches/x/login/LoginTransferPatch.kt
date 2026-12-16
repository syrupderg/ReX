// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package app.reseam.patches.x.login

import app.reseam.patch.Type
import app.reseam.patch.after
import app.reseam.patch.method
import app.reseam.patch.patch
import app.reseam.patch.settings.onAction
import app.reseam.patch.settings.section
import app.reseam.patches.x.XPatchStrings
import app.reseam.patches.x.core.X
import app.reseam.patches.x.core.XSettingsPages
import app.reseam.patches.x.core.mainActivityOnCreate
import app.reseam.patches.x.core.xSettings
import dev.syrup.rex.x.login.bindings.LoginTransfer
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings

val loginTransfer = patch(XPatchStrings.loginTransfer) {
    description(XPatchStrings.loginTransferDescription)
    compatibleWith(X)
    enabledByDefault(false)
    settings(xSettings, section(XSettingsPages.Advanced, XStrings.sectionLogin, XSettings.showImportOnLaunch, XSettings.showImportOnAddAccount, XSettings.exportLogin))

    execute {
        onAction(XSettings.exportLogin) { LoginTransfer.copyLogin(activity) }
        // Import belongs where you land when signed out; settings need a login.
        mainActivityOnCreate.after { LoginTransfer.offerImport(thisObject) }
        addAccount.after { LoginTransfer.offerImportToAdd() }
    }
}

// Runs when "Add an account" is tapped in the account switcher, and opens X's login screen.
private val addAccount = method("addAccount") {
    strings("account_switcher", "add_account")
    paramCount(0)
    returns(Type.Void)
}
