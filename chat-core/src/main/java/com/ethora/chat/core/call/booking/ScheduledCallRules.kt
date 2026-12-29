package com.ethora.chat.core.call.booking

import com.ethora.chat.core.config.ChatConfig
import com.ethora.chat.core.config.VideoCallsConfig
import java.net.URI
import java.net.URLDecoder
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId

/** Web `ScheduledCall` (REST). */
data class ScheduledCall(
    val id: String? = null,
    val chatName: String,
    val chatType: String? = null,
    val createdBy: String? = null,
    val title: String,
    val description: String? = null,
    val startAt: String,
    val durationMinutes: Int,
    val timezone: String? = null,
    val kind: String = "video",
    val slug: String,
    val status: String = "scheduled"
)

data class ScheduledCallLinks(val join: String? = null, val ics: String? = null, val google: String? = null, val outlook: String? = null)

/** GET by slug: the call, its links and the chat it belongs to. */
data class ScheduledCallDetails(
    val call: ScheduledCall,
    val links: ScheduledCallLinks,
    val chatJid: String?,
    val chatName: String?,
    val chatTitle: String?,
    val chatType: String?
)

/** Web `ScheduledCallMeta`: what the room message carries (`<data type="scheduledCall">`). */
data class ScheduledCallMeta(
    val slug: String,
    val title: String,
    val startAt: String,
    val durationMinutes: Int,
    val kind: String,
    /** `scheduled`, `updated` or `cancelled`. */
    val status: String,
    val createdBy: String? = null,
    val joinUrl: String? = null,
    val icsUrl: String? = null,
    val googleUrl: String? = null,
    val outlookUrl: String? = null
)

enum class ScheduledCallPhase { UPCOMING, JOINABLE, ENDED, CANCELLED }

/** Pure booking rules (web `calls/scheduledCall.ts`, RN `booking` folder). */
object ScheduledCallRules {
    const val JOIN_LEAD_MINUTES = 15L
    const val MIN_DURATION = 5
    const val MAX_DURATION = 480
    const val DEFAULT_DURATION = 30
    val DURATION_PRESETS = listOf(15, 30, 45, 60, 90, 120)
    const val TITLE_MAX = 200
    const val DESCRIPTION_MAX = 2000
    const val START_SKEW_MS = 120_000L
    const val DEFAULT_TITLE = "Call"
    const val REMINDER_PUSH_TYPE = "scheduledCallReminder"
    const val APP_HOST = "app.chat.ethora.com"
    private val SLUG = Regex("^[A-Za-z0-9_-]{16,128}$")
    private val FORBIDDEN_SCHEMES = setOf("http", "javascript", "data", "file", "blob", "about", "vbscript")

    fun isValidSlug(slug: String?): Boolean = slug != null && SLUG.matches(slug)

    fun parseInstant(iso: String?): Long? = try { Instant.parse(iso!!.trim()).toEpochMilli() } catch (e: Exception) { null }

    fun phase(status: String, startAt: String, durationMinutes: Int, now: Long): ScheduledCallPhase {
        if (status == "cancelled" || status == "canceled") return ScheduledCallPhase.CANCELLED
        val start = parseInstant(startAt) ?: return ScheduledCallPhase.ENDED
        return when {
            now >= start + durationMinutes * 60_000L -> ScheduledCallPhase.ENDED
            now >= start - JOIN_LEAD_MINUTES * 60_000L -> ScheduledCallPhase.JOINABLE
            else -> ScheduledCallPhase.UPCOMING
        }
    }

    /** Next moment the phase can change (join opens, call ends), or null when final. */
    fun nextTransition(startAt: String, durationMinutes: Int, now: Long): Long? {
        val start = parseInstant(startAt) ?: return null
        return listOf(start - JOIN_LEAD_MINUTES * 60_000L, start + durationMinutes * 60_000L).firstOrNull { it > now }
    }

    /** `ceil((now + 15 min) / 15 min) * 15 min`. */
    fun defaultStart(now: Long): Long {
        val step = 15 * 60_000L
        return ((now + step + step - 1) / step) * step
    }

    /** Caption key of the state pill. */
    fun stateKey(phase: ScheduledCallPhase, startAt: String, now: Long): String = when (phase) {
        ScheduledCallPhase.CANCELLED -> "booking.state.cancelled"
        ScheduledCallPhase.ENDED -> "booking.state.ended"
        ScheduledCallPhase.JOINABLE ->
            if (now >= (parseInstant(startAt) ?: Long.MAX_VALUE)) "booking.state.inProgress" else "booking.state.startingSoon"
        ScheduledCallPhase.UPCOMING -> "booking.state.upcoming"
    }

    const val TIME_STEP_MINUTES = 15L

    /** Moves by whole local days (safe across a clock change). */
    fun shiftDays(ms: Long, days: Long, zone: ZoneId): Long =
        Instant.ofEpochMilli(ms).atZone(zone).plusDays(days).toInstant().toEpochMilli()

    fun displayTitle(title: String?, localizedDefault: String): String =
        title?.trim()?.takeIf { it.isNotEmpty() && it != DEFAULT_TITLE } ?: localizedDefault

    /** Form check; returns the error key suffix (`title`, `description`, `start`, `startPast`, `duration`) or null. */
    fun validate(
        title: String,
        description: String,
        date: String,
        time: String,
        durationMinutes: Int,
        zone: ZoneId,
        now: Long,
        skipPastCheck: Boolean = false
    ): String? {
        if (title.trim().length > TITLE_MAX) return "title"
        if (description.trim().length > DESCRIPTION_MAX) return "description"
        val start = toEpochMs(date, time, zone) ?: return "start"
        if (!skipPastCheck && start < now - START_SKEW_MS) return "startPast"
        if (durationMinutes !in MIN_DURATION..MAX_DURATION) return "duration"
        return null
    }

    /** Local `YYYY-MM-DD` + `HH:mm` to epoch ms; null for a date that does not exist (Feb 30). */
    fun toEpochMs(date: String, time: String, zone: ZoneId): Long? = try {
        LocalDate.parse(date.trim()).atTime(LocalTime.parse(time.trim())).atZone(zone).toInstant().toEpochMilli()
    } catch (e: Exception) {
        null
    }

    /** "15 min", "1 h", "1 h 30 min" through the given templates. */
    fun formatDuration(minutes: Int, min: (Int) -> String, hour: (Int) -> String, hourMin: (Int, Int) -> String): String = when {
        minutes < 60 -> min(minutes)
        minutes % 60 == 0 -> hour(minutes / 60)
        else -> hourMin(minutes / 60, minutes % 60)
    }

    // ---- Gates and permissions ----

    fun isEnabled(config: ChatConfig?): Boolean =
        config?.videoCalls?.enabled == true && config.scheduledCalls?.enabled != false

    /**
     * Web `canManageScheduledCall`: the creator, the room's creator, its owner or a moderator. An
     * unknown creator grants nothing on its own.
     */
    fun canManage(userId: String?, callCreatedBy: String?, roomCreatedBy: String?, roomRole: String?): Boolean {
        val roleAllows = roomRole?.lowercase() in setOf("owner", "moderator")
        val me = userId?.takeIf { it.isNotBlank() } ?: return roleAllows
        return roleAllows || me == callCreatedBy || me == roomCreatedBy
    }

    // ---- Room message ----

    /** Web `parseScheduledCallMeta`: null unless type, slug and start are valid. */
    fun parseMeta(attrs: Map<String, String>): ScheduledCallMeta? {
        if (attrs["type"] != "scheduledCall") return null
        val slug = attrs["scheduledCallSlug"]?.trim()
        if (!isValidSlug(slug)) return null
        val startAt = attrs["scheduledCallStartAt"]?.trim().orEmpty()
        if (parseInstant(startAt) == null) return null
        val status = when (attrs["scheduledCallStatus"]?.trim()?.lowercase()) {
            "updated" -> "updated"
            "cancelled", "canceled" -> "cancelled"
            else -> "scheduled"
        }
        return ScheduledCallMeta(
            slug = slug!!,
            title = attrs["scheduledCallTitle"].orEmpty(),
            startAt = startAt,
            durationMinutes = attrs["scheduledCallDurationMinutes"]?.trim()?.toIntOrNull()?.takeIf { it > 0 } ?: DEFAULT_DURATION,
            kind = if (attrs["scheduledCallKind"]?.trim()?.lowercase() == "audio") "audio" else "video",
            status = status,
            createdBy = attrs["scheduledCallCreatedBy"]?.takeIf { it.isNotBlank() },
            joinUrl = attrs["scheduledCallJoinUrl"],
            icsUrl = attrs["scheduledCallIcsUrl"],
            googleUrl = attrs["scheduledCallGoogleUrl"],
            outlookUrl = attrs["scheduledCallOutlookUrl"]
        )
    }

    /** Web `safeCalendarLink` for links from a room message (any member could forge one). */
    fun safeCalendarLink(kind: String, url: String?, slug: String, apiOrigin: String?): String? {
        val uri = try { URI(url?.trim() ?: return null) } catch (e: Exception) { return null }
        val scheme = uri.scheme?.lowercase()
        val host = uri.host?.lowercase()
        return when (kind) {
            "google" -> url.takeIf { scheme == "https" && host in setOf("calendar.google.com", "www.google.com") }
            "outlook" -> url.takeIf { scheme == "https" && host in setOf("outlook.live.com", "outlook.office.com", "outlook.office365.com") }
            "ics" -> {
                if (scheme != "https" && scheme != "http") return null
                if (!(uri.path ?: "").endsWith("/calls/scheduled/$slug.ics")) return null
                val origin = "$scheme://${uri.rawAuthority}".lowercase()
                if (apiOrigin != null && origin != apiOrigin.lowercase().trimEnd('/')) return null
                url
            }
            else -> null
        }
    }

    // ---- Links ----

    /**
     * `https://<host>/call/<slug>` (app.chat.ethora.com or [hosts]) or `<scheme>://call/<slug>`
     * and `<scheme>:///call/<slug>`. Plain http, userinfo and dangerous schemes are refused.
     */
    fun parseLink(url: String, hosts: List<String>? = null, schemes: List<String>? = null): String? {
        val text = url.trim()
        val schemeEnd = text.indexOf("://")
        if (schemeEnd <= 0) return null
        val scheme = text.substring(0, schemeEnd).lowercase()
        val rest = text.substring(schemeEnd + 3).substringBefore('#').substringBefore('?')
        val path: String
        if (scheme == "https") {
            val authority = rest.substringBefore('/')
            if (authority.contains('@')) return null
            val host = authority.substringBefore(':').lowercase()
            val allowed = (listOf(APP_HOST) + hosts.orEmpty()).map { it.lowercase().substringAfter("://").substringBefore('/').substringBefore(':') }
            if (host !in allowed) return null
            path = "/" + rest.substringAfter('/', "")
        } else {
            if (scheme in FORBIDDEN_SCHEMES) return null
            if (schemes != null && schemes.none { it.equals(scheme, ignoreCase = true) }) return null
            path = when {
                rest.startsWith("/") -> rest
                rest.startsWith("call/") -> "/$rest"
                else -> return null
            }
        }
        val m = Regex("^/call/([^/]+)/?$").find(path) ?: return null
        val slug = try { URLDecoder.decode(m.groupValues[1], "UTF-8") } catch (e: Exception) { return null }
        return slug.takeIf { isValidSlug(it) }
    }

    fun isReminderPush(data: Map<String, String?>?): Boolean = data?.get("type") == REMINDER_PUSH_TYPE

    fun slugFromPush(data: Map<String, String?>?): String? {
        if (!isReminderPush(data)) return null
        data!!["slug"]?.trim()?.takeIf { isValidSlug(it) }?.let { return it }
        return data["joinUrl"]?.let { parseLink(it) }
    }
}
