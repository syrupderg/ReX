// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.bundle

import app.reseam.runtime.Reseam
import app.reseam.runtime.ReseamBundle

object ReseamPatches {
    const val NAME = "rex"

    fun bundle(): ReseamBundle = Reseam.bundle(NAME)
}
