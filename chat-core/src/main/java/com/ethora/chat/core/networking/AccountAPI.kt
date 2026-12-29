package com.ethora.chat.core.networking

import com.ethora.chat.core.i18n.canonicalLocale
import com.ethora.chat.core.models.User
import com.ethora.chat.core.store.ChatStore
import com.ethora.chat.core.store.ReaderLanguageStore
import com.ethora.chat.core.store.UserStore
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.ResponseBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Query
import retrofit2.http.Url
import java.io.File

/**
 * Account endpoints of the settings screen. Port of web `networking/api-requests/user.api.ts`
 * and the React Native `changePassword`.
 *
 * Every call takes an absolute URL: the shared Retrofit instance is bound to the chat base URL,
 * and `v1` and `v2` paths live side by side, so [AccountService] builds the full URL itself.
 */
interface AccountAPI {
    /** `PUT /v1/users` with one profile field, e.g. `{"appLanguage": "fr-CA"}`. */
    @PUT
    suspend fun updateProfile(
        @Url url: String,
        @Body body: Map<String, String>
    ): Response<ResponseBody>

    /** `PUT /v1/users` with one switch: `{"isProfileOpen": false}` or `{"isAssetsOpen": false}`. */
    @PUT
    suspend fun updateVisibility(
        @Url url: String,
        @Body body: Map<String, Boolean>
    ): Response<ResponseBody>

    /** `PUT /v1/users` as multipart: name, description and an optional new picture. */
    @Multipart
    @PUT
    suspend fun updateProfileForm(
        @Url url: String,
        @Part parts: List<MultipartBody.Part>
    ): Response<ResponseBody>

    /** `GET /v2/files/`: the files the account uploaded. */
    @GET
    suspend fun listFiles(
        @Url url: String,
        @Query("limit") limit: Int,
        @Query("offset") offset: Int
    ): Response<ResponseBody>

    /** `PUT /v2/users/me/password`. */
    @PUT
    suspend fun changePassword(
        @Url url: String,
        @Body body: ChangePasswordRequest
    ): Response<ResponseBody>

    /** `DELETE /v1/users`: permanently deletes the account. */
    @DELETE
    suspend fun deleteAccount(@Url url: String): Response<ResponseBody>

    /** `GET /v1/users/exportData`: the account's data as a file. */
    @GET
    suspend fun exportData(@Url url: String): Response<ResponseBody>
}

/** Body of `PUT /v2/users/me/password`. */
data class ChangePasswordRequest(
    val currentPassword: String,
    val newPassword: String
)

/** One of the account's own files, for the profile's Media and Documents tabs. */
data class AccountFile(val name: String, val url: String, val mimetype: String, val previewUrl: String? = null) {
    val isImage: Boolean get() = mimetype.startsWith("image/")
    val isMedia: Boolean get() = isImage || mimetype.startsWith("video/")
}

/** Failure from an account call. [serverMessage] is the server's reason when it sent one, [status] the HTTP code. */
class AccountException(message: String, val serverMessage: String? = null, val status: Int? = null) : Exception(message)

/**
 * Account operations for the settings screen. Each returns a [Result]; the failure carries the
 * server's own reason when it gave one.
 */
object AccountService {
    private const val LANGUAGE_FIELD_APP = "appLanguage"
    private const val LANGUAGE_FIELD_CHAT = "chatLanguage"

    /** Chat base URL without its trailing `/v1` or `/v2`, so each call can name its own version. */
    internal fun apiRoot(baseUrl: String = ChatStore.getEffectiveBaseUrl()): String =
        baseUrl.trim().trimEnd('/').replace(Regex("/v[12]$"), "")

    private fun api(): AccountAPI = ApiClient.createService(AccountAPI::class.java)

    private fun languagesEnabled(): Boolean =
        ChatStore.getConfig()?.settings?.languages?.enabled == true

    /**
     * Set the interface language. Applied at once on the device; written to the profile only when
     * the Language card is enabled. A failed write keeps the local choice.
     */
    suspend fun setAppLanguage(locale: String): Result<Unit> {
        val canonical = canonicalLocale(locale)
            ?: return Result.failure(IllegalArgumentException("Not a language tag: $locale"))
        ReaderLanguageStore.setUiLanguage(canonical)
        return if (languagesEnabled()) updateProfileField(LANGUAGE_FIELD_APP, canonical) else Result.success(Unit)
    }

    /** Set the language messages are translated into. Same rules as [setAppLanguage]. */
    suspend fun setChatLanguage(locale: String): Result<Unit> {
        val canonical = canonicalLocale(locale)
            ?: return Result.failure(IllegalArgumentException("Not a language tag: $locale"))
        ReaderLanguageStore.setChatLanguage(canonical)
        return if (languagesEnabled()) updateProfileField(LANGUAGE_FIELD_CHAT, canonical) else Result.success(Unit)
    }

    /** One field per request, so writing one language never rewrites the other. */
    suspend fun updateProfileField(field: String, value: String): Result<Unit> = runCatching {
        val response = api().updateProfile(apiRoot() + "/v1/users", mapOf(field to value))
        ensureSuccess(response.code(), response.errorBody(), "update-profile")
        UserStore.currentUser.value?.let { user ->
            val updated = when (field) {
                LANGUAGE_FIELD_APP -> user.copy(appLanguage = value)
                LANGUAGE_FIELD_CHAT -> user.copy(chatLanguage = value)
                else -> user
            }
            UserStore.setUser(updated)
        }
        Unit
    }

    /** Saves name, description and, when [picture] is set, a new profile picture; the signed-in user follows. */
    suspend fun updateProfile(
        firstName: String,
        lastName: String,
        description: String,
        picture: File? = null,
        pictureMime: String = "image/jpeg"
    ): Result<Unit> = runCatching {
        val parts = buildList {
            picture?.let {
                add(MultipartBody.Part.createFormData("file", it.name, it.asRequestBody(pictureMime.toMediaTypeOrNull())))
            }
            add(MultipartBody.Part.createFormData("firstName", firstName))
            add(MultipartBody.Part.createFormData("lastName", lastName))
            add(MultipartBody.Part.createFormData("description", description))
        }
        val response = api().updateProfileForm(apiRoot() + "/v1/users", parts)
        ensureSuccess(response.code(), response.errorBody(), "update-profile")
        val saved = userOf(response.body()?.string())
        UserStore.currentUser.value?.let { user ->
            UserStore.setUser(
                user.copy(
                    firstName = saved?.str("firstName") ?: firstName,
                    lastName = saved?.str("lastName") ?: lastName,
                    description = saved?.str("description") ?: description,
                    profileImage = saved?.str("profileImage") ?: user.profileImage
                )
            )
        }
        Unit
    }

    /** Who can see the profile: everyone, or only people with permission or a link. */
    suspend fun setProfileOpen(open: Boolean): Result<Unit> =
        setVisibility("isProfileOpen", open) { it.copy(isProfileOpen = open) }

    /** Whether everyone who sees the profile sees every document. */
    suspend fun setAssetsOpen(open: Boolean): Result<Unit> =
        setVisibility("isAssetsOpen", open) { it.copy(isAssetsOpen = open) }

    private suspend fun setVisibility(field: String, value: Boolean, change: (User) -> User): Result<Unit> = runCatching {
        val response = api().updateVisibility(apiRoot() + "/v1/users", mapOf(field to value))
        ensureSuccess(response.code(), response.errorBody(), "update-visibility")
        UserStore.currentUser.value?.let { UserStore.setUser(change(it)) }
        Unit
    }

    /** The account's own files, newest as the server sends them. */
    suspend fun listFiles(limit: Int = 100, offset: Int = 0): Result<List<AccountFile>> = runCatching {
        val response = api().listFiles(apiRoot() + "/v2/files/", limit, offset)
        ensureSuccess(response.code(), response.errorBody(), "list-files")
        parseFiles(response.body()?.string())
    }

    /** `{results|items: [...]}`; the names of the fields differ between deployments. */
    internal fun parseFiles(body: String?): List<AccountFile> {
        val root = jsonObject(body) ?: return emptyList()
        val rows = (root.get("results")?.takeIf { it.isJsonArray } ?: root.get("items")?.takeIf { it.isJsonArray })
            ?.asJsonArray ?: return emptyList()
        return rows.mapNotNull { row ->
            val file = row.takeIf { it.isJsonObject }?.asJsonObject ?: return@mapNotNull null
            val url = file.str("location")
                ?: file.get("locations")?.takeIf { it.isJsonArray }?.asJsonArray?.firstOrNull()?.takeIf { it.isJsonPrimitive }?.asString
                ?: file.str("url")
                ?: return@mapNotNull null
            AccountFile(
                name = file.str("originalname") ?: file.str("filename") ?: file.str("documentName") ?: file.str("name")
                    ?: url.substringBefore('?').substringAfterLast('/'),
                url = url,
                mimetype = file.str("mimetype").orEmpty(),
                previewUrl = file.str("locationPreview")
            )
        }
    }

    private fun jsonObject(body: String?): JsonObject? =
        runCatching { JsonParser.parseString(body.orEmpty()).takeIf { it.isJsonObject }?.asJsonObject }.getOrNull()

    /** The `user` of an update response. */
    private fun userOf(body: String?): JsonObject? =
        jsonObject(body)?.get("user")?.takeIf { it.isJsonObject }?.asJsonObject

    private fun JsonObject.str(key: String): String? =
        get(key)?.takeIf { it.isJsonPrimitive }?.asString?.takeIf { it.isNotBlank() }

    /** `PUT /v2/users/me/password`. */
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> = runCatching {
        val response = api().changePassword(
            apiRoot() + "/v2/users/me/password",
            ChangePasswordRequest(currentPassword, newPassword)
        )
        ensureSuccess(response.code(), response.errorBody(), "change-password")
        Unit
    }

    /** `DELETE /v1/users`. The caller tears the session down afterwards. */
    suspend fun deleteAccount(): Result<Unit> = runCatching {
        val response = api().deleteAccount(apiRoot() + "/v1/users")
        ensureSuccess(response.code(), response.errorBody(), "delete-account")
        Unit
    }

    /** `GET /v1/users/exportData`. The bytes of the exported file. */
    suspend fun exportData(): Result<ByteArray> = runCatching {
        val response = api().exportData(apiRoot() + "/v1/users/exportData")
        if (!response.isSuccessful) {
            throw AccountException(
                "export-data failed: HTTP ${response.code()}",
                serverMessageOf(response.errorBody()?.string()),
                response.code()
            )
        }
        response.body()?.bytes() ?: ByteArray(0)
    }

    private fun ensureSuccess(code: Int, errorBody: ResponseBody?, op: String) {
        if (code in 200..299) return
        val raw = errorBody?.string()
        throw AccountException("$op failed: HTTP $code", serverMessageOf(raw), code)
    }

    /** The reason the server gave: its `message` or `error` field, when the body is JSON. */
    internal fun serverMessageOf(body: String?): String? {
        if (body.isNullOrBlank()) return null
        return try {
            val obj = JsonParser.parseString(body).takeIf { it.isJsonObject }?.asJsonObject ?: return null
            listOf("message", "error").firstNotNullOfOrNull { key ->
                obj.get(key)?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }?.asString
            }
        } catch (e: Exception) {
            null
        }
    }
}
