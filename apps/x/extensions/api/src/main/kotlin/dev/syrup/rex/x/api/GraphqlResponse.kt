// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.api

import org.json.JSONObject

/** One GraphQL response from X, parsed on first use and shared by every rewriter. */
class GraphqlResponse(
    val operation: String,
    variables: String?,
    val body: String,
    private val load: (cursor: String) -> GraphqlResponse? = { null },
) {
    val variables: JSONObject? by lazy { variables?.let(::JSONObject) }
    val json: JSONObject by lazy { JSONObject(body) }

    /** Loads the page of this list at [cursor], as X sent it. Null when that fails. */
    fun page(cursor: String): GraphqlResponse? = load(cursor)
}

/** Changes X's GraphQL responses before the app parses them. Rewriters run in the order they register. */
interface GraphqlRewriter {
    val isEnabled: Boolean

    /** Edits [GraphqlResponse.json] in place and returns whether it changed anything. */
    fun rewrite(response: GraphqlResponse): Boolean
}

/** Reads X's GraphQL responses as the app gets them, after every rewriter. Runs on OkHttp's thread. */
interface GraphqlObserver {
    val isEnabled: Boolean

    fun observe(response: GraphqlResponse)
}

/** Reads the requests X's API turns down: [observe] gets the endpoint's last path segment, the HTTP status and the answer. */
interface ApiFailureObserver {
    val isEnabled: Boolean

    fun observe(endpoint: String, status: Int, body: String)
}
