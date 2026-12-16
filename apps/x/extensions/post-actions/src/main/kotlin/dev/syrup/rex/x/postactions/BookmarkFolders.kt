// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("BookmarkFolders")

package dev.syrup.rex.x.postactions

import android.app.Activity
import android.content.Intent
import android.net.Uri
import app.reseam.runtime.Export
import app.reseam.runtime.ui.Ui
import dev.syrup.rex.bundle.ReseamPatches
import dev.syrup.rex.bundle.objects
import dev.syrup.rex.bundle.resumedActivity
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import org.json.JSONArray
import org.json.JSONObject

private val BOOKMARK = setOf("AddToBookmarks", "RemoveFromBookmarks")

private data class SavedPost(val id: String, val author: String, val text: String)

private data class Folder(val name: String, val posts: List<SavedPost>)

/** Offers the folders for the post whose bookmark button is held. */
@Export
fun choose(presenter: Any, event: Any): Boolean {
    if (heldAction(event)?.name !in BOOKMARK) return false
    val activity = resumedActivity() ?: return false
    val post = presentedPost(presenter)
    FolderPicker(activity, SavedPost(postId(post).toString(), authorScreenName(post).orEmpty(), postText(post).orEmpty())).show()
    return true
}

@Export
fun open(activity: Activity) = FolderList(activity).show()

/** The folders with a switch each, on for those that hold [post]. */
private class FolderPicker(activity: Activity, private val post: SavedPost) {
    private val ui = ReseamPatches.bundle().ui(activity)
    private val screen = ui.listScreen(XStrings.bookmarkFolders, XStrings.bookmarkFoldersSearch)

    fun show() {
        render()
        screen.show()
    }

    private fun render() {
        val add = ui.listItem(XStrings.bookmarkFolderNew).chevron().onClick {
            ui.askName(XStrings.bookmarkFolderNew, "") { name ->
                if (load().any { it.name == name }) return@askName
                save(load() + Folder(name, listOf(post)))
                render()
            }
        }
        screen.clear().group(null, listOf(add)).group(null, load().map(::row))
    }

    private fun row(folder: Folder) = ui.listItem(folder.name).also { row ->
        val toggle = ui.switchView().apply { isChecked = folder.posts.any { it.id == post.id } }
        toggle.setOnCheckedChangeListener { _, checked ->
            change(folder.name) { saved ->
                val others = saved.posts.filter { it.id != post.id }
                saved.copy(posts = if (checked) listOf(post) + others else others)
            }
        }
        row.trailing(toggle).onClick { toggle.toggle() }
    }
}

/** Every folder, and the posts of the one that is open. */
private class FolderList(private val activity: Activity) {
    private val ui = ReseamPatches.bundle().ui(activity)
    private val screen = ui.listScreen(XStrings.bookmarkFolders, XStrings.bookmarkFoldersSearch)

    fun show() {
        renderFolders()
        screen.show()
    }

    private fun renderFolders() {
        val folders = load()
        screen.clear()
        if (folders.isEmpty()) screen.group(null, listOf(ui.listItem(XStrings.bookmarkFoldersEmpty)))
        screen.group(null, folders.map { folder ->
            ui.listItem(folder.name).supporting(folder.posts.size.toString()).chevron().onClick { renderFolder(folder.name) }
        })
    }

    private fun renderFolder(name: String) {
        val folder = load().firstOrNull { it.name == name } ?: return renderFolders()
        val all = ui.listItem(XStrings.bookmarkFoldersAll).onClick { renderFolders() }
        val rename = ui.listItem(XStrings.bookmarkFolderRename).onClick {
            ui.askName(XStrings.bookmarkFolderRename, name) { chosen ->
                if (load().any { it.name == chosen }) return@askName
                change(name) { it.copy(name = chosen) }
                renderFolder(chosen)
            }
        }
        val delete = ui.listItem(XStrings.bookmarkFolderDelete).onClick {
            ui.confirm(XStrings.bookmarkFolderDelete, name) {
                save(load().filter { it.name != name })
                renderFolders()
            }
        }
        screen.clear().group(null, listOf(all, rename, delete)).group(name, folder.posts.map { row(name, it) })
    }

    private fun row(folder: String, post: SavedPost) =
        ui.listItem("@${post.author}").supporting(post.text).onClick {
            ui.dialog()
                .title("@${post.author}")
                .message(post.text)
                .dismissAction(activity.getString(android.R.string.cancel))
                .action(XStrings.bookmarkFolderRemovePost) {
                    change(folder) { saved -> saved.copy(posts = saved.posts.filter { it.id != post.id }) }
                    renderFolder(folder)
                }
                .action(XStrings.bookmarkFolderOpenPost) { openPost(post) }
                .show()
        }

    private fun openPost(post: SavedPost) {
        val link = Intent(Intent.ACTION_VIEW, Uri.parse("https://x.com/i/status/${post.id}")).setPackage(activity.packageName)
        activity.startActivity(link)
    }
}

private fun Ui.askName(title: CharSequence, current: String, use: (String) -> Unit) {
    val name = textField(XStrings.bookmarkFolderName).text(current)
    dialog()
        .title(title)
        .view(name)
        .dismissAction(context.getString(android.R.string.cancel))
        .action(context.getString(android.R.string.ok)) { name.text.trim().takeIf(String::isNotEmpty)?.let(use) }
        .show()
}

private fun Ui.confirm(title: CharSequence, message: CharSequence, action: () -> Unit) {
    dialog()
        .title(title)
        .message(message)
        .dismissAction(context.getString(android.R.string.cancel))
        .action(context.getString(android.R.string.ok)) { action() }
        .show()
}

private fun load(): List<Folder> {
    val text = XSettings.savedBookmarkFolders.value.ifEmpty { return emptyList() }
    return JSONArray(text).objects().map { folder ->
        Folder(
            folder.getString("name"),
            folder.getJSONArray("posts").objects().map { SavedPost(it.getString("id"), it.getString("author"), it.getString("text")) },
        )
    }
}

private fun change(name: String, edit: (Folder) -> Folder) = save(load().map { if (it.name == name) edit(it) else it })

private fun save(folders: List<Folder>) {
    XSettings.savedBookmarkFolders.value = JSONArray(folders.map { folder ->
        val posts = folder.posts.map { JSONObject().put("id", it.id).put("author", it.author).put("text", it.text) }
        JSONObject().put("name", folder.name).put("posts", JSONArray(posts))
    }).toString()
}
