package com.ethora.chat.core.config

/**
 * ISO 639-1 language codes
 */
enum class Iso639_1Code(val code: String) {
    EN("en"),
    ES("es"),
    PT("pt"),
    HT("ht"),
    FR("fr"),
    ZH("zh")
}

/** How a translated message is shown: inline ("auto") or behind a Translate link ("manual"). */
enum class TranslateMode(val value: String) {
    AUTO("auto"),
    MANUAL("manual")
}

/**
 * Translations configuration. Mirrors `config.translates` of the web component.
 *
 * Translation itself runs on the server: incoming messages carry their translations inside the
 * stanza, and outgoing text is tagged with `<translate source="..."/>`.
 *
 * @param enabled Turns message translation on. Off means no tag on outgoing text and no
 *   translation UI.
 * @param translations Legacy ISO 639-1 field, kept for API compatibility.
 * @param mode Default display mode. Default [TranslateMode.AUTO].
 * @param forceType Pins [mode] as host policy: the reader cannot switch it.
 * @param readerLocale Reader's BCP-47 locale. Drives the translation target. Unset, the reader
 *   chooses it through the language selector.
 * @param showLanguageSelector Shows the globe language picker in the chat header. Default true.
 * @param showLanguageList Shows the language list inside that picker. Default true.
 * @param showMachineTranslationNotice Shows "Machine translation, may contain errors" under a
 *   translated message. Default true; only `false` hides it.
 * @param languages Languages the translation server supports, as the host read them from
 *   `GET /v1/apps/get-config` (`result.translateLanguages`). An empty list means no translation
 *   server: the language lists are hidden. Null uses the built-in list.
 */
data class TranslationsConfig(
    val enabled: Boolean,
    val translations: Iso639_1Code? = null,
    val mode: TranslateMode? = null,
    val forceType: Boolean? = null,
    val readerLocale: String? = null,
    val showLanguageSelector: Boolean? = null,
    val showLanguageList: Boolean? = null,
    val showMachineTranslationNotice: Boolean? = null,
    val languages: List<String>? = null,
    /**
     * The host's own translator for the "Translate" action. Return the translated text, or null
     * when there is none. The SDK then asks the server for nothing.
     */
    val onTranslate: (suspend (text: String, context: TranslateContext) -> String?)? = null,
    /** Decides whether a message offers "Translate". Null: when its base language is not the reader's. */
    val showTranslateForMessage: ((com.ethora.chat.core.models.Message) -> Boolean)? = null
)

/** What [TranslationsConfig.onTranslate] is told about the message. Locales are BCP-47 tags. */
data class TranslateContext(
    val sourceLocale: String?,
    val targetLocale: String,
    val message: com.ethora.chat.core.models.Message
)
