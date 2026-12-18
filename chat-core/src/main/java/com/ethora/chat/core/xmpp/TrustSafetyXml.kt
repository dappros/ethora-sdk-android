package com.ethora.chat.core.xmpp

import com.ethora.chat.core.models.Moderation

/**
 * Trust & Safety wire format (web `helpers/moderation.ts`, `sensitiveMedia.ts`,
 * `peerSuspendedBounce.ts`). Pure functions over raw XML so every shape is unit-tested.
 */
object TrustSafetyXml {
    const val MODERATION_NS = "urn:ethora:moderation"

    private val MODERATION_TAG = Regex("<moderation\\b[^>]*>")
    private val BODY = Regex("<body\\b[^>]*>(.*?)</body>", RegexOption.DOT_MATCHES_ALL)

    /** `isSensitive="true"` (and its category) on the message `<data>`. */
    fun sensitiveOf(dataXml: String): Pair<Boolean, String?> {
        val flagged = extractAttribute(dataXml, "isSensitive")?.trim()?.equals("true", ignoreCase = true) == true
        return flagged to extractAttribute(dataXml, "sensitiveCategory")?.takeIf { flagged && it.isNotBlank() }
    }

    /** Web `normalizeModerationAction`: null for unknown actions. */
    fun normalizeAction(raw: String?): String? = when (raw?.trim()?.lowercase()) {
        "blur", "blurred" -> Moderation.BLUR
        "hide", "hidden" -> Moderation.HIDDEN
        "delete", "deleted" -> Moderation.DELETED
        "restore", "restored", "keep" -> Moderation.RESTORE
        "mask", "masked" -> Moderation.MASKED
        else -> null
    }

    private fun moderationAttrs(xml: String): Map<String, String>? {
        val tag = MODERATION_TAG.find(xml)?.value ?: return null
        if (extractAttribute(tag, "xmlns") != MODERATION_NS) return null
        val names = listOf("action", "category", "by", "stanza-id", "origin-id", "user", "mask-name")
        return names.mapNotNull { name -> extractAttribute(tag, name)?.let { name to it } }.toMap()
    }

    /** The state marker on a message itself (archived or live): blur, hidden or deleted. */
    fun marker(xml: String): Moderation? {
        val attrs = moderationAttrs(xml) ?: return null
        val action = normalizeAction(attrs["action"]) ?: return null
        if (action != Moderation.BLUR && action != Moderation.HIDDEN && action != Moderation.DELETED) return null
        return Moderation(action, attrs["category"]?.takeIf { it.isNotBlank() }, attrs["by"]?.takeIf { it.isNotBlank() })
    }

    /** A live moderation notice: bodiless, names a target by stanza-id, origin-id or user. */
    data class Notice(
        val action: String,
        val category: String?,
        val by: String?,
        val stanzaId: String?,
        val originId: String?,
        val user: String?,
        val maskName: Boolean
    )

    fun notice(xml: String): Notice? {
        val attrs = moderationAttrs(xml) ?: return null
        val stanzaId = attrs["stanza-id"]?.takeIf { it.isNotBlank() }
        val originId = attrs["origin-id"]?.takeIf { it.isNotBlank() }
        val user = attrs["user"]?.takeIf { it.isNotBlank() }
        if (stanzaId == null && originId == null && user == null) return null
        if (BODY.find(xml)?.groupValues?.get(1)?.isNotBlank() == true) return null
        val action = normalizeAction(attrs["action"]) ?: return null
        return Notice(
            action = action,
            category = attrs["category"]?.takeIf { it.isNotBlank() },
            by = attrs["by"]?.takeIf { it.isNotBlank() },
            stanzaId = stanzaId,
            originId = originId,
            user = user,
            maskName = attrs["mask-name"]?.trim()?.lowercase() == "true"
        )
    }

    /** A suspension rewrote the sender to "Suspended account" (web `isMaskedSenderName`). */
    fun isMaskedSender(firstName: String?, lastName: String?, fullName: String?): Boolean {
        val first = firstName?.trim()?.lowercase()
        val last = lastName?.trim()?.lowercase()
        if (first == "suspended" && last == "account") return true
        return fullName?.trim()?.lowercase() == "suspended account"
    }

    /** `<message type="error"><error><suspended xmlns="urn:ethora:moderation"/></error>`. */
    fun isSuspendedBounce(xml: String): Boolean {
        val error = xml.substringAfter("<error", "")
        if (error.isEmpty()) return false
        val tag = Regex("<suspended\\b[^>]*>").find(error)?.value ?: return false
        return extractAttribute(tag, "xmlns") == MODERATION_NS
    }
}
