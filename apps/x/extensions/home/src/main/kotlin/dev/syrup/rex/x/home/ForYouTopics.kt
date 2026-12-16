// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("ForYouTopics")

package dev.syrup.rex.x.home

import android.app.Activity
import app.reseam.runtime.Export
import dev.syrup.rex.bundle.ReseamPatches
import dev.syrup.rex.bundle.descendants
import dev.syrup.rex.bundle.objects
import dev.syrup.rex.x.api.GraphqlObserver
import dev.syrup.rex.x.api.GraphqlResponse
import dev.syrup.rex.x.api.register
import dev.syrup.rex.x.settings.XSettings
import dev.syrup.rex.x.settings.XStrings
import org.json.JSONArray
import org.json.JSONObject

private data class Topic(val id: String, val name: String)

@Export
fun learnTopics() {
    register(TopicList)
}

/** The topics For You asks for: the ones picked in X for now, else the ones picked in settings. */
@Export
fun wanted(picked: List<*>?): List<*>? =
    if (picked.isNullOrEmpty()) chosen().toList().ifEmpty { picked } else picked

@Export
fun open(activity: Activity) {
    val ui = ReseamPatches.bundle().ui(activity)
    val topics = knownTopics()
    val rows = topics.map { topic ->
        val toggle = ui.switchView().apply { isChecked = topic.id in chosen() }
        toggle.setOnCheckedChangeListener { _, checked ->
            val ids = if (checked) chosen() + topic.id else chosen() - topic.id
            XSettings.chosenForYouTopics.value = ids.joinToString(",")
        }
        ui.listItem(topic.name).trailing(toggle).onClick { toggle.toggle() }
    }
    ui.listScreen(XStrings.forYouTopics, XStrings.forYouTopicsSearch)
        .group(null, rows.ifEmpty { listOf(ui.listItem(XStrings.forYouTopicsEmpty)) })
        .show()
}

/** X sends its topics with the For You tab's own filter menu. */
private object TopicList : GraphqlObserver {
    override val isEnabled = true

    override fun observe(response: GraphqlResponse) {
        if (response.operation != "HomeTimelineFilters") return
        val topics = response.json.descendants()
            .filter { it.optString("filter_type").equals("Topic", ignoreCase = true) }
            .flatMap { it.optJSONArray("filters")?.objects().orEmpty() }
            .map { JSONObject().put("id", it.getString("value")).put("name", it.getString("label")) }
            .toList()
        if (topics.isNotEmpty()) XSettings.knownForYouTopics.value = JSONArray(topics).toString()
    }
}

private fun chosen(): Set<String> = XSettings.chosenForYouTopics.value.split(',').filterTo(linkedSetOf(), String::isNotEmpty)

private fun knownTopics(): List<Topic> {
    val text = XSettings.knownForYouTopics.value.ifEmpty { return emptyList() }
    return JSONArray(text).objects().map { Topic(it.getString("id"), it.getString("name")) }
}
