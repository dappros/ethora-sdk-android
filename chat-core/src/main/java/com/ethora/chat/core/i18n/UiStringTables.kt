// UI captions for the SDK (chat-core). Keys and values follow the React Native table in
// ethora-chat-component-rn/src/i18n/strings.ts (RN main 8ce79ea), same keys and {placeholder}
// names, so a key means the same thing on every platform. Keys are alphabetical.
// Keys marked "SDK-only" are not in the RN table; keep them in every table in this file.
// Add new keys here (alphabetically, in every language). Do not reformat by hand.
package com.ethora.chat.core.i18n

/** Built-in UI string tables keyed by base language. */
internal object UiStringTables {
    /** Base language code -> table builder. Keep in sync with [ChatI18n.BUILTIN_LANGUAGES]. */
    val byLanguage: Map<String, () -> Map<String, String>> = linkedMapOf(
        "en" to ::english,
        "fr" to ::french,
        "es" to ::spanish,
        "pt" to ::portuguese,
        "ht" to ::haitianCreole,
        "zh" to ::chinese,
        "ar" to MoreUiStringTables::arabic,
        "id" to MoreUiStringTables::indonesian,
        "it" to MoreUiStringTables::italian,
        "ja" to MoreUiStringTables::japanese,
        "ko" to MoreUiStringTables::korean,
        "tr" to MoreUiStringTables::turkish,
        "uk" to MoreUiStringTables::ukrainian,
        "vi" to MoreUiStringTables::vietnamese,
    )

    private fun english(): Map<String, String> = mapOf(
        "account.archived.description" to "This account is no longer active.", // SDK-only
        "account.archived.title" to "Account unavailable", // SDK-only
        "account.blocked.signOut" to "Sign out", // SDK-only
        "account.suspended.description" to "This account has been suspended.", // SDK-only
        "account.suspended.descriptionUntil" to "This account has been suspended until {date}.", // SDK-only
        "account.suspended.messageLabel" to "Message from the administrator", // SDK-only
        "account.suspended.reason.child_safety" to "Child safety", // SDK-only
        "account.suspended.reason.other" to "Other", // SDK-only
        "account.suspended.reason.security" to "Security reasons", // SDK-only
        "account.suspended.reason.spam" to "Spam or abuse", // SDK-only
        "account.suspended.reason.terms_violation" to "Violation of the Terms of Service", // SDK-only
        "account.suspended.reasonLabel" to "Reason", // SDK-only
        "account.suspended.supportLabel" to "Contact support", // SDK-only
        "account.suspended.title" to "Account suspended", // SDK-only
        "action.account" to "Account",
        "action.add" to "Add",
        "action.addMembers" to "Add members",
        "action.addMoreUsers" to "Add more Users",
        "action.addNewShare" to "Add New Share",
        "action.addPhoto" to "Add photo", // SDK-only
        "action.addUsers" to "Add users",
        "action.addUsersCount" to "Add users ({count} selected)", // SDK-only
        "action.appointAsAdmin" to "Appoint as an admin",
        "action.attachFile" to "Attach file", // SDK-only
        "action.audioCall" to "Audio call",
        "action.back" to "Go back",
        "action.backToCreation" to "Back to creation",
        "action.block" to "Block user",
        "action.call" to "Call",
        "action.cancel" to "Cancel",
        "action.changePhoto" to "Change photo", // SDK-only
        "action.close" to "Close",
        "action.copyLink" to "Copy link", // SDK-only
        "action.copyUserId" to "Copy User Id",
        "action.create" to "Create",
        "action.delete" to "Delete",
        "action.deleteAndLeave" to "Delete and Leave",
        "action.deleteChat" to "Delete chat",
        "action.deleteMyAccount" to "Delete My Account",
        "action.edit" to "Edit",
        "action.editProfile" to "Edit profile", // SDK-only
        "action.emoji" to "Insert emoji", // SDK-only
        "action.encryptedMessage" to "Encrypted message",
        "action.jumpToLatest" to "Jump to latest messages",
        "action.leave" to "Leave",
        "action.logOut" to "Log Out",
        "action.message" to "Message",
        "action.moreOptions" to "More Options",
        "action.mute" to "Mute",
        "action.muted" to "Muted",
        "action.newChat" to "New chat",
        "action.no" to "No",
        "action.openChatList" to "Open chat list", // SDK-only
        "action.openSettings" to "Open Settings",
        "action.removePhoto" to "Remove photo", // SDK-only
        "action.reply" to "Reply",
        "action.report" to "Report",
        "action.retry" to "Retry",
        "action.save" to "Save",
        "action.scrollToBottom" to "Scroll to bottom", // SDK-only
        "action.search" to "Search",
        "action.send" to "Send",
        "action.sendRecording" to "Send voice message", // SDK-only
        "action.share" to "Share",
        "action.showOriginal" to "Show original",
        "action.showQr" to "Show QR code", // SDK-only
        "action.startRecording" to "Record voice message", // SDK-only
        "action.stopRecording" to "Cancel recording", // SDK-only
        "action.submit" to "Submit",
        "action.translate" to "Translate",
        "action.unban" to "Unban",
        "action.unblock" to "Unblock",
        "action.unmute" to "Unmute",
        "action.unmuted" to "Unmuted",
        "action.videoCall" to "Video call",
        "action.yes" to "Yes",
        "attach.photosAndVideos" to "Photos & Videos",
        "attach.takePhoto" to "Take photo",
        "attach.uploadFile" to "Upload a File",
        "attach.viewLibrary" to "View Library",
        "attachment.count" to "{count} attachments",
        "attachment.dropHint" to "Drop files here to attach", // SDK-only
        "attachment.hiddenFailed" to "{count} failed, tap to retry", // SDK-only
        "attachment.limit" to "You can attach up to {count} files to one message",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} more files",
        "attachment.next" to "Next file",
        "attachment.position" to "{index} of {total}",
        "attachment.previous" to "Previous file",
        "attachment.remove" to "Remove file",
        "attachment.retryUpload" to "Retry",
        "attachment.tooLarge" to "\"{name}\" is over the {max} limit",
        "attachment.uploadFailed" to "Upload failed",
        "auth.anonymousLoginMessage" to "You are logged in anonymously!",
        "auth.anonymousTextOnly" to "Only could send text messages",
        "auth.loginAnonymously" to "Login anonymously",
        "auth.loginButton" to "Login to Ethora Chat",
        "auth.loginWithGoogle" to "Login with Google",
        "auth.noAccount" to "Don't have an account?",
        "auth.orDelimiter" to "or",
        "auth.signUp" to "Sign Up to Ethora",
        "avatar.altGeneric" to "Avatar", // SDK-only
        "avatar.altWithName" to "{name} avatar", // SDK-only
        "avatar.cropError" to "Could not crop this image. Please try another file.", // SDK-only
        "avatar.cropTitle" to "Crop image", // SDK-only
        "booking.a11y.earlier" to "Earlier",
        "booking.a11y.later" to "Later",
        "booking.a11y.nextDay" to "Next day",
        "booking.a11y.previousDay" to "Previous day",
        "booking.action.cancelCall" to "Cancel call",
        "booking.action.close" to "Close",
        "booking.action.create" to "Schedule",
        "booking.action.edit" to "Edit",
        "booking.action.join" to "Join",
        "booking.action.keepCall" to "Keep call",
        "booking.action.save" to "Save",
        "booking.action.schedule" to "Schedule a call",
        "booking.calendar.add" to "Add to calendar",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to ".ics file",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "You can join from {time}",
        "booking.card.starts" to "{date} at {time}",
        "booking.confirm.cancelMessage" to "Everyone in the chat will see it as cancelled.",
        "booking.confirm.cancelTitle" to "Cancel this call?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Finish your current call first",
        "booking.error.callsOff" to "Calls are turned off",
        "booking.error.cancel" to "Could not cancel the call",
        "booking.error.cancelled" to "This call was cancelled",
        "booking.error.failed" to "Could not load the call. Try again.",
        "booking.error.joinFailed" to "Could not start the call",
        "booking.error.notFound" to "Call not found",
        "booking.error.notMember" to "You are not a member of this chat",
        "booking.error.openLink" to "Could not open the link",
        "booking.error.pastTime" to "Pick a time in the future",
        "booking.error.save" to "Could not save the call",
        "booking.field.date" to "Date",
        "booking.field.duration" to "Duration",
        "booking.field.kind" to "Type",
        "booking.field.notes" to "Notes",
        "booking.field.notesPlaceholder" to "Optional",
        "booking.field.time" to "Time",
        "booking.field.title" to "Title",
        "booking.prejoin.hint" to "The call starts only when you tap Join.",
        "booking.prejoin.joinFrom" to "Joining opens at {time}",
        "booking.prejoin.title" to "Scheduled call",
        "booking.scheduleCallLabel" to "Schedule a call",
        "booking.sheet.createTitle" to "Schedule a call",
        "booking.sheet.editTitle" to "Edit scheduled call",
        "booking.state.cancelled" to "Cancelled",
        "booking.state.ended" to "Ended",
        "booking.state.inProgress" to "In progress",
        "booking.state.startingSoon" to "Starting soon",
        "booking.state.upcoming" to "Scheduled",
        "booking.state.updated" to "Updated",
        "booking.toast.cancelled" to "Call cancelled",
        "booking.toast.scheduled" to "Call scheduled",
        "booking.toast.updated" to "Call updated",
        "call.action.accept" to "Accept",
        "call.action.cancel" to "Cancel",
        "call.action.decline" to "Decline",
        "call.action.dismiss" to "Dismiss",
        "call.action.expand" to "Expand call",
        "call.action.fillVideo" to "Stretch video",
        "call.action.fitVideo" to "Show whole video",
        "call.action.hangUp" to "Hang up",
        "call.action.minimize" to "Minimize call",
        "call.action.muteMic" to "Mute microphone",
        "call.action.speakerOff" to "Turn speaker off",
        "call.action.speakerOn" to "Turn speaker on",
        "call.action.startAudioCall" to "Start audio call",
        "call.action.startCamera" to "Turn camera on",
        "call.action.startVideoCall" to "Start video call",
        "call.action.stopCamera" to "Turn camera off",
        "call.action.swapVideo" to "Swap videos",
        "call.action.switchCamera" to "Switch camera",
        "call.action.unmuteMic" to "Unmute microphone",
        "call.audioCall" to "Audio call",
        "call.calling" to "Calling...",
        "call.callingIn" to "{caller} is calling in {room}",
        "call.connecting" to "Connecting...",
        "call.connectingToRoom" to "Connecting to room",
        "call.declined" to "Declined",
        "call.disabled.busy" to "Another call is already in progress", // SDK-only
        "call.disabled.noLivekit" to "Calls are unavailable: video service is not configured", // SDK-only
        "call.disabled.roomType" to "Calls are available only in 1:1 chats", // SDK-only
        "call.durationMin" to "{n} min",
        "call.durationMinSec" to "{m} min {s} sec",
        "call.durationSec" to "{n} sec",
        "call.error.connectFailed" to "Could not connect to the call",
        "call.error.deviceBlocked" to "Camera/microphone access is blocked. Allow it in Settings, then try again.",
        "call.error.deviceGeneric" to "Could not access your camera or microphone.",
        "call.error.deviceInUse" to "Your camera or microphone is already in use by another app.",
        "call.error.deviceNotFound" to "No camera or microphone found on this device.",
        "call.error.missingConfig" to "Calls are unavailable: missing call token or server URL.",
        "call.error.missingLivekitUrl" to "Calls are unavailable: missing livekitUrl in config.videoCalls",
        "call.error.noAnswerTimeout" to "No answer, the call timed out",
        "call.error.p2pConnect" to "The call could not be connected",
        "call.error.p2pConnectionLost" to "Connection lost",
        "call.error.p2pNoPeer" to "Cannot reach the other participant",
        "call.error.p2pPeerMedia" to "The other person could not access their camera or microphone",
        "call.error.p2pSetup" to "Could not set up the call",
        "call.error.sdkMissing" to "Calls are unavailable: the LiveKit packages are not installed in this app.",
        "call.failed" to "Call failed",
        "call.groupAudioCall" to "Group audio call",
        "call.groupVideoCall" to "Group video call",
        "call.incoming" to "Incoming call",
        "call.incomingAudio" to "Incoming audio call",
        "call.incomingGroupAudio" to "Incoming group audio call",
        "call.incomingGroupVideo" to "Incoming group video call",
        "call.incomingNeutral" to "Incoming call",
        "call.incomingVideo" to "Incoming video call",
        "call.missed" to "Missed call",
        "call.noAnswer" to "No answer",
        "call.notification.cameraOff" to "Camera off",
        "call.notification.cameraOn" to "Camera on",
        "call.notification.mute" to "Mute",
        "call.notification.ongoing" to "Ongoing call",
        "call.notification.ongoingVideo" to "Ongoing video call",
        "call.notification.unmute" to "Unmute",
        "call.outgoing" to "Outgoing call",
        "call.participant.default" to "Participant",
        "call.participant.micOff" to "Microphone is off",
        "call.participant.you" to "You",
        "call.peerMuted" to "{name} is muted",
        "call.selfMuted" to "Your microphone is muted",
        "call.status.cameraOff" to "Camera is off",
        "call.status.connecting" to "Connecting...",
        "call.status.inCall" to "In call",
        "call.status.participants" to "{count} participants",
        "call.status.reconnecting" to "Reconnecting...",
        "call.status.speaking" to "Speaking: {names}",
        "call.status.waitingForOthers" to "Waiting for others...",
        "call.status.waitingForPeer" to "Waiting for the other person",
        "call.title" to "Call",
        "call.tryAgainLater" to "Please try again later",
        "call.unknownCaller" to "Unknown caller",
        "call.videoCall" to "Video call",
        "common.or" to "Or", // SDK-only
        "connection.connecting" to "Connecting…",
        "connection.errorBody" to "Something went wrong while connecting to chat.",
        "connection.errorTitle" to "Connection error",
        "connection.retrying" to "Connection lost. Retrying...",
        "connection.updating" to "Updating…",
        "date.today" to "Today",
        "date.yesterday" to "Yesterday",
        "e2ee.devices.copied" to "Fingerprint copied",
        "e2ee.devices.hint" to "Compare a fingerprint with the one shown on the other person's device. Mark it verified only if they match.",
        "e2ee.devices.loading" to "Loading devices…",
        "e2ee.devices.none" to "Has not opened an encrypted chat yet",
        "e2ee.devices.noneOwn" to "No other devices",
        "e2ee.devices.otherDevices" to "Other devices",
        "e2ee.devices.thisDevice" to "This device",
        "e2ee.devices.title" to "End-to-end encryption",
        "e2ee.devices.unavailable" to "Encryption is not running on this device right now",
        "e2ee.notEncrypted" to "Not encrypted",
        "e2ee.notEncryptedHint" to "Sent without end-to-end encryption, because no recipient has published a key yet.",
        "e2ee.otherDevice" to "Encrypted for another device",
        "e2ee.roomEncrypted" to "End-to-end encrypted",
        "e2ee.sendUnavailable" to "This chat is end-to-end encrypted. Sending from the mobile app isn't available yet.",
        "e2ee.trust.blind" to "Not verified",
        "e2ee.trust.distrust" to "Stop trusting",
        "e2ee.trust.prompt" to "Device {id}",
        "e2ee.trust.reset" to "Clear the mark",
        "e2ee.trust.untrusted" to "Not trusted",
        "e2ee.trust.verified" to "Verified",
        "e2ee.trust.verify" to "Mark as verified",
        "e2ee.undecryptable" to "Could not decrypt this message",
        "e2ee.unsupportedMessage" to "Encrypted message. This version of the app can't read it yet.",
        "error.boundary.description" to "The chat ran into an unexpected problem. Your messages are safe.", // SDK-only
        "error.boundary.retry" to "Try again", // SDK-only
        "error.boundary.title" to "Something went wrong", // SDK-only
        "field.additionalDetails" to "Additional Details",
        "field.email" to "Email",
        "field.firstName" to "First Name",
        "field.lastName" to "Last Name",
        "field.password" to "Password",
        "field.referralCode" to "Your referral code",
        "files.action.delete" to "Delete", // SDK-only
        "files.action.download" to "Download", // SDK-only
        "files.action.loadMore" to "Load more", // SDK-only
        "files.action.preview" to "Preview", // SDK-only
        "files.action.retry" to "Retry", // SDK-only
        "files.delete.confirmMessage" to "This file will be permanently deleted. This cannot be undone.", // SDK-only
        "files.delete.confirmTitle" to "Delete file?", // SDK-only
        "files.delete.failed" to "Failed to delete file", // SDK-only
        "files.empty" to "No files yet", // SDK-only
        "files.empty.subtitle" to "Files you upload will show up here.", // SDK-only
        "files.empty.title" to "No files yet", // SDK-only
        "files.error.title" to "Could not load files", // SDK-only
        "files.filter.all" to "All", // SDK-only
        "files.filter.audio" to "Audio", // SDK-only
        "files.filter.documents" to "Documents", // SDK-only
        "files.filter.media" to "Media", // SDK-only
        "files.loading" to "Loading files...", // SDK-only
        "files.noResults" to "No files match your search", // SDK-only
        "files.noResults.moreAvailable" to "Not every file is loaded yet, load more to keep searching", // SDK-only
        "files.panel.title" to "Files", // SDK-only
        "files.search.placeholder" to "Search files...", // SDK-only
        "header.action.back" to "Back", // SDK-only
        "header.action.startAudioCall" to "Start audio call", // SDK-only
        "header.action.startVideoCall" to "Start video call", // SDK-only
        "header.chatMenu" to "Chat menu", // SDK-only
        "header.logoAlt" to "Logo", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} users",
        "header.userCountSingular" to "{count} user",
        "input.placeholder" to "Type message",
        "input.recording" to "Recording…",
        "language.select" to "Select language",
        "lastMessage.attachment" to "Attachment", // SDK-only
        "lastMessage.audio" to "Audio", // SDK-only
        "lastMessage.file" to "File", // SDK-only
        "lastMessage.files" to "{count} files", // SDK-only
        "lastMessage.photo" to "Photo", // SDK-only
        "lastMessage.photos" to "{count} photos", // SDK-only
        "lastMessage.video" to "Video", // SDK-only
        "lastMessage.videos" to "{count} videos", // SDK-only
        "lastMessage.voice" to "Voice message",
        "login.defaultAccount" to "Enter with default account",
        "login.loadFailed" to "Error on loading chat. Please, try again later",
        "login.or" to "Or",
        "media.audioPause" to "Pause voice message",
        "media.audioPlay" to "Play voice message",
        "media.audioSpeed" to "Playback speed",
        "media.audioUnavailable" to "Audio unavailable",
        "media.download" to "Download", // SDK-only
        "media.imageUnavailable" to "Image unavailable", // SDK-only
        "media.imageUnavailableHint" to "The file could not be loaded", // SDK-only
        "media.retry" to "Try again", // SDK-only
        "media.sealedDownload" to "Download and decrypt",
        "media.sealedDownloadFailed" to "Download failed — tap to retry",
        "media.sealedDownloading" to "Decrypting…",
        "media.sealedFile" to "Encrypted file",
        "media.sealedUnavailable" to "Encrypted attachment could not be opened",
        "media.sealedUnsupported" to "Can't be opened in this version of the app yet",
        "media.unsupported" to "Unsupported media type",
        "media.uploadProgress" to "Uploading {percent}%", // SDK-only
        "media.uploading" to "Uploading...",
        "media.videoPlay" to "Play video",
        "mention.loadingMembers" to "Loading more people...", // SDK-only
        "mention.pickerTitle" to "Mention someone", // SDK-only
        "mention.showAll" to "Show all {count}...", // SDK-only
        "menu.logout" to "Sign out",
        "menu.logoutConfirm" to "Are you sure you want to sign out?",
        "menu.newChat" to "New Chat",
        "menu.profile" to "Profile",
        "menu.settings" to "Settings",
        "message.blockedUser" to "Unblock to see messages.",
        "message.blockedUserName" to "Blocked user",
        "message.deleted" to "Message deleted",
        "message.deletedNotice" to "This message was deleted.",
        "message.editTitle" to "Edit Message",
        "message.edited" to "edited",
        "message.failedRetry" to "! Failed — tap to retry",
        "message.mediaLostNote" to "The files were lost on reload, so this message cannot be retried. Remove it to clear it.", // SDK-only
        "message.newMessages" to "New messages",
        "message.notDelivered" to "Not delivered", // SDK-only
        "message.receipt.delivered" to "Delivered",
        "message.receipt.deliveredTo" to "Delivered to {names}",
        "message.receipt.read" to "Read",
        "message.receipt.readBy" to "Read by {names}",
        "message.receipt.sent" to "Sent",
        "message.remove" to "Remove", // SDK-only
        "message.removeAriaLabel" to "Remove this message", // SDK-only
        "message.retry" to "Retry", // SDK-only
        "message.retryAriaLabel" to "Retry sending this message",
        "message.sending" to "sending...",
        "modal.addMembers.title" to "Add New Member",
        "modal.addMembers.userIdPlaceholder" to "Enter User Id",
        "modal.block.message" to "You will no longer see their messages, and your private chats with them will be hidden. The moderators of this app will be notified to review their content.",
        "modal.block.title" to "Block this user?",
        "modal.chatProfile.aboutSection" to "About", // SDK-only
        "modal.chatProfile.addMembers" to "Add Members",
        "modal.chatProfile.chatName" to "Chat name", // SDK-only
        "modal.chatProfile.chatType" to "Chat type",
        "modal.chatProfile.description" to "Description",
        "modal.chatProfile.filesEmpty" to "No files in this chat yet", // SDK-only
        "modal.chatProfile.filesShowAll" to "Show all", // SDK-only
        "modal.chatProfile.filesShowLess" to "Show less", // SDK-only
        "modal.chatProfile.filesTitle" to "Files", // SDK-only
        "modal.chatProfile.media" to "Media",
        "modal.chatProfile.mediaEmpty" to "No photos or videos yet",
        "modal.chatProfile.memberCountPlural" to "{count} members",
        "modal.chatProfile.memberCountSingular" to "{count} member",
        "modal.chatProfile.memberListUnavailable" to "Member list unavailable",
        "modal.chatProfile.membersLabel" to "Members: {count}",
        "modal.chatProfile.membersLoadingAll" to "Loading all members...",
        "modal.chatProfile.membersSection" to "Members", // SDK-only
        "modal.chatProfile.membersShowMore" to "Show {count} more", // SDK-only
        "modal.chatProfile.membersUnavailable" to "Member list unavailable",
        "modal.chatProfile.notifications" to "Notifications", // SDK-only
        "modal.chatProfile.removeMember" to "Remove from this chat?",
        "modal.chatProfile.removePhoto" to "Remove photo",
        "modal.chatProfile.searchMembers" to "Search members", // SDK-only
        "modal.chatProfile.title" to "Chat Profile",
        "modal.chatProfile.typeGroup" to "Group", // SDK-only
        "modal.chatProfile.typePrivate" to "Private", // SDK-only
        "modal.chatProfile.typePublic" to "Public", // SDK-only
        "modal.deleteChat.title" to "Delete this chat ?",
        "modal.deleteMessage.description" to "Are you sure you want to delete this message?",
        "modal.deleteMessage.title" to "Delete message",
        "modal.filePreview.close" to "Close", // SDK-only
        "modal.filePreview.download" to "Download", // SDK-only
        "modal.filePreview.fileLabel" to "File", // SDK-only
        "modal.filePreview.imageAlt" to "Shared image", // SDK-only
        "modal.filePreview.loading" to "Loading image", // SDK-only
        "modal.filePreview.nextItem" to "Next item", // SDK-only
        "modal.filePreview.nextPage" to "Next page", // SDK-only
        "modal.filePreview.openExternally" to "Open in a new tab", // SDK-only
        "modal.filePreview.pdfPages" to "PDF pages", // SDK-only
        "modal.filePreview.pdfUnavailable" to "This PDF cannot be displayed here. You can still open or download it.", // SDK-only
        "modal.filePreview.position" to "{current} of {total}", // SDK-only
        "modal.filePreview.previousItem" to "Previous item", // SDK-only
        "modal.filePreview.previousPage" to "Previous page", // SDK-only
        "modal.filePreview.resetZoom" to "Reset zoom", // SDK-only
        "modal.filePreview.retry" to "Try again", // SDK-only
        "modal.filePreview.showItem" to "Show item {current} of {total}", // SDK-only
        "modal.filePreview.thumbnails" to "Thumbnails", // SDK-only
        "modal.filePreview.title" to "File preview",
        "modal.filePreview.unavailable" to "This file is unavailable", // SDK-only
        "modal.filePreview.unsupported" to "Unable to open the uploaded document. The file format is not supported by the system. Please upload a file in a compatible format. You still can download this file.", // SDK-only
        "modal.filePreview.zoomIn" to "Zoom in", // SDK-only
        "modal.filePreview.zoomOut" to "Zoom out", // SDK-only
        "modal.leaveChat.description" to "Are you sure you want to leave this chat?",
        "modal.leaveChat.descriptionNamed" to "Are you sure you want to leave {name}?",
        "modal.leaveChat.title" to "Leave Chat",
        "modal.newChat.chatTypePlaceholder" to "Select chat type",
        "modal.newChat.createButton" to "Create new chat",
        "modal.newChat.descriptionPlaceholder" to "Description (optional)",
        "modal.newChat.nameTooShort" to "Chat name must be at least 3 characters.",
        "modal.newChat.roomNamePlaceholder" to "Chat name",
        "modal.newChat.selectUsersTitle" to "Select users to add to Chat",
        "modal.newChat.title" to "Create New Chat",
        "modal.newChat.typePrivate" to "Private", // SDK-only
        "modal.newChat.typePublic" to "Public", // SDK-only
        "modal.profile.about" to "About",
        "modal.profile.actions" to "Actions", // SDK-only
        "modal.profile.documents" to "Documents",
        "modal.profile.language" to "Language",
        "modal.profile.languageHint" to "Language used for captions and message translation", // SDK-only
        "modal.profile.media" to "Media",
        "modal.profile.noDescription" to "No description",
        "modal.profile.noFiles" to "Nothing here yet",
        "modal.profile.preferences" to "Preferences", // SDK-only
        "modal.profile.title" to "Profile",
        "modal.qr.hint" to "Scan this code or share the link to open this chat.", // SDK-only
        "modal.qr.title" to "QR code", // SDK-only
        "modal.report.chatTitle" to "Report Chat",
        "modal.report.messageTitle" to "Report Message",
        "modal.report.otherDetails" to "Please enter additional details relevant to your report.",
        "modal.selectUsers.empty" to "No users found", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "Search users...",
        "modal.selectUsers.title" to "Select Users (max 20)",
        "notification.attachments" to "{count} attachments", // SDK-only
        "notification.audio" to "Voice message", // SDK-only
        "notification.file" to "File", // SDK-only
        "notification.newMessage" to "New message", // SDK-only
        "notification.photo" to "Photo", // SDK-only
        "notification.photos" to "{count} photos", // SDK-only
        "notification.saved" to "Saved",
        "notification.senderFallback" to "New message",
        "notification.video" to "Video", // SDK-only
        "peer.suspended.badge" to "Suspended", // SDK-only
        "peer.suspended.notDelivered" to "Not delivered: this account is suspended", // SDK-only
        "peer.suspended.notice" to "This account is suspended. You can't message or call it.", // SDK-only
        "permission.camera" to "Camera permission is needed to take photos and videos.",
        "permission.deniedTitle" to "Permission denied",
        "permission.gallery" to "Gallery permission is needed to select photos and videos.",
        "permission.microphone" to "Microphone permission is needed to record voice messages.",
        "permission.photoLibrary" to "Photo library permission is needed to select images.",
        "permission.requiredTitle" to "Permission required",
        "permission.saveFile" to "Storage permission is required to save the file.",
        "permission.saveToGallery" to "Storage permission is required to save files to the gallery.",
        "presence.offline" to "offline",
        "presence.online" to "online",
        "presence.onlineCount" to "{count} online",
        "preview.document" to "Document",
        "preview.documentHint" to "Couldn't render an inline preview. Tap the save icon above to download the file.",
        "preview.pdfFailed" to "Couldn't load PDF:",
        "preview.unknownType" to "unknown type",
        "preview.unsupportedHint" to "This file format can't be previewed inline. Tap the save icon above to download it.",
        "publicChats.empty" to "No public chats to show",
        "publicChats.emptyFilterMore" to "No match among the chats loaded so far. Show more to keep looking.",
        "publicChats.error" to "Could not load public chats.",
        "publicChats.filter" to "Filter chats",
        "publicChats.join" to "Join",
        "publicChats.loading" to "Loading chats...",
        "publicChats.open" to "Open",
        "publicChats.title" to "Discover chats",
        "reaction.aria.mine" to "{emoji} {count}, you reacted", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "Show {count} more reactions", // SDK-only
        "reaction.tooltip.one" to "{name} reacted with {emoji}", // SDK-only
        "reaction.tooltip.other" to "{first}, {second} and {count} other reacted with {emoji}", // SDK-only
        "reaction.tooltip.others" to "{first}, {second} and {count} others reacted with {emoji}", // SDK-only
        "reaction.tooltip.two" to "{first} and {second} reacted with {emoji}", // SDK-only
        "report.category.childAbuse" to "Child Abuse",
        "report.category.illegalDrugs" to "Illegal Drugs",
        "report.category.other" to "Other",
        "report.category.personalDetails" to "Personal Details",
        "report.category.pornography" to "Pornography",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Violence",
        "room.choose.hint" to "Choose a chat to start messaging.",
        "room.choose.title" to "Start a Conversation",
        "room.created" to "Room created",
        "room.empty" to "This chat is empty",
        "room.empty.hint" to "Be the first one to start it.",
        "roomList.title" to "Chats",
        "rooms.empty" to "No chats yet", // SDK-only
        "rooms.noResults" to "No chats found", // SDK-only
        "scheduledCall.action.cancel" to "Cancel call", // SDK-only
        "scheduledCall.action.edit" to "Edit", // SDK-only
        "scheduledCall.action.join" to "Join", // SDK-only
        "scheduledCall.action.joinCall" to "Join call", // SDK-only
        "scheduledCall.action.schedule" to "Schedule call", // SDK-only
        "scheduledCall.calendar.add" to "Add to calendar", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "Download .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Cancel call", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Everyone in the chat will be told it was cancelled.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Keep call", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Cancel this call?", // SDK-only
        "scheduledCall.default.title" to "Call", // SDK-only
        "scheduledCall.duration.hour" to "{n} h", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} h {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "This call was cancelled.", // SDK-only
        "scheduledCall.error.forbidden" to "Only the person who scheduled the call or the chat owner can change it.", // SDK-only
        "scheduledCall.error.network" to "Could not open the call. Try again.", // SDK-only
        "scheduledCall.error.notFound" to "Call not found.", // SDK-only
        "scheduledCall.error.notMember" to "You are not a member of this chat.", // SDK-only
        "scheduledCall.form.date" to "Date", // SDK-only
        "scheduledCall.form.description" to "Description (optional)", // SDK-only
        "scheduledCall.form.duration" to "Duration", // SDK-only
        "scheduledCall.form.error.description" to "The description is too long.", // SDK-only
        "scheduledCall.form.error.duration" to "Pick a duration between 5 minutes and 8 hours.", // SDK-only
        "scheduledCall.form.error.save" to "Could not save the call. Try again.", // SDK-only
        "scheduledCall.form.error.start" to "Pick a valid date and time.", // SDK-only
        "scheduledCall.form.error.startPast" to "Pick a time in the future.", // SDK-only
        "scheduledCall.form.error.title" to "The title is too long.", // SDK-only
        "scheduledCall.form.submitCreate" to "Schedule", // SDK-only
        "scheduledCall.form.submitEdit" to "Save changes", // SDK-only
        "scheduledCall.form.time" to "Time", // SDK-only
        "scheduledCall.form.timezone" to "Your time zone: {tz}", // SDK-only
        "scheduledCall.form.title" to "Title", // SDK-only
        "scheduledCall.form.titleCreate" to "Schedule a call", // SDK-only
        "scheduledCall.form.titleEdit" to "Edit scheduled call", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Call", // SDK-only
        "scheduledCall.form.type" to "Call type", // SDK-only
        "scheduledCall.joinOpensAt" to "You can join from {time}", // SDK-only
        "scheduledCall.kind.audio" to "Audio call", // SDK-only
        "scheduledCall.kind.video" to "Video call", // SDK-only
        "scheduledCall.prejoin.busy" to "Another call is already in progress.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "This call was cancelled.", // SDK-only
        "scheduledCall.prejoin.chat" to "In {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "This call has ended.", // SDK-only
        "scheduledCall.prejoin.hint" to "Nothing is shared until you tap Join.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "You can join from {time}.", // SDK-only
        "scheduledCall.prejoin.title" to "Scheduled call", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Calls are not available in this chat.", // SDK-only
        "scheduledCall.status.cancelled" to "Cancelled", // SDK-only
        "scheduledCall.status.ended" to "Ended", // SDK-only
        "scheduledCall.status.open" to "Open to join", // SDK-only
        "scheduledCall.status.updated" to "Updated", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Could not cancel the call.", // SDK-only
        "scheduledCall.toast.cancelled" to "Call cancelled", // SDK-only
        "scheduledCall.toast.scheduled" to "Call scheduled", // SDK-only
        "scheduledCall.toast.updated" to "Call updated", // SDK-only
        "search.clear" to "Clear search",
        "search.members" to "Search members",
        "search.messages.archivedNote" to "This message is older than the history available in this chat, so it cannot be shown in place.",
        "search.messages.archivedTitle" to "Older message",
        "search.messages.chat" to "Chat",
        "search.messages.count" to "{count} found",
        "search.messages.dateOrder" to "The start date is after the end date.",
        "search.messages.empty" to "No messages found",
        "search.messages.error" to "Search failed.",
        "search.messages.filterClear" to "Remove filter",
        "search.messages.filterClearAll" to "Clear filters",
        "search.messages.filterSender" to "From",
        "search.messages.filterSenderPlaceholder" to "Name of the sender",
        "search.messages.filterSince" to "From date",
        "search.messages.filterUntil" to "To date",
        "search.messages.filters" to "Filters",
        "search.messages.hint" to "Type to search the conversation history",
        "search.messages.loadMore" to "Show more",
        "search.messages.notFound" to "That message is too far back to load.",
        "search.messages.placeholderAll" to "Search all chats",
        "search.messages.placeholderChat" to "Search in this chat",
        "search.messages.retry" to "Try again",
        "search.messages.scope" to "Where to search",
        "search.messages.scopeAll" to "All chats",
        "search.messages.scopeChat" to "This chat",
        "search.messages.searching" to "Searching...",
        "search.messages.someone" to "Someone",
        "search.messages.title" to "Search messages",
        "search.messages.tooShort" to "Type at least {count} characters",
        "search.messages.you" to "You",
        "search.noResults" to "Nobody found",
        "search.placeholder" to "Search...",
        "select.noOptions" to "No options found", // SDK-only
        "session.expiredBody" to "Your sign-in is no longer valid. Sign in again to continue.",
        "session.expiredTitle" to "Session expired",
        "settings.appearance.dark" to "Dark",
        "settings.appearance.light" to "Light",
        "settings.appearance.system" to "System",
        "settings.appearance.title" to "Appearance",
        "settings.blockedUsers.description" to "Users you have blocked cannot send you messages or see when you are online.",
        "settings.blockedUsers.emptyState" to "You haven't blocked anyone yet.",
        "settings.blockedUsers.hint" to "Blocked users can not reach you in private chats, and their messages in group chats are hidden.",
        "settings.blockedUsers.label" to "Blocked Users",
        "settings.blockedUsers.loadFailed" to "Could not load blocked users.",
        "settings.blockedUsers.title" to "Blocked Users",
        "settings.documentShares.currentShares" to "Current Document Shares",
        "settings.documentShares.description" to "Listed below are your currently active document sharing links. You can share or delete them.",
        "settings.documentShares.emptyState" to "There are no shares yet, or you can add them by clicking the \"Add New Share\" button",
        "settings.documentShares.title" to "Document Shares",
        "settings.export.failed" to "Could not export your data. Please try again.", // SDK-only
        "settings.export.saved" to "Your data was saved.", // SDK-only
        "settings.language.app" to "App language",
        "settings.language.appHint" to "The language of the interface.",
        "settings.language.appTitle" to "Interface language", // SDK-only
        "settings.language.chat" to "Chat language",
        "settings.language.chatHint" to "Messages are translated into this language.",
        "settings.language.chatTitle" to "Translate messages into", // SDK-only
        "settings.logout.confirmMessage" to "You will need to sign in again to use chat on this device.", // SDK-only
        "settings.logout.confirmTitle" to "Log out?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "This permanently deletes your account and signs you out. It cannot be undone.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "This permanently deletes your account and data. It cannot be undone.",
        "settings.manageData.deleteConfirmTitle" to "Delete your account?",
        "settings.manageData.deleteDescription" to "Use this only if you want to permanently delete your account & data from our system.",
        "settings.manageData.deleteDisclosure" to "Due to the immutable nature of distributed ledger technology, network nodes operated by the community may still retain historical transactions generated by your account, however your personally identifiable information such as your name, e-mail, your key-value storage etc will be removed. Any of your digital assets will be lost.",
        "settings.manageData.deleteFailed" to "Couldn't delete your account. Please try again later.",
        "settings.manageData.deleteLabel" to "Delete your account",
        "settings.manageData.deleting" to "Deleting...", // SDK-only
        "settings.manageData.downloadDescription" to "You own your data. Tap the button below to download a copy of your data",
        "settings.manageData.downloadFailed" to "Couldn't download your data. Please try again later.",
        "settings.manageData.downloadLabel" to "Download your data",
        "settings.manageData.rowHint" to "Download a copy of your data, or delete your account", // SDK-only
        "settings.manageData.section.export" to "Your data", // SDK-only
        "settings.manageData.title" to "Manage Data",
        "settings.menu.title" to "Settings",
        "settings.notifications.push" to "Push notifications",
        "settings.notifications.pushHint" to "New messages and calls wake this device even when the app is closed.",
        "settings.notifications.pushHintNoCalls" to "New messages wake this device even when the app is closed.",
        "settings.notifications.title" to "Notifications",
        "settings.password.again" to "Repeat new password",
        "settings.password.changed" to "Password changed",
        "settings.password.confirm" to "Confirm new password", // SDK-only
        "settings.password.current" to "Current password",
        "settings.password.failed" to "The password could not be changed",
        "settings.password.hint" to "Use the new password the next time you sign in.",
        "settings.password.mismatch" to "The passwords do not match",
        "settings.password.new" to "New password",
        "settings.password.sameAsCurrent" to "Must differ from the current password",
        "settings.password.saved" to "Password changed.", // SDK-only
        "settings.password.submit" to "Change password",
        "settings.password.title" to "Change password",
        "settings.password.tooShort" to "At least {min} characters",
        "settings.password.wrongCurrent" to "The current password is not right",
        "settings.profileShares.currentShares" to "Current Profile Shares",
        "settings.profileShares.description" to "Listed below are your currently active profile sharing links. You can share or delete them.",
        "settings.profileShares.title" to "Profile Shares",
        "settings.referrals.enterReferralCode" to "Or enter your referral code to earn coins",
        "settings.referrals.giftPart1" to "Gift friends 25",
        "settings.referrals.giftPart2" to "and receive 25",
        "settings.referrals.giftPart3" to "Send friends invite with your personal invitation code.",
        "settings.referrals.title" to "Referrals",
        "settings.referrals.yourCode" to "Your invitation code",
        "settings.section.privacy" to "Privacy and data", // SDK-only
        "settings.shares.listOfShares" to "List of shares",
        "settings.visibility.documentsLabel" to "Documents Visibility",
        "settings.visibility.full" to "Full (default)",
        "settings.visibility.fullDescription" to "Show all Documents to those who can see your profile.",
        "settings.visibility.individual" to "Individual",
        "settings.visibility.individualDescription" to "You need to share each document individually before others can see them.",
        "settings.visibility.open" to "Open (default)",
        "settings.visibility.openDescription" to "Your profile can be viewed by anyone who follows your profile link or QR code.",
        "settings.visibility.profileLabel" to "Profile Visibility",
        "settings.visibility.restricted" to "Restricted",
        "settings.visibility.restrictedDescription" to "Only users with your permission or temporary secure link can see your profile.",
        "settings.visibility.rowHint" to "Choose who can see your profile and documents", // SDK-only
        "settings.visibility.title" to "Visibility",
        "sort.name" to "Name",
        "sort.surname" to "Surname",
        "status.banned" to "banned",
        "status.connecting" to "Connecting…",
        "status.noInternet" to "No internet connection",
        "tabs.chats" to "Chats", // SDK-only
        "tabs.files" to "Files", // SDK-only
        "tabs.label" to "Sidebar sections", // SDK-only
        "thread.alsoSendTo" to "Also send to",
        "thread.title" to "Thread",
        "toast.blockFailed" to "Failed to block this user.",
        "toast.blockedSuccess" to "User blocked. You can unblock them in Settings → Blocked users.",
        "toast.chatDeletedSuccess" to "Chat deleted successfully",
        "toast.chatInfoUpdated" to "Chat details updated.", // SDK-only
        "toast.copied" to "Copied to clipboard!",
        "toast.copyFailed" to "Copy failed",
        "toast.couldNotOpenPrivateChat" to "Could not open the new private chat",
        "toast.couldNotResolveRecipient" to "Could not resolve recipient",
        "toast.error" to "Error",
        "toast.failedToAddUser" to "Failed to add user.",
        "toast.failedToCreateCall" to "Failed to create call",
        "toast.failedToCreatePrivateChat" to "Failed to create private chat",
        "toast.failedToCreateRoom" to "Failed to create room",
        "toast.failedToDeleteChat" to "Failed to delete chat",
        "toast.failedToDeleteUser" to "Failed to delete user.",
        "toast.failedToUpdateChat" to "Could not update chat details. Please try again.", // SDK-only
        "toast.failedToUploadImage" to "Failed to upload image",
        "toast.invalidCredentials" to "Invalid credentials",
        "toast.leaveFailed" to "Could not leave this chat",
        "toast.loginErrorMessage" to "An error occurred during login",
        "toast.loginErrorTitle" to "Login Error",
        "toast.loginFailedTitle" to "Login Failed",
        "toast.loginSuccessfulTitle" to "Login Successful",
        "toast.muteFailed" to "Could not update notifications for this chat",
        "toast.reportAlreadySent" to "You have already reported this chat. Our moderators will review it.",
        "toast.reportFailed" to "Could not send the report. Please try again.",
        "toast.reportSent" to "Report sent. Thank you.",
        "toast.roomCreatedSuccess" to "Room created successfully!",
        "toast.roomCreating" to "Room is being created...",
        "toast.roomCreationTitle" to "Room creation",
        "toast.roomImageUpdated" to "Room image updated successfully",
        "toast.saveFailed" to "Failed to save the file.",
        "toast.saveFailedNamed" to "Failed to save the file: {name}",
        "toast.saveSuccessful" to "Save successful",
        "toast.success" to "Success!",
        "toast.successTitle" to "Success",
        "toast.unblockFailed" to "Failed to unblock this user.",
        "toast.unmuteFailed" to "Failed to unmute this chat.", // SDK-only
        "toast.userAddedToRoom" to "{userName} has been added to the room.",
        "toast.userRemovedFromRoom" to "{userId} has been removed from the room.",
        "toast.usersAddedSuccess" to "Users added successfully!",
        "toast.welcomeBack" to "Welcome back!",
        "translation.enableToggleDisclaimer" to "If translations were not enabled, only new messages sent from now on will be translated.",
        "translation.enableToggleLabel" to "Translate my messages",
        "translation.failed" to "Could not translate",
        "translation.machineNotice" to "Machine translation · may contain errors",
        "translation.modeAuto" to "Auto",
        "translation.modeLabel" to "Translation display",
        "translation.modeManual" to "Manual",
        "translation.translating" to "Translating…",
        "ts.age.cancel" to "Cancel", // SDK-only
        "ts.age.confirm" to "Confirm", // SDK-only
        "ts.age.dateOfBirth" to "Date of birth", // SDK-only
        "ts.age.description" to "Some content is only shown to adults. Enter your date of birth to continue. Only your birth year is kept.", // SDK-only
        "ts.age.error" to "Could not save your date of birth. Try again.", // SDK-only
        "ts.age.invalid" to "Enter a valid date of birth.", // SDK-only
        "ts.age.locked" to "Your age is already set and cannot be changed here. Contact an administrator.", // SDK-only
        "ts.age.title" to "Confirm your age", // SDK-only
        "ts.media.removed" to "Removed by moderators", // SDK-only
        "ts.message.blurred" to "Hidden: may be offensive. Tap to view", // SDK-only
        "ts.message.blurredPersonal" to "Hidden: may contain personal or health information. Tap to view", // SDK-only
        "ts.message.blurredPersonalShort" to "Hidden: may contain personal or health information", // SDK-only
        "ts.message.blurredShort" to "Hidden: may be offensive", // SDK-only
        "ts.message.hidden" to "Message hidden by moderators", // SDK-only
        "ts.sensitive.checking" to "Checking...", // SDK-only
        "ts.sensitive.hide" to "Hide", // SDK-only
        "ts.sensitive.hideAgain" to "Blur this content again", // SDK-only
        "ts.sensitive.overlay" to "Sensitive content. Tap to view", // SDK-only
        "ts.sensitive.unavailable" to "This content is not available for your account.", // SDK-only
        "ts.upload.blocked" to "This file can't be sent because it may contain explicit content.", // SDK-only
        "ts.upload.blockedTitle" to "File not sent", // SDK-only
        "user.suspendedAccount" to "Suspended account", // SDK-only
        "user.unknown" to "Unknown user",
        "validation.invalidEmail" to "Invalid email format",
        "validation.passwordTooShort" to "Password must be at least 6 characters long",
        "validation.wrongCredentials" to "You entered wrong data. Try again",
        "video.cantPlay" to "This video can't be played",
        "video.cantPlayHint" to "Tap the save icon above to download it.",
    )

    private fun french(): Map<String, String> = mapOf(
        "account.archived.description" to "Ce compte n'est plus actif.", // SDK-only
        "account.archived.title" to "Compte indisponible", // SDK-only
        "account.blocked.signOut" to "Se déconnecter", // SDK-only
        "account.suspended.description" to "Ce compte a été suspendu.", // SDK-only
        "account.suspended.descriptionUntil" to "Ce compte est suspendu jusqu'au {date}.", // SDK-only
        "account.suspended.messageLabel" to "Message de l'administrateur", // SDK-only
        "account.suspended.reason.child_safety" to "Protection des enfants", // SDK-only
        "account.suspended.reason.other" to "Autre", // SDK-only
        "account.suspended.reason.security" to "Raisons de sécurité", // SDK-only
        "account.suspended.reason.spam" to "Spam ou abus", // SDK-only
        "account.suspended.reason.terms_violation" to "Violation des conditions d'utilisation", // SDK-only
        "account.suspended.reasonLabel" to "Motif", // SDK-only
        "account.suspended.supportLabel" to "Contacter le support", // SDK-only
        "account.suspended.title" to "Compte suspendu", // SDK-only
        "action.account" to "Compte",
        "action.add" to "Ajouter",
        "action.addMembers" to "Ajouter des membres",
        "action.addMoreUsers" to "Ajouter d'autres utilisateurs",
        "action.addNewShare" to "Ajouter un nouveau partage",
        "action.addPhoto" to "Ajouter une photo", // SDK-only
        "action.addUsers" to "Ajouter des utilisateurs",
        "action.addUsersCount" to "Ajouter des utilisateurs ({count} selectionnes)", // SDK-only
        "action.appointAsAdmin" to "Nommer administrateur",
        "action.attachFile" to "Joindre un fichier", // SDK-only
        "action.audioCall" to "Appel audio",
        "action.back" to "Retour",
        "action.backToCreation" to "Retour à la création",
        "action.block" to "Bloquer l'utilisateur",
        "action.call" to "Appeler",
        "action.cancel" to "Annuler",
        "action.changePhoto" to "Changer la photo", // SDK-only
        "action.close" to "Fermer",
        "action.copyLink" to "Copier le lien", // SDK-only
        "action.copyUserId" to "Copier l'ID utilisateur",
        "action.create" to "Créer",
        "action.delete" to "Supprimer",
        "action.deleteAndLeave" to "Supprimer et quitter",
        "action.deleteChat" to "Supprimer la discussion",
        "action.deleteMyAccount" to "Supprimer mon compte",
        "action.edit" to "Modifier",
        "action.editProfile" to "Modifier le profil", // SDK-only
        "action.emoji" to "Insérer un émoji", // SDK-only
        "action.encryptedMessage" to "Message chiffré",
        "action.jumpToLatest" to "Aller aux derniers messages",
        "action.leave" to "Quitter",
        "action.logOut" to "Déconnexion",
        "action.message" to "Message",
        "action.moreOptions" to "Plus d'options",
        "action.mute" to "Muet",
        "action.muted" to "En sourdine",
        "action.newChat" to "Nouvelle discussion",
        "action.no" to "Non",
        "action.openChatList" to "Ouvrir la liste des discussions", // SDK-only
        "action.openSettings" to "Ouvrir les réglages",
        "action.removePhoto" to "Supprimer la photo", // SDK-only
        "action.reply" to "Répondre",
        "action.report" to "Signaler",
        "action.retry" to "Réessayer",
        "action.save" to "Enregistrer",
        "action.scrollToBottom" to "Défiler vers le bas", // SDK-only
        "action.search" to "Rechercher",
        "action.send" to "Envoyer",
        "action.sendRecording" to "Envoyer le message vocal", // SDK-only
        "action.share" to "Partager",
        "action.showOriginal" to "Afficher l'original",
        "action.showQr" to "Afficher le QR", // SDK-only
        "action.startRecording" to "Enregistrer un message vocal", // SDK-only
        "action.stopRecording" to "Annuler l'enregistrement", // SDK-only
        "action.submit" to "Soumettre",
        "action.translate" to "Traduire",
        "action.unban" to "Débannir",
        "action.unblock" to "Débloquer",
        "action.unmute" to "Réactiver",
        "action.unmuted" to "Activé",
        "action.videoCall" to "Appel vidéo",
        "action.yes" to "Oui",
        "attach.photosAndVideos" to "Photos et vidéos",
        "attach.takePhoto" to "Prendre une photo",
        "attach.uploadFile" to "Téléverser un fichier",
        "attach.viewLibrary" to "Voir la bibliothèque",
        "attachment.count" to "{count} pièces jointes",
        "attachment.dropHint" to "Déposez les fichiers ici pour les joindre", // SDK-only
        "attachment.hiddenFailed" to "{count} échec(s), appuyez pour réessayer", // SDK-only
        "attachment.limit" to "Un message peut contenir au plus {count} fichiers",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} fichiers de plus",
        "attachment.next" to "Fichier suivant",
        "attachment.position" to "{index} sur {total}",
        "attachment.previous" to "Fichier précédent",
        "attachment.remove" to "Retirer le fichier",
        "attachment.retryUpload" to "Réessayer",
        "attachment.tooLarge" to "« {name} » dépasse la limite de {max}",
        "attachment.uploadFailed" to "Échec du téléversement",
        "auth.anonymousLoginMessage" to "Vous êtes connecté anonymement !",
        "auth.anonymousTextOnly" to "Peut seulement envoyer des messages texte",
        "auth.loginAnonymously" to "Se connecter anonymement",
        "auth.loginButton" to "Se connecter à Ethora Chat",
        "auth.loginWithGoogle" to "Se connecter avec Google",
        "auth.noAccount" to "Vous n'avez pas de compte ?",
        "auth.orDelimiter" to "ou",
        "auth.signUp" to "S'inscrire sur Ethora",
        "avatar.altGeneric" to "Avatar", // SDK-only
        "avatar.altWithName" to "Avatar de {name}", // SDK-only
        "avatar.cropError" to "Impossible de recadrer cette image. Essayez un autre fichier.", // SDK-only
        "avatar.cropTitle" to "Recadrer l’image", // SDK-only
        "booking.a11y.earlier" to "Plus tôt",
        "booking.a11y.later" to "Plus tard",
        "booking.a11y.nextDay" to "Jour suivant",
        "booking.a11y.previousDay" to "Jour précédent",
        "booking.action.cancelCall" to "Annuler l'appel",
        "booking.action.close" to "Fermer",
        "booking.action.create" to "Planifier",
        "booking.action.edit" to "Modifier",
        "booking.action.join" to "Rejoindre",
        "booking.action.keepCall" to "Garder l'appel",
        "booking.action.save" to "Enregistrer",
        "booking.action.schedule" to "Planifier un appel",
        "booking.calendar.add" to "Ajouter au calendrier",
        "booking.calendar.google" to "Google Agenda",
        "booking.calendar.ics" to "Fichier .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Vous pouvez rejoindre à partir de {time}",
        "booking.card.starts" to "{date} à {time}",
        "booking.confirm.cancelMessage" to "Tous les membres du chat le verront comme annulé.",
        "booking.confirm.cancelTitle" to "Annuler cet appel ?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Terminez d'abord votre appel en cours",
        "booking.error.callsOff" to "Les appels sont désactivés",
        "booking.error.cancel" to "Impossible d'annuler l'appel",
        "booking.error.cancelled" to "Cet appel a été annulé",
        "booking.error.failed" to "Impossible de charger l'appel. Réessayez.",
        "booking.error.joinFailed" to "Impossible de démarrer l'appel",
        "booking.error.notFound" to "Appel introuvable",
        "booking.error.notMember" to "Vous n'êtes pas membre de ce chat",
        "booking.error.openLink" to "Impossible d'ouvrir le lien",
        "booking.error.pastTime" to "Choisissez une heure dans le futur",
        "booking.error.save" to "Impossible d'enregistrer l'appel",
        "booking.field.date" to "Date",
        "booking.field.duration" to "Durée",
        "booking.field.kind" to "Type",
        "booking.field.notes" to "Notes",
        "booking.field.notesPlaceholder" to "Facultatif",
        "booking.field.time" to "Heure",
        "booking.field.title" to "Titre",
        "booking.prejoin.hint" to "L'appel ne démarre que lorsque vous touchez Rejoindre.",
        "booking.prejoin.joinFrom" to "Rejoindre sera possible à {time}",
        "booking.prejoin.title" to "Appel planifié",
        "booking.scheduleCallLabel" to "Planifier un appel",
        "booking.sheet.createTitle" to "Planifier un appel",
        "booking.sheet.editTitle" to "Modifier l'appel planifié",
        "booking.state.cancelled" to "Annulé",
        "booking.state.ended" to "Terminé",
        "booking.state.inProgress" to "En cours",
        "booking.state.startingSoon" to "Bientôt",
        "booking.state.upcoming" to "Planifié",
        "booking.state.updated" to "Modifié",
        "booking.toast.cancelled" to "Appel annulé",
        "booking.toast.scheduled" to "Appel planifié",
        "booking.toast.updated" to "Appel modifié",
        "call.action.accept" to "Accepter",
        "call.action.cancel" to "Annuler",
        "call.action.decline" to "Refuser",
        "call.action.dismiss" to "Fermer",
        "call.action.expand" to "Agrandir l'appel",
        "call.action.fillVideo" to "Étirer la vidéo",
        "call.action.fitVideo" to "Afficher toute la vidéo",
        "call.action.hangUp" to "Raccrocher",
        "call.action.minimize" to "Réduire l'appel",
        "call.action.muteMic" to "Couper le micro",
        "call.action.speakerOff" to "Désactiver le haut-parleur",
        "call.action.speakerOn" to "Activer le haut-parleur",
        "call.action.startAudioCall" to "Démarrer un appel audio",
        "call.action.startCamera" to "Activer la caméra",
        "call.action.startVideoCall" to "Démarrer un appel vidéo",
        "call.action.stopCamera" to "Désactiver la caméra",
        "call.action.swapVideo" to "Inverser les vidéos",
        "call.action.switchCamera" to "Changer de caméra",
        "call.action.unmuteMic" to "Activer le micro",
        "call.audioCall" to "Appel audio",
        "call.calling" to "Appel en cours...",
        "call.callingIn" to "{caller} appelle dans {room}",
        "call.connecting" to "Connexion...",
        "call.connectingToRoom" to "Connexion au salon",
        "call.declined" to "Appel refusé",
        "call.disabled.busy" to "Un autre appel est déjà en cours", // SDK-only
        "call.disabled.noLivekit" to "Appels indisponibles : service vidéo non configuré", // SDK-only
        "call.disabled.roomType" to "Les appels ne sont disponibles que dans les discussions 1:1", // SDK-only
        "call.durationMin" to "{n} min",
        "call.durationMinSec" to "{m} min {s} s",
        "call.durationSec" to "{n} s",
        "call.error.connectFailed" to "Impossible de se connecter à l'appel",
        "call.error.deviceBlocked" to "L'accès à la caméra/au micro est bloqué. Autorisez-le dans les réglages, puis réessayez.",
        "call.error.deviceGeneric" to "Impossible d'accéder à votre caméra ou microphone.",
        "call.error.deviceInUse" to "Votre caméra ou microphone est déjà utilisé par une autre application.",
        "call.error.deviceNotFound" to "Aucune caméra ni microphone trouvé sur cet appareil.",
        "call.error.missingConfig" to "Appels indisponibles : jeton d'appel ou URL du serveur manquant.",
        "call.error.missingLivekitUrl" to "Appels indisponibles : livekitUrl manquant dans config.videoCalls",
        "call.error.noAnswerTimeout" to "Pas de réponse, l'appel a expiré",
        "call.error.p2pConnect" to "L'appel n'a pas pu être établi",
        "call.error.p2pConnectionLost" to "Connexion perdue",
        "call.error.p2pNoPeer" to "Impossible de joindre l'autre participant",
        "call.error.p2pPeerMedia" to "Votre correspondant n'a pas pu accéder à sa caméra ou à son micro",
        "call.error.p2pSetup" to "Impossible de préparer l'appel",
        "call.error.sdkMissing" to "Appels indisponibles : les paquets LiveKit ne sont pas installés dans cette application.",
        "call.failed" to "Échec de l'appel",
        "call.groupAudioCall" to "Appel audio de groupe",
        "call.groupVideoCall" to "Appel vidéo de groupe",
        "call.incoming" to "Appel entrant",
        "call.incomingAudio" to "Appel audio entrant",
        "call.incomingGroupAudio" to "Appel audio de groupe entrant",
        "call.incomingGroupVideo" to "Appel vidéo de groupe entrant",
        "call.incomingNeutral" to "Appel entrant",
        "call.incomingVideo" to "Appel vidéo entrant",
        "call.missed" to "Appel manqué",
        "call.noAnswer" to "Pas de réponse",
        "call.notification.cameraOff" to "Caméra off",
        "call.notification.cameraOn" to "Caméra on",
        "call.notification.mute" to "Couper",
        "call.notification.ongoing" to "Appel en cours",
        "call.notification.ongoingVideo" to "Appel vidéo en cours",
        "call.notification.unmute" to "Réactiver",
        "call.outgoing" to "Appel sortant",
        "call.participant.default" to "Participant",
        "call.participant.micOff" to "Le micro est coupé",
        "call.participant.you" to "Vous",
        "call.peerMuted" to "{name} a coupé son micro",
        "call.selfMuted" to "Votre micro est coupé",
        "call.status.cameraOff" to "Caméra désactivée",
        "call.status.connecting" to "Connexion...",
        "call.status.inCall" to "En communication",
        "call.status.participants" to "{count} participants",
        "call.status.reconnecting" to "Reconnexion...",
        "call.status.speaking" to "Prend la parole : {names}",
        "call.status.waitingForOthers" to "En attente des autres...",
        "call.status.waitingForPeer" to "En attente de votre correspondant",
        "call.title" to "Appel",
        "call.tryAgainLater" to "Veuillez réessayer plus tard",
        "call.unknownCaller" to "Appelant inconnu",
        "call.videoCall" to "Appel vidéo",
        "common.or" to "Ou", // SDK-only
        "connection.connecting" to "Connexion…",
        "connection.errorBody" to "Un problème est survenu lors de la connexion au chat.",
        "connection.errorTitle" to "Erreur de connexion",
        "connection.retrying" to "Connexion perdue. Nouvelle tentative...",
        "connection.updating" to "Mise à jour…",
        "date.today" to "Aujourd'hui",
        "date.yesterday" to "Hier",
        "e2ee.devices.copied" to "Empreinte copiée",
        "e2ee.devices.hint" to "Comparez une empreinte avec celle affichée sur l'appareil de l'autre personne. Ne la marquez comme vérifiée que si elles correspondent.",
        "e2ee.devices.loading" to "Chargement des appareils…",
        "e2ee.devices.none" to "N'a pas encore ouvert de discussion chiffrée",
        "e2ee.devices.noneOwn" to "Aucun autre appareil",
        "e2ee.devices.otherDevices" to "Autres appareils",
        "e2ee.devices.thisDevice" to "Cet appareil",
        "e2ee.devices.title" to "Chiffrement de bout en bout",
        "e2ee.devices.unavailable" to "Le chiffrement n'est pas actif sur cet appareil pour le moment",
        "e2ee.notEncrypted" to "Non chiffré",
        "e2ee.notEncryptedHint" to "Envoyé sans chiffrement de bout en bout, car aucun destinataire n'a encore publié de clé.",
        "e2ee.otherDevice" to "Chiffré pour un autre appareil",
        "e2ee.roomEncrypted" to "Chiffré de bout en bout",
        "e2ee.sendUnavailable" to "Cette discussion est chiffrée de bout en bout. L'envoi depuis l'application mobile n'est pas encore disponible.",
        "e2ee.trust.blind" to "Non vérifié",
        "e2ee.trust.distrust" to "Ne plus faire confiance",
        "e2ee.trust.prompt" to "Appareil {id}",
        "e2ee.trust.reset" to "Effacer la marque",
        "e2ee.trust.untrusted" to "Non fiable",
        "e2ee.trust.verified" to "Vérifié",
        "e2ee.trust.verify" to "Marquer comme vérifié",
        "e2ee.undecryptable" to "Impossible de déchiffrer ce message",
        "e2ee.unsupportedMessage" to "Message chiffré. Cette version de l'application ne peut pas encore le lire.",
        "error.boundary.description" to "Le chat a rencontré un problème inattendu. Vos messages sont intacts.", // SDK-only
        "error.boundary.retry" to "Réessayer", // SDK-only
        "error.boundary.title" to "Une erreur est survenue", // SDK-only
        "field.additionalDetails" to "Détails supplémentaires",
        "field.email" to "E-mail",
        "field.firstName" to "Prénom",
        "field.lastName" to "Nom",
        "field.password" to "Mot de passe",
        "field.referralCode" to "Votre code de parrainage",
        "files.action.delete" to "Supprimer", // SDK-only
        "files.action.download" to "Télécharger", // SDK-only
        "files.action.loadMore" to "Charger plus", // SDK-only
        "files.action.preview" to "Aperçu", // SDK-only
        "files.action.retry" to "Réessayer", // SDK-only
        "files.delete.confirmMessage" to "Ce fichier sera définitivement supprimé. Cette action est irréversible.", // SDK-only
        "files.delete.confirmTitle" to "Supprimer ce fichier ?", // SDK-only
        "files.delete.failed" to "Échec de la suppression du fichier", // SDK-only
        "files.empty" to "Aucun fichier pour le moment", // SDK-only
        "files.empty.subtitle" to "Les fichiers que vous envoyez apparaîtront ici.", // SDK-only
        "files.empty.title" to "Aucun fichier", // SDK-only
        "files.error.title" to "Impossible de charger les fichiers", // SDK-only
        "files.filter.all" to "Tous", // SDK-only
        "files.filter.audio" to "Audio", // SDK-only
        "files.filter.documents" to "Documents", // SDK-only
        "files.filter.media" to "Médias", // SDK-only
        "files.loading" to "Chargement des fichiers...", // SDK-only
        "files.noResults" to "Aucun fichier ne correspond à votre recherche", // SDK-only
        "files.noResults.moreAvailable" to "Tous les fichiers ne sont pas encore chargés, chargez-en plus pour continuer la recherche", // SDK-only
        "files.panel.title" to "Fichiers", // SDK-only
        "files.search.placeholder" to "Rechercher des fichiers...", // SDK-only
        "header.action.back" to "Retour", // SDK-only
        "header.action.startAudioCall" to "Démarrer un appel audio", // SDK-only
        "header.action.startVideoCall" to "Démarrer un appel vidéo", // SDK-only
        "header.chatMenu" to "Menu du chat", // SDK-only
        "header.logoAlt" to "Logo", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} utilisateurs",
        "header.userCountSingular" to "{count} utilisateur",
        "input.placeholder" to "Écrire un message",
        "input.recording" to "Enregistrement…",
        "language.select" to "Choisir la langue",
        "lastMessage.attachment" to "Pièce jointe", // SDK-only
        "lastMessage.audio" to "Audio", // SDK-only
        "lastMessage.file" to "Fichier", // SDK-only
        "lastMessage.files" to "{count} fichiers", // SDK-only
        "lastMessage.photo" to "Photo", // SDK-only
        "lastMessage.photos" to "{count} photos", // SDK-only
        "lastMessage.video" to "Vidéo", // SDK-only
        "lastMessage.videos" to "{count} vidéos", // SDK-only
        "lastMessage.voice" to "Message vocal",
        "login.defaultAccount" to "Se connecter avec le compte par défaut",
        "login.loadFailed" to "Erreur lors du chargement de la discussion. Veuillez réessayer plus tard",
        "login.or" to "Ou",
        "media.audioPause" to "Mettre en pause le message vocal",
        "media.audioPlay" to "Lire le message vocal",
        "media.audioSpeed" to "Vitesse de lecture",
        "media.audioUnavailable" to "Audio indisponible",
        "media.download" to "Télécharger", // SDK-only
        "media.imageUnavailable" to "Image indisponible", // SDK-only
        "media.imageUnavailableHint" to "Le fichier n’a pas pu être chargé", // SDK-only
        "media.retry" to "Réessayer", // SDK-only
        "media.sealedDownload" to "Télécharger et déchiffrer",
        "media.sealedDownloadFailed" to "Échec du téléchargement — appuyez pour réessayer",
        "media.sealedDownloading" to "Déchiffrement…",
        "media.sealedFile" to "Fichier chiffré",
        "media.sealedUnavailable" to "La pièce jointe chiffrée n'a pas pu être ouverte",
        "media.sealedUnsupported" to "Ne peut pas encore être ouvert dans cette version de l'application",
        "media.unsupported" to "Type de média non pris en charge",
        "media.uploadProgress" to "Envoi en cours : {percent} %", // SDK-only
        "media.uploading" to "Envoi en cours...",
        "media.videoPlay" to "Lire la vidéo",
        "mention.loadingMembers" to "Chargement d’autres personnes...", // SDK-only
        "mention.pickerTitle" to "Mentionner quelqu’un", // SDK-only
        "mention.showAll" to "Afficher les {count}...", // SDK-only
        "menu.logout" to "Se déconnecter",
        "menu.logoutConfirm" to "Voulez-vous vraiment vous déconnecter ?",
        "menu.newChat" to "Nouvelle discussion",
        "menu.profile" to "Profil",
        "menu.settings" to "Paramètres",
        "message.blockedUser" to "Débloquez pour voir les messages.",
        "message.blockedUserName" to "Utilisateur bloqué",
        "message.deleted" to "Message supprimé",
        "message.deletedNotice" to "Ce message a été supprimé",
        "message.editTitle" to "Modifier le message",
        "message.edited" to "modifié",
        "message.failedRetry" to "! Échec — touchez pour réessayer",
        "message.mediaLostNote" to "Les fichiers ont été perdus au rechargement de la page, ce message ne peut pas être renvoyé. Supprimez-le pour le retirer.", // SDK-only
        "message.newMessages" to "Nouveaux messages",
        "message.notDelivered" to "Non envoyé", // SDK-only
        "message.receipt.delivered" to "Distribué",
        "message.receipt.deliveredTo" to "Distribué à {names}",
        "message.receipt.read" to "Lu",
        "message.receipt.readBy" to "Lu par {names}",
        "message.receipt.sent" to "Envoyé",
        "message.remove" to "Supprimer", // SDK-only
        "message.removeAriaLabel" to "Supprimer ce message", // SDK-only
        "message.retry" to "Réessayer", // SDK-only
        "message.retryAriaLabel" to "Réessayer d’envoyer ce message",
        "message.sending" to "envoi...",
        "modal.addMembers.title" to "Ajouter un nouveau membre",
        "modal.addMembers.userIdPlaceholder" to "Entrez l'ID utilisateur",
        "modal.block.message" to "Vous ne verrez plus ses messages et vos discussions privées avec cette personne seront masquées. Les modérateurs de l'application seront informés afin d'examiner son contenu.",
        "modal.block.title" to "Bloquer cet utilisateur ?",
        "modal.chatProfile.aboutSection" to "À propos", // SDK-only
        "modal.chatProfile.addMembers" to "Ajouter des membres",
        "modal.chatProfile.chatName" to "Nom de la discussion", // SDK-only
        "modal.chatProfile.chatType" to "Type de discussion",
        "modal.chatProfile.description" to "Description",
        "modal.chatProfile.filesEmpty" to "Aucun fichier dans ce salon pour le moment", // SDK-only
        "modal.chatProfile.filesShowAll" to "Tout afficher", // SDK-only
        "modal.chatProfile.filesShowLess" to "Afficher moins", // SDK-only
        "modal.chatProfile.filesTitle" to "Fichiers", // SDK-only
        "modal.chatProfile.media" to "Médias",
        "modal.chatProfile.mediaEmpty" to "Aucune photo ni vidéo pour l'instant",
        "modal.chatProfile.memberCountPlural" to "{count} membres",
        "modal.chatProfile.memberCountSingular" to "{count} membre",
        "modal.chatProfile.memberListUnavailable" to "Liste des membres indisponible",
        "modal.chatProfile.membersLabel" to "Membres : {count}",
        "modal.chatProfile.membersLoadingAll" to "Chargement de tous les membres...",
        "modal.chatProfile.membersSection" to "Membres", // SDK-only
        "modal.chatProfile.membersShowMore" to "Afficher {count} de plus", // SDK-only
        "modal.chatProfile.membersUnavailable" to "Liste des membres indisponible",
        "modal.chatProfile.notifications" to "Notifications", // SDK-only
        "modal.chatProfile.removeMember" to "Retirer de cette discussion ?",
        "modal.chatProfile.removePhoto" to "Supprimer la photo",
        "modal.chatProfile.searchMembers" to "Rechercher des membres", // SDK-only
        "modal.chatProfile.title" to "Profil de la discussion",
        "modal.chatProfile.typeGroup" to "Groupe", // SDK-only
        "modal.chatProfile.typePrivate" to "Privé", // SDK-only
        "modal.chatProfile.typePublic" to "Public", // SDK-only
        "modal.deleteChat.title" to "Supprimer cette discussion ?",
        "modal.deleteMessage.description" to "Voulez-vous vraiment supprimer ce message ?",
        "modal.deleteMessage.title" to "Supprimer le message",
        "modal.filePreview.close" to "Fermer", // SDK-only
        "modal.filePreview.download" to "Télécharger", // SDK-only
        "modal.filePreview.fileLabel" to "Fichier", // SDK-only
        "modal.filePreview.imageAlt" to "Image partagée", // SDK-only
        "modal.filePreview.loading" to "Chargement de l’image", // SDK-only
        "modal.filePreview.nextItem" to "Élément suivant", // SDK-only
        "modal.filePreview.nextPage" to "Page suivante", // SDK-only
        "modal.filePreview.openExternally" to "Ouvrir dans un nouvel onglet", // SDK-only
        "modal.filePreview.pdfPages" to "Pages du PDF", // SDK-only
        "modal.filePreview.pdfUnavailable" to "Ce PDF ne peut pas être affiché ici. Vous pouvez toujours l’ouvrir ou le télécharger.", // SDK-only
        "modal.filePreview.position" to "{current} sur {total}", // SDK-only
        "modal.filePreview.previousItem" to "Élément précédent", // SDK-only
        "modal.filePreview.previousPage" to "Page précédente", // SDK-only
        "modal.filePreview.resetZoom" to "Réinitialiser le zoom", // SDK-only
        "modal.filePreview.retry" to "Réessayer", // SDK-only
        "modal.filePreview.showItem" to "Afficher l’élément {current} sur {total}", // SDK-only
        "modal.filePreview.thumbnails" to "Miniatures", // SDK-only
        "modal.filePreview.title" to "Aperçu du fichier",
        "modal.filePreview.unavailable" to "Ce fichier est indisponible", // SDK-only
        "modal.filePreview.unsupported" to "Impossible d'ouvrir le document téléchargé. Le format du fichier n'est pas pris en charge par le système. Veuillez téléverser un fichier dans un format compatible. Vous pouvez toujours télécharger ce fichier.", // SDK-only
        "modal.filePreview.zoomIn" to "Zoom avant", // SDK-only
        "modal.filePreview.zoomOut" to "Zoom arrière", // SDK-only
        "modal.leaveChat.description" to "Voulez-vous vraiment quitter cette discussion ?",
        "modal.leaveChat.descriptionNamed" to "Voulez-vous vraiment quitter {name} ?",
        "modal.leaveChat.title" to "Quitter la discussion",
        "modal.newChat.chatTypePlaceholder" to "Choisir le type de discussion",
        "modal.newChat.createButton" to "Créer la discussion",
        "modal.newChat.descriptionPlaceholder" to "Description (facultatif)",
        "modal.newChat.nameTooShort" to "Le nom doit contenir au moins 3 caractères.",
        "modal.newChat.roomNamePlaceholder" to "Nom du salon",
        "modal.newChat.selectUsersTitle" to "Sélectionner des utilisateurs à ajouter",
        "modal.newChat.title" to "Créer une discussion",
        "modal.newChat.typePrivate" to "Privé", // SDK-only
        "modal.newChat.typePublic" to "Public", // SDK-only
        "modal.profile.about" to "À propos",
        "modal.profile.actions" to "Actions", // SDK-only
        "modal.profile.documents" to "Documents",
        "modal.profile.language" to "Langue",
        "modal.profile.languageHint" to "Langue utilisée pour les libellés et la traduction des messages", // SDK-only
        "modal.profile.media" to "Médias",
        "modal.profile.noDescription" to "Aucune description",
        "modal.profile.noFiles" to "Rien pour le moment",
        "modal.profile.preferences" to "Préférences", // SDK-only
        "modal.profile.title" to "Profil",
        "modal.qr.hint" to "Scannez ce code ou partagez le lien pour ouvrir cette conversation.", // SDK-only
        "modal.qr.title" to "Code QR", // SDK-only
        "modal.report.chatTitle" to "Signaler la discussion",
        "modal.report.messageTitle" to "Signaler le message",
        "modal.report.otherDetails" to "Veuillez indiquer des détails supplémentaires concernant votre signalement.",
        "modal.selectUsers.empty" to "Aucun utilisateur trouve", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "Rechercher des utilisateurs...",
        "modal.selectUsers.title" to "Sélectionner des utilisateurs (max 20)",
        "notification.attachments" to "{count} pièces jointes", // SDK-only
        "notification.audio" to "Message vocal", // SDK-only
        "notification.file" to "Fichier", // SDK-only
        "notification.newMessage" to "Nouveau message", // SDK-only
        "notification.photo" to "Photo", // SDK-only
        "notification.photos" to "{count} photos", // SDK-only
        "notification.saved" to "Enregistré",
        "notification.senderFallback" to "Nouveau message",
        "notification.video" to "Vidéo", // SDK-only
        "peer.suspended.badge" to "Suspendu", // SDK-only
        "peer.suspended.notDelivered" to "Non envoyé : ce compte est suspendu", // SDK-only
        "peer.suspended.notice" to "Ce compte est suspendu. Vous ne pouvez ni lui écrire ni l'appeler.", // SDK-only
        "permission.camera" to "L'autorisation d'accès à la caméra est nécessaire pour prendre des photos et des vidéos.",
        "permission.deniedTitle" to "Autorisation refusée",
        "permission.gallery" to "L'autorisation d'accès à la galerie est nécessaire pour sélectionner des photos et des vidéos.",
        "permission.microphone" to "L'autorisation d'accès au microphone est nécessaire pour enregistrer des messages vocaux.",
        "permission.photoLibrary" to "L'autorisation d'accès à la photothèque est nécessaire pour sélectionner des images.",
        "permission.requiredTitle" to "Autorisation requise",
        "permission.saveFile" to "L'autorisation d'accès au stockage est nécessaire pour enregistrer le fichier.",
        "permission.saveToGallery" to "L'autorisation d'accès au stockage est nécessaire pour enregistrer des fichiers dans la galerie.",
        "presence.offline" to "hors ligne",
        "presence.online" to "en ligne",
        "presence.onlineCount" to "{count} en ligne",
        "preview.document" to "Document",
        "preview.documentHint" to "Impossible d’afficher un aperçu. Touchez l’icône d’enregistrement ci-dessus pour télécharger le fichier.",
        "preview.pdfFailed" to "Impossible de charger le PDF :",
        "preview.unknownType" to "type inconnu",
        "preview.unsupportedHint" to "Ce format de fichier ne peut pas être affiché ici. Touchez l’icône d’enregistrement ci-dessus pour le télécharger.",
        "publicChats.empty" to "Aucune discussion publique à afficher",
        "publicChats.emptyFilterMore" to "Aucun résultat parmi les discussions chargées. Affichez-en plus pour continuer.",
        "publicChats.error" to "Impossible de charger les discussions publiques.",
        "publicChats.filter" to "Filtrer les discussions",
        "publicChats.join" to "Rejoindre",
        "publicChats.loading" to "Chargement des discussions...",
        "publicChats.open" to "Ouvrir",
        "publicChats.title" to "Découvrir des discussions",
        "reaction.aria.mine" to "{emoji} {count}, vous avez réagi", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "Afficher {count} autres réactions", // SDK-only
        "reaction.tooltip.one" to "{name} a réagi avec {emoji}", // SDK-only
        "reaction.tooltip.other" to "{first}, {second} et {count} autre a réagi avec {emoji}", // SDK-only
        "reaction.tooltip.others" to "{first}, {second} et {count} autres ont réagi avec {emoji}", // SDK-only
        "reaction.tooltip.two" to "{first} et {second} ont réagi avec {emoji}", // SDK-only
        "report.category.childAbuse" to "Maltraitance d'enfants",
        "report.category.illegalDrugs" to "Drogues illégales",
        "report.category.other" to "Autre",
        "report.category.personalDetails" to "Informations personnelles",
        "report.category.pornography" to "Pornographie",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Violence",
        "room.choose.hint" to "Choisissez une discussion pour commencer à écrire.",
        "room.choose.title" to "Démarrer une conversation",
        "room.created" to "Salon créé",
        "room.empty" to "Ce salon est vide",
        "room.empty.hint" to "Soyez le premier à écrire.",
        "roomList.title" to "Discussions",
        "rooms.empty" to "Aucun chat pour le moment", // SDK-only
        "rooms.noResults" to "Aucun chat trouvé", // SDK-only
        "scheduledCall.action.cancel" to "Annuler l'appel", // SDK-only
        "scheduledCall.action.edit" to "Modifier", // SDK-only
        "scheduledCall.action.join" to "Rejoindre", // SDK-only
        "scheduledCall.action.joinCall" to "Rejoindre l'appel", // SDK-only
        "scheduledCall.action.schedule" to "Planifier un appel", // SDK-only
        "scheduledCall.calendar.add" to "Ajouter au calendrier", // SDK-only
        "scheduledCall.calendar.google" to "Google Agenda", // SDK-only
        "scheduledCall.calendar.ics" to "Télécharger le .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Annuler l'appel", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Tous les membres du chat seront informés de l'annulation.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Garder l'appel", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Annuler cet appel ?", // SDK-only
        "scheduledCall.default.title" to "Appel", // SDK-only
        "scheduledCall.duration.hour" to "{n} h", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} h {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "Cet appel a été annulé.", // SDK-only
        "scheduledCall.error.forbidden" to "Seule la personne qui a planifié l'appel ou le propriétaire du chat peut le modifier.", // SDK-only
        "scheduledCall.error.network" to "Impossible d'ouvrir l'appel. Réessayez.", // SDK-only
        "scheduledCall.error.notFound" to "Appel introuvable.", // SDK-only
        "scheduledCall.error.notMember" to "Vous n'êtes pas membre de ce chat.", // SDK-only
        "scheduledCall.form.date" to "Date", // SDK-only
        "scheduledCall.form.description" to "Description (facultatif)", // SDK-only
        "scheduledCall.form.duration" to "Durée", // SDK-only
        "scheduledCall.form.error.description" to "La description est trop longue.", // SDK-only
        "scheduledCall.form.error.duration" to "Choisissez une durée entre 5 minutes et 8 heures.", // SDK-only
        "scheduledCall.form.error.save" to "Impossible d'enregistrer l'appel. Réessayez.", // SDK-only
        "scheduledCall.form.error.start" to "Choisissez une date et une heure valides.", // SDK-only
        "scheduledCall.form.error.startPast" to "Choisissez une heure dans le futur.", // SDK-only
        "scheduledCall.form.error.title" to "Le titre est trop long.", // SDK-only
        "scheduledCall.form.submitCreate" to "Planifier", // SDK-only
        "scheduledCall.form.submitEdit" to "Enregistrer", // SDK-only
        "scheduledCall.form.time" to "Heure", // SDK-only
        "scheduledCall.form.timezone" to "Votre fuseau horaire : {tz}", // SDK-only
        "scheduledCall.form.title" to "Titre", // SDK-only
        "scheduledCall.form.titleCreate" to "Planifier un appel", // SDK-only
        "scheduledCall.form.titleEdit" to "Modifier l'appel planifié", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Appel", // SDK-only
        "scheduledCall.form.type" to "Type d'appel", // SDK-only
        "scheduledCall.joinOpensAt" to "Vous pouvez rejoindre à partir de {time}", // SDK-only
        "scheduledCall.kind.audio" to "Appel audio", // SDK-only
        "scheduledCall.kind.video" to "Appel vidéo", // SDK-only
        "scheduledCall.prejoin.busy" to "Un autre appel est déjà en cours.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Cet appel a été annulé.", // SDK-only
        "scheduledCall.prejoin.chat" to "Dans {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Cet appel est terminé.", // SDK-only
        "scheduledCall.prejoin.hint" to "Rien n'est partagé tant que vous n'appuyez pas sur Rejoindre.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Vous pouvez rejoindre à partir de {time}.", // SDK-only
        "scheduledCall.prejoin.title" to "Appel planifié", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Les appels ne sont pas disponibles dans ce chat.", // SDK-only
        "scheduledCall.status.cancelled" to "Annulé", // SDK-only
        "scheduledCall.status.ended" to "Terminé", // SDK-only
        "scheduledCall.status.open" to "Ouvert pour rejoindre", // SDK-only
        "scheduledCall.status.updated" to "Modifié", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Impossible d'annuler l'appel.", // SDK-only
        "scheduledCall.toast.cancelled" to "Appel annulé", // SDK-only
        "scheduledCall.toast.scheduled" to "Appel planifié", // SDK-only
        "scheduledCall.toast.updated" to "Appel modifié", // SDK-only
        "search.clear" to "Effacer la recherche",
        "search.members" to "Rechercher des membres",
        "search.messages.archivedNote" to "Ce message est plus ancien que l'historique disponible dans cette discussion, il ne peut donc pas être affiché à sa place.",
        "search.messages.archivedTitle" to "Message plus ancien",
        "search.messages.chat" to "Discussion",
        "search.messages.count" to "{count} trouvés",
        "search.messages.dateOrder" to "La date de début est postérieure à la date de fin.",
        "search.messages.empty" to "Aucun message trouvé",
        "search.messages.error" to "La recherche a échoué.",
        "search.messages.filterClear" to "Retirer le filtre",
        "search.messages.filterClearAll" to "Effacer les filtres",
        "search.messages.filterSender" to "De",
        "search.messages.filterSenderPlaceholder" to "Nom de l'expéditeur",
        "search.messages.filterSince" to "Du",
        "search.messages.filterUntil" to "Au",
        "search.messages.filters" to "Filtres",
        "search.messages.hint" to "Saisissez pour chercher dans l'historique",
        "search.messages.loadMore" to "Afficher plus",
        "search.messages.notFound" to "Ce message est trop ancien pour être chargé.",
        "search.messages.placeholderAll" to "Rechercher dans toutes les discussions",
        "search.messages.placeholderChat" to "Rechercher dans cette discussion",
        "search.messages.retry" to "Réessayer",
        "search.messages.scope" to "Où chercher",
        "search.messages.scopeAll" to "Toutes",
        "search.messages.scopeChat" to "Cette discussion",
        "search.messages.searching" to "Recherche...",
        "search.messages.someone" to "Quelqu'un",
        "search.messages.title" to "Rechercher des messages",
        "search.messages.tooShort" to "Saisissez au moins {count} caractères",
        "search.messages.you" to "Vous",
        "search.noResults" to "Personne trouvée",
        "search.placeholder" to "Rechercher...",
        "select.noOptions" to "Aucune option trouvee", // SDK-only
        "session.expiredBody" to "Votre connexion n'est plus valide. Reconnectez-vous pour continuer.",
        "session.expiredTitle" to "Session expirée",
        "settings.appearance.dark" to "Sombre",
        "settings.appearance.light" to "Clair",
        "settings.appearance.system" to "Système",
        "settings.appearance.title" to "Apparence",
        "settings.blockedUsers.description" to "Les utilisateurs que vous avez bloqués ne peuvent pas vous envoyer de messages ni voir quand vous êtes en ligne.",
        "settings.blockedUsers.emptyState" to "Vous n'avez encore bloqué personne.",
        "settings.blockedUsers.hint" to "Les utilisateurs bloqués ne peuvent pas vous joindre en privé, et leurs messages dans les groupes sont masqués.",
        "settings.blockedUsers.label" to "Utilisateurs bloqués",
        "settings.blockedUsers.loadFailed" to "Impossible de charger les utilisateurs bloqués.",
        "settings.blockedUsers.title" to "Utilisateurs bloqués",
        "settings.documentShares.currentShares" to "Partages de documents actuels",
        "settings.documentShares.description" to "Voici la liste de vos liens de partage de documents actifs. Vous pouvez les partager ou les supprimer.",
        "settings.documentShares.emptyState" to "Aucun partage pour le moment - vous pouvez en ajouter en cliquant sur le bouton \"Ajouter un nouveau partage\"",
        "settings.documentShares.title" to "Partages de documents",
        "settings.export.failed" to "Impossible d'exporter vos données. Réessayez.", // SDK-only
        "settings.export.saved" to "Vos données ont été enregistrées.", // SDK-only
        "settings.language.app" to "Langue de l'application",
        "settings.language.appHint" to "La langue de l'interface.",
        "settings.language.appTitle" to "Langue de l'interface", // SDK-only
        "settings.language.chat" to "Langue du chat",
        "settings.language.chatHint" to "Les messages sont traduits dans cette langue.",
        "settings.language.chatTitle" to "Traduire les messages en", // SDK-only
        "settings.logout.confirmMessage" to "Vous devrez vous reconnecter pour utiliser le chat sur cet appareil.", // SDK-only
        "settings.logout.confirmTitle" to "Se déconnecter ?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Cette action supprime définitivement votre compte et vous déconnecte. Elle est irréversible.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Votre compte et vos données seront définitivement supprimés. Cette action est irréversible.",
        "settings.manageData.deleteConfirmTitle" to "Supprimer votre compte ?",
        "settings.manageData.deleteDescription" to "À utiliser uniquement si vous souhaitez supprimer définitivement votre compte et vos données de notre système.",
        "settings.manageData.deleteDisclosure" to "En raison de la nature immuable de la technologie des registres distribués, les nœuds du réseau exploités par la communauté peuvent conserver des transactions historiques générées par votre compte ; toutefois, vos informations personnelles identifiables telles que votre nom, e-mail, stockage clé-valeur, etc. seront supprimées. Tous vos actifs numériques seront perdus.",
        "settings.manageData.deleteFailed" to "Impossible de supprimer votre compte. Veuillez réessayer plus tard.",
        "settings.manageData.deleteLabel" to "Supprimer votre compte",
        "settings.manageData.deleting" to "Suppression...", // SDK-only
        "settings.manageData.downloadDescription" to "Vos données vous appartiennent. Appuyez sur le bouton ci-dessous pour en télécharger une copie",
        "settings.manageData.downloadFailed" to "Impossible de télécharger vos données. Veuillez réessayer plus tard.",
        "settings.manageData.downloadLabel" to "Télécharger vos données",
        "settings.manageData.rowHint" to "Téléchargez une copie de vos données ou supprimez votre compte", // SDK-only
        "settings.manageData.section.export" to "Vos données", // SDK-only
        "settings.manageData.title" to "Gérer les données",
        "settings.menu.title" to "Paramètres",
        "settings.notifications.push" to "Notifications push",
        "settings.notifications.pushHint" to "Les nouveaux messages et appels réveillent cet appareil même quand l'application est fermée.",
        "settings.notifications.pushHintNoCalls" to "Les nouveaux messages réveillent cet appareil même quand l'application est fermée.",
        "settings.notifications.title" to "Notifications",
        "settings.password.again" to "Répéter le nouveau mot de passe",
        "settings.password.changed" to "Mot de passe modifié",
        "settings.password.confirm" to "Confirmer le nouveau mot de passe", // SDK-only
        "settings.password.current" to "Mot de passe actuel",
        "settings.password.failed" to "Le mot de passe n'a pas pu être modifié",
        "settings.password.hint" to "Utilisez le nouveau mot de passe à votre prochaine connexion.",
        "settings.password.mismatch" to "Les mots de passe ne correspondent pas",
        "settings.password.new" to "Nouveau mot de passe",
        "settings.password.sameAsCurrent" to "Doit être différent du mot de passe actuel",
        "settings.password.saved" to "Mot de passe modifié.", // SDK-only
        "settings.password.submit" to "Changer le mot de passe",
        "settings.password.title" to "Changer le mot de passe",
        "settings.password.tooShort" to "Au moins {min} caractères",
        "settings.password.wrongCurrent" to "Le mot de passe actuel est incorrect",
        "settings.profileShares.currentShares" to "Partages de profil actuels",
        "settings.profileShares.description" to "Voici la liste de vos liens de partage de profil actifs. Vous pouvez les partager ou les supprimer.",
        "settings.profileShares.title" to "Partages de profil",
        "settings.referrals.enterReferralCode" to "Ou entrez votre code de parrainage pour gagner des pièces",
        "settings.referrals.giftPart1" to "Offrez 25 à vos amis",
        "settings.referrals.giftPart2" to "et recevez 25",
        "settings.referrals.giftPart3" to "Envoyez une invitation à vos amis avec votre code d'invitation personnel.",
        "settings.referrals.title" to "Parrainages",
        "settings.referrals.yourCode" to "Votre code d'invitation",
        "settings.section.privacy" to "Confidentialité et données", // SDK-only
        "settings.shares.listOfShares" to "Liste des partages",
        "settings.visibility.documentsLabel" to "Visibilité des documents",
        "settings.visibility.full" to "Complète (par défaut)",
        "settings.visibility.fullDescription" to "Montrer tous les documents à ceux qui peuvent voir votre profil.",
        "settings.visibility.individual" to "Individuelle",
        "settings.visibility.individualDescription" to "Vous devez partager chaque document individuellement avant que d'autres puissent le voir.",
        "settings.visibility.open" to "Ouvert (par défaut)",
        "settings.visibility.openDescription" to "Votre profil peut être consulté par quiconque suit votre lien de profil ou votre code QR.",
        "settings.visibility.profileLabel" to "Visibilité du profil",
        "settings.visibility.restricted" to "Restreint",
        "settings.visibility.restrictedDescription" to "Seuls les utilisateurs autorisés ou disposant d'un lien sécurisé temporaire peuvent voir votre profil.",
        "settings.visibility.rowHint" to "Choisissez qui peut voir votre profil et vos documents", // SDK-only
        "settings.visibility.title" to "Visibilité",
        "sort.name" to "Prénom",
        "sort.surname" to "Nom",
        "status.banned" to "banni",
        "status.connecting" to "Connexion…",
        "status.noInternet" to "Pas de connexion internet",
        "tabs.chats" to "Discussions", // SDK-only
        "tabs.files" to "Fichiers", // SDK-only
        "tabs.label" to "Sections de la barre latérale", // SDK-only
        "thread.alsoSendTo" to "Envoyer aussi dans",
        "thread.title" to "Fil",
        "toast.blockFailed" to "Échec du blocage de cet utilisateur.",
        "toast.blockedSuccess" to "Utilisateur bloqué. Vous pouvez le débloquer dans Paramètres → Utilisateurs bloqués.",
        "toast.chatDeletedSuccess" to "Discussion supprimée avec succès",
        "toast.chatInfoUpdated" to "Détails de la discussion mis à jour.", // SDK-only
        "toast.copied" to "Copié dans le presse-papiers !",
        "toast.copyFailed" to "Échec de la copie",
        "toast.couldNotOpenPrivateChat" to "Impossible d'ouvrir la nouvelle discussion privée",
        "toast.couldNotResolveRecipient" to "Impossible de résoudre le destinataire",
        "toast.error" to "Erreur",
        "toast.failedToAddUser" to "Échec de l'ajout de l'utilisateur.",
        "toast.failedToCreateCall" to "Échec de la création de l'appel",
        "toast.failedToCreatePrivateChat" to "Échec de la création de la discussion privée",
        "toast.failedToCreateRoom" to "Impossible de créer le salon",
        "toast.failedToDeleteChat" to "Échec de la suppression de la discussion",
        "toast.failedToDeleteUser" to "Échec de la suppression de l'utilisateur.",
        "toast.failedToUpdateChat" to "Impossible de modifier la discussion. Réessayez.", // SDK-only
        "toast.failedToUploadImage" to "Échec du téléchargement de l'image",
        "toast.invalidCredentials" to "Identifiants invalides",
        "toast.leaveFailed" to "Impossible de quitter ce chat",
        "toast.loginErrorMessage" to "Une erreur s'est produite lors de la connexion",
        "toast.loginErrorTitle" to "Erreur de connexion",
        "toast.loginFailedTitle" to "Échec de la connexion",
        "toast.loginSuccessfulTitle" to "Connexion réussie",
        "toast.muteFailed" to "Impossible de modifier les notifications de ce chat",
        "toast.reportAlreadySent" to "Vous avez déjà signalé cette discussion. Nos modérateurs vont l'examiner.",
        "toast.reportFailed" to "Impossible d'envoyer le signalement. Veuillez réessayer.",
        "toast.reportSent" to "Signalement envoyé. Merci.",
        "toast.roomCreatedSuccess" to "Salon créé avec succès !",
        "toast.roomCreating" to "Le salon est en cours de création...",
        "toast.roomCreationTitle" to "Création du salon",
        "toast.roomImageUpdated" to "Image du salon mise à jour avec succès",
        "toast.saveFailed" to "Impossible d'enregistrer le fichier.",
        "toast.saveFailedNamed" to "Impossible d'enregistrer le fichier : {name}",
        "toast.saveSuccessful" to "Enregistré",
        "toast.success" to "Succès !",
        "toast.successTitle" to "Succès",
        "toast.unblockFailed" to "Échec du déblocage de cet utilisateur.",
        "toast.unmuteFailed" to "Échec de la réactivation des notifications pour ce salon.", // SDK-only
        "toast.userAddedToRoom" to "{userName} a été ajouté au salon.",
        "toast.userRemovedFromRoom" to "{userId} a été retiré du salon.",
        "toast.usersAddedSuccess" to "Utilisateurs ajoutés avec succès !",
        "toast.welcomeBack" to "Content de vous revoir !",
        "translation.enableToggleDisclaimer" to "Si les traductions n'étaient pas activées, seuls les nouveaux messages envoyés à partir de maintenant seront traduits.",
        "translation.enableToggleLabel" to "Traduire mes messages",
        "translation.failed" to "Traduction impossible",
        "translation.machineNotice" to "Traduction automatique · peut contenir des erreurs",
        "translation.modeAuto" to "Automatique",
        "translation.modeLabel" to "Affichage des traductions",
        "translation.modeManual" to "Manuel",
        "translation.translating" to "Traduction…",
        "ts.age.cancel" to "Annuler", // SDK-only
        "ts.age.confirm" to "Confirmer", // SDK-only
        "ts.age.dateOfBirth" to "Date de naissance", // SDK-only
        "ts.age.description" to "Certains contenus ne sont affichés qu'aux adultes. Saisissez votre date de naissance pour continuer. Seule votre année de naissance est conservée.", // SDK-only
        "ts.age.error" to "Impossible d'enregistrer votre date de naissance. Réessayez.", // SDK-only
        "ts.age.invalid" to "Saisissez une date de naissance valide.", // SDK-only
        "ts.age.locked" to "Votre âge est déjà défini et ne peut pas être modifié ici. Contactez un administrateur.", // SDK-only
        "ts.age.title" to "Confirmez votre âge", // SDK-only
        "ts.media.removed" to "Supprimé par les modérateurs", // SDK-only
        "ts.message.blurred" to "Masqué : peut être offensant. Touchez pour afficher", // SDK-only
        "ts.message.blurredPersonal" to "Masqué : peut contenir des informations personnelles ou de santé. Touchez pour afficher", // SDK-only
        "ts.message.blurredPersonalShort" to "Masqué : peut contenir des informations personnelles ou de santé", // SDK-only
        "ts.message.blurredShort" to "Masqué : peut être offensant", // SDK-only
        "ts.message.hidden" to "Message masqué par les modérateurs", // SDK-only
        "ts.sensitive.checking" to "Vérification...", // SDK-only
        "ts.sensitive.hide" to "Masquer", // SDK-only
        "ts.sensitive.hideAgain" to "Flouter à nouveau ce contenu", // SDK-only
        "ts.sensitive.overlay" to "Contenu sensible. Touchez pour afficher", // SDK-only
        "ts.sensitive.unavailable" to "Ce contenu n'est pas disponible pour votre compte.", // SDK-only
        "ts.upload.blocked" to "Ce fichier ne peut pas être envoyé, car il pourrait contenir du contenu explicite.", // SDK-only
        "ts.upload.blockedTitle" to "Fichier non envoyé", // SDK-only
        "user.suspendedAccount" to "Compte suspendu", // SDK-only
        "user.unknown" to "Utilisateur inconnu",
        "validation.invalidEmail" to "Format d'e-mail invalide",
        "validation.passwordTooShort" to "Le mot de passe doit comporter au moins 6 caractères",
        "validation.wrongCredentials" to "Données incorrectes. Réessayez",
        "video.cantPlay" to "Impossible de lire cette vidéo",
        "video.cantPlayHint" to "Touchez l'icône d'enregistrement en haut pour la télécharger.",
    )

    private fun spanish(): Map<String, String> = mapOf(
        "account.archived.description" to "Esta cuenta ya no está activa.", // SDK-only
        "account.archived.title" to "Cuenta no disponible", // SDK-only
        "account.blocked.signOut" to "Cerrar sesión", // SDK-only
        "account.suspended.description" to "Esta cuenta ha sido suspendida.", // SDK-only
        "account.suspended.descriptionUntil" to "Esta cuenta está suspendida hasta el {date}.", // SDK-only
        "account.suspended.messageLabel" to "Mensaje del administrador", // SDK-only
        "account.suspended.reason.child_safety" to "Protección infantil", // SDK-only
        "account.suspended.reason.other" to "Otro", // SDK-only
        "account.suspended.reason.security" to "Motivos de seguridad", // SDK-only
        "account.suspended.reason.spam" to "Spam o abuso", // SDK-only
        "account.suspended.reason.terms_violation" to "Incumplimiento de los Términos del servicio", // SDK-only
        "account.suspended.reasonLabel" to "Motivo", // SDK-only
        "account.suspended.supportLabel" to "Contactar con soporte", // SDK-only
        "account.suspended.title" to "Cuenta suspendida", // SDK-only
        "action.account" to "Cuenta",
        "action.add" to "Añadir",
        "action.addMembers" to "Añadir miembros",
        "action.addMoreUsers" to "Añadir más usuarios",
        "action.addNewShare" to "Añadir nuevo recurso compartido",
        "action.addPhoto" to "Añadir foto", // SDK-only
        "action.addUsers" to "Añadir usuarios",
        "action.addUsersCount" to "Añadir usuarios ({count} seleccionados)", // SDK-only
        "action.appointAsAdmin" to "Nombrar administrador",
        "action.attachFile" to "Adjuntar archivo", // SDK-only
        "action.audioCall" to "Llamada de audio",
        "action.back" to "Volver",
        "action.backToCreation" to "Volver a la creación",
        "action.block" to "Bloquear usuario",
        "action.call" to "Llamar",
        "action.cancel" to "Cancelar",
        "action.changePhoto" to "Cambiar foto", // SDK-only
        "action.close" to "Cerrar",
        "action.copyLink" to "Copiar enlace", // SDK-only
        "action.copyUserId" to "Copiar ID de usuario",
        "action.create" to "Crear",
        "action.delete" to "Eliminar",
        "action.deleteAndLeave" to "Eliminar y salir",
        "action.deleteChat" to "Eliminar chat",
        "action.deleteMyAccount" to "Eliminar mi cuenta",
        "action.edit" to "Editar",
        "action.editProfile" to "Editar perfil", // SDK-only
        "action.emoji" to "Insertar emoji", // SDK-only
        "action.encryptedMessage" to "Mensaje cifrado",
        "action.jumpToLatest" to "Ir a los últimos mensajes",
        "action.leave" to "Salir",
        "action.logOut" to "Cerrar sesión",
        "action.message" to "Mensaje",
        "action.moreOptions" to "Más opciones",
        "action.mute" to "Silenciar",
        "action.muted" to "Silenciado",
        "action.newChat" to "Nuevo chat",
        "action.no" to "No",
        "action.openChatList" to "Abrir la lista de chats", // SDK-only
        "action.openSettings" to "Abrir configuración",
        "action.removePhoto" to "Eliminar foto", // SDK-only
        "action.reply" to "Responder",
        "action.report" to "Reportar",
        "action.retry" to "Reintentar",
        "action.save" to "Guardar",
        "action.scrollToBottom" to "Desplazarse al final", // SDK-only
        "action.search" to "Buscar",
        "action.send" to "Enviar",
        "action.sendRecording" to "Enviar mensaje de voz", // SDK-only
        "action.share" to "Compartir",
        "action.showOriginal" to "Ver original",
        "action.showQr" to "Mostrar QR", // SDK-only
        "action.startRecording" to "Grabar mensaje de voz", // SDK-only
        "action.stopRecording" to "Cancelar grabación", // SDK-only
        "action.submit" to "Enviar",
        "action.translate" to "Traducir",
        "action.unban" to "Desbanear",
        "action.unblock" to "Desbloquear",
        "action.unmute" to "Activar",
        "action.unmuted" to "Activado",
        "action.videoCall" to "Videollamada",
        "action.yes" to "Sí",
        "attach.photosAndVideos" to "Fotos y videos",
        "attach.takePhoto" to "Tomar foto",
        "attach.uploadFile" to "Subir un archivo",
        "attach.viewLibrary" to "Ver galería",
        "attachment.count" to "{count} archivos adjuntos",
        "attachment.dropHint" to "Suelta los archivos aquí para adjuntarlos", // SDK-only
        "attachment.hiddenFailed" to "{count} fallido(s), toca para reintentar", // SDK-only
        "attachment.limit" to "Puedes adjuntar hasta {count} archivos en un mensaje",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} archivos más",
        "attachment.next" to "Archivo siguiente",
        "attachment.position" to "{index} de {total}",
        "attachment.previous" to "Archivo anterior",
        "attachment.remove" to "Quitar archivo",
        "attachment.retryUpload" to "Reintentar",
        "attachment.tooLarge" to "\"{name}\" supera el límite de {max}",
        "attachment.uploadFailed" to "Error al subir",
        "auth.anonymousLoginMessage" to "¡Has iniciado sesión de forma anónima!",
        "auth.anonymousTextOnly" to "Solo se pueden enviar mensajes de texto",
        "auth.loginAnonymously" to "Iniciar sesión de forma anónima",
        "auth.loginButton" to "Iniciar sesión en Ethora Chat",
        "auth.loginWithGoogle" to "Iniciar sesión con Google",
        "auth.noAccount" to "¿No tienes una cuenta?",
        "auth.orDelimiter" to "o",
        "auth.signUp" to "Regístrate en Ethora",
        "avatar.altGeneric" to "Avatar", // SDK-only
        "avatar.altWithName" to "Avatar de {name}", // SDK-only
        "avatar.cropError" to "No se pudo recortar esta imagen. Prueba otro archivo.", // SDK-only
        "avatar.cropTitle" to "Recortar imagen", // SDK-only
        "booking.a11y.earlier" to "Más temprano",
        "booking.a11y.later" to "Más tarde",
        "booking.a11y.nextDay" to "Día siguiente",
        "booking.a11y.previousDay" to "Día anterior",
        "booking.action.cancelCall" to "Cancelar llamada",
        "booking.action.close" to "Cerrar",
        "booking.action.create" to "Programar",
        "booking.action.edit" to "Editar",
        "booking.action.join" to "Unirse",
        "booking.action.keepCall" to "Mantener llamada",
        "booking.action.save" to "Guardar",
        "booking.action.schedule" to "Programar una llamada",
        "booking.calendar.add" to "Añadir al calendario",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "Archivo .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Puedes unirte desde las {time}",
        "booking.card.starts" to "{date} a las {time}",
        "booking.confirm.cancelMessage" to "Todos en el chat la verán como cancelada.",
        "booking.confirm.cancelTitle" to "¿Cancelar esta llamada?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Termina primero tu llamada actual",
        "booking.error.callsOff" to "Las llamadas están desactivadas",
        "booking.error.cancel" to "No se pudo cancelar la llamada",
        "booking.error.cancelled" to "Esta llamada fue cancelada",
        "booking.error.failed" to "No se pudo cargar la llamada. Inténtalo de nuevo.",
        "booking.error.joinFailed" to "No se pudo iniciar la llamada",
        "booking.error.notFound" to "Llamada no encontrada",
        "booking.error.notMember" to "No eres miembro de este chat",
        "booking.error.openLink" to "No se pudo abrir el enlace",
        "booking.error.pastTime" to "Elige una hora futura",
        "booking.error.save" to "No se pudo guardar la llamada",
        "booking.field.date" to "Fecha",
        "booking.field.duration" to "Duración",
        "booking.field.kind" to "Tipo",
        "booking.field.notes" to "Notas",
        "booking.field.notesPlaceholder" to "Opcional",
        "booking.field.time" to "Hora",
        "booking.field.title" to "Título",
        "booking.prejoin.hint" to "La llamada solo empieza cuando tocas Unirse.",
        "booking.prejoin.joinFrom" to "Podrás unirte a las {time}",
        "booking.prejoin.title" to "Llamada programada",
        "booking.scheduleCallLabel" to "Programar una llamada",
        "booking.sheet.createTitle" to "Programar una llamada",
        "booking.sheet.editTitle" to "Editar llamada programada",
        "booking.state.cancelled" to "Cancelada",
        "booking.state.ended" to "Finalizada",
        "booking.state.inProgress" to "En curso",
        "booking.state.startingSoon" to "Empieza pronto",
        "booking.state.upcoming" to "Programada",
        "booking.state.updated" to "Actualizada",
        "booking.toast.cancelled" to "Llamada cancelada",
        "booking.toast.scheduled" to "Llamada programada",
        "booking.toast.updated" to "Llamada actualizada",
        "call.action.accept" to "Aceptar",
        "call.action.cancel" to "Cancelar",
        "call.action.decline" to "Rechazar",
        "call.action.dismiss" to "Cerrar",
        "call.action.expand" to "Ampliar llamada",
        "call.action.fillVideo" to "Ampliar vídeo",
        "call.action.fitVideo" to "Ver vídeo completo",
        "call.action.hangUp" to "Colgar",
        "call.action.minimize" to "Minimizar llamada",
        "call.action.muteMic" to "Silenciar micrófono",
        "call.action.speakerOff" to "Desactivar el altavoz",
        "call.action.speakerOn" to "Activar el altavoz",
        "call.action.startAudioCall" to "Iniciar llamada de audio",
        "call.action.startCamera" to "Encender la cámara",
        "call.action.startVideoCall" to "Iniciar videollamada",
        "call.action.stopCamera" to "Apagar la cámara",
        "call.action.swapVideo" to "Intercambiar vídeos",
        "call.action.switchCamera" to "Cambiar de cámara",
        "call.action.unmuteMic" to "Activar micrófono",
        "call.audioCall" to "Llamada de audio",
        "call.calling" to "Llamando...",
        "call.callingIn" to "{caller} está llamando en {room}",
        "call.connecting" to "Conectando...",
        "call.connectingToRoom" to "Conectando a la sala",
        "call.declined" to "Llamada rechazada",
        "call.disabled.busy" to "Ya hay otra llamada en curso", // SDK-only
        "call.disabled.noLivekit" to "Llamadas no disponibles: el servicio de video no está configurado", // SDK-only
        "call.disabled.roomType" to "Las llamadas solo están disponibles en chats 1:1", // SDK-only
        "call.durationMin" to "{n} min",
        "call.durationMinSec" to "{m} min {s} s",
        "call.durationSec" to "{n} s",
        "call.error.connectFailed" to "No se pudo conectar a la llamada",
        "call.error.deviceBlocked" to "El acceso a la cámara/micrófono está bloqueado. Actívalo en Ajustes y vuelve a intentarlo.",
        "call.error.deviceGeneric" to "No se pudo acceder a tu cámara o micrófono.",
        "call.error.deviceInUse" to "Tu cámara o micrófono ya está siendo usado por otra aplicación.",
        "call.error.deviceNotFound" to "No se encontró cámara ni micrófono en este dispositivo.",
        "call.error.missingConfig" to "Llamadas no disponibles: falta el token de llamada o la URL del servidor.",
        "call.error.missingLivekitUrl" to "Llamadas no disponibles: falta livekitUrl en config.videoCalls",
        "call.error.noAnswerTimeout" to "Sin respuesta, la llamada expiró",
        "call.error.p2pConnect" to "No se pudo establecer la llamada",
        "call.error.p2pConnectionLost" to "Conexión perdida",
        "call.error.p2pNoPeer" to "No se puede contactar con el otro participante",
        "call.error.p2pPeerMedia" to "La otra persona no pudo acceder a su cámara o micrófono",
        "call.error.p2pSetup" to "No se pudo preparar la llamada",
        "call.error.sdkMissing" to "Llamadas no disponibles: los paquetes de LiveKit no están instalados en esta aplicación.",
        "call.failed" to "Error en la llamada",
        "call.groupAudioCall" to "Llamada de audio grupal",
        "call.groupVideoCall" to "Videollamada grupal",
        "call.incoming" to "Llamada entrante",
        "call.incomingAudio" to "Llamada de audio entrante",
        "call.incomingGroupAudio" to "Llamada de audio grupal entrante",
        "call.incomingGroupVideo" to "Videollamada grupal entrante",
        "call.incomingNeutral" to "Llamada entrante",
        "call.incomingVideo" to "Videollamada entrante",
        "call.missed" to "Llamada perdida",
        "call.noAnswer" to "Sin respuesta",
        "call.notification.cameraOff" to "Cámara off",
        "call.notification.cameraOn" to "Cámara on",
        "call.notification.mute" to "Silenciar",
        "call.notification.ongoing" to "Llamada en curso",
        "call.notification.ongoingVideo" to "Videollamada en curso",
        "call.notification.unmute" to "Activar",
        "call.outgoing" to "Llamada saliente",
        "call.participant.default" to "Participante",
        "call.participant.micOff" to "El micrófono está apagado",
        "call.participant.you" to "Tú",
        "call.peerMuted" to "{name} tiene el micrófono silenciado",
        "call.selfMuted" to "Tu micrófono está silenciado",
        "call.status.cameraOff" to "Cámara desactivada",
        "call.status.connecting" to "Conectando...",
        "call.status.inCall" to "En llamada",
        "call.status.participants" to "{count} participantes",
        "call.status.reconnecting" to "Reconectando...",
        "call.status.speaking" to "Hablando: {names}",
        "call.status.waitingForOthers" to "Esperando a los demás...",
        "call.status.waitingForPeer" to "Esperando a la otra persona",
        "call.title" to "Llamada",
        "call.tryAgainLater" to "Vuelve a intentarlo más tarde",
        "call.unknownCaller" to "Llamante desconocido",
        "call.videoCall" to "Videollamada",
        "common.or" to "O", // SDK-only
        "connection.connecting" to "Conectando…",
        "connection.errorBody" to "Algo salió mal al conectar con el chat.",
        "connection.errorTitle" to "Error de conexión",
        "connection.retrying" to "Conexión perdida. Reintentando...",
        "connection.updating" to "Actualizando…",
        "date.today" to "Hoy",
        "date.yesterday" to "Ayer",
        "e2ee.devices.copied" to "Huella copiada",
        "e2ee.devices.hint" to "Compara una huella con la que aparece en el dispositivo de la otra persona. Márcala como verificada solo si coinciden.",
        "e2ee.devices.loading" to "Cargando dispositivos…",
        "e2ee.devices.none" to "Aún no ha abierto un chat cifrado",
        "e2ee.devices.noneOwn" to "No hay otros dispositivos",
        "e2ee.devices.otherDevices" to "Otros dispositivos",
        "e2ee.devices.thisDevice" to "Este dispositivo",
        "e2ee.devices.title" to "Cifrado de extremo a extremo",
        "e2ee.devices.unavailable" to "El cifrado no está activo en este dispositivo en este momento",
        "e2ee.notEncrypted" to "Sin cifrar",
        "e2ee.notEncryptedHint" to "Enviado sin cifrado de extremo a extremo, porque ningún destinatario ha publicado una clave todavía.",
        "e2ee.otherDevice" to "Cifrado para otro dispositivo",
        "e2ee.roomEncrypted" to "Cifrado de extremo a extremo",
        "e2ee.sendUnavailable" to "Este chat está cifrado de extremo a extremo. El envío desde la aplicación móvil aún no está disponible.",
        "e2ee.trust.blind" to "Sin verificar",
        "e2ee.trust.distrust" to "Dejar de confiar",
        "e2ee.trust.prompt" to "Dispositivo {id}",
        "e2ee.trust.reset" to "Quitar la marca",
        "e2ee.trust.untrusted" to "No fiable",
        "e2ee.trust.verified" to "Verificado",
        "e2ee.trust.verify" to "Marcar como verificado",
        "e2ee.undecryptable" to "No se pudo descifrar este mensaje",
        "e2ee.unsupportedMessage" to "Mensaje cifrado. Esta versión de la aplicación aún no puede leerlo.",
        "error.boundary.description" to "El chat encontró un problema inesperado. Tus mensajes están a salvo.", // SDK-only
        "error.boundary.retry" to "Intentar de nuevo", // SDK-only
        "error.boundary.title" to "Algo salió mal", // SDK-only
        "field.additionalDetails" to "Detalles adicionales",
        "field.email" to "Correo electrónico",
        "field.firstName" to "Nombre",
        "field.lastName" to "Apellido",
        "field.password" to "Contraseña",
        "field.referralCode" to "Tu código de referido",
        "files.action.delete" to "Eliminar", // SDK-only
        "files.action.download" to "Descargar", // SDK-only
        "files.action.loadMore" to "Cargar más", // SDK-only
        "files.action.preview" to "Vista previa", // SDK-only
        "files.action.retry" to "Reintentar", // SDK-only
        "files.delete.confirmMessage" to "Este archivo se eliminará permanentemente. Esta acción no se puede deshacer.", // SDK-only
        "files.delete.confirmTitle" to "¿Eliminar este archivo?", // SDK-only
        "files.delete.failed" to "No se pudo eliminar el archivo", // SDK-only
        "files.empty" to "Aun no hay archivos", // SDK-only
        "files.empty.subtitle" to "Los archivos que subas aparecerán aquí.", // SDK-only
        "files.empty.title" to "Aún no hay archivos", // SDK-only
        "files.error.title" to "No se pudieron cargar los archivos", // SDK-only
        "files.filter.all" to "Todos", // SDK-only
        "files.filter.audio" to "Audio", // SDK-only
        "files.filter.documents" to "Documentos", // SDK-only
        "files.filter.media" to "Multimedia", // SDK-only
        "files.loading" to "Cargando archivos...", // SDK-only
        "files.noResults" to "Ningún archivo coincide con tu búsqueda", // SDK-only
        "files.noResults.moreAvailable" to "Aún no se han cargado todos los archivos, carga más para seguir buscando", // SDK-only
        "files.panel.title" to "Archivos", // SDK-only
        "files.search.placeholder" to "Buscar archivos...", // SDK-only
        "header.action.back" to "Atrás", // SDK-only
        "header.action.startAudioCall" to "Iniciar llamada de audio", // SDK-only
        "header.action.startVideoCall" to "Iniciar videollamada", // SDK-only
        "header.chatMenu" to "Menú del chat", // SDK-only
        "header.logoAlt" to "Logo", // SDK-only
        "header.menu" to "Menú", // SDK-only
        "header.userCountPlural" to "{count} usuarios",
        "header.userCountSingular" to "{count} usuario",
        "input.placeholder" to "Escribe un mensaje",
        "input.recording" to "Grabando…",
        "language.select" to "Seleccionar idioma",
        "lastMessage.attachment" to "Adjunto", // SDK-only
        "lastMessage.audio" to "Audio", // SDK-only
        "lastMessage.file" to "Archivo", // SDK-only
        "lastMessage.files" to "{count} archivos", // SDK-only
        "lastMessage.photo" to "Foto", // SDK-only
        "lastMessage.photos" to "{count} fotos", // SDK-only
        "lastMessage.video" to "Video", // SDK-only
        "lastMessage.videos" to "{count} videos", // SDK-only
        "lastMessage.voice" to "Mensaje de voz",
        "login.defaultAccount" to "Entrar con la cuenta predeterminada",
        "login.loadFailed" to "Error al cargar el chat. Inténtalo de nuevo más tarde",
        "login.or" to "O",
        "media.audioPause" to "Pausar mensaje de voz",
        "media.audioPlay" to "Reproducir mensaje de voz",
        "media.audioSpeed" to "Velocidad de reproducción",
        "media.audioUnavailable" to "Audio no disponible",
        "media.download" to "Descargar", // SDK-only
        "media.imageUnavailable" to "Imagen no disponible", // SDK-only
        "media.imageUnavailableHint" to "No se pudo cargar el archivo", // SDK-only
        "media.retry" to "Reintentar", // SDK-only
        "media.sealedDownload" to "Descargar y descifrar",
        "media.sealedDownloadFailed" to "Error de descarga: toca para reintentar",
        "media.sealedDownloading" to "Descifrando…",
        "media.sealedFile" to "Archivo cifrado",
        "media.sealedUnavailable" to "No se pudo abrir el archivo adjunto cifrado",
        "media.sealedUnsupported" to "Aún no se puede abrir en esta versión de la aplicación",
        "media.unsupported" to "Tipo de archivo no compatible",
        "media.uploadProgress" to "Subiendo {percent}%", // SDK-only
        "media.uploading" to "Subiendo...",
        "media.videoPlay" to "Reproducir video",
        "mention.loadingMembers" to "Cargando más personas...", // SDK-only
        "mention.pickerTitle" to "Mencionar a alguien", // SDK-only
        "mention.showAll" to "Mostrar los {count}...", // SDK-only
        "menu.logout" to "Cerrar sesión",
        "menu.logoutConfirm" to "¿Seguro que quieres cerrar sesión?",
        "menu.newChat" to "Nuevo chat",
        "menu.profile" to "Perfil",
        "menu.settings" to "Configuración",
        "message.blockedUser" to "Desbloquea para ver los mensajes.",
        "message.blockedUserName" to "Usuario bloqueado",
        "message.deleted" to "Mensaje eliminado",
        "message.deletedNotice" to "Este mensaje se eliminó",
        "message.editTitle" to "Editar mensaje",
        "message.edited" to "editado",
        "message.failedRetry" to "! Error — toca para reintentar",
        "message.mediaLostNote" to "Los archivos se perdieron al recargar la página, así que este mensaje no se puede reintentar. Elimínalo para quitarlo.", // SDK-only
        "message.newMessages" to "Nuevos mensajes",
        "message.notDelivered" to "No enviado", // SDK-only
        "message.receipt.delivered" to "Entregado",
        "message.receipt.deliveredTo" to "Entregado a {names}",
        "message.receipt.read" to "Leído",
        "message.receipt.readBy" to "Leído por {names}",
        "message.receipt.sent" to "Enviado",
        "message.remove" to "Eliminar", // SDK-only
        "message.removeAriaLabel" to "Eliminar este mensaje", // SDK-only
        "message.retry" to "Reintentar", // SDK-only
        "message.retryAriaLabel" to "Reintentar el envío de este mensaje",
        "message.sending" to "enviando...",
        "modal.addMembers.title" to "Añadir nuevo miembro",
        "modal.addMembers.userIdPlaceholder" to "Introduce el ID de usuario",
        "modal.block.message" to "Ya no verás sus mensajes y tus chats privados con esta persona quedarán ocultos. Los moderadores de la aplicación recibirán un aviso para revisar su contenido.",
        "modal.block.title" to "¿Bloquear a este usuario?",
        "modal.chatProfile.aboutSection" to "Acerca de", // SDK-only
        "modal.chatProfile.addMembers" to "Añadir miembros",
        "modal.chatProfile.chatName" to "Nombre del chat", // SDK-only
        "modal.chatProfile.chatType" to "Tipo de chat",
        "modal.chatProfile.description" to "Descripción",
        "modal.chatProfile.filesEmpty" to "Aún no hay archivos en este chat", // SDK-only
        "modal.chatProfile.filesShowAll" to "Ver todos", // SDK-only
        "modal.chatProfile.filesShowLess" to "Mostrar menos", // SDK-only
        "modal.chatProfile.filesTitle" to "Archivos", // SDK-only
        "modal.chatProfile.media" to "Multimedia",
        "modal.chatProfile.mediaEmpty" to "Aún no hay fotos ni videos",
        "modal.chatProfile.memberCountPlural" to "{count} miembros",
        "modal.chatProfile.memberCountSingular" to "{count} miembro",
        "modal.chatProfile.memberListUnavailable" to "Lista de miembros no disponible",
        "modal.chatProfile.membersLabel" to "Miembros: {count}",
        "modal.chatProfile.membersLoadingAll" to "Cargando todos los miembros...",
        "modal.chatProfile.membersSection" to "Miembros", // SDK-only
        "modal.chatProfile.membersShowMore" to "Mostrar {count} más", // SDK-only
        "modal.chatProfile.membersUnavailable" to "Lista de miembros no disponible",
        "modal.chatProfile.notifications" to "Notificaciones", // SDK-only
        "modal.chatProfile.removeMember" to "¿Quitar de este chat?",
        "modal.chatProfile.removePhoto" to "Quitar la foto",
        "modal.chatProfile.searchMembers" to "Buscar miembros", // SDK-only
        "modal.chatProfile.title" to "Perfil del chat",
        "modal.chatProfile.typeGroup" to "Grupo", // SDK-only
        "modal.chatProfile.typePrivate" to "Privado", // SDK-only
        "modal.chatProfile.typePublic" to "Público", // SDK-only
        "modal.deleteChat.title" to "¿Eliminar este chat?",
        "modal.deleteMessage.description" to "¿Seguro que quieres eliminar este mensaje?",
        "modal.deleteMessage.title" to "Eliminar mensaje",
        "modal.filePreview.close" to "Cerrar", // SDK-only
        "modal.filePreview.download" to "Descargar", // SDK-only
        "modal.filePreview.fileLabel" to "Archivo", // SDK-only
        "modal.filePreview.imageAlt" to "Imagen compartida", // SDK-only
        "modal.filePreview.loading" to "Cargando imagen", // SDK-only
        "modal.filePreview.nextItem" to "Elemento siguiente", // SDK-only
        "modal.filePreview.nextPage" to "Página siguiente", // SDK-only
        "modal.filePreview.openExternally" to "Abrir en una pestaña nueva", // SDK-only
        "modal.filePreview.pdfPages" to "Páginas del PDF", // SDK-only
        "modal.filePreview.pdfUnavailable" to "Este PDF no se puede mostrar aquí. Aún puedes abrirlo o descargarlo.", // SDK-only
        "modal.filePreview.position" to "{current} de {total}", // SDK-only
        "modal.filePreview.previousItem" to "Elemento anterior", // SDK-only
        "modal.filePreview.previousPage" to "Página anterior", // SDK-only
        "modal.filePreview.resetZoom" to "Restablecer el zoom", // SDK-only
        "modal.filePreview.retry" to "Intentar de nuevo", // SDK-only
        "modal.filePreview.showItem" to "Mostrar elemento {current} de {total}", // SDK-only
        "modal.filePreview.thumbnails" to "Miniaturas", // SDK-only
        "modal.filePreview.title" to "Vista previa del archivo",
        "modal.filePreview.unavailable" to "Este archivo no está disponible", // SDK-only
        "modal.filePreview.unsupported" to "No se puede abrir el documento cargado. El formato del archivo no es compatible con el sistema. Cargue un archivo en un formato compatible. Aún puede descargar este archivo.", // SDK-only
        "modal.filePreview.zoomIn" to "Acercar", // SDK-only
        "modal.filePreview.zoomOut" to "Alejar", // SDK-only
        "modal.leaveChat.description" to "¿Seguro que quieres salir de este chat?",
        "modal.leaveChat.descriptionNamed" to "¿Seguro que quieres salir de {name}?",
        "modal.leaveChat.title" to "Salir del chat",
        "modal.newChat.chatTypePlaceholder" to "Selecciona el tipo de chat",
        "modal.newChat.createButton" to "Crear chat",
        "modal.newChat.descriptionPlaceholder" to "Descripción (opcional)",
        "modal.newChat.nameTooShort" to "El nombre debe tener al menos 3 caracteres.",
        "modal.newChat.roomNamePlaceholder" to "Nombre de la sala",
        "modal.newChat.selectUsersTitle" to "Selecciona usuarios para añadir al chat",
        "modal.newChat.title" to "Crear nuevo chat",
        "modal.newChat.typePrivate" to "Privado", // SDK-only
        "modal.newChat.typePublic" to "Público", // SDK-only
        "modal.profile.about" to "Acerca de",
        "modal.profile.actions" to "Acciones", // SDK-only
        "modal.profile.documents" to "Documentos",
        "modal.profile.language" to "Idioma",
        "modal.profile.languageHint" to "Idioma usado para los textos y la traducción de mensajes", // SDK-only
        "modal.profile.media" to "Multimedia",
        "modal.profile.noDescription" to "Sin descripción",
        "modal.profile.noFiles" to "Todavía no hay nada",
        "modal.profile.preferences" to "Preferencias", // SDK-only
        "modal.profile.title" to "Perfil",
        "modal.qr.hint" to "Escanea este código o comparte el enlace para abrir este chat.", // SDK-only
        "modal.qr.title" to "Código QR", // SDK-only
        "modal.report.chatTitle" to "Reportar chat",
        "modal.report.messageTitle" to "Reportar mensaje",
        "modal.report.otherDetails" to "Introduce detalles adicionales relevantes para tu reporte.",
        "modal.selectUsers.empty" to "No se encontraron usuarios", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "Buscar usuarios...",
        "modal.selectUsers.title" to "Seleccionar usuarios (máx. 20)",
        "notification.attachments" to "{count} archivos adjuntos", // SDK-only
        "notification.audio" to "Mensaje de voz", // SDK-only
        "notification.file" to "Archivo", // SDK-only
        "notification.newMessage" to "Mensaje nuevo", // SDK-only
        "notification.photo" to "Foto", // SDK-only
        "notification.photos" to "{count} fotos", // SDK-only
        "notification.saved" to "Guardado",
        "notification.senderFallback" to "Nuevo mensaje",
        "notification.video" to "Video", // SDK-only
        "peer.suspended.badge" to "Suspendida", // SDK-only
        "peer.suspended.notDelivered" to "No enviado: esta cuenta está suspendida", // SDK-only
        "peer.suspended.notice" to "Esta cuenta está suspendida. No puedes enviarle mensajes ni llamarla.", // SDK-only
        "permission.camera" to "Se necesita permiso de cámara para tomar fotos y videos.",
        "permission.deniedTitle" to "Permiso denegado",
        "permission.gallery" to "Se necesita permiso de galería para seleccionar fotos y videos.",
        "permission.microphone" to "Se necesita permiso de micrófono para grabar mensajes de voz.",
        "permission.photoLibrary" to "Se necesita permiso de acceso a la galería de fotos para seleccionar imágenes.",
        "permission.requiredTitle" to "Permiso requerido",
        "permission.saveFile" to "Se necesita permiso de almacenamiento para guardar el archivo.",
        "permission.saveToGallery" to "Se necesita permiso de almacenamiento para guardar archivos en la galería.",
        "presence.offline" to "desconectado",
        "presence.online" to "en línea",
        "presence.onlineCount" to "{count} en línea",
        "preview.document" to "Documento",
        "preview.documentHint" to "No se pudo mostrar la vista previa. Toca el icono de guardar de arriba para descargar el archivo.",
        "preview.pdfFailed" to "No se pudo cargar el PDF:",
        "preview.unknownType" to "tipo desconocido",
        "preview.unsupportedHint" to "Este formato de archivo no se puede previsualizar aquí. Toca el icono de guardar de arriba para descargarlo.",
        "publicChats.empty" to "No hay chats públicos para mostrar",
        "publicChats.emptyFilterMore" to "Sin coincidencias entre los chats cargados. Muestra más para seguir buscando.",
        "publicChats.error" to "No se pudieron cargar los chats públicos.",
        "publicChats.filter" to "Filtrar chats",
        "publicChats.join" to "Unirse",
        "publicChats.loading" to "Cargando chats...",
        "publicChats.open" to "Abrir",
        "publicChats.title" to "Descubrir chats",
        "reaction.aria.mine" to "{emoji} {count}, tú reaccionaste", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "Mostrar {count} reacciones más", // SDK-only
        "reaction.tooltip.one" to "{name} reaccionó con {emoji}", // SDK-only
        "reaction.tooltip.other" to "{first}, {second} y {count} más reaccionó con {emoji}", // SDK-only
        "reaction.tooltip.others" to "{first}, {second} y {count} más reaccionaron con {emoji}", // SDK-only
        "reaction.tooltip.two" to "{first} y {second} reaccionaron con {emoji}", // SDK-only
        "report.category.childAbuse" to "Abuso infantil",
        "report.category.illegalDrugs" to "Drogas ilegales",
        "report.category.other" to "Otro",
        "report.category.personalDetails" to "Datos personales",
        "report.category.pornography" to "Pornografía",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Violencia",
        "room.choose.hint" to "Elige un chat para empezar a escribir.",
        "room.choose.title" to "Inicia una conversación",
        "room.created" to "Sala creada",
        "room.empty" to "Este chat está vacío",
        "room.empty.hint" to "Sé el primero en escribir.",
        "roomList.title" to "Conversaciones",
        "rooms.empty" to "Aún no hay chats", // SDK-only
        "rooms.noResults" to "No se encontraron chats", // SDK-only
        "scheduledCall.action.cancel" to "Cancelar llamada", // SDK-only
        "scheduledCall.action.edit" to "Editar", // SDK-only
        "scheduledCall.action.join" to "Unirse", // SDK-only
        "scheduledCall.action.joinCall" to "Unirse a la llamada", // SDK-only
        "scheduledCall.action.schedule" to "Programar llamada", // SDK-only
        "scheduledCall.calendar.add" to "Añadir al calendario", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "Descargar .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Cancelar llamada", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Se avisará a todos los del chat de que se canceló.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Mantener llamada", // SDK-only
        "scheduledCall.cancelConfirm.title" to "¿Cancelar esta llamada?", // SDK-only
        "scheduledCall.default.title" to "Llamada", // SDK-only
        "scheduledCall.duration.hour" to "{n} h", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} h {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "Esta llamada fue cancelada.", // SDK-only
        "scheduledCall.error.forbidden" to "Solo quien programó la llamada o el propietario del chat puede cambiarla.", // SDK-only
        "scheduledCall.error.network" to "No se pudo abrir la llamada. Inténtalo de nuevo.", // SDK-only
        "scheduledCall.error.notFound" to "Llamada no encontrada.", // SDK-only
        "scheduledCall.error.notMember" to "No eres miembro de este chat.", // SDK-only
        "scheduledCall.form.date" to "Fecha", // SDK-only
        "scheduledCall.form.description" to "Descripción (opcional)", // SDK-only
        "scheduledCall.form.duration" to "Duración", // SDK-only
        "scheduledCall.form.error.description" to "La descripción es demasiado larga.", // SDK-only
        "scheduledCall.form.error.duration" to "Elige una duración entre 5 minutos y 8 horas.", // SDK-only
        "scheduledCall.form.error.save" to "No se pudo guardar la llamada. Inténtalo de nuevo.", // SDK-only
        "scheduledCall.form.error.start" to "Elige una fecha y hora válidas.", // SDK-only
        "scheduledCall.form.error.startPast" to "Elige una hora en el futuro.", // SDK-only
        "scheduledCall.form.error.title" to "El título es demasiado largo.", // SDK-only
        "scheduledCall.form.submitCreate" to "Programar", // SDK-only
        "scheduledCall.form.submitEdit" to "Guardar cambios", // SDK-only
        "scheduledCall.form.time" to "Hora", // SDK-only
        "scheduledCall.form.timezone" to "Tu zona horaria: {tz}", // SDK-only
        "scheduledCall.form.title" to "Título", // SDK-only
        "scheduledCall.form.titleCreate" to "Programar una llamada", // SDK-only
        "scheduledCall.form.titleEdit" to "Editar llamada programada", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Llamada", // SDK-only
        "scheduledCall.form.type" to "Tipo de llamada", // SDK-only
        "scheduledCall.joinOpensAt" to "Puedes unirte a partir de las {time}", // SDK-only
        "scheduledCall.kind.audio" to "Llamada de audio", // SDK-only
        "scheduledCall.kind.video" to "Videollamada", // SDK-only
        "scheduledCall.prejoin.busy" to "Ya hay otra llamada en curso.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Esta llamada fue cancelada.", // SDK-only
        "scheduledCall.prejoin.chat" to "En {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Esta llamada ha terminado.", // SDK-only
        "scheduledCall.prejoin.hint" to "No se comparte nada hasta que pulses Unirse.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Puedes unirte a partir de las {time}.", // SDK-only
        "scheduledCall.prejoin.title" to "Llamada programada", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Las llamadas no están disponibles en este chat.", // SDK-only
        "scheduledCall.status.cancelled" to "Cancelada", // SDK-only
        "scheduledCall.status.ended" to "Finalizada", // SDK-only
        "scheduledCall.status.open" to "Abierta para unirse", // SDK-only
        "scheduledCall.status.updated" to "Actualizada", // SDK-only
        "scheduledCall.toast.cancelFailed" to "No se pudo cancelar la llamada.", // SDK-only
        "scheduledCall.toast.cancelled" to "Llamada cancelada", // SDK-only
        "scheduledCall.toast.scheduled" to "Llamada programada", // SDK-only
        "scheduledCall.toast.updated" to "Llamada actualizada", // SDK-only
        "search.clear" to "Borrar búsqueda",
        "search.members" to "Buscar miembros",
        "search.messages.archivedNote" to "Este mensaje es anterior al historial disponible en este chat, por lo que no se puede mostrar en su lugar.",
        "search.messages.archivedTitle" to "Mensaje anterior",
        "search.messages.chat" to "Chat",
        "search.messages.count" to "{count} encontrados",
        "search.messages.dateOrder" to "La fecha de inicio es posterior a la de fin.",
        "search.messages.empty" to "No se encontraron mensajes",
        "search.messages.error" to "La búsqueda falló.",
        "search.messages.filterClear" to "Quitar filtro",
        "search.messages.filterClearAll" to "Borrar filtros",
        "search.messages.filterSender" to "De",
        "search.messages.filterSenderPlaceholder" to "Nombre del remitente",
        "search.messages.filterSince" to "Desde",
        "search.messages.filterUntil" to "Hasta",
        "search.messages.filters" to "Filtros",
        "search.messages.hint" to "Escribe para buscar en el historial",
        "search.messages.loadMore" to "Mostrar más",
        "search.messages.notFound" to "Ese mensaje es demasiado antiguo para cargarlo.",
        "search.messages.placeholderAll" to "Buscar en todos los chats",
        "search.messages.placeholderChat" to "Buscar en este chat",
        "search.messages.retry" to "Reintentar",
        "search.messages.scope" to "Dónde buscar",
        "search.messages.scopeAll" to "Todos",
        "search.messages.scopeChat" to "Este chat",
        "search.messages.searching" to "Buscando...",
        "search.messages.someone" to "Alguien",
        "search.messages.title" to "Buscar mensajes",
        "search.messages.tooShort" to "Escribe al menos {count} caracteres",
        "search.messages.you" to "Tú",
        "search.noResults" to "No se encontró a nadie",
        "search.placeholder" to "Buscar...",
        "select.noOptions" to "No se encontraron opciones", // SDK-only
        "session.expiredBody" to "Tu inicio de sesión ya no es válido. Vuelve a iniciar sesión para continuar.",
        "session.expiredTitle" to "Sesión caducada",
        "settings.appearance.dark" to "Oscuro",
        "settings.appearance.light" to "Claro",
        "settings.appearance.system" to "Sistema",
        "settings.appearance.title" to "Apariencia",
        "settings.blockedUsers.description" to "Los usuarios que hayas bloqueado no podrán enviarte mensajes ni ver cuándo estás en línea.",
        "settings.blockedUsers.emptyState" to "Todavía no has bloqueado a nadie.",
        "settings.blockedUsers.hint" to "Los usuarios bloqueados no pueden contactarte en chats privados y sus mensajes en los grupos quedan ocultos.",
        "settings.blockedUsers.label" to "Usuarios bloqueados",
        "settings.blockedUsers.loadFailed" to "No se pudieron cargar los usuarios bloqueados.",
        "settings.blockedUsers.title" to "Usuarios bloqueados",
        "settings.documentShares.currentShares" to "Documentos compartidos actuales",
        "settings.documentShares.description" to "A continuación se muestran tus enlaces de documentos compartidos activos. Puedes compartirlos o eliminarlos.",
        "settings.documentShares.emptyState" to "Todavía no hay recursos compartidos, o puedes añadirlos haciendo clic en el botón \"Añadir nuevo recurso compartido\"",
        "settings.documentShares.title" to "Documentos compartidos",
        "settings.export.failed" to "No se pudieron exportar tus datos. Inténtalo de nuevo.", // SDK-only
        "settings.export.saved" to "Tus datos se guardaron.", // SDK-only
        "settings.language.app" to "Idioma de la aplicación",
        "settings.language.appHint" to "El idioma de la interfaz.",
        "settings.language.appTitle" to "Idioma de la interfaz", // SDK-only
        "settings.language.chat" to "Idioma del chat",
        "settings.language.chatHint" to "Los mensajes se traducen a este idioma.",
        "settings.language.chatTitle" to "Traducir los mensajes a", // SDK-only
        "settings.logout.confirmMessage" to "Tendrás que volver a iniciar sesión para usar el chat en este dispositivo.", // SDK-only
        "settings.logout.confirmTitle" to "¿Cerrar sesión?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Esto elimina tu cuenta de forma permanente y cierra tu sesión. No se puede deshacer.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Tu cuenta y tus datos se eliminarán de forma permanente. No se puede deshacer.",
        "settings.manageData.deleteConfirmTitle" to "¿Eliminar tu cuenta?",
        "settings.manageData.deleteDescription" to "Utiliza esto solo si deseas eliminar permanentemente tu cuenta y tus datos de nuestro sistema.",
        "settings.manageData.deleteDisclosure" to "Debido a la naturaleza inmutable de la tecnología de registro distribuido, los nodos de red operados por la comunidad pueden seguir conservando transacciones históricas generadas por tu cuenta; sin embargo, tu información personal identificable, como tu nombre, correo electrónico y almacenamiento clave-valor, será eliminada. Se perderán todos tus activos digitales.",
        "settings.manageData.deleteFailed" to "No se pudo eliminar tu cuenta. Inténtalo de nuevo más tarde.",
        "settings.manageData.deleteLabel" to "Elimina tu cuenta",
        "settings.manageData.deleting" to "Eliminando...", // SDK-only
        "settings.manageData.downloadDescription" to "Tus datos te pertenecen. Toca el botón de abajo para descargar una copia de tus datos",
        "settings.manageData.downloadFailed" to "No se pudieron descargar tus datos. Inténtalo de nuevo más tarde.",
        "settings.manageData.downloadLabel" to "Descarga tus datos",
        "settings.manageData.rowHint" to "Descarga una copia de tus datos o elimina tu cuenta", // SDK-only
        "settings.manageData.section.export" to "Tus datos", // SDK-only
        "settings.manageData.title" to "Gestionar datos",
        "settings.menu.title" to "Configuración",
        "settings.notifications.push" to "Notificaciones push",
        "settings.notifications.pushHint" to "Los mensajes y llamadas nuevos despiertan este dispositivo incluso con la aplicación cerrada.",
        "settings.notifications.pushHintNoCalls" to "Los mensajes nuevos despiertan este dispositivo incluso con la aplicación cerrada.",
        "settings.notifications.title" to "Notificaciones",
        "settings.password.again" to "Repetir la nueva contraseña",
        "settings.password.changed" to "Contraseña cambiada",
        "settings.password.confirm" to "Confirmar nueva contraseña", // SDK-only
        "settings.password.current" to "Contraseña actual",
        "settings.password.failed" to "No se pudo cambiar la contraseña",
        "settings.password.hint" to "Usa la nueva contraseña la próxima vez que inicies sesión.",
        "settings.password.mismatch" to "Las contraseñas no coinciden",
        "settings.password.new" to "Nueva contraseña",
        "settings.password.sameAsCurrent" to "Debe ser distinta de la contraseña actual",
        "settings.password.saved" to "Contraseña cambiada.", // SDK-only
        "settings.password.submit" to "Cambiar contraseña",
        "settings.password.title" to "Cambiar contraseña",
        "settings.password.tooShort" to "Al menos {min} caracteres",
        "settings.password.wrongCurrent" to "La contraseña actual no es correcta",
        "settings.profileShares.currentShares" to "Perfiles compartidos actuales",
        "settings.profileShares.description" to "A continuación se muestran tus enlaces de perfil compartido activos. Puedes compartirlos o eliminarlos.",
        "settings.profileShares.title" to "Perfil compartido",
        "settings.referrals.enterReferralCode" to "O introduce tu código de referido para ganar monedas",
        "settings.referrals.giftPart1" to "Regala 25 a tus amigos",
        "settings.referrals.giftPart2" to "y recibe 25",
        "settings.referrals.giftPart3" to "Envía una invitación a tus amigos con tu código de invitación personal.",
        "settings.referrals.title" to "Referidos",
        "settings.referrals.yourCode" to "Tu código de invitación",
        "settings.section.privacy" to "Privacidad y datos", // SDK-only
        "settings.shares.listOfShares" to "Lista de recursos compartidos",
        "settings.visibility.documentsLabel" to "Visibilidad de documentos",
        "settings.visibility.full" to "Completa (predeterminada)",
        "settings.visibility.fullDescription" to "Mostrar todos los documentos a quienes puedan ver tu perfil.",
        "settings.visibility.individual" to "Individual",
        "settings.visibility.individualDescription" to "Debes compartir cada documento individualmente antes de que otros puedan verlo.",
        "settings.visibility.open" to "Abierto (predeterminado)",
        "settings.visibility.openDescription" to "Cualquiera que siga el enlace de tu perfil o tu código QR puede ver tu perfil.",
        "settings.visibility.profileLabel" to "Visibilidad del perfil",
        "settings.visibility.restricted" to "Restringido",
        "settings.visibility.restrictedDescription" to "Solo los usuarios con tu permiso o un enlace seguro temporal pueden ver tu perfil.",
        "settings.visibility.rowHint" to "Elige quién puede ver tu perfil y tus documentos", // SDK-only
        "settings.visibility.title" to "Visibilidad",
        "sort.name" to "Nombre",
        "sort.surname" to "Apellido",
        "status.banned" to "bloqueado",
        "status.connecting" to "Conectando…",
        "status.noInternet" to "Sin conexión a internet",
        "tabs.chats" to "Chats", // SDK-only
        "tabs.files" to "Archivos", // SDK-only
        "tabs.label" to "Secciones de la barra lateral", // SDK-only
        "thread.alsoSendTo" to "Enviar también a",
        "thread.title" to "Hilo",
        "toast.blockFailed" to "No se pudo bloquear a este usuario.",
        "toast.blockedSuccess" to "Usuario bloqueado. Puedes desbloquearlo en Ajustes → Usuarios bloqueados.",
        "toast.chatDeletedSuccess" to "Chat eliminado correctamente",
        "toast.chatInfoUpdated" to "Detalles del chat actualizados.", // SDK-only
        "toast.copied" to "¡Copiado al portapapeles!",
        "toast.copyFailed" to "No se pudo copiar",
        "toast.couldNotOpenPrivateChat" to "No se pudo abrir el nuevo chat privado",
        "toast.couldNotResolveRecipient" to "No se pudo resolver el destinatario",
        "toast.error" to "Error",
        "toast.failedToAddUser" to "No se pudo añadir al usuario.",
        "toast.failedToCreateCall" to "No se pudo crear la llamada",
        "toast.failedToCreatePrivateChat" to "No se pudo crear el chat privado",
        "toast.failedToCreateRoom" to "No se pudo crear la sala",
        "toast.failedToDeleteChat" to "No se pudo eliminar el chat",
        "toast.failedToDeleteUser" to "No se pudo eliminar el usuario.",
        "toast.failedToUpdateChat" to "No se pudo actualizar el chat. Inténtalo de nuevo.", // SDK-only
        "toast.failedToUploadImage" to "No se pudo subir la imagen",
        "toast.invalidCredentials" to "Credenciales inválidas",
        "toast.leaveFailed" to "No se pudo salir de este chat",
        "toast.loginErrorMessage" to "Ocurrió un error durante el inicio de sesión",
        "toast.loginErrorTitle" to "Error de inicio de sesión",
        "toast.loginFailedTitle" to "Error al iniciar sesión",
        "toast.loginSuccessfulTitle" to "Inicio de sesión exitoso",
        "toast.muteFailed" to "No se pudieron cambiar las notificaciones de este chat",
        "toast.reportAlreadySent" to "Ya reportaste este chat. Nuestros moderadores lo revisarán.",
        "toast.reportFailed" to "No se pudo enviar el reporte. Inténtalo de nuevo.",
        "toast.reportSent" to "Reporte enviado. Gracias.",
        "toast.roomCreatedSuccess" to "¡Sala creada correctamente!",
        "toast.roomCreating" to "La sala se está creando...",
        "toast.roomCreationTitle" to "Creación de sala",
        "toast.roomImageUpdated" to "Imagen de la sala actualizada correctamente",
        "toast.saveFailed" to "No se pudo guardar el archivo.",
        "toast.saveFailedNamed" to "No se pudo guardar el archivo: {name}",
        "toast.saveSuccessful" to "Guardado correctamente",
        "toast.success" to "¡Éxito!",
        "toast.successTitle" to "Éxito",
        "toast.unblockFailed" to "No se pudo desbloquear a este usuario.",
        "toast.unmuteFailed" to "No se pudo activar las notificaciones de este chat.", // SDK-only
        "toast.userAddedToRoom" to "{userName} ha sido añadido a la sala.",
        "toast.userRemovedFromRoom" to "{userId} ha sido eliminado de la sala.",
        "toast.usersAddedSuccess" to "¡Usuarios añadidos correctamente!",
        "toast.welcomeBack" to "¡Bienvenido de nuevo!",
        "translation.enableToggleDisclaimer" to "Si las traducciones no estaban activadas, solo se traducirán los mensajes nuevos enviados a partir de ahora.",
        "translation.enableToggleLabel" to "Traducir mis mensajes",
        "translation.failed" to "No se pudo traducir",
        "translation.machineNotice" to "Traducción automática · puede contener errores",
        "translation.modeAuto" to "Automático",
        "translation.modeLabel" to "Visualización de traducciones",
        "translation.modeManual" to "Manual",
        "translation.translating" to "Traduciendo…",
        "ts.age.cancel" to "Cancelar", // SDK-only
        "ts.age.confirm" to "Confirmar", // SDK-only
        "ts.age.dateOfBirth" to "Fecha de nacimiento", // SDK-only
        "ts.age.description" to "Parte del contenido solo se muestra a personas adultas. Introduce tu fecha de nacimiento para continuar. Solo se guarda tu año de nacimiento.", // SDK-only
        "ts.age.error" to "No se pudo guardar tu fecha de nacimiento. Inténtalo de nuevo.", // SDK-only
        "ts.age.invalid" to "Introduce una fecha de nacimiento válida.", // SDK-only
        "ts.age.locked" to "Tu edad ya está establecida y no se puede cambiar aquí. Contacta con un administrador.", // SDK-only
        "ts.age.title" to "Confirma tu edad", // SDK-only
        "ts.media.removed" to "Eliminado por los moderadores", // SDK-only
        "ts.message.blurred" to "Oculto: puede ser ofensivo. Toca para ver", // SDK-only
        "ts.message.blurredPersonal" to "Oculto: puede contener información personal o de salud. Toca para ver", // SDK-only
        "ts.message.blurredPersonalShort" to "Oculto: puede contener información personal o de salud", // SDK-only
        "ts.message.blurredShort" to "Oculto: puede ser ofensivo", // SDK-only
        "ts.message.hidden" to "Mensaje ocultado por los moderadores", // SDK-only
        "ts.sensitive.checking" to "Comprobando...", // SDK-only
        "ts.sensitive.hide" to "Ocultar", // SDK-only
        "ts.sensitive.hideAgain" to "Volver a difuminar este contenido", // SDK-only
        "ts.sensitive.overlay" to "Contenido sensible. Toca para ver", // SDK-only
        "ts.sensitive.unavailable" to "Este contenido no está disponible para tu cuenta.", // SDK-only
        "ts.upload.blocked" to "Este archivo no se puede enviar porque podría contener contenido explícito.", // SDK-only
        "ts.upload.blockedTitle" to "Archivo no enviado", // SDK-only
        "user.suspendedAccount" to "Cuenta suspendida", // SDK-only
        "user.unknown" to "Usuario desconocido",
        "validation.invalidEmail" to "Formato de correo inválido",
        "validation.passwordTooShort" to "La contraseña debe tener al menos 6 caracteres",
        "validation.wrongCredentials" to "Datos incorrectos. Inténtalo de nuevo",
        "video.cantPlay" to "No se puede reproducir este video",
        "video.cantPlayHint" to "Toca el icono de guardar de arriba para descargarlo.",
    )

    private fun portuguese(): Map<String, String> = mapOf(
        "account.archived.description" to "Esta conta já não está ativa.", // SDK-only
        "account.archived.title" to "Conta indisponível", // SDK-only
        "account.blocked.signOut" to "Terminar sessão", // SDK-only
        "account.suspended.description" to "Esta conta foi suspensa.", // SDK-only
        "account.suspended.descriptionUntil" to "Esta conta está suspensa até {date}.", // SDK-only
        "account.suspended.messageLabel" to "Mensagem do administrador", // SDK-only
        "account.suspended.reason.child_safety" to "Proteção de menores", // SDK-only
        "account.suspended.reason.other" to "Outro", // SDK-only
        "account.suspended.reason.security" to "Motivos de segurança", // SDK-only
        "account.suspended.reason.spam" to "Spam ou abuso", // SDK-only
        "account.suspended.reason.terms_violation" to "Violação dos Termos de Serviço", // SDK-only
        "account.suspended.reasonLabel" to "Motivo", // SDK-only
        "account.suspended.supportLabel" to "Contactar o suporte", // SDK-only
        "account.suspended.title" to "Conta suspensa", // SDK-only
        "action.account" to "Conta",
        "action.add" to "Adicionar",
        "action.addMembers" to "Adicionar membros",
        "action.addMoreUsers" to "Adicionar mais utilizadores",
        "action.addNewShare" to "Adicionar nova partilha",
        "action.addPhoto" to "Adicionar foto", // SDK-only
        "action.addUsers" to "Adicionar utilizadores",
        "action.addUsersCount" to "Adicionar utilizadores ({count} selecionados)", // SDK-only
        "action.appointAsAdmin" to "Nomear administrador",
        "action.attachFile" to "Anexar arquivo", // SDK-only
        "action.audioCall" to "Chamada de áudio",
        "action.back" to "Voltar",
        "action.backToCreation" to "Voltar à criação",
        "action.block" to "Bloquear usuário",
        "action.call" to "Ligar",
        "action.cancel" to "Cancelar",
        "action.changePhoto" to "Alterar foto", // SDK-only
        "action.close" to "Fechar",
        "action.copyLink" to "Copiar ligação", // SDK-only
        "action.copyUserId" to "Copiar ID do utilizador",
        "action.create" to "Criar",
        "action.delete" to "Eliminar",
        "action.deleteAndLeave" to "Eliminar e sair",
        "action.deleteChat" to "Eliminar chat",
        "action.deleteMyAccount" to "Eliminar a minha conta",
        "action.edit" to "Editar",
        "action.editProfile" to "Editar perfil", // SDK-only
        "action.emoji" to "Inserir emoji", // SDK-only
        "action.encryptedMessage" to "Mensagem criptografada",
        "action.jumpToLatest" to "Ir para as últimas mensagens",
        "action.leave" to "Sair",
        "action.logOut" to "Terminar sessão",
        "action.message" to "Mensagem",
        "action.moreOptions" to "Mais opções",
        "action.mute" to "Silenciar",
        "action.muted" to "Muted",
        "action.newChat" to "Novo chat",
        "action.no" to "Não",
        "action.openChatList" to "Abrir a lista de conversas", // SDK-only
        "action.openSettings" to "Abrir definições",
        "action.removePhoto" to "Remover foto", // SDK-only
        "action.reply" to "Responder",
        "action.report" to "Denunciar",
        "action.retry" to "Tentar de novo",
        "action.save" to "Guardar",
        "action.scrollToBottom" to "Rolar para o final", // SDK-only
        "action.search" to "Pesquisar",
        "action.send" to "Enviar",
        "action.sendRecording" to "Enviar mensagem de voz", // SDK-only
        "action.share" to "Partilhar",
        "action.showOriginal" to "Ver original",
        "action.showQr" to "Mostrar QR", // SDK-only
        "action.startRecording" to "Gravar mensagem de voz", // SDK-only
        "action.stopRecording" to "Cancelar gravação", // SDK-only
        "action.submit" to "Enviar",
        "action.translate" to "Traduzir",
        "action.unban" to "Desbanir",
        "action.unblock" to "Desbloquear",
        "action.unmute" to "Ativar som",
        "action.unmuted" to "Unmuted",
        "action.videoCall" to "Videochamada",
        "action.yes" to "Sim",
        "attach.photosAndVideos" to "Fotos e vídeos",
        "attach.takePhoto" to "Tirar foto",
        "attach.uploadFile" to "Carregar um ficheiro",
        "attach.viewLibrary" to "Ver biblioteca",
        "attachment.count" to "{count} anexos",
        "attachment.dropHint" to "Solte os arquivos aqui para anexar", // SDK-only
        "attachment.hiddenFailed" to "{count} falharam, toque para tentar novamente", // SDK-only
        "attachment.limit" to "Pode anexar até {count} ficheiros a uma mensagem",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "mais {count} arquivos",
        "attachment.next" to "Próximo arquivo",
        "attachment.position" to "{index} de {total}",
        "attachment.previous" to "Arquivo anterior",
        "attachment.remove" to "Remover ficheiro",
        "attachment.retryUpload" to "Tentar novamente",
        "attachment.tooLarge" to "\"{name}\" excede o limite de {max}",
        "attachment.uploadFailed" to "Falha no carregamento",
        "auth.anonymousLoginMessage" to "Iniciou sessão anonimamente!",
        "auth.anonymousTextOnly" to "Só é possível enviar mensagens de texto",
        "auth.loginAnonymously" to "Entrar anonimamente",
        "auth.loginButton" to "Entrar no Ethora Chat",
        "auth.loginWithGoogle" to "Entrar com o Google",
        "auth.noAccount" to "Ainda não tem conta?",
        "auth.orDelimiter" to "ou",
        "auth.signUp" to "Registar-se no Ethora",
        "avatar.altGeneric" to "Avatar", // SDK-only
        "avatar.altWithName" to "Avatar de {name}", // SDK-only
        "avatar.cropError" to "Não foi possível recortar a imagem. Tente outro arquivo.", // SDK-only
        "avatar.cropTitle" to "Recortar imagem", // SDK-only
        "booking.a11y.earlier" to "Mais cedo",
        "booking.a11y.later" to "Mais tarde",
        "booking.a11y.nextDay" to "Próximo dia",
        "booking.a11y.previousDay" to "Dia anterior",
        "booking.action.cancelCall" to "Cancelar chamada",
        "booking.action.close" to "Fechar",
        "booking.action.create" to "Agendar",
        "booking.action.edit" to "Editar",
        "booking.action.join" to "Entrar",
        "booking.action.keepCall" to "Manter chamada",
        "booking.action.save" to "Salvar",
        "booking.action.schedule" to "Agendar uma chamada",
        "booking.calendar.add" to "Adicionar ao calendário",
        "booking.calendar.google" to "Google Agenda",
        "booking.calendar.ics" to "Arquivo .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Você pode entrar a partir das {time}",
        "booking.card.starts" to "{date} às {time}",
        "booking.confirm.cancelMessage" to "Todos no chat verão a chamada como cancelada.",
        "booking.confirm.cancelTitle" to "Cancelar esta chamada?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Termine primeiro a chamada atual",
        "booking.error.callsOff" to "As chamadas estão desativadas",
        "booking.error.cancel" to "Não foi possível cancelar a chamada",
        "booking.error.cancelled" to "Esta chamada foi cancelada",
        "booking.error.failed" to "Não foi possível carregar a chamada. Tente novamente.",
        "booking.error.joinFailed" to "Não foi possível iniciar a chamada",
        "booking.error.notFound" to "Chamada não encontrada",
        "booking.error.notMember" to "Você não é membro deste chat",
        "booking.error.openLink" to "Não foi possível abrir o link",
        "booking.error.pastTime" to "Escolha um horário futuro",
        "booking.error.save" to "Não foi possível salvar a chamada",
        "booking.field.date" to "Data",
        "booking.field.duration" to "Duração",
        "booking.field.kind" to "Tipo",
        "booking.field.notes" to "Notas",
        "booking.field.notesPlaceholder" to "Opcional",
        "booking.field.time" to "Hora",
        "booking.field.title" to "Título",
        "booking.prejoin.hint" to "A chamada só começa quando você tocar em Entrar.",
        "booking.prejoin.joinFrom" to "Você poderá entrar às {time}",
        "booking.prejoin.title" to "Chamada agendada",
        "booking.scheduleCallLabel" to "Agendar uma chamada",
        "booking.sheet.createTitle" to "Agendar uma chamada",
        "booking.sheet.editTitle" to "Editar chamada agendada",
        "booking.state.cancelled" to "Cancelada",
        "booking.state.ended" to "Encerrada",
        "booking.state.inProgress" to "Em andamento",
        "booking.state.startingSoon" to "Começa em breve",
        "booking.state.upcoming" to "Agendada",
        "booking.state.updated" to "Atualizada",
        "booking.toast.cancelled" to "Chamada cancelada",
        "booking.toast.scheduled" to "Chamada agendada",
        "booking.toast.updated" to "Chamada atualizada",
        "call.action.accept" to "Atender",
        "call.action.cancel" to "Cancelar",
        "call.action.decline" to "Recusar",
        "call.action.dismiss" to "Fechar",
        "call.action.expand" to "Expandir chamada",
        "call.action.fillVideo" to "Esticar vídeo",
        "call.action.fitVideo" to "Mostrar vídeo inteiro",
        "call.action.hangUp" to "Desligar",
        "call.action.minimize" to "Minimizar chamada",
        "call.action.muteMic" to "Silenciar microfone",
        "call.action.speakerOff" to "Desligar o altifalante",
        "call.action.speakerOn" to "Ligar o altifalante",
        "call.action.startAudioCall" to "Iniciar chamada de áudio",
        "call.action.startCamera" to "Ligar a câmara",
        "call.action.startVideoCall" to "Iniciar videochamada",
        "call.action.stopCamera" to "Desligar a câmara",
        "call.action.swapVideo" to "Trocar vídeos",
        "call.action.switchCamera" to "Mudar de câmara",
        "call.action.unmuteMic" to "Ativar microfone",
        "call.audioCall" to "Chamada de áudio",
        "call.calling" to "A chamar...",
        "call.callingIn" to "{caller} está a ligar em {room}",
        "call.connecting" to "A ligar...",
        "call.connectingToRoom" to "A ligar à sala",
        "call.declined" to "Chamada recusada",
        "call.disabled.busy" to "Outra chamada já está em andamento", // SDK-only
        "call.disabled.noLivekit" to "Chamadas indisponíveis: serviço de vídeo não configurado", // SDK-only
        "call.disabled.roomType" to "Chamadas disponíveis apenas em conversas 1:1", // SDK-only
        "call.durationMin" to "{n} min",
        "call.durationMinSec" to "{m} min {s} s",
        "call.durationSec" to "{n} s",
        "call.error.connectFailed" to "Não foi possível ligar à chamada",
        "call.error.deviceBlocked" to "O acesso à câmara/microfone está bloqueado. Ative-o nas Definições e tente novamente.",
        "call.error.deviceGeneric" to "Não foi possível aceder à câmara ou microfone.",
        "call.error.deviceInUse" to "A sua câmara ou microfone já está a ser utilizado por outra aplicação.",
        "call.error.deviceNotFound" to "Nenhuma câmara ou microfone encontrado neste dispositivo.",
        "call.error.missingConfig" to "Chamadas indisponíveis: falta o token da chamada ou o URL do servidor.",
        "call.error.missingLivekitUrl" to "Chamadas indisponíveis: falta livekitUrl em config.videoCalls",
        "call.error.noAnswerTimeout" to "Sem resposta, a chamada expirou",
        "call.error.p2pConnect" to "Não foi possível estabelecer a chamada",
        "call.error.p2pConnectionLost" to "Ligação perdida",
        "call.error.p2pNoPeer" to "Não é possível contactar o outro participante",
        "call.error.p2pPeerMedia" to "A outra pessoa não conseguiu aceder à câmara ou ao microfone",
        "call.error.p2pSetup" to "Não foi possível preparar a chamada",
        "call.error.sdkMissing" to "Chamadas indisponíveis: os pacotes LiveKit não estão instalados nesta aplicação.",
        "call.failed" to "A chamada falhou",
        "call.groupAudioCall" to "Chamada de áudio em grupo",
        "call.groupVideoCall" to "Chamada de vídeo em grupo",
        "call.incoming" to "Chamada recebida",
        "call.incomingAudio" to "Chamada de áudio recebida",
        "call.incomingGroupAudio" to "Chamada de áudio em grupo recebida",
        "call.incomingGroupVideo" to "Chamada de vídeo em grupo recebida",
        "call.incomingNeutral" to "Chamada recebida",
        "call.incomingVideo" to "Videochamada recebida",
        "call.missed" to "Chamada perdida",
        "call.noAnswer" to "Sem resposta",
        "call.notification.cameraOff" to "Desligar câmera",
        "call.notification.cameraOn" to "Ligar câmera",
        "call.notification.mute" to "Silenciar",
        "call.notification.ongoing" to "Chamada em andamento",
        "call.notification.ongoingVideo" to "Videochamada em andamento",
        "call.notification.unmute" to "Ativar som",
        "call.outgoing" to "Chamada efetuada",
        "call.participant.default" to "Participante",
        "call.participant.micOff" to "O microfone está desativado",
        "call.participant.you" to "Você",
        "call.peerMuted" to "{name} está com o microfone desativado",
        "call.selfMuted" to "Seu microfone está desativado",
        "call.status.cameraOff" to "Câmara desligada",
        "call.status.connecting" to "A ligar...",
        "call.status.inCall" to "Em chamada",
        "call.status.participants" to "{count} participantes",
        "call.status.reconnecting" to "A religar...",
        "call.status.speaking" to "A falar: {names}",
        "call.status.waitingForOthers" to "À espera dos outros...",
        "call.status.waitingForPeer" to "À espera da outra pessoa",
        "call.title" to "Chamada",
        "call.tryAgainLater" to "Tente novamente mais tarde",
        "call.unknownCaller" to "Chamador desconhecido",
        "call.videoCall" to "Videochamada",
        "common.or" to "Ou", // SDK-only
        "connection.connecting" to "A ligar…",
        "connection.errorBody" to "Algo correu mal ao ligar ao chat.",
        "connection.errorTitle" to "Erro de ligação",
        "connection.retrying" to "Conexão perdida. Tentando novamente...",
        "connection.updating" to "A atualizar…",
        "date.today" to "Hoje",
        "date.yesterday" to "Ontem",
        "e2ee.devices.copied" to "Impressão digital copiada",
        "e2ee.devices.hint" to "Compare uma impressão digital com a exibida no dispositivo da outra pessoa. Marque como verificada somente se coincidirem.",
        "e2ee.devices.loading" to "Carregando dispositivos…",
        "e2ee.devices.none" to "Ainda não abriu uma conversa criptografada",
        "e2ee.devices.noneOwn" to "Nenhum outro dispositivo",
        "e2ee.devices.otherDevices" to "Outros dispositivos",
        "e2ee.devices.thisDevice" to "Este dispositivo",
        "e2ee.devices.title" to "Criptografia de ponta a ponta",
        "e2ee.devices.unavailable" to "A criptografia não está ativa neste dispositivo no momento",
        "e2ee.notEncrypted" to "Sem criptografia",
        "e2ee.notEncryptedHint" to "Enviado sem criptografia de ponta a ponta, porque nenhum destinatário publicou uma chave ainda.",
        "e2ee.otherDevice" to "Criptografado para outro dispositivo",
        "e2ee.roomEncrypted" to "Criptografado de ponta a ponta",
        "e2ee.sendUnavailable" to "Esta conversa é criptografada de ponta a ponta. O envio pelo aplicativo móvel ainda não está disponível.",
        "e2ee.trust.blind" to "Não verificado",
        "e2ee.trust.distrust" to "Deixar de confiar",
        "e2ee.trust.prompt" to "Dispositivo {id}",
        "e2ee.trust.reset" to "Remover a marca",
        "e2ee.trust.untrusted" to "Não confiável",
        "e2ee.trust.verified" to "Verificado",
        "e2ee.trust.verify" to "Marcar como verificado",
        "e2ee.undecryptable" to "Não foi possível descriptografar esta mensagem",
        "e2ee.unsupportedMessage" to "Mensagem criptografada. Esta versão do aplicativo ainda não consegue lê-la.",
        "error.boundary.description" to "O chat encontrou um problema inesperado. As suas mensagens estão seguras.", // SDK-only
        "error.boundary.retry" to "Tentar novamente", // SDK-only
        "error.boundary.title" to "Algo correu mal", // SDK-only
        "field.additionalDetails" to "Detalhes adicionais",
        "field.email" to "Email",
        "field.firstName" to "Nome",
        "field.lastName" to "Apelido",
        "field.password" to "Palavra-passe",
        "field.referralCode" to "O seu código de referência",
        "files.action.delete" to "Excluir", // SDK-only
        "files.action.download" to "Baixar", // SDK-only
        "files.action.loadMore" to "Carregar mais", // SDK-only
        "files.action.preview" to "Pré-visualizar", // SDK-only
        "files.action.retry" to "Tentar novamente", // SDK-only
        "files.delete.confirmMessage" to "Este arquivo será excluído permanentemente. Esta ação não pode ser desfeita.", // SDK-only
        "files.delete.confirmTitle" to "Excluir este arquivo?", // SDK-only
        "files.delete.failed" to "Falha ao excluir o arquivo", // SDK-only
        "files.empty" to "Ainda sem arquivos", // SDK-only
        "files.empty.subtitle" to "Os arquivos que você enviar aparecerão aqui.", // SDK-only
        "files.empty.title" to "Ainda não há arquivos", // SDK-only
        "files.error.title" to "Não foi possível carregar os arquivos", // SDK-only
        "files.filter.all" to "Todos", // SDK-only
        "files.filter.audio" to "Áudio", // SDK-only
        "files.filter.documents" to "Documentos", // SDK-only
        "files.filter.media" to "Mídia", // SDK-only
        "files.loading" to "Carregando arquivos...", // SDK-only
        "files.noResults" to "Nenhum arquivo corresponde à sua pesquisa", // SDK-only
        "files.noResults.moreAvailable" to "Nem todos os arquivos foram carregados, carregue mais para continuar a busca", // SDK-only
        "files.panel.title" to "Arquivos", // SDK-only
        "files.search.placeholder" to "Pesquisar arquivos...", // SDK-only
        "header.action.back" to "Voltar", // SDK-only
        "header.action.startAudioCall" to "Iniciar chamada de áudio", // SDK-only
        "header.action.startVideoCall" to "Iniciar videochamada", // SDK-only
        "header.chatMenu" to "Menu do chat", // SDK-only
        "header.logoAlt" to "Logo", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} usuários",
        "header.userCountSingular" to "{count} usuário",
        "input.placeholder" to "Escreva uma mensagem",
        "input.recording" to "Gravando…",
        "language.select" to "Selecionar idioma",
        "lastMessage.attachment" to "Anexo", // SDK-only
        "lastMessage.audio" to "Áudio", // SDK-only
        "lastMessage.file" to "Ficheiro", // SDK-only
        "lastMessage.files" to "{count} ficheiros", // SDK-only
        "lastMessage.photo" to "Foto", // SDK-only
        "lastMessage.photos" to "{count} fotos", // SDK-only
        "lastMessage.video" to "Vídeo", // SDK-only
        "lastMessage.videos" to "{count} vídeos", // SDK-only
        "lastMessage.voice" to "Mensagem de voz",
        "login.defaultAccount" to "Entrar com a conta padrão",
        "login.loadFailed" to "Erro ao carregar a conversa. Tente novamente mais tarde",
        "login.or" to "Ou",
        "media.audioPause" to "Pausar mensagem de voz",
        "media.audioPlay" to "Reproduzir mensagem de voz",
        "media.audioSpeed" to "Velocidade de reprodução",
        "media.audioUnavailable" to "Áudio indisponível",
        "media.download" to "Baixar", // SDK-only
        "media.imageUnavailable" to "Imagem indisponível", // SDK-only
        "media.imageUnavailableHint" to "Não foi possível carregar o arquivo", // SDK-only
        "media.retry" to "Tentar novamente", // SDK-only
        "media.sealedDownload" to "Baixar e descriptografar",
        "media.sealedDownloadFailed" to "Falha no download — toque para tentar novamente",
        "media.sealedDownloading" to "Descriptografando…",
        "media.sealedFile" to "Arquivo criptografado",
        "media.sealedUnavailable" to "Não foi possível abrir o anexo criptografado",
        "media.sealedUnsupported" to "Ainda não pode ser aberto nesta versão do aplicativo",
        "media.unsupported" to "Tipo de mídia não suportado",
        "media.uploadProgress" to "Enviando {percent}%", // SDK-only
        "media.uploading" to "Enviando...",
        "media.videoPlay" to "Reproduzir vídeo",
        "mention.loadingMembers" to "Carregando mais pessoas...", // SDK-only
        "mention.pickerTitle" to "Mencionar alguém", // SDK-only
        "mention.showAll" to "Mostrar todos os {count}...", // SDK-only
        "menu.logout" to "Terminar sessão",
        "menu.logoutConfirm" to "Tem a certeza de que quer terminar a sessão?",
        "menu.newChat" to "Nova conversa",
        "menu.profile" to "Perfil",
        "menu.settings" to "Definições",
        "message.blockedUser" to "Desbloqueie para ver as mensagens.",
        "message.blockedUserName" to "Usuário bloqueado",
        "message.deleted" to "Mensagem eliminada",
        "message.deletedNotice" to "Esta mensagem foi excluída",
        "message.editTitle" to "Editar mensagem",
        "message.edited" to "editado",
        "message.failedRetry" to "! Falhou — toque para tentar de novo",
        "message.mediaLostNote" to "Os arquivos foram perdidos ao recarregar a página, então esta mensagem não pode ser reenviada. Remova-a para limpar.", // SDK-only
        "message.newMessages" to "Novas mensagens",
        "message.notDelivered" to "Não enviado", // SDK-only
        "message.receipt.delivered" to "Entregue",
        "message.receipt.deliveredTo" to "Entregue para {names}",
        "message.receipt.read" to "Lida",
        "message.receipt.readBy" to "Lida por {names}",
        "message.receipt.sent" to "Enviada",
        "message.remove" to "Remover", // SDK-only
        "message.removeAriaLabel" to "Remover esta mensagem", // SDK-only
        "message.retry" to "Tentar novamente", // SDK-only
        "message.retryAriaLabel" to "Tentar enviar esta mensagem novamente",
        "message.sending" to "a enviar...",
        "modal.addMembers.title" to "Adicionar novo membro",
        "modal.addMembers.userIdPlaceholder" to "Introduza o ID do utilizador",
        "modal.block.message" to "Você não verá mais as mensagens dele e seus chats privados com essa pessoa ficarão ocultos. Os moderadores do aplicativo serão avisados para revisar o conteúdo.",
        "modal.block.title" to "Bloquear este usuário?",
        "modal.chatProfile.aboutSection" to "Sobre", // SDK-only
        "modal.chatProfile.addMembers" to "Adicionar membros",
        "modal.chatProfile.chatName" to "Nome do chat", // SDK-only
        "modal.chatProfile.chatType" to "Tipo de chat",
        "modal.chatProfile.description" to "Descrição",
        "modal.chatProfile.filesEmpty" to "Ainda não há arquivos neste chat", // SDK-only
        "modal.chatProfile.filesShowAll" to "Ver todos", // SDK-only
        "modal.chatProfile.filesShowLess" to "Mostrar menos", // SDK-only
        "modal.chatProfile.filesTitle" to "Arquivos", // SDK-only
        "modal.chatProfile.media" to "Multimédia",
        "modal.chatProfile.mediaEmpty" to "Ainda não há fotos nem vídeos",
        "modal.chatProfile.memberCountPlural" to "{count} membros",
        "modal.chatProfile.memberCountSingular" to "{count} membro",
        "modal.chatProfile.memberListUnavailable" to "Lista de membros indisponível",
        "modal.chatProfile.membersLabel" to "Membros: {count}",
        "modal.chatProfile.membersLoadingAll" to "Carregando todos os membros...",
        "modal.chatProfile.membersSection" to "Membros", // SDK-only
        "modal.chatProfile.membersShowMore" to "Mostrar mais {count}", // SDK-only
        "modal.chatProfile.membersUnavailable" to "Lista de membros indisponível",
        "modal.chatProfile.notifications" to "Notificações", // SDK-only
        "modal.chatProfile.removeMember" to "Remover deste chat?",
        "modal.chatProfile.removePhoto" to "Remover foto",
        "modal.chatProfile.searchMembers" to "Pesquisar membros", // SDK-only
        "modal.chatProfile.title" to "Perfil do chat",
        "modal.chatProfile.typeGroup" to "Grupo", // SDK-only
        "modal.chatProfile.typePrivate" to "Privado", // SDK-only
        "modal.chatProfile.typePublic" to "Público", // SDK-only
        "modal.deleteChat.title" to "Eliminar este chat?",
        "modal.deleteMessage.description" to "Tem a certeza de que quer eliminar esta mensagem?",
        "modal.deleteMessage.title" to "Eliminar mensagem",
        "modal.filePreview.close" to "Fechar", // SDK-only
        "modal.filePreview.download" to "Transferir", // SDK-only
        "modal.filePreview.fileLabel" to "Ficheiro", // SDK-only
        "modal.filePreview.imageAlt" to "Imagem partilhada", // SDK-only
        "modal.filePreview.loading" to "A carregar imagem", // SDK-only
        "modal.filePreview.nextItem" to "Próximo item", // SDK-only
        "modal.filePreview.nextPage" to "Próxima página", // SDK-only
        "modal.filePreview.openExternally" to "Abrir num novo separador", // SDK-only
        "modal.filePreview.pdfPages" to "Páginas do PDF", // SDK-only
        "modal.filePreview.pdfUnavailable" to "Este PDF não pode ser apresentado aqui. Ainda pode abri-lo ou transferi-lo.", // SDK-only
        "modal.filePreview.position" to "{current} de {total}", // SDK-only
        "modal.filePreview.previousItem" to "Item anterior", // SDK-only
        "modal.filePreview.previousPage" to "Página anterior", // SDK-only
        "modal.filePreview.resetZoom" to "Repor o zoom", // SDK-only
        "modal.filePreview.retry" to "Tentar novamente", // SDK-only
        "modal.filePreview.showItem" to "Mostrar item {current} de {total}", // SDK-only
        "modal.filePreview.thumbnails" to "Miniaturas", // SDK-only
        "modal.filePreview.title" to "Pré-visualização do ficheiro",
        "modal.filePreview.unavailable" to "Este ficheiro não está disponível", // SDK-only
        "modal.filePreview.unsupported" to "Não é possível abrir o documento carregado. O formato do ficheiro não é suportado pelo sistema. Carregue um ficheiro num formato compatível. Ainda pode transferir este ficheiro.", // SDK-only
        "modal.filePreview.zoomIn" to "Ampliar", // SDK-only
        "modal.filePreview.zoomOut" to "Reduzir", // SDK-only
        "modal.leaveChat.description" to "Tem a certeza de que quer sair deste chat?",
        "modal.leaveChat.descriptionNamed" to "Tem a certeza de que quer sair de {name}?",
        "modal.leaveChat.title" to "Sair do chat",
        "modal.newChat.chatTypePlaceholder" to "Selecione o tipo de chat",
        "modal.newChat.createButton" to "Criar conversa",
        "modal.newChat.descriptionPlaceholder" to "Descrição (opcional)",
        "modal.newChat.nameTooShort" to "O nome deve ter pelo menos 3 caracteres.",
        "modal.newChat.roomNamePlaceholder" to "Nome da sala",
        "modal.newChat.selectUsersTitle" to "Selecione utilizadores para adicionar ao chat",
        "modal.newChat.title" to "Criar novo chat",
        "modal.newChat.typePrivate" to "Privado", // SDK-only
        "modal.newChat.typePublic" to "Público", // SDK-only
        "modal.profile.about" to "Sobre",
        "modal.profile.actions" to "Ações", // SDK-only
        "modal.profile.documents" to "Documentos",
        "modal.profile.language" to "Idioma",
        "modal.profile.languageHint" to "Idioma usado nos textos e na tradução das mensagens", // SDK-only
        "modal.profile.media" to "Multimédia",
        "modal.profile.noDescription" to "Sem descrição",
        "modal.profile.noFiles" to "Ainda não há nada aqui",
        "modal.profile.preferences" to "Preferências", // SDK-only
        "modal.profile.title" to "Perfil",
        "modal.qr.hint" to "Leia este código ou partilhe a ligação para abrir este chat.", // SDK-only
        "modal.qr.title" to "Código QR", // SDK-only
        "modal.report.chatTitle" to "Denunciar chat",
        "modal.report.messageTitle" to "Denunciar mensagem",
        "modal.report.otherDetails" to "Indique detalhes adicionais relevantes para a sua denúncia.",
        "modal.selectUsers.empty" to "Nenhum utilizador encontrado", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "Pesquisar utilizadores...",
        "modal.selectUsers.title" to "Selecionar utilizadores (máx. 20)",
        "notification.attachments" to "{count} anexos", // SDK-only
        "notification.audio" to "Mensagem de voz", // SDK-only
        "notification.file" to "Arquivo", // SDK-only
        "notification.newMessage" to "Nova mensagem", // SDK-only
        "notification.photo" to "Foto", // SDK-only
        "notification.photos" to "{count} fotos", // SDK-only
        "notification.saved" to "Guardado",
        "notification.senderFallback" to "Nova mensagem",
        "notification.video" to "Vídeo", // SDK-only
        "peer.suspended.badge" to "Suspensa", // SDK-only
        "peer.suspended.notDelivered" to "Não enviado: esta conta está suspensa", // SDK-only
        "peer.suspended.notice" to "Esta conta está suspensa. Você não pode enviar mensagens nem ligar para ela.", // SDK-only
        "permission.camera" to "É necessária permissão da câmara para tirar fotos e vídeos.",
        "permission.deniedTitle" to "Permissão negada",
        "permission.gallery" to "É necessária permissão da galeria para selecionar fotos e vídeos.",
        "permission.microphone" to "É necessária permissão do microfone para gravar mensagens de voz.",
        "permission.photoLibrary" to "É necessária permissão de acesso à biblioteca de fotos para selecionar imagens.",
        "permission.requiredTitle" to "Permissão necessária",
        "permission.saveFile" to "É necessária permissão de armazenamento para guardar o ficheiro.",
        "permission.saveToGallery" to "É necessária permissão de armazenamento para guardar ficheiros na galeria.",
        "presence.offline" to "offline",
        "presence.online" to "online",
        "presence.onlineCount" to "{count} online",
        "preview.document" to "Documento",
        "preview.documentHint" to "Não foi possível exibir a prévia. Toque no ícone de salvar acima para baixar o arquivo.",
        "preview.pdfFailed" to "Não foi possível carregar o PDF:",
        "preview.unknownType" to "tipo desconhecido",
        "preview.unsupportedHint" to "Este formato de arquivo não pode ser visualizado aqui. Toque no ícone de salvar acima para baixá-lo.",
        "publicChats.empty" to "Nenhuma conversa pública para mostrar",
        "publicChats.emptyFilterMore" to "Nenhuma correspondência entre as conversas carregadas. Mostre mais para continuar.",
        "publicChats.error" to "Não foi possível carregar as conversas públicas.",
        "publicChats.filter" to "Filtrar conversas",
        "publicChats.join" to "Entrar",
        "publicChats.loading" to "Carregando conversas...",
        "publicChats.open" to "Abrir",
        "publicChats.title" to "Descobrir conversas",
        "reaction.aria.mine" to "{emoji} {count}, você reagiu", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "Mostrar mais {count} reações", // SDK-only
        "reaction.tooltip.one" to "{name} reagiu com {emoji}", // SDK-only
        "reaction.tooltip.other" to "{first}, {second} e mais {count} reagiu com {emoji}", // SDK-only
        "reaction.tooltip.others" to "{first}, {second} e mais {count} reagiram com {emoji}", // SDK-only
        "reaction.tooltip.two" to "{first} e {second} reagiram com {emoji}", // SDK-only
        "report.category.childAbuse" to "Abuso infantil",
        "report.category.illegalDrugs" to "Drogas ilegais",
        "report.category.other" to "Outro",
        "report.category.personalDetails" to "Dados pessoais",
        "report.category.pornography" to "Pornografia",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Violência",
        "room.choose.hint" to "Escolha uma conversa para começar a escrever.",
        "room.choose.title" to "Inicie uma conversa",
        "room.created" to "Sala criada",
        "room.empty" to "Este chat está vazio",
        "room.empty.hint" to "Seja o primeiro a escrever.",
        "roomList.title" to "Conversas",
        "rooms.empty" to "Nenhum chat ainda", // SDK-only
        "rooms.noResults" to "Nenhum chat encontrado", // SDK-only
        "scheduledCall.action.cancel" to "Cancelar chamada", // SDK-only
        "scheduledCall.action.edit" to "Editar", // SDK-only
        "scheduledCall.action.join" to "Entrar", // SDK-only
        "scheduledCall.action.joinCall" to "Entrar na chamada", // SDK-only
        "scheduledCall.action.schedule" to "Agendar chamada", // SDK-only
        "scheduledCall.calendar.add" to "Adicionar ao calendário", // SDK-only
        "scheduledCall.calendar.google" to "Google Agenda", // SDK-only
        "scheduledCall.calendar.ics" to "Baixar .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Cancelar chamada", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Todos na conversa serão avisados do cancelamento.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Manter chamada", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Cancelar esta chamada?", // SDK-only
        "scheduledCall.default.title" to "Chamada", // SDK-only
        "scheduledCall.duration.hour" to "{n} h", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} h {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "Esta chamada foi cancelada.", // SDK-only
        "scheduledCall.error.forbidden" to "Somente quem agendou a chamada ou o proprietário da conversa pode alterá-la.", // SDK-only
        "scheduledCall.error.network" to "Não foi possível abrir a chamada. Tente novamente.", // SDK-only
        "scheduledCall.error.notFound" to "Chamada não encontrada.", // SDK-only
        "scheduledCall.error.notMember" to "Você não é membro desta conversa.", // SDK-only
        "scheduledCall.form.date" to "Data", // SDK-only
        "scheduledCall.form.description" to "Descrição (opcional)", // SDK-only
        "scheduledCall.form.duration" to "Duração", // SDK-only
        "scheduledCall.form.error.description" to "A descrição é muito longa.", // SDK-only
        "scheduledCall.form.error.duration" to "Escolha uma duração entre 5 minutos e 8 horas.", // SDK-only
        "scheduledCall.form.error.save" to "Não foi possível salvar a chamada. Tente novamente.", // SDK-only
        "scheduledCall.form.error.start" to "Escolha uma data e hora válidas.", // SDK-only
        "scheduledCall.form.error.startPast" to "Escolha um horário no futuro.", // SDK-only
        "scheduledCall.form.error.title" to "O título é muito longo.", // SDK-only
        "scheduledCall.form.submitCreate" to "Agendar", // SDK-only
        "scheduledCall.form.submitEdit" to "Salvar alterações", // SDK-only
        "scheduledCall.form.time" to "Hora", // SDK-only
        "scheduledCall.form.timezone" to "Seu fuso horário: {tz}", // SDK-only
        "scheduledCall.form.title" to "Título", // SDK-only
        "scheduledCall.form.titleCreate" to "Agendar uma chamada", // SDK-only
        "scheduledCall.form.titleEdit" to "Editar chamada agendada", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Chamada", // SDK-only
        "scheduledCall.form.type" to "Tipo de chamada", // SDK-only
        "scheduledCall.joinOpensAt" to "Você pode entrar a partir das {time}", // SDK-only
        "scheduledCall.kind.audio" to "Chamada de áudio", // SDK-only
        "scheduledCall.kind.video" to "Chamada de vídeo", // SDK-only
        "scheduledCall.prejoin.busy" to "Já existe outra chamada em andamento.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Esta chamada foi cancelada.", // SDK-only
        "scheduledCall.prejoin.chat" to "Em {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Esta chamada foi encerrada.", // SDK-only
        "scheduledCall.prejoin.hint" to "Nada é compartilhado até você tocar em Entrar.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Você pode entrar a partir das {time}.", // SDK-only
        "scheduledCall.prejoin.title" to "Chamada agendada", // SDK-only
        "scheduledCall.prejoin.unavailable" to "As chamadas não estão disponíveis nesta conversa.", // SDK-only
        "scheduledCall.status.cancelled" to "Cancelada", // SDK-only
        "scheduledCall.status.ended" to "Encerrada", // SDK-only
        "scheduledCall.status.open" to "Aberta para entrar", // SDK-only
        "scheduledCall.status.updated" to "Atualizada", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Não foi possível cancelar a chamada.", // SDK-only
        "scheduledCall.toast.cancelled" to "Chamada cancelada", // SDK-only
        "scheduledCall.toast.scheduled" to "Chamada agendada", // SDK-only
        "scheduledCall.toast.updated" to "Chamada atualizada", // SDK-only
        "search.clear" to "Limpar pesquisa",
        "search.members" to "Pesquisar membros",
        "search.messages.archivedNote" to "Esta mensagem é anterior ao histórico disponível nesta conversa, por isso não pode ser exibida no lugar.",
        "search.messages.archivedTitle" to "Mensagem antiga",
        "search.messages.chat" to "Conversa",
        "search.messages.count" to "{count} encontradas",
        "search.messages.dateOrder" to "A data inicial é posterior à data final.",
        "search.messages.empty" to "Nenhuma mensagem encontrada",
        "search.messages.error" to "A pesquisa falhou.",
        "search.messages.filterClear" to "Remover filtro",
        "search.messages.filterClearAll" to "Limpar filtros",
        "search.messages.filterSender" to "De",
        "search.messages.filterSenderPlaceholder" to "Nome do remetente",
        "search.messages.filterSince" to "Desde",
        "search.messages.filterUntil" to "Até",
        "search.messages.filters" to "Filtros",
        "search.messages.hint" to "Digite para pesquisar o histórico",
        "search.messages.loadMore" to "Mostrar mais",
        "search.messages.notFound" to "Essa mensagem é antiga demais para ser carregada.",
        "search.messages.placeholderAll" to "Pesquisar em todas as conversas",
        "search.messages.placeholderChat" to "Pesquisar nesta conversa",
        "search.messages.retry" to "Tentar novamente",
        "search.messages.scope" to "Onde pesquisar",
        "search.messages.scopeAll" to "Todas",
        "search.messages.scopeChat" to "Esta conversa",
        "search.messages.searching" to "Pesquisando...",
        "search.messages.someone" to "Alguém",
        "search.messages.title" to "Pesquisar mensagens",
        "search.messages.tooShort" to "Digite pelo menos {count} caracteres",
        "search.messages.you" to "Você",
        "search.noResults" to "Ninguém encontrado",
        "search.placeholder" to "Pesquisar...",
        "select.noOptions" to "Nenhuma opcao encontrada", // SDK-only
        "session.expiredBody" to "O seu início de sessão já não é válido. Inicie sessão de novo para continuar.",
        "session.expiredTitle" to "Sessão expirada",
        "settings.appearance.dark" to "Escuro",
        "settings.appearance.light" to "Claro",
        "settings.appearance.system" to "Sistema",
        "settings.appearance.title" to "Aparência",
        "settings.blockedUsers.description" to "Os utilizadores que bloqueou não lhe podem enviar mensagens nem ver quando está online.",
        "settings.blockedUsers.emptyState" to "Ainda não bloqueou ninguém.",
        "settings.blockedUsers.hint" to "Usuários bloqueados não podem falar com você em chats privados, e as mensagens deles nos grupos ficam ocultas.",
        "settings.blockedUsers.label" to "Utilizadores bloqueados",
        "settings.blockedUsers.loadFailed" to "Não foi possível carregar os usuários bloqueados.",
        "settings.blockedUsers.title" to "Utilizadores bloqueados",
        "settings.documentShares.currentShares" to "Partilhas de documentos atuais",
        "settings.documentShares.description" to "Abaixo estão as suas ligações de partilha de documentos ativas. Pode partilhá-las ou eliminá-las.",
        "settings.documentShares.emptyState" to "Ainda não há partilhas, ou pode adicioná-las clicando no botão \"Adicionar nova partilha\"",
        "settings.documentShares.title" to "Partilhas de documentos",
        "settings.export.failed" to "Não foi possível exportar seus dados. Tente novamente.", // SDK-only
        "settings.export.saved" to "Seus dados foram salvos.", // SDK-only
        "settings.language.app" to "Idioma do aplicativo",
        "settings.language.appHint" to "O idioma da interface.",
        "settings.language.appTitle" to "Idioma da interface", // SDK-only
        "settings.language.chat" to "Idioma do chat",
        "settings.language.chatHint" to "As mensagens são traduzidas para este idioma.",
        "settings.language.chatTitle" to "Traduzir mensagens para", // SDK-only
        "settings.logout.confirmMessage" to "Você precisará entrar novamente para usar o chat neste dispositivo.", // SDK-only
        "settings.logout.confirmTitle" to "Sair?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Isso exclui sua conta permanentemente e encerra sua sessão. Não é possível desfazer.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "A sua conta e os seus dados serão eliminados permanentemente. Não é possível anular.",
        "settings.manageData.deleteConfirmTitle" to "Eliminar a sua conta?",
        "settings.manageData.deleteDescription" to "Use isto apenas se quiser eliminar permanentemente a sua conta e os seus dados do nosso sistema.",
        "settings.manageData.deleteDisclosure" to "Devido à natureza imutável da tecnologia de registo distribuído, os nós da rede operados pela comunidade podem manter transações históricas geradas pela sua conta; no entanto, as suas informações de identificação pessoal, como nome, email e armazenamento chave-valor, serão removidas. Todos os seus ativos digitais serão perdidos.",
        "settings.manageData.deleteFailed" to "Não foi possível eliminar a sua conta. Tente novamente mais tarde.",
        "settings.manageData.deleteLabel" to "Eliminar a sua conta",
        "settings.manageData.deleting" to "Excluindo...", // SDK-only
        "settings.manageData.downloadDescription" to "Os dados são seus. Toque no botão abaixo para transferir uma cópia dos seus dados",
        "settings.manageData.downloadFailed" to "Não foi possível transferir os seus dados. Tente novamente mais tarde.",
        "settings.manageData.downloadLabel" to "Transferir os seus dados",
        "settings.manageData.rowHint" to "Baixe uma cópia dos seus dados ou exclua sua conta", // SDK-only
        "settings.manageData.section.export" to "Seus dados", // SDK-only
        "settings.manageData.title" to "Gerir dados",
        "settings.menu.title" to "Definições",
        "settings.notifications.push" to "Notificações push",
        "settings.notifications.pushHint" to "Novas mensagens e chamadas acordam este dispositivo mesmo com o aplicativo fechado.",
        "settings.notifications.pushHintNoCalls" to "Novas mensagens acordam este dispositivo mesmo com o aplicativo fechado.",
        "settings.notifications.title" to "Notificações",
        "settings.password.again" to "Repetir a nova senha",
        "settings.password.changed" to "Senha alterada",
        "settings.password.confirm" to "Confirmar nova senha", // SDK-only
        "settings.password.current" to "Senha atual",
        "settings.password.failed" to "Não foi possível alterar a senha",
        "settings.password.hint" to "Use a nova senha na próxima vez que entrar.",
        "settings.password.mismatch" to "As senhas não coincidem",
        "settings.password.new" to "Nova senha",
        "settings.password.sameAsCurrent" to "Deve ser diferente da senha atual",
        "settings.password.saved" to "Senha alterada.", // SDK-only
        "settings.password.submit" to "Alterar senha",
        "settings.password.title" to "Alterar senha",
        "settings.password.tooShort" to "Pelo menos {min} caracteres",
        "settings.password.wrongCurrent" to "A senha atual não está correta",
        "settings.profileShares.currentShares" to "Partilhas de perfil atuais",
        "settings.profileShares.description" to "Abaixo estão as suas ligações de partilha de perfil ativas. Pode partilhá-las ou eliminá-las.",
        "settings.profileShares.title" to "Partilhas de perfil",
        "settings.referrals.enterReferralCode" to "Ou introduza o seu código de referência para ganhar moedas",
        "settings.referrals.giftPart1" to "Ofereça 25 aos amigos",
        "settings.referrals.giftPart2" to "e receba 25",
        "settings.referrals.giftPart3" to "Envie um convite aos amigos com o seu código de convite pessoal.",
        "settings.referrals.title" to "Referências",
        "settings.referrals.yourCode" to "O seu código de convite",
        "settings.section.privacy" to "Privacidade e dados", // SDK-only
        "settings.shares.listOfShares" to "Lista de partilhas",
        "settings.visibility.documentsLabel" to "Visibilidade dos documentos",
        "settings.visibility.full" to "Total (predefinição)",
        "settings.visibility.fullDescription" to "Mostrar todos os documentos a quem pode ver o seu perfil.",
        "settings.visibility.individual" to "Individual",
        "settings.visibility.individualDescription" to "Tem de partilhar cada documento individualmente antes que outros o possam ver.",
        "settings.visibility.open" to "Aberto (predefinição)",
        "settings.visibility.openDescription" to "O seu perfil pode ser visto por qualquer pessoa que siga a ligação do seu perfil ou o código QR.",
        "settings.visibility.profileLabel" to "Visibilidade do perfil",
        "settings.visibility.restricted" to "Restrito",
        "settings.visibility.restrictedDescription" to "Só os utilizadores com a sua permissão ou com uma ligação segura temporária podem ver o seu perfil.",
        "settings.visibility.rowHint" to "Escolha quem pode ver seu perfil e seus documentos", // SDK-only
        "settings.visibility.title" to "Visibilidade",
        "sort.name" to "Nome",
        "sort.surname" to "Apelido",
        "status.banned" to "banido",
        "status.connecting" to "A ligar…",
        "status.noInternet" to "Sem ligação à internet",
        "tabs.chats" to "Conversas", // SDK-only
        "tabs.files" to "Arquivos", // SDK-only
        "tabs.label" to "Seções da barra lateral", // SDK-only
        "thread.alsoSendTo" to "Enviar também para",
        "thread.title" to "Tópico",
        "toast.blockFailed" to "Falha ao bloquear este usuário.",
        "toast.blockedSuccess" to "Usuário bloqueado. Você pode desbloqueá-lo em Configurações → Usuários bloqueados.",
        "toast.chatDeletedSuccess" to "Chat eliminado com sucesso",
        "toast.chatInfoUpdated" to "Detalhes do chat atualizados.", // SDK-only
        "toast.copied" to "Copiado para a área de transferência!",
        "toast.copyFailed" to "Falha ao copiar",
        "toast.couldNotOpenPrivateChat" to "Não foi possível abrir o novo chat privado",
        "toast.couldNotResolveRecipient" to "Não foi possível identificar o destinatário",
        "toast.error" to "Erro",
        "toast.failedToAddUser" to "Falha ao adicionar o utilizador.",
        "toast.failedToCreateCall" to "Falha ao criar a chamada",
        "toast.failedToCreatePrivateChat" to "Falha ao criar o chat privado",
        "toast.failedToCreateRoom" to "Falha ao criar a sala",
        "toast.failedToDeleteChat" to "Falha ao eliminar o chat",
        "toast.failedToDeleteUser" to "Falha ao eliminar o utilizador.",
        "toast.failedToUpdateChat" to "Não foi possível atualizar o chat. Tente novamente.", // SDK-only
        "toast.failedToUploadImage" to "Falha ao carregar a imagem",
        "toast.invalidCredentials" to "Credenciais inválidas",
        "toast.leaveFailed" to "Não foi possível sair deste chat",
        "toast.loginErrorMessage" to "Ocorreu um erro ao iniciar sessão",
        "toast.loginErrorTitle" to "Erro ao iniciar sessão",
        "toast.loginFailedTitle" to "Falha ao iniciar sessão",
        "toast.loginSuccessfulTitle" to "Sessão iniciada",
        "toast.muteFailed" to "Could not update notifications for this chat",
        "toast.reportAlreadySent" to "Você já denunciou este chat. Nossos moderadores vão analisá-lo.",
        "toast.reportFailed" to "Não foi possível enviar a denúncia. Tente novamente.",
        "toast.reportSent" to "Denúncia enviada. Obrigado.",
        "toast.roomCreatedSuccess" to "Sala criada com sucesso!",
        "toast.roomCreating" to "A sala está a ser criada...",
        "toast.roomCreationTitle" to "Criação de sala",
        "toast.roomImageUpdated" to "Imagem da sala atualizada com sucesso",
        "toast.saveFailed" to "Não foi possível guardar o ficheiro.",
        "toast.saveFailedNamed" to "Não foi possível guardar o ficheiro: {name}",
        "toast.saveSuccessful" to "Guardado com sucesso",
        "toast.success" to "Sucesso!",
        "toast.successTitle" to "Sucesso",
        "toast.unblockFailed" to "Falha ao desbloquear este usuário.",
        "toast.unmuteFailed" to "Falha ao ativar as notificações desta conversa.", // SDK-only
        "toast.userAddedToRoom" to "{userName} foi adicionado à sala.",
        "toast.userRemovedFromRoom" to "{userId} foi removido da sala.",
        "toast.usersAddedSuccess" to "Utilizadores adicionados com sucesso!",
        "toast.welcomeBack" to "Bem-vindo de volta!",
        "translation.enableToggleDisclaimer" to "Se as traduções não estavam ativadas, apenas as novas mensagens enviadas a partir de agora serão traduzidas.",
        "translation.enableToggleLabel" to "Traduzir minhas mensagens",
        "translation.failed" to "Não foi possível traduzir",
        "translation.machineNotice" to "Tradução automática · pode conter erros",
        "translation.modeAuto" to "Automático",
        "translation.modeLabel" to "Exibição de traduções",
        "translation.modeManual" to "Manual",
        "translation.translating" to "A traduzir…",
        "ts.age.cancel" to "Cancelar", // SDK-only
        "ts.age.confirm" to "Confirmar", // SDK-only
        "ts.age.dateOfBirth" to "Data de nascimento", // SDK-only
        "ts.age.description" to "Algum conteúdo só é mostrado a adultos. Introduza a sua data de nascimento para continuar. Apenas o ano de nascimento é guardado.", // SDK-only
        "ts.age.error" to "Não foi possível guardar a sua data de nascimento. Tente novamente.", // SDK-only
        "ts.age.invalid" to "Introduza uma data de nascimento válida.", // SDK-only
        "ts.age.locked" to "A sua idade já está definida e não pode ser alterada aqui. Contacte um administrador.", // SDK-only
        "ts.age.title" to "Confirme a sua idade", // SDK-only
        "ts.media.removed" to "Removido pelos moderadores", // SDK-only
        "ts.message.blurred" to "Oculto: pode ser ofensivo. Toque para ver", // SDK-only
        "ts.message.blurredPersonal" to "Oculto: pode conter informações pessoais ou de saúde. Toque para ver", // SDK-only
        "ts.message.blurredPersonalShort" to "Oculto: pode conter informações pessoais ou de saúde", // SDK-only
        "ts.message.blurredShort" to "Oculto: pode ser ofensivo", // SDK-only
        "ts.message.hidden" to "Mensagem ocultada pelos moderadores", // SDK-only
        "ts.sensitive.checking" to "A verificar...", // SDK-only
        "ts.sensitive.hide" to "Ocultar", // SDK-only
        "ts.sensitive.hideAgain" to "Desfocar este conteúdo novamente", // SDK-only
        "ts.sensitive.overlay" to "Conteúdo sensível. Toque para ver", // SDK-only
        "ts.sensitive.unavailable" to "Este conteúdo não está disponível para a sua conta.", // SDK-only
        "ts.upload.blocked" to "Este ficheiro não pode ser enviado porque pode conter conteúdo explícito.", // SDK-only
        "ts.upload.blockedTitle" to "Ficheiro não enviado", // SDK-only
        "user.suspendedAccount" to "Conta suspensa", // SDK-only
        "user.unknown" to "Utilizador desconhecido",
        "validation.invalidEmail" to "Formato de email inválido",
        "validation.passwordTooShort" to "A palavra-passe deve ter pelo menos 6 caracteres",
        "validation.wrongCredentials" to "Dados incorretos. Tente novamente",
        "video.cantPlay" to "Não é possível reproduzir este vídeo",
        "video.cantPlayHint" to "Toque no ícone de guardar acima para o transferir.",
    )

    private fun haitianCreole(): Map<String, String> = mapOf(
        "account.archived.description" to "Kont sa a pa aktif ankò.", // SDK-only
        "account.archived.title" to "Kont pa disponib", // SDK-only
        "account.blocked.signOut" to "Dekonekte", // SDK-only
        "account.suspended.description" to "Kont sa a sispann.", // SDK-only
        "account.suspended.descriptionUntil" to "Kont sa a sispann jiska {date}.", // SDK-only
        "account.suspended.messageLabel" to "Mesaj administratè a", // SDK-only
        "account.suspended.reason.child_safety" to "Sekirite timoun", // SDK-only
        "account.suspended.reason.other" to "Lòt", // SDK-only
        "account.suspended.reason.security" to "Rezon sekirite", // SDK-only
        "account.suspended.reason.spam" to "Spam oswa abi", // SDK-only
        "account.suspended.reason.terms_violation" to "Vyolasyon Kondisyon Itilizasyon yo", // SDK-only
        "account.suspended.reasonLabel" to "Rezon", // SDK-only
        "account.suspended.supportLabel" to "Kontakte sipò", // SDK-only
        "account.suspended.title" to "Kont sispann", // SDK-only
        "action.account" to "Kont",
        "action.add" to "Ajoute",
        "action.addMembers" to "Ajoute manm",
        "action.addMoreUsers" to "Ajoute plis itilizatè",
        "action.addNewShare" to "Ajoute yon nouvo pataj",
        "action.addPhoto" to "Ajoute foto", // SDK-only
        "action.addUsers" to "Ajoute itilizatè",
        "action.addUsersCount" to "Ajoute itilizatè ({count} chwazi)", // SDK-only
        "action.appointAsAdmin" to "Nonmen kòm administratè",
        "action.attachFile" to "Tache yon fichye", // SDK-only
        "action.audioCall" to "Apèl odyo",
        "action.back" to "Tounen",
        "action.backToCreation" to "Retounen nan kreyasyon",
        "action.block" to "Bloke itilizatè",
        "action.call" to "Rele",
        "action.cancel" to "Anile",
        "action.changePhoto" to "Chanje foto", // SDK-only
        "action.close" to "Fèmen",
        "action.copyLink" to "Kopye lyen an", // SDK-only
        "action.copyUserId" to "Kopye ID itilizatè a",
        "action.create" to "Kreye",
        "action.delete" to "Efase",
        "action.deleteAndLeave" to "Efase epi kite",
        "action.deleteChat" to "Efase chat la",
        "action.deleteMyAccount" to "Efase kont mwen",
        "action.edit" to "Modifye",
        "action.editProfile" to "Modifye pwofil", // SDK-only
        "action.emoji" to "Mete yon emoji", // SDK-only
        "action.encryptedMessage" to "Mesaj chifre",
        "action.jumpToLatest" to "Ale nan dènye mesaj yo",
        "action.leave" to "Kite",
        "action.logOut" to "Dekonekte",
        "action.message" to "Mesaj",
        "action.moreOptions" to "Plis opsyon",
        "action.mute" to "Mete an silans",
        "action.muted" to "Muted",
        "action.newChat" to "Nouvo chat",
        "action.no" to "Non",
        "action.openChatList" to "Louvri lis chat yo", // SDK-only
        "action.openSettings" to "Louvri Paramèt yo",
        "action.removePhoto" to "Retire foto", // SDK-only
        "action.reply" to "Reponn",
        "action.report" to "Rapòte",
        "action.retry" to "Eseye ankò",
        "action.save" to "Anrejistre",
        "action.scrollToBottom" to "Desann nan ba a", // SDK-only
        "action.search" to "Chèche",
        "action.send" to "Voye",
        "action.sendRecording" to "Voye mesaj vokal la", // SDK-only
        "action.share" to "Pataje",
        "action.showOriginal" to "Montre orijinal la",
        "action.showQr" to "Montre kòd QR", // SDK-only
        "action.startRecording" to "Anrejistre yon mesaj vokal", // SDK-only
        "action.stopRecording" to "Anile anrejistreman an", // SDK-only
        "action.submit" to "Soumèt",
        "action.translate" to "Tradui",
        "action.unban" to "Retire Ban",
        "action.unblock" to "Debloke",
        "action.unmute" to "Retire silans",
        "action.unmuted" to "Unmuted",
        "action.videoCall" to "Apèl videyo",
        "action.yes" to "Wi",
        "attach.photosAndVideos" to "Foto ak videyo",
        "attach.takePhoto" to "Pran yon foto",
        "attach.uploadFile" to "Telechaje yon fichye",
        "attach.viewLibrary" to "Wè bibliyotèk la",
        "attachment.count" to "{count} pyès jwenn",
        "attachment.dropHint" to "Lage fichye yo isit la pou tache yo", // SDK-only
        "attachment.hiddenFailed" to "{count} echwe, tape pou re-eseye", // SDK-only
        "attachment.limit" to "Ou ka mete jiska {count} fichye nan yon mesaj",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} lòt fichye ankò",
        "attachment.next" to "Fichye ki vini an",
        "attachment.position" to "{index} sou {total}",
        "attachment.previous" to "Fichye anvan an",
        "attachment.remove" to "Retire fichye a",
        "attachment.retryUpload" to "Eseye ankò",
        "attachment.tooLarge" to "\"{name}\" depase limit {max} la",
        "attachment.uploadFailed" to "Telechajman an echwe",
        "auth.anonymousLoginMessage" to "Ou konekte anonim!",
        "auth.anonymousTextOnly" to "Ou ka voye sèlman mesaj tèks",
        "auth.loginAnonymously" to "Konekte anonim",
        "auth.loginButton" to "Konekte nan Ethora Chat",
        "auth.loginWithGoogle" to "Konekte ak Google",
        "auth.noAccount" to "Ou pa gen yon kont?",
        "auth.orDelimiter" to "oswa",
        "auth.signUp" to "Enskri nan Ethora",
        "avatar.altGeneric" to "Avata", // SDK-only
        "avatar.altWithName" to "Avata {name}", // SDK-only
        "avatar.cropError" to "Nou pa t kapab rekòte imaj la. Eseye yon lòt fichye.", // SDK-only
        "avatar.cropTitle" to "Rekòte imaj", // SDK-only
        "booking.a11y.earlier" to "Pi bonè",
        "booking.a11y.later" to "Pi ta",
        "booking.a11y.nextDay" to "Jou apre",
        "booking.a11y.previousDay" to "Jou anvan",
        "booking.action.cancelCall" to "Anile apèl la",
        "booking.action.close" to "Fèmen",
        "booking.action.create" to "Pwograme",
        "booking.action.edit" to "Modifye",
        "booking.action.join" to "Antre",
        "booking.action.keepCall" to "Kenbe apèl la",
        "booking.action.save" to "Anrejistre",
        "booking.action.schedule" to "Pwograme yon apèl",
        "booking.calendar.add" to "Ajoute nan kalandriye",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "Fichye .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Ou ka antre depi {time}",
        "booking.card.starts" to "{date} a {time}",
        "booking.confirm.cancelMessage" to "Tout moun nan chat la ap wè l kòm anile.",
        "booking.confirm.cancelTitle" to "Anile apèl sa a?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Fini apèl ou genyen kounye a anvan",
        "booking.error.callsOff" to "Apèl yo dezaktive",
        "booking.error.cancel" to "Pa t kapab anile apèl la",
        "booking.error.cancelled" to "Apèl sa a te anile",
        "booking.error.failed" to "Pa t kapab chaje apèl la. Eseye ankò.",
        "booking.error.joinFailed" to "Pa t kapab kòmanse apèl la",
        "booking.error.notFound" to "Apèl la pa jwenn",
        "booking.error.notMember" to "Ou pa manm chat sa a",
        "booking.error.openLink" to "Pa t kapab louvri lyen an",
        "booking.error.pastTime" to "Chwazi yon lè nan lavni",
        "booking.error.save" to "Pa t kapab anrejistre apèl la",
        "booking.field.date" to "Dat",
        "booking.field.duration" to "Dire",
        "booking.field.kind" to "Kalite",
        "booking.field.notes" to "Nòt",
        "booking.field.notesPlaceholder" to "Opsyonèl",
        "booking.field.time" to "Lè",
        "booking.field.title" to "Tit",
        "booking.prejoin.hint" to "Apèl la kòmanse sèlman lè ou peze Antre.",
        "booking.prejoin.joinFrom" to "Ou ap ka antre a {time}",
        "booking.prejoin.title" to "Apèl pwograme",
        "booking.scheduleCallLabel" to "Pwograme yon apèl",
        "booking.sheet.createTitle" to "Pwograme yon apèl",
        "booking.sheet.editTitle" to "Modifye apèl ki pwograme a",
        "booking.state.cancelled" to "Anile",
        "booking.state.ended" to "Fini",
        "booking.state.inProgress" to "Ap dewoule",
        "booking.state.startingSoon" to "Ap kòmanse talè",
        "booking.state.upcoming" to "Pwograme",
        "booking.state.updated" to "Mizajou",
        "booking.toast.cancelled" to "Apèl anile",
        "booking.toast.scheduled" to "Apèl pwograme",
        "booking.toast.updated" to "Apèl mizajou",
        "call.action.accept" to "Aksepte",
        "call.action.cancel" to "Anile",
        "call.action.decline" to "Refize",
        "call.action.dismiss" to "Fèmen",
        "call.action.expand" to "Agrandi apèl la",
        "call.action.fillVideo" to "Lonje videyo a",
        "call.action.fitVideo" to "Montre tout videyo a",
        "call.action.hangUp" to "Rakwoche",
        "call.action.minimize" to "Diminye apèl la",
        "call.action.muteMic" to "Etenn mikwo a",
        "call.action.speakerOff" to "Etenn opalè a",
        "call.action.speakerOn" to "Limen opalè a",
        "call.action.startAudioCall" to "Kòmanse yon apèl odyo",
        "call.action.startCamera" to "Limen kamera a",
        "call.action.startVideoCall" to "Kòmanse yon apèl videyo",
        "call.action.stopCamera" to "Etenn kamera a",
        "call.action.swapVideo" to "Chanje videyo yo",
        "call.action.switchCamera" to "Chanje kamera",
        "call.action.unmuteMic" to "Limen mikwo a",
        "call.audioCall" to "Apèl odyo",
        "call.calling" to "Ap rele...",
        "call.callingIn" to "{caller} ap rele nan {room}",
        "call.connecting" to "Ap konekte...",
        "call.connectingToRoom" to "Ap konekte nan sal la",
        "call.declined" to "Apèl refize",
        "call.disabled.busy" to "Gen yon lòt apèl k ap fèt deja", // SDK-only
        "call.disabled.noLivekit" to "Apèl pa disponib: sèvis videyo a pa konfigire", // SDK-only
        "call.disabled.roomType" to "Apèl yo disponib sèlman nan chat 1:1", // SDK-only
        "call.durationMin" to "{n} minit",
        "call.durationMinSec" to "{m} minit {s} segond",
        "call.durationSec" to "{n} segond",
        "call.error.connectFailed" to "Nou pa t kapab konekte nan apèl la",
        "call.error.deviceBlocked" to "Aksè kamera/mikwofòn bloke. Otorize l nan Paramèt, epi eseye ankò.",
        "call.error.deviceGeneric" to "Nou pa t kapab jwenn aksè nan kamera oswa mikwofòn ou.",
        "call.error.deviceInUse" to "Kamera oswa mikwofòn ou deja ap itilize pa yon lòt app.",
        "call.error.deviceNotFound" to "Pa gen kamera ni mikwofòn jwenn sou aparèy sa a.",
        "call.error.missingConfig" to "Apèl pa disponib: token apèl la oswa URL sèvè a manke.",
        "call.error.missingLivekitUrl" to "Apèl pa disponib: livekitUrl manke nan config.videoCalls",
        "call.error.noAnswerTimeout" to "Pa gen repons, apèl la fini",
        "call.error.p2pConnect" to "Pa t ka konekte apèl la",
        "call.error.p2pConnectionLost" to "Koneksyon an pèdi",
        "call.error.p2pNoPeer" to "Pa ka jwenn lòt patisipan an",
        "call.error.p2pPeerMedia" to "Lòt moun nan pa t ka jwenn aksè nan kamera oswa mikwo li",
        "call.error.p2pSetup" to "Pa t ka prepare apèl la",
        "call.error.sdkMissing" to "Apèl pa disponib: pakè LiveKit yo pa enstale nan aplikasyon sa a.",
        "call.failed" to "Apèl la echwe",
        "call.groupAudioCall" to "Apèl odyo gwoup",
        "call.groupVideoCall" to "Apèl videyo gwoup",
        "call.incoming" to "Apèl antran",
        "call.incomingAudio" to "Apèl odyo antran",
        "call.incomingGroupAudio" to "Apèl odyo gwoup k ap antre",
        "call.incomingGroupVideo" to "Apèl videyo gwoup k ap antre",
        "call.incomingNeutral" to "Apèl k ap antre",
        "call.incomingVideo" to "Apèl videyo antran",
        "call.missed" to "Apèl ou rate",
        "call.noAnswer" to "Pa gen repons",
        "call.notification.cameraOff" to "Etenn kamera",
        "call.notification.cameraOn" to "Limen kamera",
        "call.notification.mute" to "Fèmen mikwo",
        "call.notification.ongoing" to "Apèl k ap fèt",
        "call.notification.ongoingVideo" to "Apèl videyo k ap fèt",
        "call.notification.unmute" to "Louvri mikwo",
        "call.outgoing" to "Apèl sòtan",
        "call.participant.default" to "Patisipan",
        "call.participant.micOff" to "Mikwo a koupe",
        "call.participant.you" to "Ou menm",
        "call.peerMuted" to "{name} koupe mikwo li",
        "call.selfMuted" to "Mikwo ou koupe",
        "call.status.cameraOff" to "Kamera a etenn",
        "call.status.connecting" to "Ap konekte...",
        "call.status.inCall" to "Nan apèl",
        "call.status.participants" to "{count} patisipan",
        "call.status.reconnecting" to "Ap rekonekte...",
        "call.status.speaking" to "Ap pale : {names}",
        "call.status.waitingForOthers" to "Ap tann lòt yo...",
        "call.status.waitingForPeer" to "Ap tann lòt moun nan",
        "call.title" to "Apèl",
        "call.tryAgainLater" to "Tanpri eseye ankò pita",
        "call.unknownCaller" to "Moun ki rele a enkoni",
        "call.videoCall" to "Apèl videyo",
        "common.or" to "Oswa", // SDK-only
        "connection.connecting" to "Ap konekte…",
        "connection.errorBody" to "Yon bagay pa mache pandan koneksyon ak chat la.",
        "connection.errorTitle" to "Erè koneksyon",
        "connection.retrying" to "Koneksyon an pèdi. N ap eseye ankò...",
        "connection.updating" to "Ap mete ajou…",
        "date.today" to "Jodi a",
        "date.yesterday" to "Yè",
        "e2ee.devices.copied" to "Anprent kopye",
        "e2ee.devices.hint" to "Konpare yon anprent ak sa ki parèt sou aparèy lòt moun nan. Make li kòm verifye sèlman si yo menm.",
        "e2ee.devices.loading" to "Ap chaje aparèy yo…",
        "e2ee.devices.none" to "Poko louvri yon chat chifre",
        "e2ee.devices.noneOwn" to "Pa gen lòt aparèy",
        "e2ee.devices.otherDevices" to "Lòt aparèy",
        "e2ee.devices.thisDevice" to "Aparèy sa a",
        "e2ee.devices.title" to "Chifraj bout-a-bout",
        "e2ee.devices.unavailable" to "Chifraj la pa aktif sou aparèy sa a kounye a",
        "e2ee.notEncrypted" to "Pa chifre",
        "e2ee.notEncryptedHint" to "Voye san chifraj bout-a-bout, paske okenn moun ki resevwa a poko pibliye yon kle.",
        "e2ee.otherDevice" to "Chifre pou yon lòt aparèy",
        "e2ee.roomEncrypted" to "Chifre bout-a-bout",
        "e2ee.sendUnavailable" to "Chat sa a chifre bout-a-bout. Voye mesaj depi aplikasyon mobil la poko disponib.",
        "e2ee.trust.blind" to "Pa verifye",
        "e2ee.trust.distrust" to "Sispann fè konfyans",
        "e2ee.trust.prompt" to "Aparèy {id}",
        "e2ee.trust.reset" to "Retire mak la",
        "e2ee.trust.untrusted" to "Pa fè konfyans",
        "e2ee.trust.verified" to "Verifye",
        "e2ee.trust.verify" to "Make kòm verifye",
        "e2ee.undecryptable" to "Nou pa t kapab dechifre mesaj sa a",
        "e2ee.unsupportedMessage" to "Mesaj chifre. Vèsyon aplikasyon sa a poko ka li li.",
        "error.boundary.description" to "Chat la jwenn yon pwoblèm inatandi. Mesaj ou yo an sekirite.", // SDK-only
        "error.boundary.retry" to "Eseye ankò", // SDK-only
        "error.boundary.title" to "Gen yon bagay ki pa mache", // SDK-only
        "field.additionalDetails" to "Detay anplis",
        "field.email" to "Imèl",
        "field.firstName" to "Prenon",
        "field.lastName" to "Siyati",
        "field.password" to "Modpas",
        "field.referralCode" to "Kòd referans ou",
        "files.action.delete" to "Efase", // SDK-only
        "files.action.download" to "Telechaje", // SDK-only
        "files.action.loadMore" to "Chaje plis", // SDK-only
        "files.action.preview" to "Apèsi", // SDK-only
        "files.action.retry" to "Eseye ankò", // SDK-only
        "files.delete.confirmMessage" to "Fichye sa a ap efase pou tout tan. Ou pa ka defèt sa.", // SDK-only
        "files.delete.confirmTitle" to "Efase fichye sa a?", // SDK-only
        "files.delete.failed" to "Echèk nan efase fichye a", // SDK-only
        "files.empty" to "Poko gen fichye", // SDK-only
        "files.empty.subtitle" to "Fichye ou telechaje yo ap parèt isit la.", // SDK-only
        "files.empty.title" to "Poko gen fichye", // SDK-only
        "files.error.title" to "Pa t kapab chaje fichye yo", // SDK-only
        "files.filter.all" to "Tout", // SDK-only
        "files.filter.audio" to "Odyo", // SDK-only
        "files.filter.documents" to "Dokiman", // SDK-only
        "files.filter.media" to "Medya", // SDK-only
        "files.loading" to "K ap chaje fichye...", // SDK-only
        "files.noResults" to "Pa gen fichye ki matche ak rechèch ou", // SDK-only
        "files.noResults.moreAvailable" to "Tout fichye yo poko chaje, chaje plis pou kontinye chèche", // SDK-only
        "files.panel.title" to "Fichye", // SDK-only
        "files.search.placeholder" to "Chèche fichye...", // SDK-only
        "header.action.back" to "Retounen", // SDK-only
        "header.action.startAudioCall" to "Kòmanse yon apèl odyo", // SDK-only
        "header.action.startVideoCall" to "Kòmanse yon apèl videyo", // SDK-only
        "header.chatMenu" to "Meni chat la", // SDK-only
        "header.logoAlt" to "Logo", // SDK-only
        "header.menu" to "Meni", // SDK-only
        "header.userCountPlural" to "{count} itilizatè",
        "header.userCountSingular" to "{count} itilizatè",
        "input.placeholder" to "Ekri yon mesaj",
        "input.recording" to "L ap anrejistre…",
        "language.select" to "Chwazi lang",
        "lastMessage.attachment" to "Pyès jwenn", // SDK-only
        "lastMessage.audio" to "Odyo", // SDK-only
        "lastMessage.file" to "Fichye", // SDK-only
        "lastMessage.files" to "{count} fichye", // SDK-only
        "lastMessage.photo" to "Foto", // SDK-only
        "lastMessage.photos" to "{count} foto", // SDK-only
        "lastMessage.video" to "Videyo", // SDK-only
        "lastMessage.videos" to "{count} videyo", // SDK-only
        "lastMessage.voice" to "Mesaj vokal",
        "login.defaultAccount" to "Antre ak kont pa defo a",
        "login.loadFailed" to "Erè pandan chat la ap chaje. Tanpri eseye ankò pita",
        "login.or" to "Oswa",
        "media.audioPause" to "Poze mesaj vokal la",
        "media.audioPlay" to "Jwe mesaj vokal la",
        "media.audioSpeed" to "Vitès lekti",
        "media.audioUnavailable" to "Odyo pa disponib",
        "media.download" to "Telechaje", // SDK-only
        "media.imageUnavailable" to "Imaj pa disponib", // SDK-only
        "media.imageUnavailableHint" to "Fichye a pa t ka chaje", // SDK-only
        "media.retry" to "Eseye ankò", // SDK-only
        "media.sealedDownload" to "Telechaje epi dechifre",
        "media.sealedDownloadFailed" to "Telechajman echwe — peze pou reeseye",
        "media.sealedDownloading" to "Ap dechifre…",
        "media.sealedFile" to "Fichye chifre",
        "media.sealedUnavailable" to "Nou pa t kapab louvri atachman chifre a",
        "media.sealedUnsupported" to "Poko ka louvri nan vèsyon aplikasyon sa a",
        "media.unsupported" to "Kalite medya sa a pa sipòte",
        "media.uploadProgress" to "Y ap voye {percent}%", // SDK-only
        "media.uploading" to "L ap voye...",
        "media.videoPlay" to "Jwe videyo a",
        "mention.loadingMembers" to "N ap chaje plis moun...", // SDK-only
        "mention.pickerTitle" to "Mansyone yon moun", // SDK-only
        "mention.showAll" to "Montre tout {count}...", // SDK-only
        "menu.logout" to "Dekonekte",
        "menu.logoutConfirm" to "Èske ou sèten ou vle dekonekte?",
        "menu.newChat" to "Nouvo chat",
        "menu.profile" to "Pwofil",
        "menu.settings" to "Paramèt",
        "message.blockedUser" to "Debloke pou wè mesaj yo.",
        "message.blockedUserName" to "Itilizatè bloke",
        "message.deleted" to "Mesaj efase",
        "message.deletedNotice" to "Mesaj sa a efase",
        "message.editTitle" to "Modifye mesaj la",
        "message.edited" to "modifye",
        "message.failedRetry" to "! Echwe — tape pou eseye ankò",
        "message.mediaLostNote" to "Fichye yo te pèdi lè paj la te rechaje, konsa mesaj sa a pa ka reeseye. Retire li pou netwaye l.", // SDK-only
        "message.newMessages" to "Nouvo mesaj yo",
        "message.notDelivered" to "Pa voye", // SDK-only
        "message.receipt.delivered" to "Livre",
        "message.receipt.deliveredTo" to "Livre a {names}",
        "message.receipt.read" to "Li",
        "message.receipt.readBy" to "Li pa {names}",
        "message.receipt.sent" to "Voye",
        "message.remove" to "Retire", // SDK-only
        "message.removeAriaLabel" to "Retire mesaj sa a", // SDK-only
        "message.retry" to "Reeseye", // SDK-only
        "message.retryAriaLabel" to "Reeseye voye mesaj sa a",
        "message.sending" to "ap voye...",
        "modal.addMembers.title" to "Ajoute yon nouvo manm",
        "modal.addMembers.userIdPlaceholder" to "Antre ID itilizatè a",
        "modal.block.message" to "Ou p ap wè mesaj li yo ankò, epi chat prive ou genyen avè l ap kache. Moderatè aplikasyon an ap resevwa yon avi pou yo egzamine kontni li.",
        "modal.block.title" to "Bloke itilizatè sa a?",
        "modal.chatProfile.aboutSection" to "Konsènan", // SDK-only
        "modal.chatProfile.addMembers" to "Ajoute manm",
        "modal.chatProfile.chatName" to "Non chat la", // SDK-only
        "modal.chatProfile.chatType" to "Tip chat",
        "modal.chatProfile.description" to "Deskripsyon",
        "modal.chatProfile.filesEmpty" to "Poko gen fichye nan chat sa a", // SDK-only
        "modal.chatProfile.filesShowAll" to "Wè tout", // SDK-only
        "modal.chatProfile.filesShowLess" to "Montre mwens", // SDK-only
        "modal.chatProfile.filesTitle" to "Fichye", // SDK-only
        "modal.chatProfile.media" to "Medya",
        "modal.chatProfile.mediaEmpty" to "Poko gen foto ni videyo",
        "modal.chatProfile.memberCountPlural" to "{count} manm",
        "modal.chatProfile.memberCountSingular" to "{count} manm",
        "modal.chatProfile.memberListUnavailable" to "Lis manm yo pa disponib",
        "modal.chatProfile.membersLabel" to "Manm: {count}",
        "modal.chatProfile.membersLoadingAll" to "N ap chaje tout manm yo...",
        "modal.chatProfile.membersSection" to "Manm", // SDK-only
        "modal.chatProfile.membersShowMore" to "Montre {count} anplis", // SDK-only
        "modal.chatProfile.membersUnavailable" to "Lis manm yo pa disponib",
        "modal.chatProfile.notifications" to "Notifikasyon", // SDK-only
        "modal.chatProfile.removeMember" to "Retire nan chat sa a?",
        "modal.chatProfile.removePhoto" to "Retire foto a",
        "modal.chatProfile.searchMembers" to "Chèche manm", // SDK-only
        "modal.chatProfile.title" to "Pwofil chat la",
        "modal.chatProfile.typeGroup" to "Gwoup", // SDK-only
        "modal.chatProfile.typePrivate" to "Prive", // SDK-only
        "modal.chatProfile.typePublic" to "Piblik", // SDK-only
        "modal.deleteChat.title" to "Efase chat sa a?",
        "modal.deleteMessage.description" to "Èske ou sèten ou vle efase mesaj sa a?",
        "modal.deleteMessage.title" to "Efase mesaj",
        "modal.filePreview.close" to "Fèmen", // SDK-only
        "modal.filePreview.download" to "Telechaje", // SDK-only
        "modal.filePreview.fileLabel" to "Fichye", // SDK-only
        "modal.filePreview.imageAlt" to "Imaj pataje", // SDK-only
        "modal.filePreview.loading" to "Ap chaje imaj la", // SDK-only
        "modal.filePreview.nextItem" to "Atik apre", // SDK-only
        "modal.filePreview.nextPage" to "Pwochen paj", // SDK-only
        "modal.filePreview.openExternally" to "Louvri nan yon nouvo onglè", // SDK-only
        "modal.filePreview.pdfPages" to "Paj PDF yo", // SDK-only
        "modal.filePreview.pdfUnavailable" to "Nou pa ka montre PDF sa a isit la. Ou toujou ka louvri l oswa telechaje l.", // SDK-only
        "modal.filePreview.position" to "{current} sou {total}", // SDK-only
        "modal.filePreview.previousItem" to "Atik anvan", // SDK-only
        "modal.filePreview.previousPage" to "Paj anvan", // SDK-only
        "modal.filePreview.resetZoom" to "Remete zoum lan", // SDK-only
        "modal.filePreview.retry" to "Eseye ankò", // SDK-only
        "modal.filePreview.showItem" to "Montre atik {current} sou {total}", // SDK-only
        "modal.filePreview.thumbnails" to "Miniati yo", // SDK-only
        "modal.filePreview.title" to "Apèsi fichye",
        "modal.filePreview.unavailable" to "Fichye sa a pa disponib", // SDK-only
        "modal.filePreview.unsupported" to "Nou pa ka louvri dokiman telechaje a. Fòma fichye a pa sipòte pa sistèm nan. Tanpri telechaje yon fichye nan yon fòma konpatib. Ou toujou ka telechaje fichye sa a.", // SDK-only
        "modal.filePreview.zoomIn" to "Zoume pi pre", // SDK-only
        "modal.filePreview.zoomOut" to "Zoume pi lwen", // SDK-only
        "modal.leaveChat.description" to "Èske ou sèten ou vle kite chat sa a?",
        "modal.leaveChat.descriptionNamed" to "Èske ou sèten ou vle kite {name}?",
        "modal.leaveChat.title" to "Kite chat la",
        "modal.newChat.chatTypePlaceholder" to "Chwazi tip chat la",
        "modal.newChat.createButton" to "Kreye chat la",
        "modal.newChat.descriptionPlaceholder" to "Deskripsyon (opsyonèl)",
        "modal.newChat.nameTooShort" to "Non an dwe gen omwen 3 karaktè.",
        "modal.newChat.roomNamePlaceholder" to "Antre non sal la",
        "modal.newChat.selectUsersTitle" to "Chwazi itilizatè pou ajoute nan chat la",
        "modal.newChat.title" to "Kreye yon nouvo chat",
        "modal.newChat.typePrivate" to "Prive", // SDK-only
        "modal.newChat.typePublic" to "Piblik", // SDK-only
        "modal.profile.about" to "Konsènan",
        "modal.profile.actions" to "Aksyon", // SDK-only
        "modal.profile.documents" to "Dokiman",
        "modal.profile.language" to "Lang",
        "modal.profile.languageHint" to "Lang yo itilize pou tèks yo ak tradiksyon mesaj yo", // SDK-only
        "modal.profile.media" to "Medya",
        "modal.profile.noDescription" to "Pa gen deskripsyon",
        "modal.profile.noFiles" to "Poko gen anyen",
        "modal.profile.preferences" to "Preferans", // SDK-only
        "modal.profile.title" to "Pwofil",
        "modal.qr.hint" to "Eskane kòd sa a oswa pataje lyen an pou ouvri chat sa a.", // SDK-only
        "modal.qr.title" to "Kòd QR", // SDK-only
        "modal.report.chatTitle" to "Rapòte chat la",
        "modal.report.messageTitle" to "Rapòte mesaj la",
        "modal.report.otherDetails" to "Tanpri antre detay anplis ki gen rapò ak rapò ou a.",
        "modal.selectUsers.empty" to "Pa gen itilizatè yo jwenn", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "Chèche itilizatè...",
        "modal.selectUsers.title" to "Chwazi itilizatè (maksimòm 20)",
        "notification.attachments" to "{count} atachman", // SDK-only
        "notification.audio" to "Mesaj vokal", // SDK-only
        "notification.file" to "Fichye", // SDK-only
        "notification.newMessage" to "Nouvo mesaj", // SDK-only
        "notification.photo" to "Foto", // SDK-only
        "notification.photos" to "{count} foto", // SDK-only
        "notification.saved" to "Anrejistre",
        "notification.senderFallback" to "Nouvo mesaj",
        "notification.video" to "Videyo", // SDK-only
        "peer.suspended.badge" to "Sispann", // SDK-only
        "peer.suspended.notDelivered" to "Pa voye: kont sa a sispann", // SDK-only
        "peer.suspended.notice" to "Kont sa a sispann. Ou pa ka voye mesaj ba li ni rele li.", // SDK-only
        "permission.camera" to "Nou bezwen otorizasyon kamera pou pran foto ak videyo.",
        "permission.deniedTitle" to "Otorizasyon refize",
        "permission.gallery" to "Nou bezwen otorizasyon galri pou chwazi foto ak videyo.",
        "permission.microphone" to "Nou bezwen otorizasyon mikwo pou anrejistre mesaj vokal.",
        "permission.photoLibrary" to "Nou bezwen otorizasyon pou aksè nan bibliyotèk foto ou pou chwazi imaj.",
        "permission.requiredTitle" to "Otorizasyon nesesè",
        "permission.saveFile" to "Nou bezwen otorizasyon depo pou anrejistre fichye a.",
        "permission.saveToGallery" to "Nou bezwen otorizasyon depo pou anrejistre fichye nan galri a.",
        "presence.offline" to "pa an liy",
        "presence.online" to "an liy",
        "presence.onlineCount" to "{count} an liy",
        "preview.document" to "Dokiman",
        "preview.documentHint" to "Nou pa t kapab montre yon apèsi. Peze ikòn anrejistre ki anwo a pou telechaje fichye a.",
        "preview.pdfFailed" to "Nou pa t kapab chaje PDF la:",
        "preview.unknownType" to "tip enkoni",
        "preview.unsupportedHint" to "Fòma fichye sa a pa ka montre isit la. Peze ikòn anrejistre ki anwo a pou telechaje li.",
        "publicChats.empty" to "Pa gen chat piblik pou montre",
        "publicChats.emptyFilterMore" to "Pa gen rezilta nan chat ki chaje yo. Montre plis pou kontinye.",
        "publicChats.error" to "Nou pa t ka chaje chat piblik yo.",
        "publicChats.filter" to "Filtre chat yo",
        "publicChats.join" to "Antre",
        "publicChats.loading" to "Y ap chaje chat yo...",
        "publicChats.open" to "Louvri",
        "publicChats.title" to "Dekouvri chat",
        "reaction.aria.mine" to "{emoji} {count}, ou reyaji", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "Montre {count} lòt reyaksyon", // SDK-only
        "reaction.tooltip.one" to "{name} reyaji ak {emoji}", // SDK-only
        "reaction.tooltip.other" to "{first}, {second} ak {count} lòt reyaji ak {emoji}", // SDK-only
        "reaction.tooltip.others" to "{first}, {second} ak {count} lòt reyaji ak {emoji}", // SDK-only
        "reaction.tooltip.two" to "{first} ak {second} reyaji ak {emoji}", // SDK-only
        "report.category.childAbuse" to "Abi sou timoun",
        "report.category.illegalDrugs" to "Dwòg ilegal",
        "report.category.other" to "Lòt",
        "report.category.personalDetails" to "Enfòmasyon pèsonèl",
        "report.category.pornography" to "Pònografi",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Vyolans",
        "room.choose.hint" to "Chwazi yon chat pou kòmanse ekri.",
        "room.choose.title" to "Kòmanse yon konvèsasyon",
        "room.created" to "Sal la kreye",
        "room.empty" to "Chat sa a vid",
        "room.empty.hint" to "Se ou menm premye pou kòmanse li.",
        "roomList.title" to "Chat yo",
        "rooms.empty" to "Pa gen chat ankò", // SDK-only
        "rooms.noResults" to "Pa jwenn okenn chat", // SDK-only
        "scheduledCall.action.cancel" to "Anile apèl la", // SDK-only
        "scheduledCall.action.edit" to "Modifye", // SDK-only
        "scheduledCall.action.join" to "Rantre", // SDK-only
        "scheduledCall.action.joinCall" to "Rantre nan apèl la", // SDK-only
        "scheduledCall.action.schedule" to "Pwograme yon apèl", // SDK-only
        "scheduledCall.calendar.add" to "Ajoute nan kalandriye", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "Telechaje .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Anile apèl la", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Y ap di tout moun nan chat la ke yo anile l.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Kenbe apèl la", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Anile apèl sa a?", // SDK-only
        "scheduledCall.default.title" to "Apèl", // SDK-only
        "scheduledCall.duration.hour" to "{n} è", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} è {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "Yo anile apèl sa a.", // SDK-only
        "scheduledCall.error.forbidden" to "Se sèlman moun ki pwograme apèl la oswa pwopriyetè chat la ki ka chanje l.", // SDK-only
        "scheduledCall.error.network" to "Nou pa t kapab louvri apèl la. Eseye ankò.", // SDK-only
        "scheduledCall.error.notFound" to "Pa jwenn apèl la.", // SDK-only
        "scheduledCall.error.notMember" to "Ou pa manm chat sa a.", // SDK-only
        "scheduledCall.form.date" to "Dat", // SDK-only
        "scheduledCall.form.description" to "Deskripsyon (si ou vle)", // SDK-only
        "scheduledCall.form.duration" to "Dire", // SDK-only
        "scheduledCall.form.error.description" to "Deskripsyon an two long.", // SDK-only
        "scheduledCall.form.error.duration" to "Chwazi yon dire ant 5 minit ak 8 èdtan.", // SDK-only
        "scheduledCall.form.error.save" to "Nou pa t kapab anrejistre apèl la. Eseye ankò.", // SDK-only
        "scheduledCall.form.error.start" to "Chwazi yon dat ak yon lè ki valid.", // SDK-only
        "scheduledCall.form.error.startPast" to "Chwazi yon lè nan lavni.", // SDK-only
        "scheduledCall.form.error.title" to "Tit la two long.", // SDK-only
        "scheduledCall.form.submitCreate" to "Pwograme", // SDK-only
        "scheduledCall.form.submitEdit" to "Anrejistre chanjman yo", // SDK-only
        "scheduledCall.form.time" to "Lè", // SDK-only
        "scheduledCall.form.timezone" to "Fizo orè ou: {tz}", // SDK-only
        "scheduledCall.form.title" to "Tit", // SDK-only
        "scheduledCall.form.titleCreate" to "Pwograme yon apèl", // SDK-only
        "scheduledCall.form.titleEdit" to "Modifye apèl pwograme a", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Apèl", // SDK-only
        "scheduledCall.form.type" to "Kalite apèl", // SDK-only
        "scheduledCall.joinOpensAt" to "Ou ka rantre apati {time}", // SDK-only
        "scheduledCall.kind.audio" to "Apèl odyo", // SDK-only
        "scheduledCall.kind.video" to "Apèl videyo", // SDK-only
        "scheduledCall.prejoin.busy" to "Gen yon lòt apèl k ap fèt deja.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Yo anile apèl sa a.", // SDK-only
        "scheduledCall.prejoin.chat" to "Nan {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Apèl sa a fini.", // SDK-only
        "scheduledCall.prejoin.hint" to "Anyen pa pataje jiskaske ou peze Rantre.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Ou ka rantre apati {time}.", // SDK-only
        "scheduledCall.prejoin.title" to "Apèl pwograme", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Apèl pa disponib nan chat sa a.", // SDK-only
        "scheduledCall.status.cancelled" to "Anile", // SDK-only
        "scheduledCall.status.ended" to "Fini", // SDK-only
        "scheduledCall.status.open" to "Louvri pou rantre", // SDK-only
        "scheduledCall.status.updated" to "Mete ajou", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Nou pa t kapab anile apèl la.", // SDK-only
        "scheduledCall.toast.cancelled" to "Apèl anile", // SDK-only
        "scheduledCall.toast.scheduled" to "Apèl pwograme", // SDK-only
        "scheduledCall.toast.updated" to "Apèl mete ajou", // SDK-only
        "search.clear" to "Efase rechèch",
        "search.members" to "Chèche manm",
        "search.messages.archivedNote" to "Mesaj sa a pi ansyen pase istwa ki disponib nan chat sa a, kidonk nou pa ka montre l kote li ye a.",
        "search.messages.archivedTitle" to "Mesaj ki pi ansyen",
        "search.messages.chat" to "Chat",
        "search.messages.count" to "{count} jwenn",
        "search.messages.dateOrder" to "Dat kòmansman an pi ta pase dat fen an.",
        "search.messages.empty" to "Pa gen mesaj jwenn",
        "search.messages.error" to "Rechèch la echwe.",
        "search.messages.filterClear" to "Retire filt la",
        "search.messages.filterClearAll" to "Efase filt yo",
        "search.messages.filterSender" to "Soti kay",
        "search.messages.filterSenderPlaceholder" to "Non moun ki voye a",
        "search.messages.filterSince" to "Depi",
        "search.messages.filterUntil" to "Jiska",
        "search.messages.filters" to "Filt",
        "search.messages.hint" to "Tape pou chèche nan istwa a",
        "search.messages.loadMore" to "Montre plis",
        "search.messages.notFound" to "Mesaj sa a twò ansyen pou chaje.",
        "search.messages.placeholderAll" to "Chèche nan tout chat yo",
        "search.messages.placeholderChat" to "Chèche nan chat sa a",
        "search.messages.retry" to "Eseye ankò",
        "search.messages.scope" to "Ki kote pou chèche",
        "search.messages.scopeAll" to "Tout",
        "search.messages.scopeChat" to "Chat sa a",
        "search.messages.searching" to "Y ap chèche...",
        "search.messages.someone" to "Yon moun",
        "search.messages.title" to "Chèche mesaj",
        "search.messages.tooShort" to "Tape omwen {count} karaktè",
        "search.messages.you" to "Ou",
        "search.noResults" to "Pa jwenn pèsonn",
        "search.placeholder" to "Chèche...",
        "select.noOptions" to "Pa gen okenn opsyon jwenn", // SDK-only
        "session.expiredBody" to "Koneksyon ou an pa valab ankò. Konekte ankò pou kontinye.",
        "session.expiredTitle" to "Sesyon an ekspire",
        "settings.appearance.dark" to "Fonse",
        "settings.appearance.light" to "Klè",
        "settings.appearance.system" to "Sistèm",
        "settings.appearance.title" to "Aparans",
        "settings.blockedUsers.description" to "Itilizatè ou bloke yo pa ka voye mesaj ba ou ni wè lè ou an liy.",
        "settings.blockedUsers.emptyState" to "Ou poko bloke pèsonn.",
        "settings.blockedUsers.hint" to "Itilizatè bloke yo pa ka kontakte w nan chat prive, epi mesaj yo nan gwoup yo kache.",
        "settings.blockedUsers.label" to "Itilizatè bloke",
        "settings.blockedUsers.loadFailed" to "Nou pa t ka chaje itilizatè bloke yo.",
        "settings.blockedUsers.title" to "Itilizatè bloke",
        "settings.documentShares.currentShares" to "Pataj dokiman aktyèl yo",
        "settings.documentShares.description" to "Anba a se lyen pataj dokiman ou yo ki aktif. Ou ka pataje yo oswa efase yo.",
        "settings.documentShares.emptyState" to "Pa gen pataj pou kounye a, oswa ou ka ajoute yo lè ou klike sou bouton \"Ajoute yon nouvo pataj\"",
        "settings.documentShares.title" to "Pataj dokiman",
        "settings.export.failed" to "Nou pa t kapab ekspòte done ou yo. Eseye ankò.", // SDK-only
        "settings.export.saved" to "Done ou yo sove.", // SDK-only
        "settings.language.app" to "Lang aplikasyon an",
        "settings.language.appHint" to "Lang entèfas la.",
        "settings.language.appTitle" to "Lang entèfas la", // SDK-only
        "settings.language.chat" to "Lang chat la",
        "settings.language.chatHint" to "Mesaj yo tradui nan lang sa a.",
        "settings.language.chatTitle" to "Tradui mesaj yo nan", // SDK-only
        "settings.logout.confirmMessage" to "Ou pral bezwen konekte ankò pou itilize chat sou aparèy sa a.", // SDK-only
        "settings.logout.confirmTitle" to "Dekonekte?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Sa efase kont ou nèt epi dekonekte ou. Ou pa ka defè l.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Sa ap efase kont ou ak done ou yo nèt. Ou pa ka defèt sa.",
        "settings.manageData.deleteConfirmTitle" to "Efase kont ou?",
        "settings.manageData.deleteDescription" to "Sèvi ak sa a sèlman si ou vle efase kont ou ak done ou yo nèt nan sistèm nou an.",
        "settings.manageData.deleteDisclosure" to "Akoz nati imityab teknoloji rejis distribiye a, nœud rezo kominote a opere yo ka toujou kenbe tranzaksyon istorik kont ou an te jenere; sepandan, enfòmasyon idantifyab pèsonèl ou yo tankou non ou, imèl ou ak depo kle-valè ou yo ap retire. Tout byen dijital ou yo ap pèdi.",
        "settings.manageData.deleteFailed" to "Nou pa t ka efase kont ou. Tanpri eseye ankò pita.",
        "settings.manageData.deleteLabel" to "Efase kont ou",
        "settings.manageData.deleting" to "N ap efase...", // SDK-only
        "settings.manageData.downloadDescription" to "Done yo se pa ou. Peze bouton anba a pou telechaje yon kopi done ou yo",
        "settings.manageData.downloadFailed" to "Nou pa t ka telechaje done ou yo. Tanpri eseye ankò pita.",
        "settings.manageData.downloadLabel" to "Telechaje done ou yo",
        "settings.manageData.rowHint" to "Telechaje yon kopi done ou yo, oswa efase kont ou", // SDK-only
        "settings.manageData.section.export" to "Done ou yo", // SDK-only
        "settings.manageData.title" to "Jere done",
        "settings.menu.title" to "Paramèt",
        "settings.notifications.push" to "Notifikasyon push",
        "settings.notifications.pushHint" to "Nouvo mesaj ak apèl reveye aparèy sa a menm lè aplikasyon an fèmen.",
        "settings.notifications.pushHintNoCalls" to "Nouvo mesaj reveye aparèy sa a menm lè aplikasyon an fèmen.",
        "settings.notifications.title" to "Notifikasyon",
        "settings.password.again" to "Repete nouvo modpas la",
        "settings.password.changed" to "Modpas chanje",
        "settings.password.confirm" to "Konfime nouvo modpas la", // SDK-only
        "settings.password.current" to "Modpas aktyèl",
        "settings.password.failed" to "Modpas la pa t ka chanje",
        "settings.password.hint" to "Sèvi ak nouvo modpas la pwochen fwa ou konekte.",
        "settings.password.mismatch" to "Modpas yo pa menm",
        "settings.password.new" to "Nouvo modpas",
        "settings.password.sameAsCurrent" to "Dwe diferan de modpas aktyèl la",
        "settings.password.saved" to "Modpas la chanje.", // SDK-only
        "settings.password.submit" to "Chanje modpas",
        "settings.password.title" to "Chanje modpas",
        "settings.password.tooShort" to "Omwen {min} karaktè",
        "settings.password.wrongCurrent" to "Modpas aktyèl la pa kòrèk",
        "settings.profileShares.currentShares" to "Pataj pwofil aktyèl yo",
        "settings.profileShares.description" to "Anba a se lyen pataj pwofil ou yo ki aktif. Ou ka pataje yo oswa efase yo.",
        "settings.profileShares.title" to "Pataj pwofil",
        "settings.referrals.enterReferralCode" to "Oswa antre kòd referans ou pou touche pyès monnen",
        "settings.referrals.giftPart1" to "Bay zanmi 25",
        "settings.referrals.giftPart2" to "epi resevwa 25",
        "settings.referrals.giftPart3" to "Voye yon envitasyon bay zanmi ou ak kòd envitasyon pèsonèl ou.",
        "settings.referrals.title" to "Referans",
        "settings.referrals.yourCode" to "Kòd envitasyon ou",
        "settings.section.privacy" to "Konfidansyalite ak done", // SDK-only
        "settings.shares.listOfShares" to "Lis pataj yo",
        "settings.visibility.documentsLabel" to "Vizibilite dokiman yo",
        "settings.visibility.full" to "Konplè (default)",
        "settings.visibility.fullDescription" to "Montre tout dokiman yo bay moun ki ka wè pwofil ou.",
        "settings.visibility.individual" to "Endividyèl",
        "settings.visibility.individualDescription" to "Ou dwe pataje chak dokiman endividyèlman anvan lòt moun ka wè yo.",
        "settings.visibility.open" to "Louvri (default)",
        "settings.visibility.openDescription" to "Nenpòt moun ki swiv lyen pwofil ou a oswa kòd QR ou a ka wè pwofil ou.",
        "settings.visibility.profileLabel" to "Vizibilite pwofil la",
        "settings.visibility.restricted" to "Limite",
        "settings.visibility.restrictedDescription" to "Sèlman itilizatè ki gen pèmisyon ou oswa yon lyen sekirize tanporè ka wè pwofil ou.",
        "settings.visibility.rowHint" to "Chwazi kiyès ki ka wè pwofil ou ak dokiman ou yo", // SDK-only
        "settings.visibility.title" to "Vizibilite",
        "sort.name" to "Prenon",
        "sort.surname" to "Siyati",
        "status.banned" to "bloke",
        "status.connecting" to "Koneksyon…",
        "status.noInternet" to "Pa gen koneksyon entènèt",
        "tabs.chats" to "Chat", // SDK-only
        "tabs.files" to "Fichye", // SDK-only
        "tabs.label" to "Seksyon bò kote", // SDK-only
        "thread.alsoSendTo" to "Voye tou nan",
        "thread.title" to "Fil",
        "toast.blockFailed" to "Echèk pou bloke itilizatè sa a.",
        "toast.blockedSuccess" to "Itilizatè bloke. Ou ka debloke li nan Paramèt → Itilizatè bloke.",
        "toast.chatDeletedSuccess" to "Chat la efase avèk siksè",
        "toast.chatInfoUpdated" to "Detay chat la mete ajou.", // SDK-only
        "toast.copied" to "Kopye nan clipboard la!",
        "toast.copyFailed" to "Kopi a echwe",
        "toast.couldNotOpenPrivateChat" to "Pa t kapab louvri nouvo chat prive a",
        "toast.couldNotResolveRecipient" to "Pa t kapab jwenn destinatè a",
        "toast.error" to "Erè",
        "toast.failedToAddUser" to "Echèk pou ajoute itilizatè a.",
        "toast.failedToCreateCall" to "Echèk pou kreye apèl la",
        "toast.failedToCreatePrivateChat" to "Echèk pou kreye chat prive a",
        "toast.failedToCreateRoom" to "Echwe pou kreye sal la",
        "toast.failedToDeleteChat" to "Echèk pou efase chat la",
        "toast.failedToDeleteUser" to "Echèk pou efase itilizatè a.",
        "toast.failedToUpdateChat" to "Pa t kapab mete detay chat la ajou. Eseye ankò.", // SDK-only
        "toast.failedToUploadImage" to "Echèk pou telechaje imaj la",
        "toast.invalidCredentials" to "Enfòmasyon koneksyon yo pa valab",
        "toast.leaveFailed" to "Pa t kapab kite chat sa a",
        "toast.loginErrorMessage" to "Yon erè rive pandan koneksyon an",
        "toast.loginErrorTitle" to "Erè koneksyon",
        "toast.loginFailedTitle" to "Koneksyon echwe",
        "toast.loginSuccessfulTitle" to "Koneksyon reyisi",
        "toast.muteFailed" to "Could not update notifications for this chat",
        "toast.reportAlreadySent" to "Ou deja rapòte chat sa a. Moderatè nou yo pral egzamine l.",
        "toast.reportFailed" to "Nou pa t kapab voye rapò a. Tanpri eseye ankò.",
        "toast.reportSent" to "Rapò a voye. Mèsi.",
        "toast.roomCreatedSuccess" to "Sal la kreye avèk siksè!",
        "toast.roomCreating" to "Sal la ap kreye...",
        "toast.roomCreationTitle" to "Kreyasyon sal",
        "toast.roomImageUpdated" to "Imaj sal la mete ajou avèk siksè",
        "toast.saveFailed" to "Nou pa t kapab anrejistre fichye a.",
        "toast.saveFailedNamed" to "Nou pa t kapab anrejistre fichye a: {name}",
        "toast.saveSuccessful" to "Anrejistre avèk siksè",
        "toast.success" to "Siksè!",
        "toast.successTitle" to "Siksè",
        "toast.unblockFailed" to "Echèk pou debloke itilizatè sa a.",
        "toast.unmuteFailed" to "Echèk pou reyaktive notifikasyon pou chat sa a.", // SDK-only
        "toast.userAddedToRoom" to "{userName} ajoute nan sal la.",
        "toast.userRemovedFromRoom" to "{userId} retire nan sal la.",
        "toast.usersAddedSuccess" to "Itilizatè yo ajoute avèk siksè!",
        "toast.welcomeBack" to "Byenveni ankò!",
        "translation.enableToggleDisclaimer" to "Si tradiksyon yo pa t aktive, se sèlman nouvo mesaj ou voye apati kounye a ki pral tradui.",
        "translation.enableToggleLabel" to "Tradui mesaj mwen yo",
        "translation.failed" to "Pa t kapab tradui",
        "translation.machineNotice" to "Tradiksyon otomatik · ka gen erè",
        "translation.modeAuto" to "Otomatik",
        "translation.modeLabel" to "Afichaj tradiksyon",
        "translation.modeManual" to "Manyèl",
        "translation.translating" to "Ap tradui…",
        "ts.age.cancel" to "Anile", // SDK-only
        "ts.age.confirm" to "Konfime", // SDK-only
        "ts.age.dateOfBirth" to "Dat nesans", // SDK-only
        "ts.age.description" to "Gen kèk kontni ki parèt sèlman pou granmoun. Antre dat nesans ou pou kontinye. Se ane nesans ou sèlman yo kenbe.", // SDK-only
        "ts.age.error" to "Nou pa t ka anrejistre dat nesans ou. Eseye ankò.", // SDK-only
        "ts.age.invalid" to "Antre yon dat nesans ki valab.", // SDK-only
        "ts.age.locked" to "Laj ou deja anrejistre epi ou pa ka chanje l isit la. Kontakte yon administratè.", // SDK-only
        "ts.age.title" to "Konfime laj ou", // SDK-only
        "ts.media.removed" to "Moderatè yo retire l", // SDK-only
        "ts.message.blurred" to "Kache: ka ofansan. Tape pou wè", // SDK-only
        "ts.message.blurredPersonal" to "Kache: ka gen enfòmasyon pèsonèl oswa enfòmasyon sou sante. Tape pou wè", // SDK-only
        "ts.message.blurredPersonalShort" to "Kache: ka gen enfòmasyon pèsonèl oswa enfòmasyon sou sante", // SDK-only
        "ts.message.blurredShort" to "Kache: ka ofansan", // SDK-only
        "ts.message.hidden" to "Moderatè yo kache mesaj sa a", // SDK-only
        "ts.sensitive.checking" to "N ap verifye...", // SDK-only
        "ts.sensitive.hide" to "Kache", // SDK-only
        "ts.sensitive.hideAgain" to "Twouble kontni sa a ankò", // SDK-only
        "ts.sensitive.overlay" to "Kontni sansib. Tape pou wè", // SDK-only
        "ts.sensitive.unavailable" to "Kontni sa a pa disponib pou kont ou.", // SDK-only
        "ts.upload.blocked" to "Yo pa ka voye fichye sa a paske li ka gen kontni eksplisit.", // SDK-only
        "ts.upload.blockedTitle" to "Fichye a pa voye", // SDK-only
        "user.suspendedAccount" to "Kont sispann", // SDK-only
        "user.unknown" to "Itilizatè enkoni",
        "validation.invalidEmail" to "Fòma imèl la pa valab",
        "validation.passwordTooShort" to "Modpas la dwe gen omwen 6 karaktè",
        "validation.wrongCredentials" to "Ou antre move enfòmasyon. Eseye ankò",
        "video.cantPlay" to "Videyo sa a pa ka jwe",
        "video.cantPlayHint" to "Peze ikòn sove anwo a pou telechaje li.",
    )

    private fun chinese(): Map<String, String> = mapOf(
        "account.archived.description" to "此账户已不再有效。", // SDK-only
        "account.archived.title" to "账户不可用", // SDK-only
        "account.blocked.signOut" to "退出登录", // SDK-only
        "account.suspended.description" to "此账户已被暂停。", // SDK-only
        "account.suspended.descriptionUntil" to "此账户已被暂停至 {date}。", // SDK-only
        "account.suspended.messageLabel" to "管理员留言", // SDK-only
        "account.suspended.reason.child_safety" to "儿童安全", // SDK-only
        "account.suspended.reason.other" to "其他", // SDK-only
        "account.suspended.reason.security" to "安全原因", // SDK-only
        "account.suspended.reason.spam" to "垃圾信息或滥用", // SDK-only
        "account.suspended.reason.terms_violation" to "违反服务条款", // SDK-only
        "account.suspended.reasonLabel" to "原因", // SDK-only
        "account.suspended.supportLabel" to "联系支持", // SDK-only
        "account.suspended.title" to "账户已被暂停", // SDK-only
        "action.account" to "账户",
        "action.add" to "添加",
        "action.addMembers" to "添加成员",
        "action.addMoreUsers" to "添加更多用户",
        "action.addNewShare" to "添加新分享",
        "action.addPhoto" to "添加照片", // SDK-only
        "action.addUsers" to "添加用户",
        "action.addUsersCount" to "添加用户（已选 {count} 人）", // SDK-only
        "action.appointAsAdmin" to "设为管理员",
        "action.attachFile" to "添加附件", // SDK-only
        "action.audioCall" to "语音通话",
        "action.back" to "返回",
        "action.backToCreation" to "返回创建",
        "action.block" to "屏蔽用户",
        "action.call" to "通话",
        "action.cancel" to "取消",
        "action.changePhoto" to "更换照片", // SDK-only
        "action.close" to "关闭",
        "action.copyLink" to "复制链接", // SDK-only
        "action.copyUserId" to "复制用户 ID",
        "action.create" to "创建",
        "action.delete" to "删除",
        "action.deleteAndLeave" to "删除并退出",
        "action.deleteChat" to "删除聊天",
        "action.deleteMyAccount" to "删除我的账户",
        "action.edit" to "编辑",
        "action.editProfile" to "编辑资料", // SDK-only
        "action.emoji" to "插入表情", // SDK-only
        "action.encryptedMessage" to "加密消息",
        "action.jumpToLatest" to "跳到最新消息",
        "action.leave" to "退出",
        "action.logOut" to "退出登录",
        "action.message" to "发消息",
        "action.moreOptions" to "更多选项",
        "action.mute" to "静音",
        "action.muted" to "Muted",
        "action.newChat" to "新建聊天",
        "action.no" to "否",
        "action.openChatList" to "打开聊天列表", // SDK-only
        "action.openSettings" to "打开设置",
        "action.removePhoto" to "移除照片", // SDK-only
        "action.reply" to "回复",
        "action.report" to "举报",
        "action.retry" to "重试",
        "action.save" to "保存",
        "action.scrollToBottom" to "滚动到底部", // SDK-only
        "action.search" to "搜索",
        "action.send" to "发送",
        "action.sendRecording" to "发送语音消息", // SDK-only
        "action.share" to "分享",
        "action.showOriginal" to "显示原文",
        "action.showQr" to "显示二维码", // SDK-only
        "action.startRecording" to "录制语音消息", // SDK-only
        "action.stopRecording" to "取消录音", // SDK-only
        "action.submit" to "提交",
        "action.translate" to "翻译",
        "action.unban" to "解除封禁",
        "action.unblock" to "解除屏蔽",
        "action.unmute" to "取消静音",
        "action.unmuted" to "Unmuted",
        "action.videoCall" to "视频通话",
        "action.yes" to "是",
        "attach.photosAndVideos" to "照片和视频",
        "attach.takePhoto" to "拍照",
        "attach.uploadFile" to "上传文件",
        "attach.viewLibrary" to "查看相册",
        "attachment.count" to "{count} 个附件",
        "attachment.dropHint" to "将文件拖放到此处以添加附件", // SDK-only
        "attachment.hiddenFailed" to "{count} 个失败，点击重试", // SDK-only
        "attachment.limit" to "一条消息最多附带 {count} 个文件",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "另外 {count} 个文件",
        "attachment.next" to "下一个文件",
        "attachment.position" to "第 {index} 个，共 {total} 个",
        "attachment.previous" to "上一个文件",
        "attachment.remove" to "移除文件",
        "attachment.retryUpload" to "重试",
        "attachment.tooLarge" to "\"{name}\" 超过 {max} 的限制",
        "attachment.uploadFailed" to "上传失败",
        "auth.anonymousLoginMessage" to "您已匿名登录！",
        "auth.anonymousTextOnly" to "仅能发送文字消息",
        "auth.loginAnonymously" to "匿名登录",
        "auth.loginButton" to "登录 Ethora Chat",
        "auth.loginWithGoogle" to "使用 Google 登录",
        "auth.noAccount" to "还没有账户？",
        "auth.orDelimiter" to "或",
        "auth.signUp" to "注册 Ethora",
        "avatar.altGeneric" to "头像", // SDK-only
        "avatar.altWithName" to "{name}的头像", // SDK-only
        "avatar.cropError" to "无法裁剪图片，请尝试其他文件。", // SDK-only
        "avatar.cropTitle" to "裁剪图片", // SDK-only
        "booking.a11y.earlier" to "提前",
        "booking.a11y.later" to "推迟",
        "booking.a11y.nextDay" to "后一天",
        "booking.a11y.previousDay" to "前一天",
        "booking.action.cancelCall" to "取消通话",
        "booking.action.close" to "关闭",
        "booking.action.create" to "预约",
        "booking.action.edit" to "编辑",
        "booking.action.join" to "加入",
        "booking.action.keepCall" to "保留通话",
        "booking.action.save" to "保存",
        "booking.action.schedule" to "预约通话",
        "booking.calendar.add" to "添加到日历",
        "booking.calendar.google" to "Google 日历",
        "booking.calendar.ics" to ".ics 文件",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "{time} 起可加入",
        "booking.card.starts" to "{date} {time}",
        "booking.confirm.cancelMessage" to "聊天中的所有人都会看到它已取消。",
        "booking.confirm.cancelTitle" to "取消此通话？",
        "booking.duration.minutes" to "{n} 分钟",
        "booking.error.busy" to "请先结束当前通话",
        "booking.error.callsOff" to "通话已关闭",
        "booking.error.cancel" to "无法取消通话",
        "booking.error.cancelled" to "此通话已取消",
        "booking.error.failed" to "无法加载通话，请重试。",
        "booking.error.joinFailed" to "无法开始通话",
        "booking.error.notFound" to "未找到通话",
        "booking.error.notMember" to "你不是此聊天的成员",
        "booking.error.openLink" to "无法打开链接",
        "booking.error.pastTime" to "请选择未来的时间",
        "booking.error.save" to "无法保存通话",
        "booking.field.date" to "日期",
        "booking.field.duration" to "时长",
        "booking.field.kind" to "类型",
        "booking.field.notes" to "备注",
        "booking.field.notesPlaceholder" to "可选",
        "booking.field.time" to "时间",
        "booking.field.title" to "标题",
        "booking.prejoin.hint" to "只有点击加入后通话才会开始。",
        "booking.prejoin.joinFrom" to "{time} 起可加入",
        "booking.prejoin.title" to "预约通话",
        "booking.scheduleCallLabel" to "预约通话",
        "booking.sheet.createTitle" to "预约通话",
        "booking.sheet.editTitle" to "编辑预约通话",
        "booking.state.cancelled" to "已取消",
        "booking.state.ended" to "已结束",
        "booking.state.inProgress" to "进行中",
        "booking.state.startingSoon" to "即将开始",
        "booking.state.upcoming" to "已预约",
        "booking.state.updated" to "已更新",
        "booking.toast.cancelled" to "通话已取消",
        "booking.toast.scheduled" to "通话已预约",
        "booking.toast.updated" to "通话已更新",
        "call.action.accept" to "接听",
        "call.action.cancel" to "取消",
        "call.action.decline" to "拒接",
        "call.action.dismiss" to "关闭",
        "call.action.expand" to "展开通话",
        "call.action.fillVideo" to "铺满画面",
        "call.action.fitVideo" to "显示完整画面",
        "call.action.hangUp" to "挂断",
        "call.action.minimize" to "最小化通话",
        "call.action.muteMic" to "静音麦克风",
        "call.action.speakerOff" to "关闭扬声器",
        "call.action.speakerOn" to "打开扬声器",
        "call.action.startAudioCall" to "发起语音通话",
        "call.action.startCamera" to "打开摄像头",
        "call.action.startVideoCall" to "发起视频通话",
        "call.action.stopCamera" to "关闭摄像头",
        "call.action.swapVideo" to "切换画面",
        "call.action.switchCamera" to "切换摄像头",
        "call.action.unmuteMic" to "取消静音",
        "call.audioCall" to "语音通话",
        "call.calling" to "正在呼叫…",
        "call.callingIn" to "{caller} 正在 {room} 中呼叫",
        "call.connecting" to "正在连接…",
        "call.connectingToRoom" to "正在连接房间",
        "call.declined" to "已拒接",
        "call.disabled.busy" to "已有另一通话正在进行", // SDK-only
        "call.disabled.noLivekit" to "通话不可用：未配置视频服务", // SDK-only
        "call.disabled.roomType" to "通话仅在一对一聊天中可用", // SDK-only
        "call.durationMin" to "{n} 分钟",
        "call.durationMinSec" to "{m} 分 {s} 秒",
        "call.durationSec" to "{n} 秒",
        "call.error.connectFailed" to "无法连接到通话",
        "call.error.deviceBlocked" to "摄像头/麦克风访问被阻止。请在设置中允许后重试。",
        "call.error.deviceGeneric" to "无法访问您的摄像头或麦克风。",
        "call.error.deviceInUse" to "您的摄像头或麦克风正被其他应用占用。",
        "call.error.deviceNotFound" to "此设备未找到摄像头或麦克风。",
        "call.error.missingConfig" to "无法通话：缺少通话令牌或服务器地址。",
        "call.error.missingLivekitUrl" to "无法通话：config.videoCalls 中缺少 livekitUrl",
        "call.error.noAnswerTimeout" to "无人接听，通话已超时",
        "call.error.p2pConnect" to "无法接通通话",
        "call.error.p2pConnectionLost" to "连接已断开",
        "call.error.p2pNoPeer" to "无法联系到另一位参与者",
        "call.error.p2pPeerMedia" to "对方无法使用摄像头或麦克风",
        "call.error.p2pSetup" to "无法准备通话",
        "call.error.sdkMissing" to "无法通话：此应用未安装 LiveKit 组件包。",
        "call.failed" to "通话失败",
        "call.groupAudioCall" to "群组语音通话",
        "call.groupVideoCall" to "群组视频通话",
        "call.incoming" to "来电",
        "call.incomingAudio" to "语音来电",
        "call.incomingGroupAudio" to "群组语音来电",
        "call.incomingGroupVideo" to "群组视频来电",
        "call.incomingNeutral" to "来电",
        "call.incomingVideo" to "视频来电",
        "call.missed" to "未接来电",
        "call.noAnswer" to "无人接听",
        "call.notification.cameraOff" to "关闭摄像头",
        "call.notification.cameraOn" to "开启摄像头",
        "call.notification.mute" to "静音",
        "call.notification.ongoing" to "通话中",
        "call.notification.ongoingVideo" to "视频通话中",
        "call.notification.unmute" to "取消静音",
        "call.outgoing" to "拨出通话",
        "call.participant.default" to "参与者",
        "call.participant.micOff" to "麦克风已关闭",
        "call.participant.you" to "你",
        "call.peerMuted" to "{name} 已静音",
        "call.selfMuted" to "你的麦克风已静音",
        "call.status.cameraOff" to "摄像头已关闭",
        "call.status.connecting" to "正在连接…",
        "call.status.inCall" to "通话中",
        "call.status.participants" to "{count} 位参与者",
        "call.status.reconnecting" to "正在重新连接…",
        "call.status.speaking" to "正在发言：{names}",
        "call.status.waitingForOthers" to "正在等待其他人…",
        "call.status.waitingForPeer" to "正在等待对方",
        "call.title" to "通话",
        "call.tryAgainLater" to "请稍后再试",
        "call.unknownCaller" to "未知来电者",
        "call.videoCall" to "视频通话",
        "common.or" to "或", // SDK-only
        "connection.connecting" to "连接中…",
        "connection.errorBody" to "连接聊天时出了问题。",
        "connection.errorTitle" to "连接错误",
        "connection.retrying" to "连接已断开，正在重试...",
        "connection.updating" to "更新中…",
        "date.today" to "今天",
        "date.yesterday" to "昨天",
        "e2ee.devices.copied" to "指纹已复制",
        "e2ee.devices.hint" to "将指纹与对方设备上显示的指纹进行比较。仅在两者一致时才标记为已验证。",
        "e2ee.devices.loading" to "正在加载设备…",
        "e2ee.devices.none" to "尚未打开过加密聊天",
        "e2ee.devices.noneOwn" to "没有其他设备",
        "e2ee.devices.otherDevices" to "其他设备",
        "e2ee.devices.thisDevice" to "此设备",
        "e2ee.devices.title" to "端到端加密",
        "e2ee.devices.unavailable" to "此设备上的加密当前未运行",
        "e2ee.notEncrypted" to "未加密",
        "e2ee.notEncryptedHint" to "未使用端到端加密发送，因为还没有收件人发布密钥。",
        "e2ee.otherDevice" to "已为其他设备加密",
        "e2ee.roomEncrypted" to "端到端加密",
        "e2ee.sendUnavailable" to "此聊天已启用端到端加密，暂不支持从移动应用发送消息。",
        "e2ee.trust.blind" to "未验证",
        "e2ee.trust.distrust" to "停止信任",
        "e2ee.trust.prompt" to "设备 {id}",
        "e2ee.trust.reset" to "清除标记",
        "e2ee.trust.untrusted" to "不受信任",
        "e2ee.trust.verified" to "已验证",
        "e2ee.trust.verify" to "标记为已验证",
        "e2ee.undecryptable" to "无法解密此消息",
        "e2ee.unsupportedMessage" to "加密消息。此版本的应用暂时无法读取。",
        "error.boundary.description" to "聊天遇到了意外问题。您的消息是安全的。", // SDK-only
        "error.boundary.retry" to "重试", // SDK-only
        "error.boundary.title" to "出了点问题", // SDK-only
        "field.additionalDetails" to "补充信息",
        "field.email" to "邮箱",
        "field.firstName" to "名字",
        "field.lastName" to "姓氏",
        "field.password" to "密码",
        "field.referralCode" to "您的推荐码",
        "files.action.delete" to "删除", // SDK-only
        "files.action.download" to "下载", // SDK-only
        "files.action.loadMore" to "加载更多", // SDK-only
        "files.action.preview" to "预览", // SDK-only
        "files.action.retry" to "重试", // SDK-only
        "files.delete.confirmMessage" to "此文件将被永久删除，且无法恢复。", // SDK-only
        "files.delete.confirmTitle" to "删除此文件？", // SDK-only
        "files.delete.failed" to "删除文件失败", // SDK-only
        "files.empty" to "暂无文件", // SDK-only
        "files.empty.subtitle" to "您上传的文件将显示在这里。", // SDK-only
        "files.empty.title" to "暂无文件", // SDK-only
        "files.error.title" to "无法加载文件", // SDK-only
        "files.filter.all" to "全部", // SDK-only
        "files.filter.audio" to "音频", // SDK-only
        "files.filter.documents" to "文档", // SDK-only
        "files.filter.media" to "媒体", // SDK-only
        "files.loading" to "正在加载文件...", // SDK-only
        "files.noResults" to "没有匹配的文件", // SDK-only
        "files.noResults.moreAvailable" to "尚未加载全部文件，加载更多以继续搜索", // SDK-only
        "files.panel.title" to "文件", // SDK-only
        "files.search.placeholder" to "搜索文件...", // SDK-only
        "header.action.back" to "返回", // SDK-only
        "header.action.startAudioCall" to "开始语音通话", // SDK-only
        "header.action.startVideoCall" to "开始视频通话", // SDK-only
        "header.chatMenu" to "聊天菜单", // SDK-only
        "header.logoAlt" to "标志", // SDK-only
        "header.menu" to "菜单", // SDK-only
        "header.userCountPlural" to "{count} 位用户",
        "header.userCountSingular" to "{count} 位用户",
        "input.placeholder" to "输入消息",
        "input.recording" to "正在录音…",
        "language.select" to "选择语言",
        "lastMessage.attachment" to "附件", // SDK-only
        "lastMessage.audio" to "音频", // SDK-only
        "lastMessage.file" to "文件", // SDK-only
        "lastMessage.files" to "{count} 个文件", // SDK-only
        "lastMessage.photo" to "照片", // SDK-only
        "lastMessage.photos" to "{count} 张照片", // SDK-only
        "lastMessage.video" to "视频", // SDK-only
        "lastMessage.videos" to "{count} 个视频", // SDK-only
        "lastMessage.voice" to "语音消息",
        "login.defaultAccount" to "使用默认账户进入",
        "login.loadFailed" to "加载聊天时出错，请稍后重试",
        "login.or" to "或",
        "media.audioPause" to "暂停语音消息",
        "media.audioPlay" to "播放语音消息",
        "media.audioSpeed" to "播放速度",
        "media.audioUnavailable" to "音频不可用",
        "media.download" to "下载", // SDK-only
        "media.imageUnavailable" to "图片不可用", // SDK-only
        "media.imageUnavailableHint" to "无法加载该文件", // SDK-only
        "media.retry" to "重试", // SDK-only
        "media.sealedDownload" to "下载并解密",
        "media.sealedDownloadFailed" to "下载失败 — 点击重试",
        "media.sealedDownloading" to "正在解密…",
        "media.sealedFile" to "加密文件",
        "media.sealedUnavailable" to "无法打开加密附件",
        "media.sealedUnsupported" to "此版本的应用暂时无法打开",
        "media.unsupported" to "不支持的媒体类型",
        "media.uploadProgress" to "上传中 {percent}%", // SDK-only
        "media.uploading" to "正在上传...",
        "media.videoPlay" to "播放视频",
        "mention.loadingMembers" to "正在加载更多成员...", // SDK-only
        "mention.pickerTitle" to "提及某人", // SDK-only
        "mention.showAll" to "显示全部 {count} 个...", // SDK-only
        "menu.logout" to "退出登录",
        "menu.logoutConfirm" to "确定要退出登录吗？",
        "menu.newChat" to "新聊天",
        "menu.profile" to "个人资料",
        "menu.settings" to "设置",
        "message.blockedUser" to "解除屏蔽以查看消息。",
        "message.blockedUserName" to "已屏蔽用户",
        "message.deleted" to "消息已删除",
        "message.deletedNotice" to "此消息已删除",
        "message.editTitle" to "编辑消息",
        "message.edited" to "已编辑",
        "message.failedRetry" to "! 发送失败 — 点击重试",
        "message.mediaLostNote" to "页面刷新后文件已丢失，此消息无法重新发送。请移除它。", // SDK-only
        "message.newMessages" to "新消息",
        "message.notDelivered" to "未发送", // SDK-only
        "message.receipt.delivered" to "已送达",
        "message.receipt.deliveredTo" to "已送达：{names}",
        "message.receipt.read" to "已读",
        "message.receipt.readBy" to "已读：{names}",
        "message.receipt.sent" to "已发送",
        "message.remove" to "移除", // SDK-only
        "message.removeAriaLabel" to "移除这条消息", // SDK-only
        "message.retry" to "重试", // SDK-only
        "message.retryAriaLabel" to "重新发送这条消息",
        "message.sending" to "发送中...",
        "modal.addMembers.title" to "添加新成员",
        "modal.addMembers.userIdPlaceholder" to "输入用户 ID",
        "modal.block.message" to "你将不再看到对方的消息，与对方的私聊也会被隐藏。应用的管理员会收到通知并审核其内容。",
        "modal.block.title" to "屏蔽该用户？",
        "modal.chatProfile.aboutSection" to "关于", // SDK-only
        "modal.chatProfile.addMembers" to "添加成员",
        "modal.chatProfile.chatName" to "聊天名称", // SDK-only
        "modal.chatProfile.chatType" to "聊天类型",
        "modal.chatProfile.description" to "描述",
        "modal.chatProfile.filesEmpty" to "此聊天中还没有文件", // SDK-only
        "modal.chatProfile.filesShowAll" to "查看全部", // SDK-only
        "modal.chatProfile.filesShowLess" to "收起", // SDK-only
        "modal.chatProfile.filesTitle" to "文件", // SDK-only
        "modal.chatProfile.media" to "媒体",
        "modal.chatProfile.mediaEmpty" to "暂无图片或视频",
        "modal.chatProfile.memberCountPlural" to "{count} 位成员",
        "modal.chatProfile.memberCountSingular" to "{count} 位成员",
        "modal.chatProfile.memberListUnavailable" to "成员列表不可用",
        "modal.chatProfile.membersLabel" to "成员：{count}",
        "modal.chatProfile.membersLoadingAll" to "正在加载全部成员...",
        "modal.chatProfile.membersSection" to "成员", // SDK-only
        "modal.chatProfile.membersShowMore" to "显示另外 {count} 位", // SDK-only
        "modal.chatProfile.membersUnavailable" to "成员列表不可用",
        "modal.chatProfile.notifications" to "通知", // SDK-only
        "modal.chatProfile.removeMember" to "将其移出该聊天？",
        "modal.chatProfile.removePhoto" to "移除图片",
        "modal.chatProfile.searchMembers" to "搜索成员", // SDK-only
        "modal.chatProfile.title" to "聊天资料",
        "modal.chatProfile.typeGroup" to "群组", // SDK-only
        "modal.chatProfile.typePrivate" to "私密", // SDK-only
        "modal.chatProfile.typePublic" to "公开", // SDK-only
        "modal.deleteChat.title" to "删除此聊天？",
        "modal.deleteMessage.description" to "确定要删除这条消息吗？",
        "modal.deleteMessage.title" to "删除消息",
        "modal.filePreview.close" to "关闭", // SDK-only
        "modal.filePreview.download" to "下载", // SDK-only
        "modal.filePreview.fileLabel" to "文件", // SDK-only
        "modal.filePreview.imageAlt" to "共享的图片", // SDK-only
        "modal.filePreview.loading" to "正在加载图片", // SDK-only
        "modal.filePreview.nextItem" to "下一项", // SDK-only
        "modal.filePreview.nextPage" to "下一页", // SDK-only
        "modal.filePreview.openExternally" to "在新标签页中打开", // SDK-only
        "modal.filePreview.pdfPages" to "PDF 页面", // SDK-only
        "modal.filePreview.pdfUnavailable" to "此 PDF 无法在此显示，但仍可打开或下载。", // SDK-only
        "modal.filePreview.position" to "第 {current} 张，共 {total} 张", // SDK-only
        "modal.filePreview.previousItem" to "上一项", // SDK-only
        "modal.filePreview.previousPage" to "上一页", // SDK-only
        "modal.filePreview.resetZoom" to "重置缩放", // SDK-only
        "modal.filePreview.retry" to "重试", // SDK-only
        "modal.filePreview.showItem" to "显示第 {current} 项，共 {total} 项", // SDK-only
        "modal.filePreview.thumbnails" to "缩略图", // SDK-only
        "modal.filePreview.title" to "文件预览",
        "modal.filePreview.unavailable" to "此文件不可用", // SDK-only
        "modal.filePreview.unsupported" to "无法打开上传的文档。系统不支持该文件格式,请上传兼容格式的文件。您仍可以下载此文件。", // SDK-only
        "modal.filePreview.zoomIn" to "放大", // SDK-only
        "modal.filePreview.zoomOut" to "缩小", // SDK-only
        "modal.leaveChat.description" to "确定要退出此聊天吗？",
        "modal.leaveChat.descriptionNamed" to "确定要退出 {name} 吗？",
        "modal.leaveChat.title" to "退出聊天",
        "modal.newChat.chatTypePlaceholder" to "选择聊天类型",
        "modal.newChat.createButton" to "创建聊天",
        "modal.newChat.descriptionPlaceholder" to "描述（可选）",
        "modal.newChat.nameTooShort" to "名称至少需要 3 个字符。",
        "modal.newChat.roomNamePlaceholder" to "输入聊天室名称",
        "modal.newChat.selectUsersTitle" to "选择要添加到聊天的用户",
        "modal.newChat.title" to "创建新聊天",
        "modal.newChat.typePrivate" to "私密", // SDK-only
        "modal.newChat.typePublic" to "公开", // SDK-only
        "modal.profile.about" to "简介",
        "modal.profile.actions" to "操作", // SDK-only
        "modal.profile.documents" to "文件",
        "modal.profile.language" to "语言",
        "modal.profile.languageHint" to "用于界面文字和消息翻译的语言", // SDK-only
        "modal.profile.media" to "媒体",
        "modal.profile.noDescription" to "暂无简介",
        "modal.profile.noFiles" to "这里还没有内容",
        "modal.profile.preferences" to "偏好设置", // SDK-only
        "modal.profile.title" to "个人资料",
        "modal.qr.hint" to "扫描此二维码或分享链接即可打开此聊天。", // SDK-only
        "modal.qr.title" to "二维码", // SDK-only
        "modal.report.chatTitle" to "举报聊天",
        "modal.report.messageTitle" to "举报消息",
        "modal.report.otherDetails" to "请填写与您举报相关的补充信息。",
        "modal.selectUsers.empty" to "未找到用户", // SDK-only
        "modal.selectUsers.searchPlaceholder" to "搜索用户...",
        "modal.selectUsers.title" to "选择用户（最多 20 个）",
        "notification.attachments" to "{count} 个附件", // SDK-only
        "notification.audio" to "语音消息", // SDK-only
        "notification.file" to "文件", // SDK-only
        "notification.newMessage" to "新消息", // SDK-only
        "notification.photo" to "照片", // SDK-only
        "notification.photos" to "{count} 张照片", // SDK-only
        "notification.saved" to "已保存",
        "notification.senderFallback" to "新消息",
        "notification.video" to "视频", // SDK-only
        "peer.suspended.badge" to "已暂停", // SDK-only
        "peer.suspended.notDelivered" to "未发送：此账户已被暂停", // SDK-only
        "peer.suspended.notice" to "此账户已被暂停。您无法给其发消息或通话。", // SDK-only
        "permission.camera" to "需要相机权限才能拍摄照片和视频。",
        "permission.deniedTitle" to "权限被拒绝",
        "permission.gallery" to "需要相册权限才能选择照片和视频。",
        "permission.microphone" to "需要麦克风权限才能录制语音消息。",
        "permission.photoLibrary" to "需要照片图库权限才能选择图片。",
        "permission.requiredTitle" to "需要权限",
        "permission.saveFile" to "需要存储权限才能保存文件。",
        "permission.saveToGallery" to "需要存储权限才能将文件保存到相册。",
        "presence.offline" to "离线",
        "presence.online" to "在线",
        "presence.onlineCount" to "{count} 人在线",
        "preview.document" to "文档",
        "preview.documentHint" to "无法显示预览。点按上方的保存图标下载文件。",
        "preview.pdfFailed" to "无法加载 PDF：",
        "preview.unknownType" to "未知类型",
        "preview.unsupportedHint" to "此文件格式无法在此预览。点按上方的保存图标下载。",
        "publicChats.empty" to "没有可显示的公共聊天",
        "publicChats.emptyFilterMore" to "已加载的聊天中没有匹配项。显示更多以继续查找。",
        "publicChats.error" to "无法加载公共聊天。",
        "publicChats.filter" to "筛选聊天",
        "publicChats.join" to "加入",
        "publicChats.loading" to "正在加载聊天...",
        "publicChats.open" to "打开",
        "publicChats.title" to "发现聊天",
        "reaction.aria.mine" to "{emoji} {count}，你已回应", // SDK-only
        "reaction.aria.theirs" to "{emoji} {count}", // SDK-only
        "reaction.more" to "显示另外 {count} 个回应", // SDK-only
        "reaction.tooltip.one" to "{name} 用 {emoji} 回应了", // SDK-only
        "reaction.tooltip.other" to "{first}、{second} 和另外 {count} 人用 {emoji} 回应了", // SDK-only
        "reaction.tooltip.others" to "{first}、{second} 和另外 {count} 人用 {emoji} 回应了", // SDK-only
        "reaction.tooltip.two" to "{first} 和 {second} 用 {emoji} 回应了", // SDK-only
        "report.category.childAbuse" to "虐待儿童",
        "report.category.illegalDrugs" to "违禁药物",
        "report.category.other" to "其他",
        "report.category.personalDetails" to "个人信息",
        "report.category.pornography" to "色情内容",
        "report.category.spam" to "垃圾信息",
        "report.category.violence" to "暴力",
        "room.choose.hint" to "选择一个聊天开始发消息。",
        "room.choose.title" to "开始对话",
        "room.created" to "聊天室已创建",
        "room.empty" to "此聊天为空",
        "room.empty.hint" to "快来发送第一条消息吧。",
        "roomList.title" to "聊天",
        "rooms.empty" to "还没有聊天", // SDK-only
        "rooms.noResults" to "未找到聊天", // SDK-only
        "scheduledCall.action.cancel" to "取消通话", // SDK-only
        "scheduledCall.action.edit" to "编辑", // SDK-only
        "scheduledCall.action.join" to "加入", // SDK-only
        "scheduledCall.action.joinCall" to "加入通话", // SDK-only
        "scheduledCall.action.schedule" to "预约通话", // SDK-only
        "scheduledCall.calendar.add" to "添加到日历", // SDK-only
        "scheduledCall.calendar.google" to "Google 日历", // SDK-only
        "scheduledCall.calendar.ics" to "下载 .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "取消通话", // SDK-only
        "scheduledCall.cancelConfirm.description" to "聊天中的所有人都会收到取消通知。", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "保留通话", // SDK-only
        "scheduledCall.cancelConfirm.title" to "取消此通话？", // SDK-only
        "scheduledCall.default.title" to "通话", // SDK-only
        "scheduledCall.duration.hour" to "{n} 小时", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} 小时 {m} 分钟", // SDK-only
        "scheduledCall.duration.min" to "{n} 分钟", // SDK-only
        "scheduledCall.error.cancelled" to "此通话已被取消。", // SDK-only
        "scheduledCall.error.forbidden" to "只有预约通话的人或聊天所有者可以修改。", // SDK-only
        "scheduledCall.error.network" to "无法打开通话，请重试。", // SDK-only
        "scheduledCall.error.notFound" to "找不到该通话。", // SDK-only
        "scheduledCall.error.notMember" to "您不是此聊天的成员。", // SDK-only
        "scheduledCall.form.date" to "日期", // SDK-only
        "scheduledCall.form.description" to "说明（可选）", // SDK-only
        "scheduledCall.form.duration" to "时长", // SDK-only
        "scheduledCall.form.error.description" to "说明太长。", // SDK-only
        "scheduledCall.form.error.duration" to "请选择 5 分钟到 8 小时之间的时长。", // SDK-only
        "scheduledCall.form.error.save" to "无法保存通话，请重试。", // SDK-only
        "scheduledCall.form.error.start" to "请选择有效的日期和时间。", // SDK-only
        "scheduledCall.form.error.startPast" to "请选择未来的时间。", // SDK-only
        "scheduledCall.form.error.title" to "标题太长。", // SDK-only
        "scheduledCall.form.submitCreate" to "预约", // SDK-only
        "scheduledCall.form.submitEdit" to "保存更改", // SDK-only
        "scheduledCall.form.time" to "时间", // SDK-only
        "scheduledCall.form.timezone" to "您的时区：{tz}", // SDK-only
        "scheduledCall.form.title" to "标题", // SDK-only
        "scheduledCall.form.titleCreate" to "预约通话", // SDK-only
        "scheduledCall.form.titleEdit" to "编辑预约通话", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "通话", // SDK-only
        "scheduledCall.form.type" to "通话类型", // SDK-only
        "scheduledCall.joinOpensAt" to "您可从 {time} 起加入", // SDK-only
        "scheduledCall.kind.audio" to "语音通话", // SDK-only
        "scheduledCall.kind.video" to "视频通话", // SDK-only
        "scheduledCall.prejoin.busy" to "已有另一通话正在进行。", // SDK-only
        "scheduledCall.prejoin.cancelled" to "此通话已被取消。", // SDK-only
        "scheduledCall.prejoin.chat" to "位于 {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "此通话已结束。", // SDK-only
        "scheduledCall.prejoin.hint" to "点击“加入”之前不会共享任何内容。", // SDK-only
        "scheduledCall.prejoin.notOpen" to "您可从 {time} 起加入。", // SDK-only
        "scheduledCall.prejoin.title" to "预约通话", // SDK-only
        "scheduledCall.prejoin.unavailable" to "此聊天不支持通话。", // SDK-only
        "scheduledCall.status.cancelled" to "已取消", // SDK-only
        "scheduledCall.status.ended" to "已结束", // SDK-only
        "scheduledCall.status.open" to "可加入", // SDK-only
        "scheduledCall.status.updated" to "已更新", // SDK-only
        "scheduledCall.toast.cancelFailed" to "无法取消通话。", // SDK-only
        "scheduledCall.toast.cancelled" to "通话已取消", // SDK-only
        "scheduledCall.toast.scheduled" to "通话已预约", // SDK-only
        "scheduledCall.toast.updated" to "通话已更新", // SDK-only
        "search.clear" to "清除搜索",
        "search.members" to "搜索成员",
        "search.messages.archivedNote" to "这条消息早于此聊天中可用的历史记录，因此无法在原位显示。",
        "search.messages.archivedTitle" to "较早的消息",
        "search.messages.chat" to "聊天",
        "search.messages.count" to "找到 {count} 条",
        "search.messages.dateOrder" to "开始日期晚于结束日期。",
        "search.messages.empty" to "未找到消息",
        "search.messages.error" to "搜索失败。",
        "search.messages.filterClear" to "移除筛选",
        "search.messages.filterClearAll" to "清除筛选",
        "search.messages.filterSender" to "发送者",
        "search.messages.filterSenderPlaceholder" to "发送者姓名",
        "search.messages.filterSince" to "开始日期",
        "search.messages.filterUntil" to "结束日期",
        "search.messages.filters" to "筛选",
        "search.messages.hint" to "输入以搜索聊天记录",
        "search.messages.loadMore" to "显示更多",
        "search.messages.notFound" to "该消息太久远，无法加载。",
        "search.messages.placeholderAll" to "在所有聊天中搜索",
        "search.messages.placeholderChat" to "在此聊天中搜索",
        "search.messages.retry" to "重试",
        "search.messages.scope" to "搜索范围",
        "search.messages.scopeAll" to "全部",
        "search.messages.scopeChat" to "此聊天",
        "search.messages.searching" to "搜索中...",
        "search.messages.someone" to "某人",
        "search.messages.title" to "搜索消息",
        "search.messages.tooShort" to "请至少输入 {count} 个字符",
        "search.messages.you" to "你",
        "search.noResults" to "未找到成员",
        "search.placeholder" to "搜索...",
        "select.noOptions" to "未找到选项", // SDK-only
        "session.expiredBody" to "您的登录已失效，请重新登录以继续。",
        "session.expiredTitle" to "会话已过期",
        "settings.appearance.dark" to "深色",
        "settings.appearance.light" to "浅色",
        "settings.appearance.system" to "跟随系统",
        "settings.appearance.title" to "外观",
        "settings.blockedUsers.description" to "被您屏蔽的用户无法向您发送消息，也无法看到您何时在线。",
        "settings.blockedUsers.emptyState" to "您还没有屏蔽任何人。",
        "settings.blockedUsers.hint" to "被屏蔽的用户无法在私聊中联系你，其在群聊中的消息也会被隐藏。",
        "settings.blockedUsers.label" to "已屏蔽用户",
        "settings.blockedUsers.loadFailed" to "无法加载已屏蔽用户。",
        "settings.blockedUsers.title" to "已屏蔽用户",
        "settings.documentShares.currentShares" to "当前文档分享",
        "settings.documentShares.description" to "以下是您当前有效的文档分享链接。您可以分享或删除它们。",
        "settings.documentShares.emptyState" to "暂无分享，您可以点击“添加新分享”按钮来添加",
        "settings.documentShares.title" to "文档分享",
        "settings.export.failed" to "无法导出您的数据，请重试。", // SDK-only
        "settings.export.saved" to "您的数据已保存。", // SDK-only
        "settings.language.app" to "应用语言",
        "settings.language.appHint" to "界面语言。",
        "settings.language.appTitle" to "界面语言", // SDK-only
        "settings.language.chat" to "聊天语言",
        "settings.language.chatHint" to "消息会翻译成此语言。",
        "settings.language.chatTitle" to "将消息翻译为", // SDK-only
        "settings.logout.confirmMessage" to "您需要重新登录才能在此设备上使用聊天。", // SDK-only
        "settings.logout.confirmTitle" to "退出登录？", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "此操作将永久删除您的账户并退出登录，且无法撤销。", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "这将永久删除您的账户和数据，且无法撤销。",
        "settings.manageData.deleteConfirmTitle" to "删除您的账户？",
        "settings.manageData.deleteDescription" to "仅当您希望从我们的系统中永久删除您的账户及数据时才使用此功能。",
        "settings.manageData.deleteDisclosure" to "由于分布式账本技术的不可篡改特性，社区运营的网络节点可能仍会保留您账户生成的历史交易记录；但您的个人身份信息，如姓名、电子邮箱、键值存储等将被移除。您的所有数字资产都将丢失。",
        "settings.manageData.deleteFailed" to "无法删除您的账户，请稍后重试。",
        "settings.manageData.deleteLabel" to "删除您的账户",
        "settings.manageData.deleting" to "正在删除...", // SDK-only
        "settings.manageData.downloadDescription" to "您的数据归您所有。点击下方按钮下载您的数据副本",
        "settings.manageData.downloadFailed" to "无法下载您的数据，请稍后重试。",
        "settings.manageData.downloadLabel" to "下载您的数据",
        "settings.manageData.rowHint" to "下载数据副本，或删除您的账户", // SDK-only
        "settings.manageData.section.export" to "您的数据", // SDK-only
        "settings.manageData.title" to "管理数据",
        "settings.menu.title" to "设置",
        "settings.notifications.push" to "推送通知",
        "settings.notifications.pushHint" to "即使应用已关闭，新消息和来电也会唤醒此设备。",
        "settings.notifications.pushHintNoCalls" to "即使应用已关闭，新消息也会唤醒此设备。",
        "settings.notifications.title" to "通知",
        "settings.password.again" to "再次输入新密码",
        "settings.password.changed" to "密码已修改",
        "settings.password.confirm" to "确认新密码", // SDK-only
        "settings.password.current" to "当前密码",
        "settings.password.failed" to "无法修改密码",
        "settings.password.hint" to "下次登录时请使用新密码。",
        "settings.password.mismatch" to "两次输入的密码不一致",
        "settings.password.new" to "新密码",
        "settings.password.sameAsCurrent" to "必须与当前密码不同",
        "settings.password.saved" to "密码已更改。", // SDK-only
        "settings.password.submit" to "修改密码",
        "settings.password.title" to "修改密码",
        "settings.password.tooShort" to "至少 {min} 个字符",
        "settings.password.wrongCurrent" to "当前密码不正确",
        "settings.profileShares.currentShares" to "当前资料分享",
        "settings.profileShares.description" to "以下是您当前有效的资料分享链接。您可以分享或删除它们。",
        "settings.profileShares.title" to "资料分享",
        "settings.referrals.enterReferralCode" to "或输入您的推荐码以赚取代币",
        "settings.referrals.giftPart1" to "赠送好友 25",
        "settings.referrals.giftPart2" to "并获得 25",
        "settings.referrals.giftPart3" to "用您的专属邀请码向好友发送邀请。",
        "settings.referrals.title" to "推荐",
        "settings.referrals.yourCode" to "您的邀请码",
        "settings.section.privacy" to "隐私与数据", // SDK-only
        "settings.shares.listOfShares" to "分享列表",
        "settings.visibility.documentsLabel" to "文档可见性",
        "settings.visibility.full" to "全部（默认）",
        "settings.visibility.fullDescription" to "向所有能查看您资料的人显示全部文档。",
        "settings.visibility.individual" to "单独",
        "settings.visibility.individualDescription" to "您需要单独分享每个文档，其他人才能查看。",
        "settings.visibility.open" to "公开（默认）",
        "settings.visibility.openDescription" to "任何打开您资料链接或扫描您二维码的人都可以查看您的资料。",
        "settings.visibility.profileLabel" to "资料可见性",
        "settings.visibility.restricted" to "受限",
        "settings.visibility.restrictedDescription" to "只有获得您许可或持有临时安全链接的用户才能查看您的资料。",
        "settings.visibility.rowHint" to "选择谁可以查看您的资料和文档", // SDK-only
        "settings.visibility.title" to "可见性",
        "sort.name" to "名字",
        "sort.surname" to "姓氏",
        "status.banned" to "已封禁",
        "status.connecting" to "连接中…",
        "status.noInternet" to "无网络连接",
        "tabs.chats" to "聊天", // SDK-only
        "tabs.files" to "文件", // SDK-only
        "tabs.label" to "侧边栏分区", // SDK-only
        "thread.alsoSendTo" to "同时发送到",
        "thread.title" to "话题",
        "toast.blockFailed" to "屏蔽该用户失败。",
        "toast.blockedSuccess" to "已屏蔽该用户。可在\"设置 → 已屏蔽用户\"中解除屏蔽。",
        "toast.chatDeletedSuccess" to "聊天已成功删除",
        "toast.chatInfoUpdated" to "聊天信息已更新。", // SDK-only
        "toast.copied" to "已复制到剪贴板！",
        "toast.copyFailed" to "复制失败",
        "toast.couldNotOpenPrivateChat" to "无法打开新的私聊",
        "toast.couldNotResolveRecipient" to "无法识别收件人",
        "toast.error" to "错误",
        "toast.failedToAddUser" to "添加用户失败。",
        "toast.failedToCreateCall" to "创建通话失败",
        "toast.failedToCreatePrivateChat" to "创建私聊失败",
        "toast.failedToCreateRoom" to "创建房间失败",
        "toast.failedToDeleteChat" to "删除聊天失败",
        "toast.failedToDeleteUser" to "删除用户失败。",
        "toast.failedToUpdateChat" to "无法更新聊天信息，请重试。", // SDK-only
        "toast.failedToUploadImage" to "图片上传失败",
        "toast.invalidCredentials" to "凭据无效",
        "toast.leaveFailed" to "无法退出此聊天",
        "toast.loginErrorMessage" to "登录过程中发生错误",
        "toast.loginErrorTitle" to "登录错误",
        "toast.loginFailedTitle" to "登录失败",
        "toast.loginSuccessfulTitle" to "登录成功",
        "toast.muteFailed" to "Could not update notifications for this chat",
        "toast.reportAlreadySent" to "你已举报过此聊天，我们的管理员会进行审核。",
        "toast.reportFailed" to "无法发送举报，请重试。",
        "toast.reportSent" to "举报已发送，谢谢。",
        "toast.roomCreatedSuccess" to "聊天室创建成功！",
        "toast.roomCreating" to "正在创建聊天室...",
        "toast.roomCreationTitle" to "创建聊天室",
        "toast.roomImageUpdated" to "聊天室图片更新成功",
        "toast.saveFailed" to "无法保存文件。",
        "toast.saveFailedNamed" to "无法保存文件：{name}",
        "toast.saveSuccessful" to "保存成功",
        "toast.success" to "成功！",
        "toast.successTitle" to "成功",
        "toast.unblockFailed" to "解除屏蔽失败。",
        "toast.unmuteFailed" to "取消静音失败。", // SDK-only
        "toast.userAddedToRoom" to "{userName} 已被添加到聊天室。",
        "toast.userRemovedFromRoom" to "{userId} 已被移出聊天室。",
        "toast.usersAddedSuccess" to "用户添加成功！",
        "toast.welcomeBack" to "欢迎回来！",
        "translation.enableToggleDisclaimer" to "如果之前未启用翻译，只有从现在开始发送的新消息才会被翻译。",
        "translation.enableToggleLabel" to "翻译我的消息",
        "translation.failed" to "无法翻译",
        "translation.machineNotice" to "机器翻译 · 可能有误",
        "translation.modeAuto" to "自动",
        "translation.modeLabel" to "翻译显示方式",
        "translation.modeManual" to "手动",
        "translation.translating" to "翻译中…",
        "ts.age.cancel" to "取消", // SDK-only
        "ts.age.confirm" to "确认", // SDK-only
        "ts.age.dateOfBirth" to "出生日期", // SDK-only
        "ts.age.description" to "部分内容仅向成年人显示。请输入您的出生日期以继续。系统只会保存您的出生年份。", // SDK-only
        "ts.age.error" to "无法保存您的出生日期，请重试。", // SDK-only
        "ts.age.invalid" to "请输入有效的出生日期。", // SDK-only
        "ts.age.locked" to "您的年龄已设置，无法在此更改。请联系管理员。", // SDK-only
        "ts.age.title" to "确认您的年龄", // SDK-only
        "ts.media.removed" to "已被管理员移除", // SDK-only
        "ts.message.blurred" to "已隐藏：可能含有冒犯性内容。点击查看", // SDK-only
        "ts.message.blurredPersonal" to "已隐藏：可能包含个人或健康信息。点击查看", // SDK-only
        "ts.message.blurredPersonalShort" to "已隐藏：可能包含个人或健康信息", // SDK-only
        "ts.message.blurredShort" to "已隐藏：可能含有冒犯性内容", // SDK-only
        "ts.message.hidden" to "消息已被管理员隐藏", // SDK-only
        "ts.sensitive.checking" to "正在检查...", // SDK-only
        "ts.sensitive.hide" to "隐藏", // SDK-only
        "ts.sensitive.hideAgain" to "重新模糊此内容", // SDK-only
        "ts.sensitive.overlay" to "敏感内容。点击查看", // SDK-only
        "ts.sensitive.unavailable" to "您的账户无法查看此内容。", // SDK-only
        "ts.upload.blocked" to "此文件可能包含露骨内容，无法发送。", // SDK-only
        "ts.upload.blockedTitle" to "文件未发送", // SDK-only
        "user.suspendedAccount" to "已停用的账户", // SDK-only
        "user.unknown" to "未知用户",
        "validation.invalidEmail" to "邮箱格式无效",
        "validation.passwordTooShort" to "密码至少需要 6 个字符",
        "validation.wrongCredentials" to "您输入的信息有误。请重试",
        "video.cantPlay" to "无法播放此视频",
        "video.cantPlayHint" to "点击上方的保存图标下载。",
    )
}
