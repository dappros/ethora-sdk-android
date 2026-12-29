package com.ethora.chat.core.config

import com.ethora.chat.core.models.Room
import com.ethora.chat.core.models.CustomComponents

/**
 * Main chat configuration class mirroring IConfig from web and ChatConfig from Swift
 * Contains all configuration options available in the web version
 */
data class ChatConfig(
    // Basic UI Settings
    val disableHeader: Boolean? = null,
    val disableMedia: Boolean? = null,
    val colors: ChatColors? = null,
    /** Configurable font family / weights for the chat UI. Null = system default. */
    val typography: ChatTypographyConfig? = null,
    /**
     * Force a specific theme regardless of system setting.
     *   true  → always dark
     *   false → always light
     *   null  → follow the system (default)
     */
    val forceDarkTheme: Boolean? = null,

    // Login Configurations
    val googleLogin: GoogleLoginConfig? = null,
    val jwtLogin: JWTLoginConfig? = null,
    val userLogin: UserLoginConfig? = null,
    val customLogin: CustomLoginConfig? = null,

    // API & XMPP Settings (mirrors React IConfig)
    val appId: String? = null,
    val baseUrl: String? = null,
    val customAppToken: String? = null,
    val xmppSettings: XMPPSettings? = null,
    /** Optional DNS fallback: hostname -> IP when system DNS fails (e.g. emulator). Example: "xmpp-dev.example.com" -> "1.2.3.4" */
    val dnsFallbackOverrides: Map<String, String>? = null,

    // Room Settings
    val disableRooms: Boolean? = null,
    val defaultLogin: Boolean? = null,
    val disableInteractions: Boolean? = null,
    val chatHeaderBurgerMenu: Boolean? = null,
    val forceSetRoom: Boolean? = null,
    val setRoomJidInPath: Boolean? = null,
    val disableRoomMenu: Boolean? = null,
    val disableRoomConfig: Boolean? = null,
    val disableNewChatButton: Boolean? = null,
    val defaultRooms: List<Room>? = null,
    val customRooms: CustomRoomsConfig? = null,

    // Styling
    val roomListStyles: Map<String, Any>? = null,
    val chatRoomStyles: Map<String, Any>? = null,
    val backgroundChat: BackgroundChatConfig? = null,
    val bubleMessage: MessageBubbleStyle? = null,

    // Header
    val headerLogo: String? = null,
    val headerMenu: (() -> Unit)? = null,
    val headerChatMenu: (() -> Unit)? = null,

    // Tokens & Auth
    val refreshTokens: RefreshTokensConfig? = null,

    // Translations
    val translates: TranslationsConfig? = null,

    // Features
    val disableProfilesInteractions: Boolean? = null,
    val disableUserCount: Boolean? = null,
    val clearStoreBeforeInit: Boolean? = null,
    val disableSentLogic: Boolean? = null,
    val initBeforeLoad: Boolean? = null,
    val newArch: Boolean? = true,
    val qrUrl: String? = null,

    // Secondary Send Button
    val secondarySendButton: SecondarySendButtonConfig? = null,

    // Retry
    val enableRoomsRetry: EnableRoomsRetryConfig? = null,

    // Chat Header Additional
    val chatHeaderAdditional: ChatHeaderAdditionalConfig? = null,

    // Bot & Messages
    val botMessageAutoScroll: Boolean? = null,
    val messageTextFilter: MessageTextFilterConfig? = null,
    val whitelistSystemMessage: List<String>? = null,
    val customSystemMessage: (@androidx.compose.runtime.Composable (com.ethora.chat.core.models.MessageProps) -> Unit)? = null,

    // Typing Indicator
    val disableTypingIndicator: Boolean? = null,
    val customTypingIndicator: CustomTypingIndicatorConfig? = null,

    // Block Message Sending
    val blockMessageSendingWhenProcessing: BlockMessageSendingConfig? = null,

    // Chat Info
    val disableChatInfo: DisableChatInfoConfig? = null,
    val chatHeaderSettings: ChatHeaderSettingsConfig? = null,

    // Store
    val useStoreConsoleEnabled: Boolean? = null,

    // Notifications
    val messageNotifications: MessageNotificationConfig? = null,

    // Device push registration (off unless enabled)
    val pushNotifications: PushNotificationsConfig? = null,

    // Retry behaviour for failed text/media sends. Defaults to autoRetry = false.
    val retryConfig: RetryConfig = RetryConfig(),

    // Event Handlers
    val eventHandlers: ChatEventHandlers? = null,

    // Custom Components
    val customComponents: CustomComponents? = null,

    // Send interception hook
    val onBeforeSend: ((OutgoingSendInput) -> SendDecision)? = null,

    // Structured event stream
    val onChatEvent: ((ChatEvent) -> Unit)? = null,

    // Light / dark / system, mirrors web `colorScheme`. Takes precedence over forceDarkTheme.
    val colorScheme: ChatColorScheme? = null,

    // Side-by-side room list and chat on wide screens. null = auto (on at >= 600dp),
    // false = always single pane, true = always two pane.
    val twoPaneLayout: Boolean? = null,
    // Room management (web parity)
    /** Hides the per-room mute, report and leave actions on the room list rows. */
    val disableRoomSwipeActions: Boolean? = null,
    /** Hides the mute action (web disableRoomMute). */
    val disableRoomMute: Boolean? = null,
    /** Hides the public chats directory entry. */
    val disablePublicChatsDirectory: Boolean? = null,
    // Reactions and replies (web/RN key names). disableReactions hard-disables
    // reactions; reactions.enabled=false does the same. disableReplies hides only
    // the "Reply" menu item, threads still open from the quote or the reply count.
    val disableReactions: Boolean? = null,
    val reactions: ReactionsConfig? = null,
    val disableReplies: Boolean? = null,
    // Message search (web enableMessageSearch / disableMessageSearch). Needs appId too.
    val enableMessageSearch: Boolean? = null,
    val disableMessageSearch: Boolean? = null,
    // Composer limits for multi-file media messages (web `attachments`)
    val attachments: AttachmentsConfig = AttachmentsConfig(),
    // Static UI captions (locale + string overrides)
    val i18n: I18nConfig? = null,

    // Account settings screen (language card, change password)
    val settings: SettingsConfig? = null,

    // Logout action in the account settings screen
    val logout: LogoutConfig? = null,
    // 1:1 audio and video calls (LiveKit). Off unless enabled.
    val videoCalls: VideoCallsConfig? = null,
    // End-to-end encryption (OMEMO 2). Off by default.
    val e2ee: E2eeConfig? = null,
    // Optional features that need backend routes (user blocking). Off by default.
    val features: FeaturesConfig? = null,
    // Always hides blocking, even with features.userBlock.
    val disableUserBlock: Boolean? = null,
    // Turns off suspended badges, the 1:1 notice and the suspended-status lookups.
    val disableSuspendedPeers: Boolean? = null,
    // Called once when the API reports the signed-in account as suspended or archived.
    val onAccountBlocked: ((AccountBlockedInfo) -> Unit)? = null,
    // Upload route: auto (secure, then legacy), secure or legacy.
    val uploads: UploadsConfig? = null,
    // Server-published visual config, applied live.
    val remoteAppearance: RemoteAppearanceConfig? = null,
    // Scheduled calls (booking). On whenever video calls are on, unless enabled = false.
    val scheduledCalls: ScheduledCallsConfig? = null,
    // Voice messages: the microphone in the composer. Off by default (RN `enableAudio`).
    val enableAudio: Boolean? = null,
    /** Hides the appearance (light / dark / system) choice in settings; the host's colorScheme then always wins. */
    val hideAppearance: Boolean? = null,
    /** Hides the push notifications switch in settings (shown while `pushNotifications` is enabled). */
    val hidePushToggle: Boolean? = null,
    /** Hides "Message" on the profile of another user. */
    val hideMemberSendMessageAction: Boolean? = null,
    /** Background history preload of the room list. */
    val historyPreload: HistoryPreloadConfig? = null,
    /** How the stored session is checked on start. */
    val initBeforeLoadAuth: InitBeforeLoadAuthConfig? = null,
    /** Route that resolves unknown message senders. Default: v1, then v2. */
    val userLookupRoute: UserLookupRoute? = null,
    /** Who may push server events, as `local@domain` or `local`. Default: any account of the own XMPP domain. */
    val trustedEventSenders: List<String>? = null,
    /** Sends neither delivery receipts nor read markers, so others see no "delivered" or "seen". */
    val disableReadReceipts: Boolean? = null,
    /** Does not sync read positions with the server, so they stay on this device. */
    val disableLastRead: Boolean? = null,
) {
    /**
     * Builder class for creating ChatConfig instances
     */
    class Builder {
        private var disableHeader: Boolean? = null
        private var disableMedia: Boolean? = null
        private var enableAudio: Boolean? = null
        private var hideAppearance: Boolean? = null
        private var hidePushToggle: Boolean? = null
        private var hideMemberSendMessageAction: Boolean? = null
        private var features: FeaturesConfig? = null
        private var attachments: AttachmentsConfig = AttachmentsConfig()
        private var colors: ChatColors? = null
        private var typography: ChatTypographyConfig? = null
        private var forceDarkTheme: Boolean? = null
        private var googleLogin: GoogleLoginConfig? = null
        private var jwtLogin: JWTLoginConfig? = null
        private var userLogin: UserLoginConfig? = null
        private var customLogin: CustomLoginConfig? = null
        private var appId: String? = null
        private var baseUrl: String? = null
        private var customAppToken: String? = null
        private var xmppSettings: XMPPSettings? = null
        private var dnsFallbackOverrides: Map<String, String>? = null
        private var disableRooms: Boolean? = null
        private var defaultLogin: Boolean? = null
        private var disableInteractions: Boolean? = null
        private var chatHeaderBurgerMenu: Boolean? = null
        private var forceSetRoom: Boolean? = null
        private var setRoomJidInPath: Boolean? = null
        private var disableRoomMenu: Boolean? = null
        private var disableRoomConfig: Boolean? = null
        private var disableNewChatButton: Boolean? = null
        private var defaultRooms: List<Room>? = null
        private var customRooms: CustomRoomsConfig? = null
        private var roomListStyles: Map<String, Any>? = null
        private var chatRoomStyles: Map<String, Any>? = null
        private var backgroundChat: BackgroundChatConfig? = null
        private var bubleMessage: MessageBubbleStyle? = null
        private var headerLogo: String? = null
        private var headerMenu: (() -> Unit)? = null
        private var headerChatMenu: (() -> Unit)? = null
        private var refreshTokens: RefreshTokensConfig? = null
        private var translates: TranslationsConfig? = null
        private var disableProfilesInteractions: Boolean? = null
        private var disableUserCount: Boolean? = null
        private var clearStoreBeforeInit: Boolean? = null
        private var disableSentLogic: Boolean? = null
        private var initBeforeLoad: Boolean? = null
        private var newArch: Boolean? = true
        private var qrUrl: String? = null
        private var secondarySendButton: SecondarySendButtonConfig? = null
        private var enableRoomsRetry: EnableRoomsRetryConfig? = null
        private var chatHeaderAdditional: ChatHeaderAdditionalConfig? = null
        private var botMessageAutoScroll: Boolean? = null
        private var messageTextFilter: MessageTextFilterConfig? = null
        private var whitelistSystemMessage: List<String>? = null
        private var customSystemMessage: (@androidx.compose.runtime.Composable (com.ethora.chat.core.models.MessageProps) -> Unit)? = null
        private var disableTypingIndicator: Boolean? = null
        private var customTypingIndicator: CustomTypingIndicatorConfig? = null
        private var blockMessageSendingWhenProcessing: BlockMessageSendingConfig? = null
        private var disableChatInfo: DisableChatInfoConfig? = null
        private var chatHeaderSettings: ChatHeaderSettingsConfig? = null
        private var useStoreConsoleEnabled: Boolean? = null
        private var messageNotifications: MessageNotificationConfig? = null
        private var pushNotifications: PushNotificationsConfig? = null
        private var eventHandlers: ChatEventHandlers? = null
        private var customComponents: CustomComponents? = null
        private var onBeforeSend: ((OutgoingSendInput) -> SendDecision)? = null
        private var onChatEvent: ((ChatEvent) -> Unit)? = null
        private var colorScheme: ChatColorScheme? = null
        private var twoPaneLayout: Boolean? = null
        private var disableRoomSwipeActions: Boolean? = null
        private var disableRoomMute: Boolean? = null
        private var disablePublicChatsDirectory: Boolean? = null

        fun disableRoomSwipeActions(value: Boolean) = apply { this.disableRoomSwipeActions = value }
        fun disableRoomMute(value: Boolean) = apply { this.disableRoomMute = value }
        fun disablePublicChatsDirectory(value: Boolean) = apply { this.disablePublicChatsDirectory = value }
        private var disableReactions: Boolean? = null
        private var reactions: ReactionsConfig? = null
        private var disableReplies: Boolean? = null
        private var enableMessageSearch: Boolean? = null
        private var disableMessageSearch: Boolean? = null
        private var i18n: I18nConfig? = null
        private var settings: SettingsConfig? = null
        private var logout: LogoutConfig? = null
        private var videoCalls: VideoCallsConfig? = null
        private var e2ee: E2eeConfig? = null
        private var historyPreload: HistoryPreloadConfig? = null
        private var initBeforeLoadAuth: InitBeforeLoadAuthConfig? = null
        private var userLookupRoute: UserLookupRoute? = null
        private var trustedEventSenders: List<String>? = null
        private var disableReadReceipts: Boolean? = null
        private var disableLastRead: Boolean? = null
        private var disableUserBlock: Boolean? = null
        private var disableSuspendedPeers: Boolean? = null
        private var onAccountBlocked: ((AccountBlockedInfo) -> Unit)? = null
        private var uploads: UploadsConfig? = null
        private var remoteAppearance: RemoteAppearanceConfig? = null
        private var scheduledCalls: ScheduledCallsConfig? = null
        private var retryConfig: RetryConfig = RetryConfig()

        fun disableHeader(value: Boolean) = apply { this.disableHeader = value }
        fun disableMedia(value: Boolean) = apply { this.disableMedia = value }
        fun enableAudio(value: Boolean) = apply { this.enableAudio = value }
        fun hideAppearance(value: Boolean) = apply { this.hideAppearance = value }
        fun hidePushToggle(value: Boolean) = apply { this.hidePushToggle = value }
        fun hideMemberSendMessageAction(value: Boolean) = apply { this.hideMemberSendMessageAction = value }
        fun features(value: FeaturesConfig) = apply { this.features = value }
        fun colors(value: ChatColors) = apply { this.colors = value }
        fun typography(value: ChatTypographyConfig) = apply { this.typography = value }
        fun forceDarkTheme(value: Boolean?) = apply { this.forceDarkTheme = value }
        fun googleLogin(value: GoogleLoginConfig) = apply { this.googleLogin = value }
        fun jwtLogin(value: JWTLoginConfig) = apply { this.jwtLogin = value }
        fun userLogin(value: UserLoginConfig) = apply { this.userLogin = value }
        fun customLogin(value: CustomLoginConfig) = apply { this.customLogin = value }
        fun appId(value: String) = apply { this.appId = value }
        fun baseUrl(value: String) = apply { this.baseUrl = value }
        fun customAppToken(value: String) = apply { this.customAppToken = value }
        fun xmppSettings(value: XMPPSettings) = apply { this.xmppSettings = value }
        fun dnsFallbackOverrides(value: Map<String, String>) = apply { this.dnsFallbackOverrides = value }
        fun disableRooms(value: Boolean) = apply { this.disableRooms = value }
        fun defaultLogin(value: Boolean) = apply { this.defaultLogin = value }
        fun disableInteractions(value: Boolean) = apply { this.disableInteractions = value }
        fun chatHeaderBurgerMenu(value: Boolean) = apply { this.chatHeaderBurgerMenu = value }
        fun forceSetRoom(value: Boolean) = apply { this.forceSetRoom = value }
        fun setRoomJidInPath(value: Boolean) = apply { this.setRoomJidInPath = value }
        fun disableRoomMenu(value: Boolean) = apply { this.disableRoomMenu = value }
        fun disableRoomConfig(value: Boolean) = apply { this.disableRoomConfig = value }
        fun disableNewChatButton(value: Boolean) = apply { this.disableNewChatButton = value }
        fun defaultRooms(value: List<Room>) = apply { this.defaultRooms = value }
        fun customRooms(value: CustomRoomsConfig) = apply { this.customRooms = value }
        fun roomListStyles(value: Map<String, Any>) = apply { this.roomListStyles = value }
        fun chatRoomStyles(value: Map<String, Any>) = apply { this.chatRoomStyles = value }
        fun backgroundChat(value: BackgroundChatConfig) = apply { this.backgroundChat = value }
        fun bubleMessage(value: MessageBubbleStyle) = apply { this.bubleMessage = value }
        fun headerLogo(value: String) = apply { this.headerLogo = value }
        fun headerMenu(value: () -> Unit) = apply { this.headerMenu = value }
        fun headerChatMenu(value: () -> Unit) = apply { this.headerChatMenu = value }
        fun refreshTokens(value: RefreshTokensConfig) = apply { this.refreshTokens = value }
        fun translates(value: TranslationsConfig) = apply { this.translates = value }
        fun disableProfilesInteractions(value: Boolean) = apply { this.disableProfilesInteractions = value }
        fun disableUserCount(value: Boolean) = apply { this.disableUserCount = value }
        fun clearStoreBeforeInit(value: Boolean) = apply { this.clearStoreBeforeInit = value }
        fun disableSentLogic(value: Boolean) = apply { this.disableSentLogic = value }
        fun initBeforeLoad(value: Boolean) = apply { this.initBeforeLoad = value }
        fun newArch(value: Boolean) = apply { this.newArch = value }
        fun qrUrl(value: String) = apply { this.qrUrl = value }
        fun secondarySendButton(value: SecondarySendButtonConfig) = apply { this.secondarySendButton = value }
        fun enableRoomsRetry(value: EnableRoomsRetryConfig) = apply { this.enableRoomsRetry = value }
        fun chatHeaderAdditional(value: ChatHeaderAdditionalConfig) = apply { this.chatHeaderAdditional = value }
        fun botMessageAutoScroll(value: Boolean) = apply { this.botMessageAutoScroll = value }
        fun messageTextFilter(value: MessageTextFilterConfig) = apply { this.messageTextFilter = value }
        fun whitelistSystemMessage(value: List<String>) = apply { this.whitelistSystemMessage = value }
        fun customSystemMessage(value: @androidx.compose.runtime.Composable (com.ethora.chat.core.models.MessageProps) -> Unit) = apply { this.customSystemMessage = value }
        fun disableTypingIndicator(value: Boolean) = apply { this.disableTypingIndicator = value }
        fun customTypingIndicator(value: CustomTypingIndicatorConfig) = apply { this.customTypingIndicator = value }
        fun blockMessageSendingWhenProcessing(value: BlockMessageSendingConfig) = apply { this.blockMessageSendingWhenProcessing = value }
        fun disableChatInfo(value: DisableChatInfoConfig) = apply { this.disableChatInfo = value }
        fun chatHeaderSettings(value: ChatHeaderSettingsConfig) = apply { this.chatHeaderSettings = value }
        fun useStoreConsoleEnabled(value: Boolean) = apply { this.useStoreConsoleEnabled = value }
        fun messageNotifications(value: MessageNotificationConfig) = apply { this.messageNotifications = value }
        fun pushNotifications(value: PushNotificationsConfig) = apply { this.pushNotifications = value }
        fun eventHandlers(value: ChatEventHandlers) = apply { this.eventHandlers = value }
        fun customComponents(value: CustomComponents) = apply { this.customComponents = value }
        fun onBeforeSend(value: (OutgoingSendInput) -> SendDecision) = apply { this.onBeforeSend = value }
        fun onChatEvent(value: (ChatEvent) -> Unit) = apply { this.onChatEvent = value }
        fun colorScheme(value: ChatColorScheme?) = apply { this.colorScheme = value }
        fun twoPaneLayout(value: Boolean?) = apply { this.twoPaneLayout = value }
        fun disableReactions(value: Boolean) = apply { this.disableReactions = value }
        fun reactions(value: ReactionsConfig) = apply { this.reactions = value }
        fun disableReplies(value: Boolean) = apply { this.disableReplies = value }
        fun enableMessageSearch(value: Boolean) = apply { this.enableMessageSearch = value }
        fun disableMessageSearch(value: Boolean) = apply { this.disableMessageSearch = value }
        fun attachments(value: AttachmentsConfig) = apply { this.attachments = value }
        fun i18n(value: I18nConfig) = apply { this.i18n = value }
        fun settings(value: SettingsConfig) = apply { this.settings = value }
        fun logout(value: LogoutConfig) = apply { this.logout = value }
        fun videoCalls(value: VideoCallsConfig) = apply { this.videoCalls = value }
        fun e2ee(value: E2eeConfig) = apply { this.e2ee = value }
        fun historyPreload(value: HistoryPreloadConfig) = apply { this.historyPreload = value }
        fun initBeforeLoadAuth(value: InitBeforeLoadAuthConfig) = apply { this.initBeforeLoadAuth = value }
        fun userLookupRoute(value: UserLookupRoute) = apply { this.userLookupRoute = value }
        fun trustedEventSenders(value: List<String>) = apply { this.trustedEventSenders = value }
        fun disableReadReceipts(value: Boolean) = apply { this.disableReadReceipts = value }
        fun disableLastRead(value: Boolean) = apply { this.disableLastRead = value }
        fun disableUserBlock(value: Boolean) = apply { this.disableUserBlock = value }
        fun disableSuspendedPeers(value: Boolean) = apply { this.disableSuspendedPeers = value }
        fun onAccountBlocked(value: (AccountBlockedInfo) -> Unit) = apply { this.onAccountBlocked = value }
        fun uploads(value: UploadsConfig) = apply { this.uploads = value }
        fun remoteAppearance(value: RemoteAppearanceConfig) = apply { this.remoteAppearance = value }
        fun scheduledCalls(value: ScheduledCallsConfig) = apply { this.scheduledCalls = value }
        fun retryConfig(value: RetryConfig) = apply { this.retryConfig = value }

        fun build() = ChatConfig(
            disableHeader = disableHeader,
            disableMedia = disableMedia,
            enableAudio = enableAudio,
            hideAppearance = hideAppearance,
            hidePushToggle = hidePushToggle,
            hideMemberSendMessageAction = hideMemberSendMessageAction,
            features = features,
            colors = colors,
            typography = typography,
            forceDarkTheme = forceDarkTheme,
            googleLogin = googleLogin,
            jwtLogin = jwtLogin,
            userLogin = userLogin,
            customLogin = customLogin,
            appId = appId,
            baseUrl = baseUrl,
            customAppToken = customAppToken,
            xmppSettings = xmppSettings,
            dnsFallbackOverrides = dnsFallbackOverrides,
            disableRooms = disableRooms,
            defaultLogin = defaultLogin,
            disableInteractions = disableInteractions,
            chatHeaderBurgerMenu = chatHeaderBurgerMenu,
            forceSetRoom = forceSetRoom,
            setRoomJidInPath = setRoomJidInPath,
            disableRoomMenu = disableRoomMenu,
            disableRoomConfig = disableRoomConfig,
            disableNewChatButton = disableNewChatButton,
            defaultRooms = defaultRooms,
            customRooms = customRooms,
            roomListStyles = roomListStyles,
            chatRoomStyles = chatRoomStyles,
            backgroundChat = backgroundChat,
            bubleMessage = bubleMessage,
            headerLogo = headerLogo,
            headerMenu = headerMenu,
            headerChatMenu = headerChatMenu,
            refreshTokens = refreshTokens,
            translates = translates,
            disableProfilesInteractions = disableProfilesInteractions,
            disableUserCount = disableUserCount,
            clearStoreBeforeInit = clearStoreBeforeInit,
            disableSentLogic = disableSentLogic,
            initBeforeLoad = initBeforeLoad,
            newArch = newArch,
            qrUrl = qrUrl,
            secondarySendButton = secondarySendButton,
            enableRoomsRetry = enableRoomsRetry,
            chatHeaderAdditional = chatHeaderAdditional,
            botMessageAutoScroll = botMessageAutoScroll,
            messageTextFilter = messageTextFilter,
            whitelistSystemMessage = whitelistSystemMessage,
            customSystemMessage = customSystemMessage,
            disableTypingIndicator = disableTypingIndicator,
            customTypingIndicator = customTypingIndicator,
            blockMessageSendingWhenProcessing = blockMessageSendingWhenProcessing,
            disableChatInfo = disableChatInfo,
            chatHeaderSettings = chatHeaderSettings,
            useStoreConsoleEnabled = useStoreConsoleEnabled,
            messageNotifications = messageNotifications,
            pushNotifications = pushNotifications,
            eventHandlers = eventHandlers,
            customComponents = customComponents,
            onBeforeSend = onBeforeSend,
            onChatEvent = onChatEvent,
            colorScheme = colorScheme,
            twoPaneLayout = twoPaneLayout,
            disableRoomSwipeActions = disableRoomSwipeActions,
            disableRoomMute = disableRoomMute,
            disablePublicChatsDirectory = disablePublicChatsDirectory,
            disableReactions = disableReactions,
            reactions = reactions,
            disableReplies = disableReplies,
            enableMessageSearch = enableMessageSearch,
            disableMessageSearch = disableMessageSearch,
            attachments = attachments,
            i18n = i18n,
            settings = settings,
            logout = logout,
            videoCalls = videoCalls,
            e2ee = e2ee,
            historyPreload = historyPreload,
            initBeforeLoadAuth = initBeforeLoadAuth,
            userLookupRoute = userLookupRoute,
            trustedEventSenders = trustedEventSenders,
            disableReadReceipts = disableReadReceipts,
            disableLastRead = disableLastRead,
            disableUserBlock = disableUserBlock,
            disableSuspendedPeers = disableSuspendedPeers,
            onAccountBlocked = onAccountBlocked,
            uploads = uploads,
            remoteAppearance = remoteAppearance,
            scheduledCalls = scheduledCalls,
            retryConfig = retryConfig
        )
    }

    companion object {
        fun builder() = Builder()
    }
}
