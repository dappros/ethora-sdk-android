package com.ethora.chat.core.call.booking

import com.ethora.chat.core.networking.ApiClient
import com.ethora.chat.core.networking.AuthAPIHelper
import com.ethora.chat.core.store.ChatStore
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** `/v1/chats/calls/scheduled` (web `scheduledCalls.api.ts`). */
interface ScheduledCallsAPI {
    @POST("chats/calls/scheduled")
    suspend fun create(@Body body: Map<String, @JvmSuppressWildcards Any>): Response<JsonElement>

    @GET("chats/calls/scheduled")
    suspend fun list(@Query("chatName") chatName: String?, @Query("from") from: String?, @Query("to") to: String?): Response<JsonElement>

    @GET("chats/calls/scheduled/{slug}")
    suspend fun get(@Path("slug") slug: String): Response<JsonElement>

    @PATCH("chats/calls/scheduled/{slug}")
    suspend fun update(@Path("slug") slug: String, @Body body: Map<String, @JvmSuppressWildcards Any>): Response<JsonElement>

    @DELETE("chats/calls/scheduled/{slug}")
    suspend fun cancel(@Path("slug") slug: String): Response<JsonElement>
}

/** Web `ScheduledCallApiError`: reason `not-found`, `not-a-member`, `forbidden`, `invalid`, `conflict`, `network`. */
class ScheduledCallApiError(val status: Int?, val reason: String, val code: String? = null) : Exception(reason)

object ScheduledCallsAPIHelper {
    private fun api() = ApiClient.createService<ScheduledCallsAPI>(ChatStore.getEffectiveBaseUrl())

    suspend fun createScheduledCall(input: Map<String, Any>): Pair<ScheduledCall, ScheduledCallLinks> =
        call { api().create(input) }.let { parseCallEnvelope(it) }

    suspend fun listScheduledCalls(chatName: String? = null, from: String? = null, to: String? = null): List<Pair<ScheduledCall, ScheduledCallLinks>> {
        val body = call { api().list(chatName, from, to) }
        val items = body?.takeIf { it.isJsonObject }?.asJsonObject?.get("items")?.takeIf { it.isJsonArray }?.asJsonArray ?: return emptyList()
        return items.mapNotNull { runCatching { parseCallEnvelope(it) }.getOrNull() }
    }

    suspend fun getScheduledCall(slug: String): ScheduledCallDetails {
        val body = call { api().get(slug) }
        val (scheduled, links) = parseCallEnvelope(body)
        val chat = body?.asJsonObject?.get("chat")?.takeIf { it.isJsonObject }?.asJsonObject
        val jid = chat?.str("jid") ?: throw ScheduledCallApiError(null, "network")
        return ScheduledCallDetails(scheduled, links, jid, chat.str("name"), chat.str("title"), chat.str("type"))
    }

    suspend fun updateScheduledCall(slug: String, changes: Map<String, Any>): Pair<ScheduledCall, ScheduledCallLinks> =
        call { api().update(slug, changes) }.let { parseCallEnvelope(it) }

    suspend fun cancelScheduledCall(slug: String): ScheduledCall =
        parseCallEnvelope(call { api().cancel(slug) }).first

    private suspend fun call(block: suspend () -> Response<JsonElement>): JsonElement? {
        val response = try {
            block()
        } catch (e: Exception) {
            throw ScheduledCallApiError(null, "network")
        }
        if (response.isSuccessful) return response.body()
        val raw = response.errorBody()?.string()
        throw errorFor(response.code(), raw)
    }

    internal fun errorFor(status: Int, body: String?): ScheduledCallApiError {
        val code = AuthAPIHelper.errorCodeOf(body)
        val error = runCatching {
            com.google.gson.JsonParser.parseString(body.orEmpty()).asJsonObject.get("error")?.takeIf { it.isJsonPrimitive }?.asString
        }.getOrNull()
        val reason = when (status) {
            404 -> "not-found"
            403 -> if (error == null || error == "not-a-member") "not-a-member" else "forbidden"
            400, 422 -> "invalid"
            409 -> "conflict"
            else -> "network"
        }
        return ScheduledCallApiError(status, reason, code)
    }

    /** `{scheduledCall, links}`; a missing call or slug is a bad response. */
    internal fun parseCallEnvelope(body: JsonElement?): Pair<ScheduledCall, ScheduledCallLinks> {
        val root = body?.takeIf { it.isJsonObject }?.asJsonObject ?: throw ScheduledCallApiError(null, "network")
        val c = root.get("scheduledCall")?.takeIf { it.isJsonObject }?.asJsonObject ?: throw ScheduledCallApiError(null, "network")
        val slug = c.str("slug") ?: throw ScheduledCallApiError(null, "network")
        val l = root.get("links")?.takeIf { it.isJsonObject }?.asJsonObject
        return ScheduledCall(
            id = c.str("id") ?: c.str("_id"),
            chatName = c.str("chatName").orEmpty(),
            chatType = c.str("chatType"),
            createdBy = c.str("createdBy"),
            title = c.str("title").orEmpty(),
            description = c.str("description"),
            startAt = c.str("startAt").orEmpty(),
            durationMinutes = c.get("durationMinutes")?.takeIf { it.isJsonPrimitive }?.asDouble?.toInt() ?: ScheduledCallRules.DEFAULT_DURATION,
            timezone = c.str("timezone"),
            kind = if (c.str("kind") == "audio") "audio" else "video",
            slug = slug,
            status = c.str("status") ?: "scheduled"
        ) to ScheduledCallLinks(l?.str("join"), l?.str("ics"), l?.str("google"), l?.str("outlook"))
    }

    private fun JsonObject.str(k: String): String? = get(k)?.takeIf { it.isJsonPrimitive }?.asString
}
