package com.ethora.chat.core.networking

import com.ethora.chat.core.store.ChatStore
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.HEAD
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Url

/** Trust & Safety routes (web `trustSafety.api.ts`). All v2, so called by absolute URL. */
interface TrustSafetyAPI {
    @GET
    suspend fun get(@Url url: String): Response<JsonElement>

    @PUT
    suspend fun put(@Url url: String, @Body body: Map<String, String>): Response<JsonElement>

    @POST
    suspend fun post(@Url url: String, @Body body: Map<String, List<String>>): Response<JsonElement>

    @HEAD
    suspend fun head(@Url url: String): Response<Void>
}

/** App policy: is the sensitive-media age gate on (unknown counts as on). */
data class TrustSafetyPolicy(val enabled: Boolean, val ageGate: Boolean)

data class AgeStatus(
    val birthYear: Int?,
    val isAdult: Boolean?,
    val declaredAt: String?,
    val canDeclareAdult: Boolean = true
)

/** Probe of a media original (web `fileAccessProbe.ts`). */
enum class FileAccess { OK, AGE_REQUIRED, MODERATION, FORBIDDEN, UNKNOWN }

class AgeLockedException : Exception("AGE_LOCKED")

object TrustSafetyAPIHelper {
    private fun api() = ApiClient.createService<TrustSafetyAPI>(ChatStore.getEffectiveBaseUrl())

    /** API root without its `/v1` or `/v2` suffix. */
    internal fun root(baseUrl: String = ChatStore.getEffectiveBaseUrl()): String =
        baseUrl.trimEnd('/').replace(Regex("/v[12]$", RegexOption.IGNORE_CASE), "")

    suspend fun policy(appId: String): TrustSafetyPolicy {
        val response = api().get("${root()}/v2/apps/$appId/trust-safety")
        if (!response.isSuccessful) throw Exception("trust-safety ${response.code()}")
        return parsePolicy(response.body())
    }

    suspend fun age(): AgeStatus {
        val response = api().get("${root()}/v2/users/me/age")
        if (!response.isSuccessful) throw Exception("age ${response.code()}")
        return parseAge(response.body())
    }

    /** Declares the date of birth (`YYYY-MM-DD`). Throws [AgeLockedException] on 409 / AGE_LOCKED. */
    suspend fun declareAge(dateOfBirth: String): AgeStatus {
        val response = api().put("${root()}/v2/users/me/age", mapOf("dateOfBirth" to dateOfBirth))
        if (!response.isSuccessful) {
            val code = AuthAPIHelper.errorCodeOf(response.errorBody()?.string())
            if (response.code() == 409 || code == "AGE_LOCKED") throw AgeLockedException()
            throw Exception("age ${response.code()}")
        }
        return parseAge(response.body())
    }

    /** Localparts among [usernames] that are suspended. Throws with the status on failure. */
    suspend fun suspendedStatus(usernames: List<String>): Set<String> {
        val response = api().post("${root()}/v2/users/suspended-status", mapOf("xmppUsernames" to usernames))
        if (!response.isSuccessful) throw HttpStatusException(response.code())
        return parseSuspended(response.body())
    }

    /** HEAD the original of a media file; never throws. */
    suspend fun probe(url: String): FileAccess = try {
        val response = api().head(url)
        classifyProbe(response.code(), response.headers()["X-Ethora-Block"])
    } catch (e: Exception) {
        FileAccess.UNKNOWN
    }

    // ---- Parsing (pure) ----

    private fun payload(body: JsonElement?): JsonObject? {
        val root = body?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        return listOf("data", "result").firstNotNullOfOrNull { root.get(it)?.takeIf { e -> e.isJsonObject }?.asJsonObject } ?: root
    }

    private fun JsonObject.bool(key: String): Boolean? = get(key)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive?.let {
        when {
            it.isBoolean -> it.asBoolean
            it.isString -> when (it.asString.trim().lowercase()) { "true" -> true; "false" -> false; else -> null }
            else -> null
        }
    }

    internal fun parsePolicy(body: JsonElement?): TrustSafetyPolicy {
        val p = payload(body)
        val effective = p?.get("effective")?.takeIf { it.isJsonObject }?.asJsonObject
        return TrustSafetyPolicy(
            enabled = p?.bool("enabled") ?: false,
            ageGate = p?.bool("ageGate") ?: effective?.bool("ageGate") ?: true
        )
    }

    internal fun parseAge(body: JsonElement?): AgeStatus {
        val p = payload(body)
        val a = p?.get("age")?.takeIf { it.isJsonObject }?.asJsonObject ?: p
        val year = a?.get("birthYear")?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }?.asInt?.takeIf { it > 0 }
        return AgeStatus(
            birthYear = year,
            isAdult = a?.bool("isAdult"),
            declaredAt = a?.get("declaredAt")?.takeIf { it.isJsonPrimitive }?.asString,
            canDeclareAdult = a?.bool("canDeclareAdult") ?: true
        )
    }

    internal fun parseSuspended(body: JsonElement?): Set<String> {
        val arr = when {
            body == null -> null
            body.isJsonArray -> body.asJsonArray
            else -> payload(body)?.get("suspended")?.takeIf { it.isJsonArray }?.asJsonArray
        } ?: return emptySet()
        return arr.mapNotNull { it.takeIf { e -> e.isJsonPrimitive }?.asString?.substringBefore('@') }.toSet()
    }

    internal fun classifyProbe(status: Int, block: String?): FileAccess = when {
        status in 200..399 -> FileAccess.OK
        status == 403 && block?.trim()?.lowercase() == "age-required" -> FileAccess.AGE_REQUIRED
        status == 403 && block?.trim()?.lowercase() == "moderation" -> FileAccess.MODERATION
        status == 403 -> FileAccess.FORBIDDEN
        else -> FileAccess.UNKNOWN
    }
}

class HttpStatusException(val status: Int) : Exception("HTTP $status")
