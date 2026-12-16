// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

package dev.syrup.rex.x.postactions

import app.reseam.runtime.ToggleValue

/** The actions, named as in X's action type enum, of every setting that is on. */
internal fun Map<ToggleValue, Set<String>>.hidden(): Set<String> =
    filterKeys { it.value }.values.flatten().toSet()
