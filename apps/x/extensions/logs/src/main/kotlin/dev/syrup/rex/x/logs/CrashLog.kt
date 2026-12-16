// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("CrashLog")

package dev.syrup.rex.x.logs

import android.content.Context
import android.os.Build
import android.widget.Toast
import app.reseam.runtime.Export
import dev.syrup.rex.bundle.Logger
import dev.syrup.rex.bundle.saveToDownloads
import dev.syrup.rex.bundle.showToast
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import java.io.File
import java.util.Date

private const val MIME_TYPE = "text/plain"

private fun Context.crashLog() = File(filesDir, "reseam-crash.txt")

/** Writes each crash down before the app's own handlers, which end the process. */
@Export
fun keep(context: Context) {
    val app = context.applicationContext ?: context
    val next = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        if (XSettings.keepCrashLog.value) runCatching { app.crashLog().writeText(app.report(thread, error)) }
        next?.uncaughtException(thread, error)
    }
}

@Export
fun save(context: Context) {
    val log = context.crashLog()
    if (!log.exists()) return context.showToast(XStrings.crashLogEmpty, Toast.LENGTH_SHORT)
    val saved = runCatching { context.saveToDownloads("x-crash-${log.lastModified()}.txt", MIME_TYPE, log.readBytes()) }
        .onFailure { Logger.error(it) { "Couldn't save the crash log" } }
        .isSuccess
    context.showToast(if (saved) XStrings.crashLogSaved else XStrings.crashLogFailed, Toast.LENGTH_SHORT)
}

private fun Context.report(thread: Thread, error: Throwable): String = buildString {
    val version = packageManager.getPackageInfo(packageName, 0).versionName
    appendLine(Date())
    appendLine("X $version, Android ${Build.VERSION.RELEASE}, ${Build.MANUFACTURER} ${Build.MODEL}")
    appendLine("Thread ${thread.name}")
    append(error.stackTraceToString())
}
