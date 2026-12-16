// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("ServerErrors")

package dev.syrup.rex.x.logs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import app.reseam.runtime.Export
import dev.syrup.rex.bundle.objects
import dev.syrup.rex.bundle.showToast
import dev.syrup.rex.x.api.ApiFailureObserver
import dev.syrup.rex.x.api.GraphqlObserver
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import java.util.Date
import org.json.JSONObject

private const val KEPT = 100
private val errors = ArrayDeque<String>()

@Export
fun watch() {
    register(PartialErrors)
    register(Failures)
}

@Export
fun copy(context: Context) {
    val log = synchronized(errors) { errors.joinToString("\n") }
    if (log.isEmpty()) return context.showToast(XStrings.serverErrorsEmpty, Toast.LENGTH_SHORT)
    context.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("X server errors", log))
    context.showToast(XStrings.serverErrorsCopied, Toast.LENGTH_SHORT)
}

/** Errors X reports inside an answer that otherwise succeeded. */
private object PartialErrors : GraphqlObserver {
    override val isEnabled: Boolean
        get() = XSettings.logServerErrors.value

    override fun observe(response: GraphqlResponse) {
        if ("\"errors\":[" in response.body) log(response.operation, 200, response.json)
    }
}

private object Failures : ApiFailureObserver {
    override val isEnabled: Boolean
        get() = XSettings.logServerErrors.value

    override fun observe(endpoint: String, status: Int, body: String) =
        log(endpoint, status, runCatching { JSONObject(body) }.getOrNull())
}

// Only what X says went wrong: requests and answers can hold private data.
private fun log(endpoint: String, status: Int, answer: JSONObject?) {
    val reasons = answer?.optJSONArray("errors")?.objects().orEmpty().map { "${it.opt("code") ?: "?"} ${it.optString("message")}" }
    if (status == 200 && reasons.isEmpty()) return
    synchronized(errors) {
        if (errors.size == KEPT) errors.removeFirst()
        errors.addLast("${Date()} $endpoint: HTTP $status ${reasons.joinToString("; ")}".trim())
    }
}
