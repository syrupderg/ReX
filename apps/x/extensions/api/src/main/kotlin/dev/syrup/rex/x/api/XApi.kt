// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("XApi")

package dev.syrup.rex.x.api

import app.reseam.runtime.Export
import dev.syrup.rex.bundle.Logger
import java.util.concurrent.CopyOnWriteArrayList
import okhttp3.HttpUrl
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.RequestBody
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.json.JSONObject

private const val API_HOST = "api.x.com"
private val JSON = "application/json".toMediaType()
private val rewriters = CopyOnWriteArrayList<GraphqlRewriter>()
private val observers = CopyOnWriteArrayList<GraphqlObserver>()
private val responders = CopyOnWriteArrayList<ApiResponder>()
private val failureObservers = CopyOnWriteArrayList<ApiFailureObserver>()

fun register(rewriter: GraphqlRewriter) {
    rewriters.addIfAbsent(rewriter)
}

fun register(observer: GraphqlObserver) {
    observers.addIfAbsent(observer)
}

fun register(responder: ApiResponder) {
    responders.addIfAbsent(responder)
}

fun register(observer: ApiFailureObserver) {
    failureObservers.addIfAbsent(observer)
}

@Export
fun install(builder: OkHttpClient.Builder?) {
    if (builder == null || builder.interceptors().any { it is XApiInterceptor }) return
    builder.addInterceptor(XApiInterceptor)
}

/** The bytes a request sends. Filled in by the patch, since it writes them through the app's own okio. */
@Export
external fun requestBytes(body: RequestBody): ByteArray

private object XApiInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        if (request.url.host != API_HOST) return chain.proceed(request)
        answer(request)?.let { return it }
        val response = chain.proceed(request)
        return if (response.code < 400) rewrite(chain, request, response) else reportFailure(request, response)
    }

    private fun reportFailure(request: Request, response: Response): Response {
        val watching = failureObservers.filter { it.isEnabled }
        if (watching.isEmpty()) return response
        val type = response.body.contentType()
        val body = response.body.string()
        watching.forEach { observer ->
            runCatching { observer.observe(request.url.pathSegments.last(), response.code, body) }
                .onFailure { Logger.error(it) { "${observer::class.simpleName} failed on ${request.url.encodedPath}" } }
        }
        return response.newBuilder().body(body.toResponseBody(type)).build()
    }

    private fun answer(request: Request): Response? {
        val path = request.url.encodedPath
        val enabled = responders.filter { it.isEnabled && it.path == path }
        if (enabled.isEmpty()) return null
        val apiRequest = ApiRequest(path) { request.body?.let(::requestBytes) }
        val body = enabled.firstNotNullOfOrNull { it.tryRespond(apiRequest) } ?: return null
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(body.toResponseBody(JSON))
            .build()
    }

    private fun rewrite(chain: Interceptor.Chain, request: Request, response: Response): Response {
        val enabled = rewriters.filter { it.isEnabled }
        val watching = observers.filter { it.isEnabled }
        if (enabled.isEmpty() && watching.isEmpty() || !request.url.isGraphql || !response.isJson) return response
        val type = response.body.contentType()
        val graphql = graphqlResponse(chain, request, response)
        val changed = enabled.map { rewriter -> rewriter.tryRewrite(graphql) }.any { it }
        watching.forEach { it.tryObserve(graphql) }
        val body = if (changed) graphql.json.toString() else graphql.body
        return response.newBuilder().body(body.toResponseBody(type)).build()
    }

    private fun graphqlResponse(chain: Interceptor.Chain, request: Request, response: Response): GraphqlResponse =
        GraphqlResponse(request.url.pathSegments.last(), request.url.queryParameter("variables"), response.body.string()) { cursor ->
            runCatching { loadPage(chain, request, cursor) }
                .onFailure { Logger.warn(it) { "Next page failed for ${request.url.encodedPath}" } }
                .getOrNull()
        }

    /** Repeats [request] for another page of its list. */
    private fun loadPage(chain: Interceptor.Chain, request: Request, cursor: String): GraphqlResponse? {
        val variables = JSONObject(request.url.queryParameter("variables") ?: return null).put("cursor", cursor)
        val url = request.url.newBuilder().setQueryParameter("variables", variables.toString()).build()
        val next = request.newBuilder().url(url).build()
        val response = chain.proceed(next)
        if (response.isJson) return graphqlResponse(chain, next, response)
        response.close()
        return null
    }

    private fun GraphqlRewriter.tryRewrite(response: GraphqlResponse): Boolean =
        runCatching { rewrite(response) }
            .onFailure { Logger.error(it) { "${this::class.simpleName} failed on ${response.operation}" } }
            .getOrDefault(false)

    private fun GraphqlObserver.tryObserve(response: GraphqlResponse) {
        runCatching { observe(response) }
            .onFailure { Logger.error(it) { "${this::class.simpleName} failed on ${response.operation}" } }
    }

    private fun ApiResponder.tryRespond(request: ApiRequest): String? =
        runCatching { respond(request) }
            .onFailure { Logger.error(it) { "${this::class.simpleName} failed on ${request.path}" } }
            .getOrNull()

    private val HttpUrl.isGraphql: Boolean
        get() = encodedPath.startsWith("/graphql/")

    private val Response.isJson: Boolean
        get() = code == 200 && body.contentType()?.subtype == "json"
}
