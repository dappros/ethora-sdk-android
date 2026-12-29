package com.ethora.chat.core.networking

import com.ethora.chat.core.models.User
import com.google.gson.Gson
import com.google.gson.JsonElement
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Url

/** Reads the signed-in user, to check and refresh a stored session on start. */
interface MyUserAPI {
    @GET
    suspend fun getMyUser(@Url url: String, @Header("Authorization") authorization: String): Response<JsonElement>
}

/** The server answered, with an error status. */
class ApiStatusException(val status: Int) : Exception("HTTP $status") {
    val isAuth: Boolean get() = status == 401 || status == 403
}

object MyUserHelper {
    const val DEFAULT_ENDPOINT = "/v1/users/my"

    /** [endpoint] is a path from the API root, or an absolute URL. */
    internal fun resolveUrl(endpoint: String?, apiRoot: String): String {
        val value = endpoint?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_ENDPOINT
        if (value.startsWith("http://") || value.startsWith("https://")) return value
        return apiRoot.trimEnd('/') + "/" + value.trimStart('/')
    }

    /** The body is `{ "user": {...} }` or the user itself. Null when neither has an id. */
    internal fun parse(body: JsonElement?): User? {
        val root = body?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        val user = root.get("user")?.takeIf { it.isJsonObject }?.asJsonObject ?: root
        if (user.get("_id")?.isJsonPrimitive != true) return null
        return runCatching { Gson().fromJson(user, UserResponse::class.java).toUser() }.getOrNull()
    }

    suspend fun fetch(token: String, endpoint: String?): User? {
        val url = resolveUrl(endpoint, AccountService.apiRoot())
        val response = ApiClient.createService(MyUserAPI::class.java).getMyUser(url, token)
        if (!response.isSuccessful) throw ApiStatusException(response.code())
        return parse(response.body())
    }
}
