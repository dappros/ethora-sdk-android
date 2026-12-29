package com.ethora.chat.core.config

import com.ethora.chat.core.models.User

/**
 * Google login configuration
 */
data class GoogleLoginConfig(
    val enabled: Boolean,
    val firebaseConfig: FirebaseConfig
)

/**
 * JWT login configuration
 */
data class JWTLoginConfig(
    val token: String,
    val enabled: Boolean
)

/**
 * User login configuration (pre-authenticated user)
 */
data class UserLoginConfig(
    val enabled: Boolean,
    val user: User?
)

/** How the session is checked on start (RN `initBeforeLoadAuth`). */
data class InitBeforeLoadAuthConfig(
    /** Path (from the API root) or absolute URL that returns the signed-in user. */
    val myEndpoint: String? = null
)

/** Which backend route resolves an unknown message sender (RN `userLookupRoute`). */
enum class UserLookupRoute { AUTO, V1, V2 }

/**
 * Custom login configuration with custom login function
 */
data class CustomLoginConfig(
    val enabled: Boolean,
    val loginFunction: suspend () -> User?
)
