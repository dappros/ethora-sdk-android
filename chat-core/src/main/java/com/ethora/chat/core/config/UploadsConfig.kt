package com.ethora.chat.core.config

/**
 * Upload route (web `uploads.endpoint`): `auto` (default) tries `POST /v2/files/secure` and
 * falls back to `POST /v1/files/` on the known rejection; `secure` never falls back; `legacy`
 * never calls the secure route.
 */
data class UploadsConfig(val endpoint: String = AUTO) {
    companion object {
        const val AUTO = "auto"
        const val SECURE = "secure"
        const val LEGACY = "legacy"
    }
}

/**
 * Web `remoteAppearance`: read the visual config published for [appId] from
 * `GET {origin}/v2/chat-component/config` and lay it over the host config. The first paint
 * waits at most [initialWaitMs].
 */
data class RemoteAppearanceConfig(
    val appId: String,
    val baseUrl: String? = null,
    val initialWaitMs: Long = 2_500L
)
