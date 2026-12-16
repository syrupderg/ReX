// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("PostData")

package dev.syrup.rex.x.postactions

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.ScrollView
import app.reseam.runtime.Export
import dev.syrup.rex.bundle.ReseamPatches
import dev.syrup.rex.bundle.resumedActivity
import dev.syrup.rex.x.settings.XStrings

private val REPOST = setOf("Retweet", "UndoRetweet")

/** Shows what X knows about the post whose repost button is held. */
@Export
fun show(presenter: Any, event: Any): Boolean {
    if (heldAction(event)?.name !in REPOST) return false
    val activity = resumedActivity() ?: return false
    val data = indent(presentedPost(presenter).toString())
    val ui = ReseamPatches.bundle().ui(activity)
    val text = ui.text(data, ui.type.bodyMedium, ui.colors.onSurface).apply { setTextIsSelectable(true) }
    ui.dialog()
        .title(XStrings.postData)
        .view(ScrollView(activity).apply { addView(text) })
        .dismissAction(activity.getString(android.R.string.cancel))
        .action(activity.getString(android.R.string.copy)) {
            activity.getSystemService(ClipboardManager::class.java).setPrimaryClip(ClipData.newPlainText("X post", data))
        }
        .show()
    return true
}

/** Puts each field of a data class's text on its own line. */
private fun indent(text: String): String = buildString {
    var depth = 0
    var index = 0
    fun newLine() {
        append('\n')
        repeat(depth) { append("  ") }
    }
    while (index < text.length) {
        val char = text[index]
        val next = text.getOrNull(index + 1)
        when {
            (char == '(' && next == ')') || (char == '[' && next == ']') -> {
                append(char).append(next)
                index++
            }
            char == '(' || char == '[' -> {
                append(char)
                depth++
                newLine()
            }
            char == ')' || char == ']' -> {
                depth = (depth - 1).coerceAtLeast(0)
                newLine()
                append(char)
            }
            char == ',' && next == ' ' -> {
                append(char)
                newLine()
                index++
            }
            else -> append(char)
        }
        index++
    }
}
