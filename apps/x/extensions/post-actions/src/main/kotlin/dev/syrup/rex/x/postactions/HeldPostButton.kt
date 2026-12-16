// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("HeldPostButton")

package dev.syrup.rex.x.postactions

import android.app.Application
import app.reseam.runtime.Export
import dev.syrup.rex.bundle.trackResumedActivity

/** The action of the button [event] says is held, or null for another event. */
@Export external fun heldAction(event: Any): Enum<*>?

@Export external fun presentedPost(presenter: Any): Any

@Export external fun postId(post: Any): Long

@Export external fun postText(post: Any): String?

/** The author's handle, without the @. */
@Export external fun authorScreenName(post: Any): String?

@Export
fun start(application: Application) = trackResumedActivity(application)
