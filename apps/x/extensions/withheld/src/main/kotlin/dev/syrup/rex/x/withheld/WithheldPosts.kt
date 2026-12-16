// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("WithheldPosts")

package dev.syrup.rex.x.withheld

import android.content.Context
import app.reseam.runtime.Export
import dev.syrup.rex.x.api.register

@Export
fun init(context: Context) {
    register(WithheldRewriter)
    register(RefusedRepostNotice(context.applicationContext))
}
