// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("ProfileSort")

package dev.syrup.rex.x.profile

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings

/** Whether a profile opens on its popular posts instead of its latest. */
@Export
fun initial(popular: Boolean?): Boolean? =
    when (XSettings.defaultProfileSort.value) {
        "popular" -> true
        "latest" -> false
        else -> popular
    }
