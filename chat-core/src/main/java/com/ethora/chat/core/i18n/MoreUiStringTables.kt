// Captions for the languages added with RN 26.12: ar, id, it, ja, ko, tr, uk, vi.
// Same rules as UiStringTables.kt. SDK-only keys that no Android screen shows are left out here
// and fall back to English.
package com.ethora.chat.core.i18n

internal object MoreUiStringTables {
    fun arabic(): Map<String, String> = mapOf(
        "account.archived.description" to "لم يعد هذا الحساب نشطًا.", // SDK-only
        "account.archived.title" to "الحساب غير متاح", // SDK-only
        "account.blocked.signOut" to "تسجيل الخروج", // SDK-only
        "account.suspended.description" to "تم تعليق هذا الحساب.", // SDK-only
        "account.suspended.descriptionUntil" to "تم تعليق هذا الحساب حتى {date}.", // SDK-only
        "account.suspended.messageLabel" to "رسالة من المسؤول", // SDK-only
        "account.suspended.reason.child_safety" to "سلامة الأطفال", // SDK-only
        "account.suspended.reason.other" to "غير ذلك", // SDK-only
        "account.suspended.reason.security" to "أسباب أمنية", // SDK-only
        "account.suspended.reason.spam" to "رسائل مزعجة أو إساءة", // SDK-only
        "account.suspended.reason.terms_violation" to "انتهاك شروط الخدمة", // SDK-only
        "account.suspended.reasonLabel" to "السبب", // SDK-only
        "account.suspended.supportLabel" to "التواصل مع الدعم", // SDK-only
        "account.suspended.title" to "الحساب معلّق", // SDK-only
        "action.account" to "الحساب",
        "action.add" to "إضافة",
        "action.addMembers" to "إضافة أعضاء",
        "action.addMoreUsers" to "إضافة مزيد من المستخدمين",
        "action.addNewShare" to "إضافة رابط مشاركة جديد",
        "action.addPhoto" to "إضافة صورة", // SDK-only
        "action.addUsers" to "إضافة مستخدمين",
        "action.appointAsAdmin" to "تعيين كمسؤول",
        "action.audioCall" to "مكالمة صوتية",
        "action.back" to "رجوع",
        "action.backToCreation" to "العودة إلى الإنشاء",
        "action.block" to "حظر المستخدم",
        "action.call" to "مكالمة",
        "action.cancel" to "إلغاء",
        "action.changePhoto" to "تغيير الصورة", // SDK-only
        "action.close" to "إغلاق",
        "action.copyUserId" to "نسخ معرّف المستخدم",
        "action.create" to "إنشاء",
        "action.delete" to "حذف",
        "action.deleteAndLeave" to "حذف ومغادرة",
        "action.deleteChat" to "حذف الدردشة",
        "action.deleteMyAccount" to "حذف حسابي",
        "action.edit" to "تعديل",
        "action.editProfile" to "تعديل الملف الشخصي", // SDK-only
        "action.encryptedMessage" to "رسالة مشفّرة",
        "action.jumpToLatest" to "الانتقال إلى أحدث الرسائل",
        "action.leave" to "مغادرة",
        "action.logOut" to "تسجيل الخروج",
        "action.message" to "رسالة",
        "action.moreOptions" to "مزيد من الخيارات",
        "action.mute" to "كتم",
        "action.muted" to "تم الكتم",
        "action.newChat" to "دردشة جديدة",
        "action.no" to "لا",
        "action.openSettings" to "فتح الإعدادات",
        "action.removePhoto" to "إزالة الصورة", // SDK-only
        "action.reply" to "رد",
        "action.report" to "إبلاغ",
        "action.retry" to "إعادة المحاولة",
        "action.save" to "حفظ",
        "action.search" to "بحث",
        "action.send" to "إرسال",
        "action.share" to "مشاركة",
        "action.showOriginal" to "إظهار الأصل",
        "action.submit" to "إرسال",
        "action.translate" to "ترجمة",
        "action.unban" to "إلغاء الحظر",
        "action.unblock" to "إلغاء الحظر",
        "action.unmute" to "إلغاء الكتم",
        "action.unmuted" to "تم إلغاء الكتم",
        "action.videoCall" to "مكالمة فيديو",
        "action.yes" to "نعم",
        "attach.photosAndVideos" to "الصور ومقاطع الفيديو",
        "attach.takePhoto" to "التقاط صورة",
        "attach.uploadFile" to "تحميل ملف",
        "attach.viewLibrary" to "عرض المكتبة",
        "attachment.count" to "المرفقات: {count}",
        "attachment.limit" to "الحد الأقصى لعدد الملفات المرفقة في الرسالة الواحدة: {count}",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "ملفات أخرى: {count}",
        "attachment.next" to "الملف التالي",
        "attachment.position" to "{index} من {total}",
        "attachment.previous" to "الملف السابق",
        "attachment.remove" to "إزالة الملف",
        "attachment.retryUpload" to "إعادة المحاولة",
        "attachment.tooLarge" to "حجم «{name}» يتجاوز الحد الأقصى ({max})",
        "attachment.uploadFailed" to "فشل التحميل",
        "auth.anonymousLoginMessage" to "تم تسجيل دخولك كمجهول!",
        "auth.anonymousTextOnly" to "يمكن إرسال رسائل نصية فقط",
        "auth.loginAnonymously" to "تسجيل الدخول كمجهول",
        "auth.loginButton" to "تسجيل الدخول إلى Ethora Chat",
        "auth.loginWithGoogle" to "تسجيل الدخول عبر Google",
        "auth.noAccount" to "ليس لديك حساب؟",
        "auth.orDelimiter" to "أو",
        "auth.signUp" to "إنشاء حساب في Ethora",
        "booking.a11y.earlier" to "وقت أبكر",
        "booking.a11y.later" to "وقت لاحق",
        "booking.a11y.nextDay" to "اليوم التالي",
        "booking.a11y.previousDay" to "اليوم السابق",
        "booking.action.cancelCall" to "إلغاء المكالمة",
        "booking.action.close" to "إغلاق",
        "booking.action.create" to "جدولة",
        "booking.action.edit" to "تعديل",
        "booking.action.join" to "انضمام",
        "booking.action.keepCall" to "الإبقاء على المكالمة",
        "booking.action.save" to "حفظ",
        "booking.action.schedule" to "جدولة مكالمة",
        "booking.calendar.add" to "إضافة إلى التقويم",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "ملف .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "يمكنك الانضمام بدءًا من {time}",
        "booking.card.starts" to "{date} في {time}",
        "booking.confirm.cancelMessage" to "سيرى جميع من في الدردشة أنها أُلغيت.",
        "booking.confirm.cancelTitle" to "هل تريد إلغاء هذه المكالمة؟",
        "booking.duration.minutes" to "{n} د",
        "booking.error.busy" to "أنهِ مكالمتك الحالية أولًا",
        "booking.error.callsOff" to "المكالمات متوقفة",
        "booking.error.cancel" to "تعذّر إلغاء المكالمة",
        "booking.error.cancelled" to "أُلغيت هذه المكالمة",
        "booking.error.failed" to "تعذّر تحميل المكالمة. حاول مرة أخرى.",
        "booking.error.joinFailed" to "تعذّر بدء المكالمة",
        "booking.error.notFound" to "لم يُعثر على المكالمة",
        "booking.error.notMember" to "لست عضوًا في هذه الدردشة",
        "booking.error.openLink" to "تعذّر فتح الرابط",
        "booking.error.pastTime" to "اختر وقتًا في المستقبل",
        "booking.error.save" to "تعذّر حفظ المكالمة",
        "booking.field.date" to "التاريخ",
        "booking.field.duration" to "المدة",
        "booking.field.kind" to "النوع",
        "booking.field.notes" to "ملاحظات",
        "booking.field.notesPlaceholder" to "اختياري",
        "booking.field.time" to "الوقت",
        "booking.field.title" to "العنوان",
        "booking.prejoin.hint" to "لا تبدأ المكالمة إلا عندما تضغط على «انضمام».",
        "booking.prejoin.joinFrom" to "يبدأ الانضمام في {time}",
        "booking.prejoin.title" to "مكالمة مجدولة",
        "booking.scheduleCallLabel" to "جدولة مكالمة",
        "booking.sheet.createTitle" to "جدولة مكالمة",
        "booking.sheet.editTitle" to "تعديل المكالمة المجدولة",
        "booking.state.cancelled" to "أُلغيت",
        "booking.state.ended" to "انتهت",
        "booking.state.inProgress" to "جارية الآن",
        "booking.state.startingSoon" to "تبدأ قريبًا",
        "booking.state.upcoming" to "مجدولة",
        "booking.state.updated" to "تم التحديث",
        "booking.toast.cancelled" to "تم إلغاء المكالمة",
        "booking.toast.scheduled" to "تمت جدولة المكالمة",
        "booking.toast.updated" to "تم تحديث المكالمة",
        "call.action.accept" to "قبول",
        "call.action.cancel" to "إلغاء",
        "call.action.decline" to "رفض",
        "call.action.dismiss" to "إغلاق",
        "call.action.expand" to "توسيع المكالمة",
        "call.action.fillVideo" to "ملء الشاشة بالفيديو",
        "call.action.fitVideo" to "عرض الفيديو كاملًا",
        "call.action.hangUp" to "إنهاء المكالمة",
        "call.action.minimize" to "تصغير المكالمة",
        "call.action.muteMic" to "كتم الميكروفون",
        "call.action.speakerOff" to "إيقاف مكبر الصوت",
        "call.action.speakerOn" to "تشغيل مكبر الصوت",
        "call.action.startAudioCall" to "بدء مكالمة صوتية",
        "call.action.startCamera" to "تشغيل الكاميرا",
        "call.action.startVideoCall" to "بدء مكالمة فيديو",
        "call.action.stopCamera" to "إيقاف الكاميرا",
        "call.action.swapVideo" to "تبديل موضعي الفيديو",
        "call.action.switchCamera" to "تبديل الكاميرا",
        "call.action.unmuteMic" to "إلغاء كتم الميكروفون",
        "call.audioCall" to "مكالمة صوتية",
        "call.calling" to "جارٍ الاتصال...",
        "call.callingIn" to "مكالمة من {caller} في {room}",
        "call.connecting" to "جارٍ إنشاء الاتصال...",
        "call.connectingToRoom" to "جارٍ الاتصال بالغرفة",
        "call.declined" to "مكالمة مرفوضة",
        "call.durationMin" to "{n} د",
        "call.durationMinSec" to "{m} د {s} ث",
        "call.durationSec" to "{n} ث",
        "call.error.connectFailed" to "تعذّر الاتصال بالمكالمة",
        "call.error.deviceBlocked" to "الوصول إلى الكاميرا/الميكروفون محظور. اسمح به من الإعدادات، ثم حاول مرة أخرى.",
        "call.error.deviceGeneric" to "تعذّر الوصول إلى الكاميرا أو الميكروفون.",
        "call.error.deviceInUse" to "الكاميرا أو الميكروفون قيد الاستخدام بالفعل في تطبيق آخر.",
        "call.error.deviceNotFound" to "لم يُعثر على كاميرا أو ميكروفون على هذا الجهاز.",
        "call.error.missingConfig" to "المكالمات غير متاحة: رمز المكالمة المميّز أو عنوان URL للخادم مفقود.",
        "call.error.missingLivekitUrl" to "المكالمات غير متاحة: livekitUrl مفقود في config.videoCalls",
        "call.error.noAnswerTimeout" to "لا رد، انتهت مهلة المكالمة",
        "call.error.p2pConnect" to "تعذّر توصيل المكالمة",
        "call.error.p2pConnectionLost" to "انقطع الاتصال",
        "call.error.p2pNoPeer" to "تعذّر الوصول إلى المشارك الآخر",
        "call.error.p2pPeerMedia" to "تعذّر على الطرف الآخر الوصول إلى الكاميرا أو الميكروفون",
        "call.error.p2pSetup" to "تعذّر إعداد المكالمة",
        "call.error.sdkMissing" to "المكالمات غير متاحة: حزم LiveKit غير مثبّتة في هذا التطبيق.",
        "call.failed" to "فشلت المكالمة",
        "call.groupAudioCall" to "مكالمة صوتية جماعية",
        "call.groupVideoCall" to "مكالمة فيديو جماعية",
        "call.incoming" to "مكالمة واردة",
        "call.incomingAudio" to "مكالمة صوتية واردة",
        "call.incomingGroupAudio" to "مكالمة صوتية جماعية واردة",
        "call.incomingGroupVideo" to "مكالمة فيديو جماعية واردة",
        "call.incomingNeutral" to "مكالمة واردة",
        "call.incomingVideo" to "مكالمة فيديو واردة",
        "call.missed" to "مكالمة فائتة",
        "call.noAnswer" to "لا رد",
        "call.notification.cameraOff" to "إيقاف الكاميرا",
        "call.notification.cameraOn" to "تشغيل الكاميرا",
        "call.notification.mute" to "كتم الصوت",
        "call.notification.ongoing" to "مكالمة جارية",
        "call.notification.ongoingVideo" to "مكالمة فيديو جارية",
        "call.notification.unmute" to "إلغاء كتم الصوت",
        "call.outgoing" to "مكالمة صادرة",
        "call.participant.default" to "مشارك",
        "call.participant.micOff" to "الميكروفون متوقف",
        "call.participant.you" to "أنت",
        "call.peerMuted" to "ميكروفون {name} مكتوم",
        "call.selfMuted" to "الميكروفون لديك مكتوم",
        "call.status.cameraOff" to "الكاميرا متوقفة",
        "call.status.connecting" to "جارٍ إنشاء الاتصال...",
        "call.status.inCall" to "في مكالمة",
        "call.status.participants" to "المشاركون: {count}",
        "call.status.reconnecting" to "جارٍ إعادة الاتصال...",
        "call.status.speaking" to "يتحدث الآن: {names}",
        "call.status.waitingForOthers" to "في انتظار الآخرين...",
        "call.status.waitingForPeer" to "في انتظار الطرف الآخر",
        "call.title" to "مكالمة",
        "call.tryAgainLater" to "حاول مرة أخرى لاحقًا",
        "call.unknownCaller" to "متصل غير معروف",
        "call.videoCall" to "مكالمة فيديو",
        "common.or" to "أو", // SDK-only
        "connection.connecting" to "جارٍ الاتصال…",
        "connection.errorBody" to "حدث خطأ ما أثناء الاتصال بالدردشة.",
        "connection.errorTitle" to "خطأ في الاتصال",
        "connection.retrying" to "انقطع الاتصال. جارٍ إعادة المحاولة...",
        "connection.updating" to "جارٍ التحديث…",
        "date.today" to "اليوم",
        "date.yesterday" to "أمس",
        "e2ee.devices.copied" to "تم نسخ البصمة",
        "e2ee.devices.hint" to "قارن البصمة بتلك المعروضة على جهاز الطرف الآخر. لا تضع علامة «تم التحقق» إلا إذا تطابقتا.",
        "e2ee.devices.loading" to "جارٍ تحميل الأجهزة…",
        "e2ee.devices.none" to "لم يفتح أي دردشة مشفّرة بعد",
        "e2ee.devices.noneOwn" to "لا توجد أجهزة أخرى",
        "e2ee.devices.otherDevices" to "الأجهزة الأخرى",
        "e2ee.devices.thisDevice" to "هذا الجهاز",
        "e2ee.devices.title" to "التشفير التام بين الطرفين",
        "e2ee.devices.unavailable" to "التشفير لا يعمل على هذا الجهاز حاليًا",
        "e2ee.notEncrypted" to "غير مشفّرة",
        "e2ee.notEncryptedHint" to "أُرسلت من دون تشفير تام بين الطرفين، لأن أيًا من المستلمين لم ينشر مفتاحًا بعد.",
        "e2ee.otherDevice" to "مشفّرة لجهاز آخر",
        "e2ee.roomEncrypted" to "تشفير تام بين الطرفين",
        "e2ee.sendUnavailable" to "هذه الدردشة مشفّرة تشفيرًا تامًا بين الطرفين. الإرسال من تطبيق الهاتف غير متاح بعد.",
        "e2ee.trust.blind" to "لم يتم التحقق منه",
        "e2ee.trust.distrust" to "إلغاء الوثوق",
        "e2ee.trust.prompt" to "الجهاز {id}",
        "e2ee.trust.reset" to "مسح العلامة",
        "e2ee.trust.untrusted" to "غير موثوق",
        "e2ee.trust.verified" to "تم التحقق منه",
        "e2ee.trust.verify" to "وضع علامة «تم التحقق»",
        "e2ee.undecryptable" to "تعذّر فك تشفير هذه الرسالة",
        "e2ee.unsupportedMessage" to "رسالة مشفّرة. لا يمكن لهذا الإصدار من التطبيق قراءتها بعد.",
        "error.boundary.retry" to "حاول مرة أخرى", // SDK-only
        "field.additionalDetails" to "تفاصيل إضافية",
        "field.email" to "البريد الإلكتروني",
        "field.firstName" to "الاسم الأول",
        "field.lastName" to "اسم العائلة",
        "field.password" to "كلمة المرور",
        "field.referralCode" to "رمز الإحالة الخاص بك",
        "files.action.delete" to "حذف", // SDK-only
        "files.action.retry" to "إعادة المحاولة", // SDK-only
        "files.filter.documents" to "المستندات", // SDK-only
        "files.filter.media" to "الوسائط", // SDK-only
        "header.action.back" to "رجوع", // SDK-only
        "header.action.startAudioCall" to "بدء مكالمة صوتية", // SDK-only
        "header.action.startVideoCall" to "بدء مكالمة فيديو", // SDK-only
        "header.chatMenu" to "قائمة الدردشة", // SDK-only
        "header.menu" to "القائمة", // SDK-only
        "header.userCountPlural" to "المستخدمون: {count}",
        "header.userCountSingular" to "المستخدمون: {count}",
        "input.placeholder" to "اكتب رسالة",
        "input.recording" to "جارٍ التسجيل…",
        "language.select" to "اختيار اللغة",
        "lastMessage.voice" to "رسالة صوتية",
        "login.defaultAccount" to "الدخول بالحساب الافتراضي",
        "login.loadFailed" to "حدث خطأ أثناء تحميل الدردشة. حاول مرة أخرى لاحقًا",
        "login.or" to "أو",
        "media.audioPause" to "إيقاف الرسالة الصوتية مؤقتًا",
        "media.audioPlay" to "تشغيل الرسالة الصوتية",
        "media.audioSpeed" to "سرعة التشغيل",
        "media.audioUnavailable" to "المقطع الصوتي غير متاح",
        "media.retry" to "حاول مرة أخرى", // SDK-only
        "media.sealedDownload" to "تنزيل وفك التشفير",
        "media.sealedDownloadFailed" to "فشل التنزيل: اضغط لإعادة المحاولة",
        "media.sealedDownloading" to "جارٍ فك التشفير…",
        "media.sealedFile" to "ملف مشفّر",
        "media.sealedUnavailable" to "تعذّر فتح المرفق المشفّر",
        "media.sealedUnsupported" to "لا يمكن فتحه في هذا الإصدار من التطبيق بعد",
        "media.unsupported" to "نوع وسائط غير مدعوم",
        "media.uploading" to "جارٍ التحميل...",
        "media.videoPlay" to "تشغيل الفيديو",
        "menu.logout" to "تسجيل الخروج",
        "menu.logoutConfirm" to "هل تريد بالتأكيد تسجيل الخروج؟",
        "menu.newChat" to "دردشة جديدة",
        "menu.profile" to "الملف الشخصي",
        "menu.settings" to "الإعدادات",
        "message.blockedUser" to "ألغِ الحظر لرؤية الرسائل.",
        "message.blockedUserName" to "مستخدم محظور",
        "message.deleted" to "تم حذف الرسالة",
        "message.deletedNotice" to "تم حذف هذه الرسالة",
        "message.editTitle" to "تعديل الرسالة",
        "message.edited" to "معدّلة",
        "message.failedRetry" to "! فشل الإرسال: اضغط لإعادة المحاولة",
        "message.newMessages" to "رسائل جديدة",
        "message.receipt.delivered" to "تم التسليم",
        "message.receipt.deliveredTo" to "سُلّمت إلى {names}",
        "message.receipt.read" to "قُرئت",
        "message.receipt.readBy" to "قرأها {names}",
        "message.receipt.sent" to "أُرسلت",
        "message.remove" to "إزالة", // SDK-only
        "message.retry" to "إعادة المحاولة", // SDK-only
        "message.retryAriaLabel" to "إعادة محاولة إرسال هذه الرسالة",
        "message.sending" to "جارٍ الإرسال...",
        "modal.addMembers.title" to "إضافة عضو جديد",
        "modal.addMembers.userIdPlaceholder" to "أدخل معرّف المستخدم",
        "modal.block.message" to "لن ترى رسائله بعد الآن، وستُخفى دردشاتك الخاصة معه. سيُبلَّغ مشرفو هذا التطبيق لمراجعة المحتوى الذي ينشره.",
        "modal.block.title" to "هل تريد حظر هذا المستخدم؟",
        "modal.chatProfile.aboutSection" to "نبذة", // SDK-only
        "modal.chatProfile.addMembers" to "إضافة أعضاء",
        "modal.chatProfile.chatName" to "اسم الدردشة", // SDK-only
        "modal.chatProfile.chatType" to "نوع الدردشة",
        "modal.chatProfile.description" to "الوصف",
        "modal.chatProfile.media" to "الوسائط",
        "modal.chatProfile.mediaEmpty" to "لا توجد صور أو مقاطع فيديو بعد",
        "modal.chatProfile.memberCountPlural" to "الأعضاء: {count}",
        "modal.chatProfile.memberCountSingular" to "الأعضاء: {count}",
        "modal.chatProfile.memberListUnavailable" to "قائمة الأعضاء غير متاحة",
        "modal.chatProfile.membersLabel" to "الأعضاء: {count}",
        "modal.chatProfile.membersLoadingAll" to "جارٍ تحميل جميع الأعضاء...",
        "modal.chatProfile.membersUnavailable" to "قائمة الأعضاء غير متاحة",
        "modal.chatProfile.notifications" to "الإشعارات", // SDK-only
        "modal.chatProfile.removeMember" to "هل تريد الإزالة من هذه الدردشة؟",
        "modal.chatProfile.removePhoto" to "إزالة الصورة",
        "modal.chatProfile.searchMembers" to "البحث عن الأعضاء", // SDK-only
        "modal.chatProfile.title" to "ملف الدردشة",
        "modal.deleteChat.title" to "هل تريد حذف هذه الدردشة؟",
        "modal.deleteMessage.description" to "هل تريد بالتأكيد حذف هذه الرسالة؟",
        "modal.deleteMessage.title" to "حذف الرسالة",
        "modal.filePreview.close" to "إغلاق", // SDK-only
        "modal.filePreview.retry" to "حاول مرة أخرى", // SDK-only
        "modal.filePreview.title" to "معاينة الملف",
        "modal.leaveChat.description" to "هل تريد بالتأكيد مغادرة هذه الدردشة؟",
        "modal.leaveChat.descriptionNamed" to "هل تريد بالتأكيد مغادرة {name}؟",
        "modal.leaveChat.title" to "مغادرة الدردشة",
        "modal.newChat.chatTypePlaceholder" to "اختر نوع الدردشة",
        "modal.newChat.createButton" to "إنشاء دردشة جديدة",
        "modal.newChat.descriptionPlaceholder" to "الوصف (اختياري)",
        "modal.newChat.nameTooShort" to "يجب ألا يقل اسم الدردشة عن 3 أحرف.",
        "modal.newChat.roomNamePlaceholder" to "اسم الدردشة",
        "modal.newChat.selectUsersTitle" to "اختر المستخدمين لإضافتهم إلى الدردشة",
        "modal.newChat.title" to "إنشاء دردشة جديدة",
        "modal.profile.about" to "نبذة",
        "modal.profile.documents" to "المستندات",
        "modal.profile.language" to "اللغة",
        "modal.profile.languageHint" to "اللغة المستخدمة للواجهة وترجمة الرسائل", // SDK-only
        "modal.profile.media" to "الوسائط",
        "modal.profile.noDescription" to "لا يوجد وصف",
        "modal.profile.noFiles" to "لا يوجد شيء هنا بعد",
        "modal.profile.preferences" to "التفضيلات", // SDK-only
        "modal.profile.title" to "الملف الشخصي",
        "modal.report.chatTitle" to "الإبلاغ عن الدردشة",
        "modal.report.messageTitle" to "الإبلاغ عن الرسالة",
        "modal.report.otherDetails" to "أدخل تفاصيل إضافية ذات صلة ببلاغك.",
        "modal.selectUsers.searchPlaceholder" to "البحث عن مستخدمين...",
        "modal.selectUsers.title" to "اختيار المستخدمين (20 كحد أقصى)",
        "notification.attachments" to "المرفقات: {count}", // SDK-only
        "notification.audio" to "رسالة صوتية", // SDK-only
        "notification.newMessage" to "رسالة جديدة", // SDK-only
        "notification.saved" to "تم الحفظ",
        "notification.senderFallback" to "رسالة جديدة",
        "peer.suspended.badge" to "معلّق", // SDK-only
        "peer.suspended.notDelivered" to "لم تُسلَّم: هذا الحساب معلّق", // SDK-only
        "peer.suspended.notice" to "هذا الحساب معلّق. لا يمكنك مراسلته أو الاتصال به.", // SDK-only
        "permission.camera" to "يلزم إذن الوصول إلى الكاميرا لالتقاط الصور ومقاطع الفيديو.",
        "permission.deniedTitle" to "تم رفض الإذن",
        "permission.gallery" to "يلزم إذن الوصول إلى المعرض لاختيار الصور ومقاطع الفيديو.",
        "permission.microphone" to "يلزم إذن الوصول إلى الميكروفون لتسجيل الرسائل الصوتية.",
        "permission.photoLibrary" to "يلزم إذن الوصول إلى مكتبة الصور لاختيار الصور.",
        "permission.requiredTitle" to "الإذن مطلوب",
        "permission.saveFile" to "يلزم إذن الوصول إلى التخزين لحفظ الملف.",
        "permission.saveToGallery" to "يلزم إذن الوصول إلى التخزين لحفظ الملفات في المعرض.",
        "presence.offline" to "غير متصل",
        "presence.online" to "متصل",
        "presence.onlineCount" to "المتصلون: {count}",
        "preview.document" to "مستند",
        "preview.documentHint" to "تعذّر عرض معاينة هنا. اضغط على أيقونة الحفظ أعلاه لتنزيل الملف.",
        "preview.pdfFailed" to "تعذّر تحميل ملف PDF:",
        "preview.unknownType" to "نوع غير معروف",
        "preview.unsupportedHint" to "لا يمكن معاينة هذا التنسيق هنا. اضغط على أيقونة الحفظ أعلاه لتنزيل الملف.",
        "publicChats.empty" to "لا توجد دردشات عامة لعرضها",
        "publicChats.emptyFilterMore" to "لا يوجد تطابق بين الدردشات المحمّلة حتى الآن. اعرض المزيد لمتابعة البحث.",
        "publicChats.error" to "تعذّر تحميل الدردشات العامة.",
        "publicChats.filter" to "تصفية الدردشات",
        "publicChats.join" to "انضمام",
        "publicChats.loading" to "جارٍ تحميل الدردشات...",
        "publicChats.open" to "فتح",
        "publicChats.title" to "استكشاف الدردشات",
        "report.category.childAbuse" to "إساءة معاملة الأطفال",
        "report.category.illegalDrugs" to "مخدرات غير قانونية",
        "report.category.other" to "غير ذلك",
        "report.category.personalDetails" to "بيانات شخصية",
        "report.category.pornography" to "مواد إباحية",
        "report.category.spam" to "محتوى مزعج",
        "report.category.violence" to "عنف",
        "room.choose.hint" to "اختر دردشة لبدء المراسلة.",
        "room.choose.title" to "ابدأ محادثة",
        "room.created" to "تم إنشاء الغرفة",
        "room.empty" to "هذه الدردشة فارغة",
        "room.empty.hint" to "كن أول من يبدأها.",
        "roomList.title" to "الدردشات",
        "rooms.empty" to "لا توجد دردشات بعد", // SDK-only
        "rooms.noResults" to "لم يتم العثور على دردشات", // SDK-only
        "scheduledCall.action.cancel" to "إلغاء المكالمة", // SDK-only
        "scheduledCall.action.edit" to "تعديل", // SDK-only
        "scheduledCall.action.join" to "انضمام", // SDK-only
        "scheduledCall.action.joinCall" to "انضمام", // SDK-only
        "scheduledCall.action.schedule" to "جدولة مكالمة", // SDK-only
        "scheduledCall.calendar.add" to "إضافة إلى التقويم", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "ملف .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "إلغاء المكالمة", // SDK-only
        "scheduledCall.cancelConfirm.description" to "سيرى جميع من في الدردشة أنها أُلغيت.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "الإبقاء على المكالمة", // SDK-only
        "scheduledCall.cancelConfirm.title" to "هل تريد إلغاء هذه المكالمة؟", // SDK-only
        "scheduledCall.default.title" to "مكالمة", // SDK-only
        "scheduledCall.duration.hour" to "{n} س", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} س {m} د", // SDK-only
        "scheduledCall.duration.min" to "{n} د", // SDK-only
        "scheduledCall.error.cancelled" to "أُلغيت هذه المكالمة", // SDK-only
        "scheduledCall.error.forbidden" to "لا يمكن تغيير المكالمة إلا لمن جدولها أو لمالك الدردشة.", // SDK-only
        "scheduledCall.error.network" to "تعذّر تحميل المكالمة. حاول مرة أخرى.", // SDK-only
        "scheduledCall.error.notFound" to "لم يُعثر على المكالمة", // SDK-only
        "scheduledCall.error.notMember" to "لست عضوًا في هذه الدردشة", // SDK-only
        "scheduledCall.form.date" to "التاريخ", // SDK-only
        "scheduledCall.form.description" to "الوصف (اختياري)", // SDK-only
        "scheduledCall.form.duration" to "المدة", // SDK-only
        "scheduledCall.form.error.description" to "الوصف طويل جدًا.", // SDK-only
        "scheduledCall.form.error.duration" to "اختر مدة بين 5 دقائق و8 ساعات.", // SDK-only
        "scheduledCall.form.error.save" to "تعذّر حفظ المكالمة", // SDK-only
        "scheduledCall.form.error.start" to "اختر تاريخًا ووقتًا صالحين.", // SDK-only
        "scheduledCall.form.error.startPast" to "اختر وقتًا في المستقبل", // SDK-only
        "scheduledCall.form.error.title" to "العنوان طويل جدًا.", // SDK-only
        "scheduledCall.form.submitCreate" to "جدولة", // SDK-only
        "scheduledCall.form.submitEdit" to "حفظ", // SDK-only
        "scheduledCall.form.time" to "الوقت", // SDK-only
        "scheduledCall.form.timezone" to "منطقتك الزمنية: {tz}", // SDK-only
        "scheduledCall.form.title" to "العنوان", // SDK-only
        "scheduledCall.form.titleCreate" to "جدولة مكالمة", // SDK-only
        "scheduledCall.form.titleEdit" to "تعديل المكالمة المجدولة", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "مكالمة", // SDK-only
        "scheduledCall.form.type" to "النوع", // SDK-only
        "scheduledCall.joinOpensAt" to "يمكنك الانضمام بدءًا من {time}", // SDK-only
        "scheduledCall.kind.audio" to "مكالمة صوتية", // SDK-only
        "scheduledCall.kind.video" to "مكالمة فيديو", // SDK-only
        "scheduledCall.prejoin.busy" to "هناك مكالمة أخرى جارية.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "أُلغيت هذه المكالمة", // SDK-only
        "scheduledCall.prejoin.chat" to "في {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "انتهت هذه المكالمة.", // SDK-only
        "scheduledCall.prejoin.hint" to "لا تبدأ المكالمة إلا عندما تضغط على «انضمام».", // SDK-only
        "scheduledCall.prejoin.notOpen" to "يمكنك الانضمام بدءًا من {time}", // SDK-only
        "scheduledCall.prejoin.title" to "مكالمة مجدولة", // SDK-only
        "scheduledCall.prejoin.unavailable" to "المكالمات غير متاحة في هذه الدردشة.", // SDK-only
        "scheduledCall.status.cancelled" to "أُلغيت", // SDK-only
        "scheduledCall.status.ended" to "انتهت", // SDK-only
        "scheduledCall.status.open" to "جارية الآن", // SDK-only
        "scheduledCall.status.updated" to "تم التحديث", // SDK-only
        "scheduledCall.toast.cancelFailed" to "تعذّر إلغاء المكالمة", // SDK-only
        "scheduledCall.toast.cancelled" to "تم إلغاء المكالمة", // SDK-only
        "scheduledCall.toast.scheduled" to "تمت جدولة المكالمة", // SDK-only
        "scheduledCall.toast.updated" to "تم تحديث المكالمة", // SDK-only
        "search.clear" to "مسح البحث",
        "search.members" to "البحث عن الأعضاء",
        "search.messages.archivedNote" to "هذه الرسالة أقدم من السجل المتاح في هذه الدردشة، لذا لا يمكن عرضها في موضعها.",
        "search.messages.archivedTitle" to "رسالة أقدم",
        "search.messages.chat" to "دردشة",
        "search.messages.count" to "النتائج: {count}",
        "search.messages.dateOrder" to "تاريخ البداية بعد تاريخ النهاية.",
        "search.messages.empty" to "لم يُعثر على رسائل",
        "search.messages.error" to "فشل البحث.",
        "search.messages.filterClear" to "إزالة عامل التصفية",
        "search.messages.filterClearAll" to "مسح عوامل التصفية",
        "search.messages.filterSender" to "من",
        "search.messages.filterSenderPlaceholder" to "اسم المُرسِل",
        "search.messages.filterSince" to "من تاريخ",
        "search.messages.filterUntil" to "إلى تاريخ",
        "search.messages.filters" to "عوامل التصفية",
        "search.messages.hint" to "اكتب للبحث في سجل المحادثات",
        "search.messages.loadMore" to "عرض المزيد",
        "search.messages.notFound" to "هذه الرسالة أقدم من أن تُحمَّل.",
        "search.messages.placeholderAll" to "البحث في جميع الدردشات",
        "search.messages.placeholderChat" to "البحث في هذه الدردشة",
        "search.messages.retry" to "حاول مرة أخرى",
        "search.messages.scope" to "مكان البحث",
        "search.messages.scopeAll" to "جميع الدردشات",
        "search.messages.scopeChat" to "هذه الدردشة",
        "search.messages.searching" to "جارٍ البحث...",
        "search.messages.someone" to "شخص ما",
        "search.messages.title" to "البحث في الرسائل",
        "search.messages.tooShort" to "الحد الأدنى لعدد الأحرف: {count}",
        "search.messages.you" to "أنت",
        "search.noResults" to "لم يُعثر على أحد",
        "search.placeholder" to "بحث...",
        "session.expiredBody" to "لم يعد تسجيل دخولك صالحًا. سجّل الدخول مرة أخرى للمتابعة.",
        "session.expiredTitle" to "انتهت صلاحية الجلسة",
        "settings.appearance.dark" to "داكن",
        "settings.appearance.light" to "فاتح",
        "settings.appearance.system" to "النظام",
        "settings.appearance.title" to "المظهر",
        "settings.blockedUsers.description" to "لا يمكن للمستخدمين الذين حظرتهم إرسال رسائل إليك أو معرفة متى تكون متصلًا.",
        "settings.blockedUsers.emptyState" to "لم تحظر أحدًا بعد.",
        "settings.blockedUsers.hint" to "لا يمكن للمستخدمين المحظورين التواصل معك في الدردشات الخاصة، وتُخفى رسائلهم في الدردشات الجماعية.",
        "settings.blockedUsers.label" to "المستخدمون المحظورون",
        "settings.blockedUsers.loadFailed" to "تعذّر تحميل المستخدمين المحظورين.",
        "settings.blockedUsers.title" to "المستخدمون المحظورون",
        "settings.documentShares.currentShares" to "روابط مشاركة المستندات الحالية",
        "settings.documentShares.description" to "في ما يلي روابط مشاركة المستندات النشطة حاليًا. يمكنك مشاركتها أو حذفها.",
        "settings.documentShares.emptyState" to "لا توجد روابط مشاركة بعد. يمكنك إضافتها بالضغط على الزر «إضافة رابط مشاركة جديد»",
        "settings.documentShares.title" to "روابط مشاركة المستندات",
        "settings.export.failed" to "تعذّر تنزيل بياناتك. حاول مرة أخرى لاحقًا.", // SDK-only
        "settings.export.saved" to "تم حفظ بياناتك.", // SDK-only
        "settings.language.app" to "لغة التطبيق",
        "settings.language.appHint" to "لغة الواجهة.",
        "settings.language.appTitle" to "لغة التطبيق", // SDK-only
        "settings.language.chat" to "لغة الدردشة",
        "settings.language.chatHint" to "تُترجم الرسائل إلى هذه اللغة.",
        "settings.language.chatTitle" to "لغة الدردشة", // SDK-only
        "settings.logout.confirmMessage" to "ستحتاج إلى تسجيل الدخول مجددًا لاستخدام الدردشة على هذا الجهاز.", // SDK-only
        "settings.logout.confirmTitle" to "هل تريد بالتأكيد تسجيل الخروج؟", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "يحذف هذا حسابك وبياناتك نهائيًا. لا يمكن التراجع عن ذلك.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "يحذف هذا حسابك وبياناتك نهائيًا. لا يمكن التراجع عن ذلك.",
        "settings.manageData.deleteConfirmTitle" to "هل تريد حذف حسابك؟",
        "settings.manageData.deleteDescription" to "استخدم هذا الخيار فقط إذا أردت حذف حسابك وبياناتك من نظامنا نهائيًا.",
        "settings.manageData.deleteDisclosure" to "نظرًا إلى الطبيعة غير القابلة للتغيير لتقنية السجلات الموزعة، قد تظل عُقد الشبكة التي يشغّلها المجتمع محتفظة بالمعاملات السابقة التي أنشأها حسابك، لكن ستُزال معلوماتك التي تحدد هويتك الشخصية، مثل اسمك وبريدك الإلكتروني ومخزن المفاتيح والقيم الخاص بك وغير ذلك. ستفقد جميع أصولك الرقمية.",
        "settings.manageData.deleteFailed" to "تعذّر حذف حسابك. حاول مرة أخرى لاحقًا.",
        "settings.manageData.deleteLabel" to "حذف حسابك",
        "settings.manageData.deleting" to "جارٍ الحذف...", // SDK-only
        "settings.manageData.downloadDescription" to "بياناتك ملك لك. اضغط على الزر أدناه لتنزيل نسخة منها",
        "settings.manageData.downloadFailed" to "تعذّر تنزيل بياناتك. حاول مرة أخرى لاحقًا.",
        "settings.manageData.downloadLabel" to "تنزيل بياناتك",
        "settings.manageData.rowHint" to "نزّل نسخة من بياناتك أو احذف حسابك", // SDK-only
        "settings.manageData.section.export" to "بياناتك", // SDK-only
        "settings.manageData.title" to "إدارة البيانات",
        "settings.menu.title" to "الإعدادات",
        "settings.notifications.push" to "الإشعارات الفورية",
        "settings.notifications.pushHint" to "الرسائل والمكالمات الجديدة تنبّه هذا الجهاز حتى عندما يكون التطبيق مغلقًا.",
        "settings.notifications.pushHintNoCalls" to "الرسائل الجديدة تنبّه هذا الجهاز حتى عندما يكون التطبيق مغلقًا.",
        "settings.notifications.title" to "الإشعارات",
        "settings.password.again" to "كرّر كلمة المرور الجديدة",
        "settings.password.changed" to "تم تغيير كلمة المرور",
        "settings.password.confirm" to "كرّر كلمة المرور الجديدة", // SDK-only
        "settings.password.current" to "كلمة المرور الحالية",
        "settings.password.failed" to "تعذّر تغيير كلمة المرور",
        "settings.password.hint" to "استخدم كلمة المرور الجديدة عند تسجيل الدخول في المرة القادمة.",
        "settings.password.mismatch" to "كلمتا المرور غير متطابقتين",
        "settings.password.new" to "كلمة المرور الجديدة",
        "settings.password.sameAsCurrent" to "يجب أن تختلف عن كلمة المرور الحالية",
        "settings.password.saved" to "تم تغيير كلمة المرور", // SDK-only
        "settings.password.submit" to "تغيير كلمة المرور",
        "settings.password.title" to "تغيير كلمة المرور",
        "settings.password.tooShort" to "الحد الأدنى لعدد الأحرف: {min}",
        "settings.password.wrongCurrent" to "كلمة المرور الحالية غير صحيحة",
        "settings.profileShares.currentShares" to "روابط مشاركة الملف الشخصي الحالية",
        "settings.profileShares.description" to "في ما يلي روابط مشاركة الملف الشخصي النشطة حاليًا. يمكنك مشاركتها أو حذفها.",
        "settings.profileShares.title" to "روابط مشاركة الملف الشخصي",
        "settings.referrals.enterReferralCode" to "أو أدخل رمز الإحالة لكسب العملات",
        "settings.referrals.giftPart1" to "أهدِ أصدقاءك 25",
        "settings.referrals.giftPart2" to "واحصل على 25",
        "settings.referrals.giftPart3" to "أرسل إلى أصدقائك دعوة تتضمن رمز الدعوة الخاص بك.",
        "settings.referrals.title" to "الإحالات",
        "settings.referrals.yourCode" to "رمز الدعوة الخاص بك",
        "settings.shares.listOfShares" to "قائمة روابط المشاركة",
        "settings.visibility.documentsLabel" to "ظهور المستندات",
        "settings.visibility.full" to "كامل (افتراضي)",
        "settings.visibility.fullDescription" to "إظهار جميع المستندات لمن يمكنهم مشاهدة ملفك الشخصي.",
        "settings.visibility.individual" to "فردي",
        "settings.visibility.individualDescription" to "عليك مشاركة كل مستند على حدة ليتمكن الآخرون من مشاهدته.",
        "settings.visibility.open" to "مفتوح (افتراضي)",
        "settings.visibility.openDescription" to "يمكن لأي شخص يفتح رابط ملفك الشخصي أو رمز QR الخاص به مشاهدته.",
        "settings.visibility.profileLabel" to "ظهور الملف الشخصي",
        "settings.visibility.restricted" to "مقيّد",
        "settings.visibility.restrictedDescription" to "لا يمكن مشاهدة ملفك الشخصي إلا للمستخدمين الذين لديهم إذنك أو رابط آمن مؤقت.",
        "settings.visibility.title" to "الظهور",
        "sort.name" to "الاسم",
        "sort.surname" to "اسم العائلة",
        "status.banned" to "محظور",
        "status.connecting" to "جارٍ الاتصال…",
        "status.noInternet" to "لا يوجد اتصال بالإنترنت",
        "tabs.chats" to "الدردشات", // SDK-only
        "thread.alsoSendTo" to "إرسال أيضًا إلى",
        "thread.title" to "سلسلة الردود",
        "toast.blockFailed" to "تعذّر حظر هذا المستخدم.",
        "toast.blockedSuccess" to "تم حظر المستخدم. يمكنك إلغاء حظره من الإعدادات ← المستخدمون المحظورون.",
        "toast.chatDeletedSuccess" to "تم حذف الدردشة بنجاح",
        "toast.chatInfoUpdated" to "تم تحديث تفاصيل الدردشة.", // SDK-only
        "toast.copied" to "تم النسخ إلى الحافظة!",
        "toast.copyFailed" to "فشل النسخ",
        "toast.couldNotOpenPrivateChat" to "تعذّر فتح الدردشة الخاصة الجديدة",
        "toast.couldNotResolveRecipient" to "تعذّر تحديد المستلم",
        "toast.error" to "خطأ",
        "toast.failedToAddUser" to "تعذّرت إضافة المستخدم.",
        "toast.failedToCreateCall" to "تعذّر إنشاء المكالمة",
        "toast.failedToCreatePrivateChat" to "تعذّر إنشاء الدردشة الخاصة",
        "toast.failedToCreateRoom" to "تعذّر إنشاء الغرفة",
        "toast.failedToDeleteChat" to "تعذّر حذف الدردشة",
        "toast.failedToDeleteUser" to "تعذّر حذف المستخدم.",
        "toast.failedToUpdateChat" to "تعذّر تحديث تفاصيل الدردشة. حاول مجددًا.", // SDK-only
        "toast.failedToUploadImage" to "تعذّر تحميل الصورة",
        "toast.invalidCredentials" to "بيانات الدخول غير صحيحة",
        "toast.leaveFailed" to "تعذّرت مغادرة هذه الدردشة",
        "toast.loginErrorMessage" to "حدث خطأ أثناء تسجيل الدخول",
        "toast.loginErrorTitle" to "خطأ في تسجيل الدخول",
        "toast.loginFailedTitle" to "فشل تسجيل الدخول",
        "toast.loginSuccessfulTitle" to "تم تسجيل الدخول بنجاح",
        "toast.muteFailed" to "تعذّر تحديث إشعارات هذه الدردشة",
        "toast.reportAlreadySent" to "سبق أن أبلغت عن هذه الدردشة. سيراجعها مشرفونا.",
        "toast.reportFailed" to "تعذّر إرسال البلاغ. حاول مرة أخرى.",
        "toast.reportSent" to "تم إرسال البلاغ. شكرًا لك.",
        "toast.roomCreatedSuccess" to "تم إنشاء الغرفة بنجاح!",
        "toast.roomCreating" to "جارٍ إنشاء الغرفة...",
        "toast.roomCreationTitle" to "إنشاء الغرفة",
        "toast.roomImageUpdated" to "تم تحديث صورة الغرفة بنجاح",
        "toast.saveFailed" to "تعذّر حفظ الملف.",
        "toast.saveFailedNamed" to "تعذّر حفظ الملف: {name}",
        "toast.saveSuccessful" to "تم الحفظ بنجاح",
        "toast.success" to "تم بنجاح!",
        "toast.successTitle" to "تم بنجاح",
        "toast.unblockFailed" to "تعذّر إلغاء حظر هذا المستخدم.",
        "toast.userAddedToRoom" to "تمت إضافة {userName} إلى الغرفة.",
        "toast.userRemovedFromRoom" to "تمت إزالة {userId} من الغرفة.",
        "toast.usersAddedSuccess" to "تمت إضافة المستخدمين بنجاح!",
        "toast.welcomeBack" to "مرحبًا بعودتك!",
        "translation.enableToggleDisclaimer" to "إذا لم تكن الترجمة مفعّلة من قبل، فستُترجم فقط الرسائل الجديدة المُرسلة من الآن فصاعدًا.",
        "translation.enableToggleLabel" to "ترجمة رسائلي",
        "translation.failed" to "تعذّرت الترجمة",
        "translation.machineNotice" to "ترجمة آلية · قد تحتوي على أخطاء",
        "translation.modeAuto" to "تلقائي",
        "translation.modeLabel" to "عرض الترجمة",
        "translation.modeManual" to "يدوي",
        "translation.translating" to "جارٍ الترجمة…",
        "ts.age.cancel" to "إلغاء", // SDK-only
        "ts.age.confirm" to "تأكيد", // SDK-only
        "ts.age.dateOfBirth" to "تاريخ الميلاد", // SDK-only
        "ts.age.description" to "بعض المحتوى مخصص للبالغين فقط. أدخل تاريخ ميلادك للمتابعة. نحتفظ بسنة الميلاد فقط.", // SDK-only
        "ts.age.error" to "تعذّر حفظ تاريخ ميلادك. حاول مجددًا.", // SDK-only
        "ts.age.invalid" to "أدخل تاريخ ميلاد صالحًا.", // SDK-only
        "ts.age.locked" to "تم تحديد عمرك بالفعل ولا يمكن تغييره هنا. تواصل مع أحد المسؤولين.", // SDK-only
        "ts.age.title" to "أكّد عمرك", // SDK-only
        "ts.media.removed" to "أزاله المشرفون", // SDK-only
        "ts.message.blurred" to "مخفية: قد تكون مسيئة. انقر للعرض", // SDK-only
        "ts.message.blurredPersonal" to "مخفية: قد تحتوي على معلومات شخصية أو صحية. انقر للعرض", // SDK-only
        "ts.message.blurredPersonalShort" to "مخفية: قد تحتوي على معلومات شخصية أو صحية", // SDK-only
        "ts.message.blurredShort" to "مخفية: قد تكون مسيئة", // SDK-only
        "ts.message.hidden" to "أخفى المشرفون الرسالة", // SDK-only
        "ts.sensitive.checking" to "جارٍ التحقق...", // SDK-only
        "ts.sensitive.hide" to "إخفاء", // SDK-only
        "ts.sensitive.overlay" to "محتوى حساس. انقر للعرض", // SDK-only
        "ts.sensitive.unavailable" to "هذا المحتوى غير متاح لحسابك.", // SDK-only
        "ts.upload.blocked" to "لا يمكن إرسال هذا الملف لأنه قد يحتوي على محتوى فاضح.", // SDK-only
        "ts.upload.blockedTitle" to "لم يُرسل الملف", // SDK-only
        "user.suspendedAccount" to "حساب معلّق", // SDK-only
        "user.unknown" to "مستخدم غير معروف",
        "validation.invalidEmail" to "صيغة البريد الإلكتروني غير صالحة",
        "validation.passwordTooShort" to "يجب ألا تقل كلمة المرور عن 6 أحرف",
        "validation.wrongCredentials" to "أدخلت بيانات خاطئة. حاول مرة أخرى",
        "video.cantPlay" to "لا يمكن تشغيل هذا الفيديو",
        "video.cantPlayHint" to "اضغط على أيقونة الحفظ أعلاه لتنزيله.",
    )

    fun indonesian(): Map<String, String> = mapOf(
        "account.archived.description" to "Akun ini sudah tidak aktif.", // SDK-only
        "account.archived.title" to "Akun tidak tersedia", // SDK-only
        "account.blocked.signOut" to "Keluar", // SDK-only
        "account.suspended.description" to "Akun ini telah ditangguhkan.", // SDK-only
        "account.suspended.descriptionUntil" to "Akun ini ditangguhkan hingga {date}.", // SDK-only
        "account.suspended.messageLabel" to "Pesan dari administrator", // SDK-only
        "account.suspended.reason.child_safety" to "Keselamatan anak", // SDK-only
        "account.suspended.reason.other" to "Lainnya", // SDK-only
        "account.suspended.reason.security" to "Alasan keamanan", // SDK-only
        "account.suspended.reason.spam" to "Spam atau penyalahgunaan", // SDK-only
        "account.suspended.reason.terms_violation" to "Pelanggaran Ketentuan Layanan", // SDK-only
        "account.suspended.reasonLabel" to "Alasan", // SDK-only
        "account.suspended.supportLabel" to "Hubungi dukungan", // SDK-only
        "account.suspended.title" to "Akun ditangguhkan", // SDK-only
        "action.account" to "Akun",
        "action.add" to "Tambah",
        "action.addMembers" to "Tambah anggota",
        "action.addMoreUsers" to "Tambah pengguna lain",
        "action.addNewShare" to "Tambah tautan berbagi",
        "action.addPhoto" to "Tambah foto", // SDK-only
        "action.addUsers" to "Tambah pengguna",
        "action.appointAsAdmin" to "Jadikan admin",
        "action.audioCall" to "Panggilan suara",
        "action.back" to "Kembali",
        "action.backToCreation" to "Kembali ke pembuatan",
        "action.block" to "Blokir pengguna",
        "action.call" to "Panggil",
        "action.cancel" to "Batal",
        "action.changePhoto" to "Ubah foto", // SDK-only
        "action.close" to "Tutup",
        "action.copyUserId" to "Salin ID pengguna",
        "action.create" to "Buat",
        "action.delete" to "Hapus",
        "action.deleteAndLeave" to "Hapus dan keluar",
        "action.deleteChat" to "Hapus chat",
        "action.deleteMyAccount" to "Hapus akun saya",
        "action.edit" to "Edit",
        "action.editProfile" to "Edit profil", // SDK-only
        "action.encryptedMessage" to "Pesan terenkripsi",
        "action.jumpToLatest" to "Lompat ke pesan terbaru",
        "action.leave" to "Keluar",
        "action.logOut" to "Keluar",
        "action.message" to "Pesan",
        "action.moreOptions" to "Opsi lainnya",
        "action.mute" to "Bisukan",
        "action.muted" to "Dibisukan",
        "action.newChat" to "Chat baru",
        "action.no" to "Tidak",
        "action.openSettings" to "Buka Pengaturan",
        "action.removePhoto" to "Hapus foto", // SDK-only
        "action.reply" to "Balas",
        "action.report" to "Laporkan",
        "action.retry" to "Coba lagi",
        "action.save" to "Simpan",
        "action.search" to "Cari",
        "action.send" to "Kirim",
        "action.share" to "Bagikan",
        "action.showOriginal" to "Tampilkan teks asli",
        "action.submit" to "Kirim",
        "action.translate" to "Terjemahkan",
        "action.unban" to "Buka blokir",
        "action.unblock" to "Buka blokir",
        "action.unmute" to "Bunyikan",
        "action.unmuted" to "Dibunyikan",
        "action.videoCall" to "Panggilan video",
        "action.yes" to "Ya",
        "attach.photosAndVideos" to "Foto & video",
        "attach.takePhoto" to "Ambil foto",
        "attach.uploadFile" to "Unggah file",
        "attach.viewLibrary" to "Lihat galeri",
        "attachment.count" to "{count} lampiran",
        "attachment.limit" to "Anda dapat melampirkan hingga {count} file ke satu pesan",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} file lainnya",
        "attachment.next" to "File berikutnya",
        "attachment.position" to "{index} dari {total}",
        "attachment.previous" to "File sebelumnya",
        "attachment.remove" to "Hapus file",
        "attachment.retryUpload" to "Coba lagi",
        "attachment.tooLarge" to "\"{name}\" melebihi batas {max}",
        "attachment.uploadFailed" to "Gagal mengunggah",
        "auth.anonymousLoginMessage" to "Anda masuk secara anonim!",
        "auth.anonymousTextOnly" to "Hanya dapat mengirim pesan teks",
        "auth.loginAnonymously" to "Masuk secara anonim",
        "auth.loginButton" to "Masuk ke Ethora Chat",
        "auth.loginWithGoogle" to "Masuk dengan Google",
        "auth.noAccount" to "Belum punya akun?",
        "auth.orDelimiter" to "atau",
        "auth.signUp" to "Daftar ke Ethora",
        "booking.a11y.earlier" to "Lebih awal",
        "booking.a11y.later" to "Lebih akhir",
        "booking.a11y.nextDay" to "Hari berikutnya",
        "booking.a11y.previousDay" to "Hari sebelumnya",
        "booking.action.cancelCall" to "Batalkan panggilan",
        "booking.action.close" to "Tutup",
        "booking.action.create" to "Jadwalkan",
        "booking.action.edit" to "Edit",
        "booking.action.join" to "Bergabung",
        "booking.action.keepCall" to "Jangan batalkan",
        "booking.action.save" to "Simpan",
        "booking.action.schedule" to "Jadwalkan panggilan",
        "booking.calendar.add" to "Tambahkan ke kalender",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "File .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Anda dapat bergabung mulai {time}",
        "booking.card.starts" to "{date} pukul {time}",
        "booking.confirm.cancelMessage" to "Semua orang di chat akan melihat bahwa panggilan ini dibatalkan.",
        "booking.confirm.cancelTitle" to "Batalkan panggilan ini?",
        "booking.duration.minutes" to "{n} mnt",
        "booking.error.busy" to "Akhiri dulu panggilan Anda saat ini",
        "booking.error.callsOff" to "Panggilan dinonaktifkan",
        "booking.error.cancel" to "Tidak dapat membatalkan panggilan",
        "booking.error.cancelled" to "Panggilan ini dibatalkan",
        "booking.error.failed" to "Tidak dapat memuat panggilan. Coba lagi.",
        "booking.error.joinFailed" to "Tidak dapat memulai panggilan",
        "booking.error.notFound" to "Panggilan tidak ditemukan",
        "booking.error.notMember" to "Anda bukan anggota chat ini",
        "booking.error.openLink" to "Tidak dapat membuka tautan",
        "booking.error.pastTime" to "Pilih waktu yang akan datang",
        "booking.error.save" to "Tidak dapat menyimpan panggilan",
        "booking.field.date" to "Tanggal",
        "booking.field.duration" to "Durasi",
        "booking.field.kind" to "Jenis",
        "booking.field.notes" to "Catatan",
        "booking.field.notesPlaceholder" to "Opsional",
        "booking.field.time" to "Waktu",
        "booking.field.title" to "Judul",
        "booking.prejoin.hint" to "Panggilan baru dimulai saat Anda mengetuk Bergabung.",
        "booking.prejoin.joinFrom" to "Dapat diikuti mulai {time}",
        "booking.prejoin.title" to "Panggilan terjadwal",
        "booking.scheduleCallLabel" to "Jadwalkan panggilan",
        "booking.sheet.createTitle" to "Jadwalkan panggilan",
        "booking.sheet.editTitle" to "Edit panggilan terjadwal",
        "booking.state.cancelled" to "Dibatalkan",
        "booking.state.ended" to "Berakhir",
        "booking.state.inProgress" to "Sedang berlangsung",
        "booking.state.startingSoon" to "Segera dimulai",
        "booking.state.upcoming" to "Terjadwal",
        "booking.state.updated" to "Diperbarui",
        "booking.toast.cancelled" to "Panggilan dibatalkan",
        "booking.toast.scheduled" to "Panggilan dijadwalkan",
        "booking.toast.updated" to "Panggilan diperbarui",
        "call.action.accept" to "Terima",
        "call.action.cancel" to "Batal",
        "call.action.decline" to "Tolak",
        "call.action.dismiss" to "Tutup",
        "call.action.expand" to "Perbesar panggilan",
        "call.action.fillVideo" to "Penuhi layar dengan video",
        "call.action.fitVideo" to "Tampilkan seluruh video",
        "call.action.hangUp" to "Tutup telepon",
        "call.action.minimize" to "Perkecil panggilan",
        "call.action.muteMic" to "Matikan mikrofon",
        "call.action.speakerOff" to "Matikan speaker",
        "call.action.speakerOn" to "Nyalakan speaker",
        "call.action.startAudioCall" to "Mulai panggilan suara",
        "call.action.startCamera" to "Nyalakan kamera",
        "call.action.startVideoCall" to "Mulai panggilan video",
        "call.action.stopCamera" to "Matikan kamera",
        "call.action.swapVideo" to "Tukar video",
        "call.action.switchCamera" to "Ganti kamera",
        "call.action.unmuteMic" to "Nyalakan mikrofon",
        "call.audioCall" to "Panggilan suara",
        "call.calling" to "Memanggil...",
        "call.callingIn" to "{caller} memanggil di {room}",
        "call.connecting" to "Menghubungkan...",
        "call.connectingToRoom" to "Menghubungkan ke ruang",
        "call.declined" to "Ditolak",
        "call.durationMin" to "{n} mnt",
        "call.durationMinSec" to "{m} mnt {s} dtk",
        "call.durationSec" to "{n} dtk",
        "call.error.connectFailed" to "Tidak dapat terhubung ke panggilan",
        "call.error.deviceBlocked" to "Akses kamera/mikrofon diblokir. Izinkan di Pengaturan, lalu coba lagi.",
        "call.error.deviceGeneric" to "Tidak dapat mengakses kamera atau mikrofon Anda.",
        "call.error.deviceInUse" to "Kamera atau mikrofon Anda sedang digunakan aplikasi lain.",
        "call.error.deviceNotFound" to "Kamera atau mikrofon tidak ditemukan di perangkat ini.",
        "call.error.missingConfig" to "Panggilan tidak tersedia: token panggilan atau URL server tidak ada.",
        "call.error.missingLivekitUrl" to "Panggilan tidak tersedia: livekitUrl tidak ada di config.videoCalls",
        "call.error.noAnswerTimeout" to "Tidak dijawab, waktu tunggu panggilan habis",
        "call.error.p2pConnect" to "Panggilan tidak dapat tersambung",
        "call.error.p2pConnectionLost" to "Koneksi terputus",
        "call.error.p2pNoPeer" to "Tidak dapat menjangkau peserta lain",
        "call.error.p2pPeerMedia" to "Lawan bicara tidak dapat mengakses kamera atau mikrofonnya",
        "call.error.p2pSetup" to "Tidak dapat menyiapkan panggilan",
        "call.error.sdkMissing" to "Panggilan tidak tersedia: paket LiveKit belum terpasang di aplikasi ini.",
        "call.failed" to "Panggilan gagal",
        "call.groupAudioCall" to "Panggilan suara grup",
        "call.groupVideoCall" to "Panggilan video grup",
        "call.incoming" to "Panggilan masuk",
        "call.incomingAudio" to "Panggilan suara masuk",
        "call.incomingGroupAudio" to "Panggilan suara grup masuk",
        "call.incomingGroupVideo" to "Panggilan video grup masuk",
        "call.incomingNeutral" to "Panggilan masuk",
        "call.incomingVideo" to "Panggilan video masuk",
        "call.missed" to "Panggilan tak terjawab",
        "call.noAnswer" to "Tidak dijawab",
        "call.notification.cameraOff" to "Matikan kamera",
        "call.notification.cameraOn" to "Nyalakan kamera",
        "call.notification.mute" to "Bisukan",
        "call.notification.ongoing" to "Panggilan sedang berlangsung",
        "call.notification.ongoingVideo" to "Panggilan video sedang berlangsung",
        "call.notification.unmute" to "Bunyikan",
        "call.outgoing" to "Panggilan keluar",
        "call.participant.default" to "Peserta",
        "call.participant.micOff" to "Mikrofon mati",
        "call.participant.you" to "Anda",
        "call.peerMuted" to "Mikrofon {name} dimatikan",
        "call.selfMuted" to "Mikrofon Anda dimatikan",
        "call.status.cameraOff" to "Kamera mati",
        "call.status.connecting" to "Menghubungkan...",
        "call.status.inCall" to "Dalam panggilan",
        "call.status.participants" to "{count} peserta",
        "call.status.reconnecting" to "Menghubungkan kembali...",
        "call.status.speaking" to "Sedang berbicara: {names}",
        "call.status.waitingForOthers" to "Menunggu yang lain...",
        "call.status.waitingForPeer" to "Menunggu lawan bicara",
        "call.title" to "Panggilan",
        "call.tryAgainLater" to "Silakan coba lagi nanti",
        "call.unknownCaller" to "Penelepon tidak dikenal",
        "call.videoCall" to "Panggilan video",
        "common.or" to "atau", // SDK-only
        "connection.connecting" to "Menghubungkan…",
        "connection.errorBody" to "Terjadi kesalahan saat menghubungkan ke chat.",
        "connection.errorTitle" to "Kesalahan koneksi",
        "connection.retrying" to "Koneksi terputus. Mencoba lagi...",
        "connection.updating" to "Memperbarui…",
        "date.today" to "Hari ini",
        "date.yesterday" to "Kemarin",
        "e2ee.devices.copied" to "Sidik jari disalin",
        "e2ee.devices.hint" to "Bandingkan sidik jari dengan yang ditampilkan di perangkat orang tersebut. Tandai terverifikasi hanya jika keduanya cocok.",
        "e2ee.devices.loading" to "Memuat perangkat…",
        "e2ee.devices.none" to "Belum pernah membuka chat terenkripsi",
        "e2ee.devices.noneOwn" to "Tidak ada perangkat lain",
        "e2ee.devices.otherDevices" to "Perangkat lain",
        "e2ee.devices.thisDevice" to "Perangkat ini",
        "e2ee.devices.title" to "Enkripsi end-to-end",
        "e2ee.devices.unavailable" to "Enkripsi sedang tidak berjalan di perangkat ini",
        "e2ee.notEncrypted" to "Tidak dienkripsi",
        "e2ee.notEncryptedHint" to "Dikirim tanpa enkripsi end-to-end karena belum ada penerima yang menerbitkan kunci.",
        "e2ee.otherDevice" to "Dienkripsi untuk perangkat lain",
        "e2ee.roomEncrypted" to "Terenkripsi end-to-end",
        "e2ee.sendUnavailable" to "Chat ini terenkripsi end-to-end. Pengiriman dari aplikasi seluler belum tersedia.",
        "e2ee.trust.blind" to "Belum diverifikasi",
        "e2ee.trust.distrust" to "Berhenti memercayai",
        "e2ee.trust.prompt" to "Perangkat {id}",
        "e2ee.trust.reset" to "Hapus tanda",
        "e2ee.trust.untrusted" to "Tidak dipercaya",
        "e2ee.trust.verified" to "Terverifikasi",
        "e2ee.trust.verify" to "Tandai terverifikasi",
        "e2ee.undecryptable" to "Tidak dapat mendekripsi pesan ini",
        "e2ee.unsupportedMessage" to "Pesan terenkripsi. Versi aplikasi ini belum dapat membacanya.",
        "error.boundary.retry" to "Coba lagi", // SDK-only
        "field.additionalDetails" to "Detail tambahan",
        "field.email" to "Email",
        "field.firstName" to "Nama depan",
        "field.lastName" to "Nama belakang",
        "field.password" to "Kata sandi",
        "field.referralCode" to "Kode referral Anda",
        "files.action.delete" to "Hapus", // SDK-only
        "files.action.retry" to "Coba lagi", // SDK-only
        "files.filter.documents" to "Dokumen", // SDK-only
        "files.filter.media" to "Media", // SDK-only
        "header.action.back" to "Kembali", // SDK-only
        "header.action.startAudioCall" to "Mulai panggilan suara", // SDK-only
        "header.action.startVideoCall" to "Mulai panggilan video", // SDK-only
        "header.chatMenu" to "Menu obrolan", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} pengguna",
        "header.userCountSingular" to "{count} pengguna",
        "input.placeholder" to "Ketik pesan",
        "input.recording" to "Merekam…",
        "language.select" to "Pilih bahasa",
        "lastMessage.voice" to "Pesan suara",
        "login.defaultAccount" to "Masuk dengan akun default",
        "login.loadFailed" to "Gagal memuat chat. Silakan coba lagi nanti",
        "login.or" to "Atau",
        "media.audioPause" to "Jeda pesan suara",
        "media.audioPlay" to "Putar pesan suara",
        "media.audioSpeed" to "Kecepatan pemutaran",
        "media.audioUnavailable" to "Audio tidak tersedia",
        "media.retry" to "Coba lagi", // SDK-only
        "media.sealedDownload" to "Unduh dan dekripsi",
        "media.sealedDownloadFailed" to "Unduhan gagal — ketuk untuk mencoba lagi",
        "media.sealedDownloading" to "Mendekripsi…",
        "media.sealedFile" to "File terenkripsi",
        "media.sealedUnavailable" to "Lampiran terenkripsi tidak dapat dibuka",
        "media.sealedUnsupported" to "Belum dapat dibuka di versi aplikasi ini",
        "media.unsupported" to "Jenis media tidak didukung",
        "media.uploading" to "Mengunggah...",
        "media.videoPlay" to "Putar video",
        "menu.logout" to "Keluar",
        "menu.logoutConfirm" to "Yakin ingin keluar dari akun?",
        "menu.newChat" to "Chat baru",
        "menu.profile" to "Profil",
        "menu.settings" to "Pengaturan",
        "message.blockedUser" to "Buka blokir untuk melihat pesan.",
        "message.blockedUserName" to "Pengguna diblokir",
        "message.deleted" to "Pesan dihapus",
        "message.deletedNotice" to "Pesan ini telah dihapus",
        "message.editTitle" to "Edit pesan",
        "message.edited" to "diedit",
        "message.failedRetry" to "! Gagal — ketuk untuk mencoba lagi",
        "message.newMessages" to "Pesan baru",
        "message.receipt.delivered" to "Tersampaikan",
        "message.receipt.deliveredTo" to "Tersampaikan ke {names}",
        "message.receipt.read" to "Dibaca",
        "message.receipt.readBy" to "Dibaca oleh {names}",
        "message.receipt.sent" to "Terkirim",
        "message.remove" to "Hapus", // SDK-only
        "message.retry" to "Coba lagi", // SDK-only
        "message.retryAriaLabel" to "Coba kirim lagi pesan ini",
        "message.sending" to "mengirim...",
        "modal.addMembers.title" to "Tambah anggota baru",
        "modal.addMembers.userIdPlaceholder" to "Masukkan ID pengguna",
        "modal.block.message" to "Anda tidak akan lagi melihat pesannya, dan chat pribadi Anda dengannya akan disembunyikan. Moderator aplikasi ini akan diberi tahu untuk meninjau kontennya.",
        "modal.block.title" to "Blokir pengguna ini?",
        "modal.chatProfile.aboutSection" to "Tentang", // SDK-only
        "modal.chatProfile.addMembers" to "Tambah anggota",
        "modal.chatProfile.chatName" to "Nama chat", // SDK-only
        "modal.chatProfile.chatType" to "Jenis chat",
        "modal.chatProfile.description" to "Deskripsi",
        "modal.chatProfile.media" to "Media",
        "modal.chatProfile.mediaEmpty" to "Belum ada foto atau video",
        "modal.chatProfile.memberCountPlural" to "{count} anggota",
        "modal.chatProfile.memberCountSingular" to "{count} anggota",
        "modal.chatProfile.memberListUnavailable" to "Daftar anggota tidak tersedia",
        "modal.chatProfile.membersLabel" to "Anggota: {count}",
        "modal.chatProfile.membersLoadingAll" to "Memuat semua anggota...",
        "modal.chatProfile.membersUnavailable" to "Daftar anggota tidak tersedia",
        "modal.chatProfile.notifications" to "Notifikasi", // SDK-only
        "modal.chatProfile.removeMember" to "Keluarkan dari chat ini?",
        "modal.chatProfile.removePhoto" to "Hapus foto",
        "modal.chatProfile.searchMembers" to "Cari anggota", // SDK-only
        "modal.chatProfile.title" to "Profil chat",
        "modal.deleteChat.title" to "Hapus chat ini?",
        "modal.deleteMessage.description" to "Yakin ingin menghapus pesan ini?",
        "modal.deleteMessage.title" to "Hapus pesan",
        "modal.filePreview.close" to "Tutup", // SDK-only
        "modal.filePreview.retry" to "Coba lagi", // SDK-only
        "modal.filePreview.title" to "Pratinjau file",
        "modal.leaveChat.description" to "Yakin ingin keluar dari chat ini?",
        "modal.leaveChat.descriptionNamed" to "Yakin ingin keluar dari {name}?",
        "modal.leaveChat.title" to "Keluar dari chat",
        "modal.newChat.chatTypePlaceholder" to "Pilih jenis chat",
        "modal.newChat.createButton" to "Buat chat baru",
        "modal.newChat.descriptionPlaceholder" to "Deskripsi (opsional)",
        "modal.newChat.nameTooShort" to "Nama chat minimal 3 karakter.",
        "modal.newChat.roomNamePlaceholder" to "Nama chat",
        "modal.newChat.selectUsersTitle" to "Pilih pengguna untuk ditambahkan ke chat",
        "modal.newChat.title" to "Buat chat baru",
        "modal.profile.about" to "Tentang",
        "modal.profile.documents" to "Dokumen",
        "modal.profile.language" to "Bahasa",
        "modal.profile.languageHint" to "Bahasa untuk antarmuka dan terjemahan pesan", // SDK-only
        "modal.profile.media" to "Media",
        "modal.profile.noDescription" to "Tidak ada deskripsi",
        "modal.profile.noFiles" to "Belum ada apa pun di sini",
        "modal.profile.preferences" to "Preferensi", // SDK-only
        "modal.profile.title" to "Profil",
        "modal.report.chatTitle" to "Laporkan chat",
        "modal.report.messageTitle" to "Laporkan pesan",
        "modal.report.otherDetails" to "Masukkan detail tambahan yang terkait dengan laporan Anda.",
        "modal.selectUsers.searchPlaceholder" to "Cari pengguna...",
        "modal.selectUsers.title" to "Pilih pengguna (maks. 20)",
        "notification.attachments" to "{count} lampiran", // SDK-only
        "notification.audio" to "Pesan suara", // SDK-only
        "notification.newMessage" to "Pesan baru", // SDK-only
        "notification.saved" to "Disimpan",
        "notification.senderFallback" to "Pesan baru",
        "peer.suspended.badge" to "Ditangguhkan", // SDK-only
        "peer.suspended.notDelivered" to "Tidak terkirim: akun ini ditangguhkan", // SDK-only
        "peer.suspended.notice" to "Akun ini ditangguhkan. Anda tidak dapat mengirim pesan atau menelepon.", // SDK-only
        "permission.camera" to "Izin kamera diperlukan untuk mengambil foto dan video.",
        "permission.deniedTitle" to "Izin ditolak",
        "permission.gallery" to "Izin galeri diperlukan untuk memilih foto dan video.",
        "permission.microphone" to "Izin mikrofon diperlukan untuk merekam pesan suara.",
        "permission.photoLibrary" to "Izin galeri foto diperlukan untuk memilih gambar.",
        "permission.requiredTitle" to "Izin diperlukan",
        "permission.saveFile" to "Izin penyimpanan diperlukan untuk menyimpan file.",
        "permission.saveToGallery" to "Izin penyimpanan diperlukan untuk menyimpan file ke galeri.",
        "presence.offline" to "offline",
        "presence.online" to "online",
        "presence.onlineCount" to "{count} sedang online",
        "preview.document" to "Dokumen",
        "preview.documentHint" to "Tidak dapat menampilkan pratinjau. Ketuk ikon simpan di atas untuk mengunduh file.",
        "preview.pdfFailed" to "Tidak dapat memuat PDF:",
        "preview.unknownType" to "jenis tidak dikenal",
        "preview.unsupportedHint" to "Format file ini tidak dapat dipratinjau di sini. Ketuk ikon simpan di atas untuk mengunduhnya.",
        "publicChats.empty" to "Tidak ada chat publik untuk ditampilkan",
        "publicChats.emptyFilterMore" to "Tidak ada yang cocok di antara chat yang sudah dimuat. Tampilkan lainnya untuk melanjutkan pencarian.",
        "publicChats.error" to "Tidak dapat memuat chat publik.",
        "publicChats.filter" to "Filter chat",
        "publicChats.join" to "Bergabung",
        "publicChats.loading" to "Memuat chat...",
        "publicChats.open" to "Buka",
        "publicChats.title" to "Jelajahi chat",
        "report.category.childAbuse" to "Kekerasan terhadap anak",
        "report.category.illegalDrugs" to "Narkoba ilegal",
        "report.category.other" to "Lainnya",
        "report.category.personalDetails" to "Data pribadi",
        "report.category.pornography" to "Pornografi",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Kekerasan",
        "room.choose.hint" to "Pilih chat untuk mulai berkirim pesan.",
        "room.choose.title" to "Mulai percakapan",
        "room.created" to "Ruang dibuat",
        "room.empty" to "Chat ini kosong",
        "room.empty.hint" to "Jadilah yang pertama memulai.",
        "roomList.title" to "Chat",
        "rooms.empty" to "Belum ada obrolan", // SDK-only
        "rooms.noResults" to "Obrolan tidak ditemukan", // SDK-only
        "scheduledCall.action.cancel" to "Batalkan panggilan", // SDK-only
        "scheduledCall.action.edit" to "Edit", // SDK-only
        "scheduledCall.action.join" to "Bergabung", // SDK-only
        "scheduledCall.action.joinCall" to "Bergabung", // SDK-only
        "scheduledCall.action.schedule" to "Jadwalkan panggilan", // SDK-only
        "scheduledCall.calendar.add" to "Tambahkan ke kalender", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "File .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Batalkan panggilan", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Semua orang di chat akan melihat bahwa panggilan ini dibatalkan.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Jangan batalkan", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Batalkan panggilan ini?", // SDK-only
        "scheduledCall.default.title" to "Panggilan", // SDK-only
        "scheduledCall.duration.hour" to "{n} j", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} j {m} mnt", // SDK-only
        "scheduledCall.duration.min" to "{n} mnt", // SDK-only
        "scheduledCall.error.cancelled" to "Panggilan ini dibatalkan", // SDK-only
        "scheduledCall.error.forbidden" to "Hanya penjadwal panggilan atau pemilik obrolan yang dapat mengubahnya.", // SDK-only
        "scheduledCall.error.network" to "Tidak dapat memuat panggilan. Coba lagi.", // SDK-only
        "scheduledCall.error.notFound" to "Panggilan tidak ditemukan", // SDK-only
        "scheduledCall.error.notMember" to "Anda bukan anggota chat ini", // SDK-only
        "scheduledCall.form.date" to "Tanggal", // SDK-only
        "scheduledCall.form.description" to "Deskripsi (opsional)", // SDK-only
        "scheduledCall.form.duration" to "Durasi", // SDK-only
        "scheduledCall.form.error.description" to "Deskripsi terlalu panjang.", // SDK-only
        "scheduledCall.form.error.duration" to "Pilih durasi antara 5 menit dan 8 jam.", // SDK-only
        "scheduledCall.form.error.save" to "Tidak dapat menyimpan panggilan", // SDK-only
        "scheduledCall.form.error.start" to "Pilih tanggal dan waktu yang valid.", // SDK-only
        "scheduledCall.form.error.startPast" to "Pilih waktu yang akan datang", // SDK-only
        "scheduledCall.form.error.title" to "Judul terlalu panjang.", // SDK-only
        "scheduledCall.form.submitCreate" to "Jadwalkan", // SDK-only
        "scheduledCall.form.submitEdit" to "Simpan", // SDK-only
        "scheduledCall.form.time" to "Waktu", // SDK-only
        "scheduledCall.form.timezone" to "Zona waktu Anda: {tz}", // SDK-only
        "scheduledCall.form.title" to "Judul", // SDK-only
        "scheduledCall.form.titleCreate" to "Jadwalkan panggilan", // SDK-only
        "scheduledCall.form.titleEdit" to "Edit panggilan terjadwal", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Panggilan", // SDK-only
        "scheduledCall.form.type" to "Jenis", // SDK-only
        "scheduledCall.joinOpensAt" to "Anda dapat bergabung mulai {time}", // SDK-only
        "scheduledCall.kind.audio" to "Panggilan suara", // SDK-only
        "scheduledCall.kind.video" to "Panggilan video", // SDK-only
        "scheduledCall.prejoin.busy" to "Panggilan lain sedang berlangsung.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Panggilan ini dibatalkan", // SDK-only
        "scheduledCall.prejoin.chat" to "Di {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Panggilan ini telah berakhir.", // SDK-only
        "scheduledCall.prejoin.hint" to "Panggilan baru dimulai saat Anda mengetuk Bergabung.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Anda dapat bergabung mulai {time}", // SDK-only
        "scheduledCall.prejoin.title" to "Panggilan terjadwal", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Panggilan tidak tersedia di obrolan ini.", // SDK-only
        "scheduledCall.status.cancelled" to "Dibatalkan", // SDK-only
        "scheduledCall.status.ended" to "Berakhir", // SDK-only
        "scheduledCall.status.open" to "Sedang berlangsung", // SDK-only
        "scheduledCall.status.updated" to "Diperbarui", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Tidak dapat membatalkan panggilan", // SDK-only
        "scheduledCall.toast.cancelled" to "Panggilan dibatalkan", // SDK-only
        "scheduledCall.toast.scheduled" to "Panggilan dijadwalkan", // SDK-only
        "scheduledCall.toast.updated" to "Panggilan diperbarui", // SDK-only
        "search.clear" to "Hapus pencarian",
        "search.members" to "Cari anggota",
        "search.messages.archivedNote" to "Pesan ini lebih lama dari riwayat yang tersedia di chat ini, jadi tidak dapat ditampilkan di posisinya.",
        "search.messages.archivedTitle" to "Pesan lama",
        "search.messages.chat" to "Chat",
        "search.messages.count" to "{count} ditemukan",
        "search.messages.dateOrder" to "Tanggal mulai setelah tanggal akhir.",
        "search.messages.empty" to "Tidak ada pesan yang ditemukan",
        "search.messages.error" to "Pencarian gagal.",
        "search.messages.filterClear" to "Hapus filter",
        "search.messages.filterClearAll" to "Hapus semua filter",
        "search.messages.filterSender" to "Dari",
        "search.messages.filterSenderPlaceholder" to "Nama pengirim",
        "search.messages.filterSince" to "Dari tanggal",
        "search.messages.filterUntil" to "Sampai tanggal",
        "search.messages.filters" to "Filter",
        "search.messages.hint" to "Ketik untuk mencari di riwayat percakapan",
        "search.messages.loadMore" to "Tampilkan lainnya",
        "search.messages.notFound" to "Pesan itu terlalu lama untuk dimuat.",
        "search.messages.placeholderAll" to "Cari di semua chat",
        "search.messages.placeholderChat" to "Cari di chat ini",
        "search.messages.retry" to "Coba lagi",
        "search.messages.scope" to "Tempat pencarian",
        "search.messages.scopeAll" to "Semua chat",
        "search.messages.scopeChat" to "Chat ini",
        "search.messages.searching" to "Mencari...",
        "search.messages.someone" to "Seseorang",
        "search.messages.title" to "Cari pesan",
        "search.messages.tooShort" to "Ketik minimal {count} karakter",
        "search.messages.you" to "Anda",
        "search.noResults" to "Tidak ada yang ditemukan",
        "search.placeholder" to "Cari...",
        "session.expiredBody" to "Sesi masuk Anda sudah tidak berlaku. Masuk lagi untuk melanjutkan.",
        "session.expiredTitle" to "Sesi berakhir",
        "settings.appearance.dark" to "Gelap",
        "settings.appearance.light" to "Terang",
        "settings.appearance.system" to "Sistem",
        "settings.appearance.title" to "Tampilan",
        "settings.blockedUsers.description" to "Pengguna yang Anda blokir tidak dapat mengirim pesan kepada Anda atau melihat saat Anda online.",
        "settings.blockedUsers.emptyState" to "Anda belum memblokir siapa pun.",
        "settings.blockedUsers.hint" to "Pengguna yang diblokir tidak dapat menghubungi Anda di chat pribadi, dan pesannya di chat grup disembunyikan.",
        "settings.blockedUsers.label" to "Pengguna yang diblokir",
        "settings.blockedUsers.loadFailed" to "Tidak dapat memuat pengguna yang diblokir.",
        "settings.blockedUsers.title" to "Pengguna yang diblokir",
        "settings.documentShares.currentShares" to "Tautan berbagi dokumen saat ini",
        "settings.documentShares.description" to "Berikut adalah tautan berbagi dokumen Anda yang sedang aktif. Anda dapat membagikan atau menghapusnya.",
        "settings.documentShares.emptyState" to "Belum ada tautan berbagi. Anda dapat menambahkannya dengan mengeklik tombol \"Tambah tautan berbagi\"",
        "settings.documentShares.title" to "Tautan berbagi dokumen",
        "settings.export.failed" to "Tidak dapat mengunduh data Anda. Silakan coba lagi nanti.", // SDK-only
        "settings.export.saved" to "Data Anda telah disimpan.", // SDK-only
        "settings.language.app" to "Bahasa aplikasi",
        "settings.language.appHint" to "Bahasa antarmuka.",
        "settings.language.appTitle" to "Bahasa aplikasi", // SDK-only
        "settings.language.chat" to "Bahasa chat",
        "settings.language.chatHint" to "Pesan diterjemahkan ke bahasa ini.",
        "settings.language.chatTitle" to "Bahasa chat", // SDK-only
        "settings.logout.confirmMessage" to "Anda perlu masuk lagi untuk memakai obrolan di perangkat ini.", // SDK-only
        "settings.logout.confirmTitle" to "Yakin ingin keluar dari akun?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Tindakan ini menghapus akun dan data Anda secara permanen. Tindakan ini tidak dapat dibatalkan.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Tindakan ini menghapus akun dan data Anda secara permanen. Tindakan ini tidak dapat dibatalkan.",
        "settings.manageData.deleteConfirmTitle" to "Hapus akun Anda?",
        "settings.manageData.deleteDescription" to "Gunakan ini hanya jika Anda ingin menghapus akun & data Anda secara permanen dari sistem kami.",
        "settings.manageData.deleteDisclosure" to "Karena teknologi buku besar terdistribusi tidak dapat diubah, node jaringan yang dioperasikan komunitas mungkin masih menyimpan riwayat transaksi dari akun Anda. Namun, informasi pengenal pribadi Anda seperti nama, email, penyimpanan key-value, dan lainnya akan dihapus. Semua aset digital Anda akan hilang.",
        "settings.manageData.deleteFailed" to "Tidak dapat menghapus akun Anda. Silakan coba lagi nanti.",
        "settings.manageData.deleteLabel" to "Hapus akun Anda",
        "settings.manageData.deleting" to "Menghapus...", // SDK-only
        "settings.manageData.downloadDescription" to "Data Anda adalah milik Anda. Ketuk tombol di bawah untuk mengunduh salinannya",
        "settings.manageData.downloadFailed" to "Tidak dapat mengunduh data Anda. Silakan coba lagi nanti.",
        "settings.manageData.downloadLabel" to "Unduh data Anda",
        "settings.manageData.rowHint" to "Unduh salinan data Anda, atau hapus akun", // SDK-only
        "settings.manageData.section.export" to "Data Anda", // SDK-only
        "settings.manageData.title" to "Kelola data",
        "settings.menu.title" to "Pengaturan",
        "settings.notifications.push" to "Notifikasi push",
        "settings.notifications.pushHint" to "Pesan dan panggilan baru membangunkan perangkat ini meskipun aplikasi ditutup.",
        "settings.notifications.pushHintNoCalls" to "Pesan baru membangunkan perangkat ini meskipun aplikasi ditutup.",
        "settings.notifications.title" to "Notifikasi",
        "settings.password.again" to "Ulangi kata sandi baru",
        "settings.password.changed" to "Kata sandi diubah",
        "settings.password.confirm" to "Ulangi kata sandi baru", // SDK-only
        "settings.password.current" to "Kata sandi saat ini",
        "settings.password.failed" to "Kata sandi tidak dapat diubah",
        "settings.password.hint" to "Gunakan kata sandi baru saat Anda masuk berikutnya.",
        "settings.password.mismatch" to "Kata sandi tidak cocok",
        "settings.password.new" to "Kata sandi baru",
        "settings.password.sameAsCurrent" to "Harus berbeda dari kata sandi saat ini",
        "settings.password.saved" to "Kata sandi diubah", // SDK-only
        "settings.password.submit" to "Ubah kata sandi",
        "settings.password.title" to "Ubah kata sandi",
        "settings.password.tooShort" to "Minimal {min} karakter",
        "settings.password.wrongCurrent" to "Kata sandi saat ini salah",
        "settings.profileShares.currentShares" to "Tautan berbagi profil saat ini",
        "settings.profileShares.description" to "Berikut adalah tautan berbagi profil Anda yang sedang aktif. Anda dapat membagikan atau menghapusnya.",
        "settings.profileShares.title" to "Tautan berbagi profil",
        "settings.referrals.enterReferralCode" to "Atau masukkan kode referral Anda untuk mendapatkan koin",
        "settings.referrals.giftPart1" to "Beri teman 25",
        "settings.referrals.giftPart2" to "dan dapatkan 25",
        "settings.referrals.giftPart3" to "Kirim undangan ke teman dengan kode undangan pribadi Anda.",
        "settings.referrals.title" to "Referral",
        "settings.referrals.yourCode" to "Kode undangan Anda",
        "settings.shares.listOfShares" to "Daftar tautan berbagi",
        "settings.visibility.documentsLabel" to "Visibilitas dokumen",
        "settings.visibility.full" to "Penuh (default)",
        "settings.visibility.fullDescription" to "Tampilkan semua dokumen kepada orang yang dapat melihat profil Anda.",
        "settings.visibility.individual" to "Individual",
        "settings.visibility.individualDescription" to "Anda harus membagikan setiap dokumen satu per satu agar orang lain dapat melihatnya.",
        "settings.visibility.open" to "Terbuka (default)",
        "settings.visibility.openDescription" to "Profil Anda dapat dilihat oleh siapa pun yang membuka tautan profil atau kode QR Anda.",
        "settings.visibility.profileLabel" to "Visibilitas profil",
        "settings.visibility.restricted" to "Terbatas",
        "settings.visibility.restrictedDescription" to "Hanya pengguna dengan izin Anda atau tautan aman sementara yang dapat melihat profil Anda.",
        "settings.visibility.title" to "Visibilitas",
        "sort.name" to "Nama",
        "sort.surname" to "Nama belakang",
        "status.banned" to "diblokir",
        "status.connecting" to "Menghubungkan…",
        "status.noInternet" to "Tidak ada koneksi internet",
        "tabs.chats" to "Chat", // SDK-only
        "thread.alsoSendTo" to "Kirim juga ke",
        "thread.title" to "Utas",
        "toast.blockFailed" to "Gagal memblokir pengguna ini.",
        "toast.blockedSuccess" to "Pengguna diblokir. Anda dapat membuka blokirnya di Pengaturan → Pengguna yang diblokir.",
        "toast.chatDeletedSuccess" to "Chat berhasil dihapus",
        "toast.chatInfoUpdated" to "Detail obrolan diperbarui.", // SDK-only
        "toast.copied" to "Disalin ke papan klip!",
        "toast.copyFailed" to "Gagal menyalin",
        "toast.couldNotOpenPrivateChat" to "Tidak dapat membuka chat pribadi baru",
        "toast.couldNotResolveRecipient" to "Tidak dapat menemukan penerima",
        "toast.error" to "Kesalahan",
        "toast.failedToAddUser" to "Gagal menambahkan pengguna.",
        "toast.failedToCreateCall" to "Gagal membuat panggilan",
        "toast.failedToCreatePrivateChat" to "Gagal membuat chat pribadi",
        "toast.failedToCreateRoom" to "Gagal membuat ruang",
        "toast.failedToDeleteChat" to "Gagal menghapus chat",
        "toast.failedToDeleteUser" to "Gagal menghapus pengguna.",
        "toast.failedToUpdateChat" to "Tidak dapat memperbarui detail obrolan. Coba lagi.", // SDK-only
        "toast.failedToUploadImage" to "Gagal mengunggah gambar",
        "toast.invalidCredentials" to "Kredensial tidak valid",
        "toast.leaveFailed" to "Tidak dapat keluar dari chat ini",
        "toast.loginErrorMessage" to "Terjadi kesalahan saat masuk",
        "toast.loginErrorTitle" to "Kesalahan saat masuk",
        "toast.loginFailedTitle" to "Gagal masuk",
        "toast.loginSuccessfulTitle" to "Berhasil masuk",
        "toast.muteFailed" to "Tidak dapat memperbarui notifikasi untuk chat ini",
        "toast.reportAlreadySent" to "Anda sudah melaporkan chat ini. Moderator kami akan meninjaunya.",
        "toast.reportFailed" to "Tidak dapat mengirim laporan. Silakan coba lagi.",
        "toast.reportSent" to "Laporan terkirim. Terima kasih.",
        "toast.roomCreatedSuccess" to "Ruang berhasil dibuat!",
        "toast.roomCreating" to "Ruang sedang dibuat...",
        "toast.roomCreationTitle" to "Pembuatan ruang",
        "toast.roomImageUpdated" to "Gambar ruang berhasil diperbarui",
        "toast.saveFailed" to "Gagal menyimpan file.",
        "toast.saveFailedNamed" to "Gagal menyimpan file: {name}",
        "toast.saveSuccessful" to "Berhasil disimpan",
        "toast.success" to "Berhasil!",
        "toast.successTitle" to "Berhasil",
        "toast.unblockFailed" to "Gagal membuka blokir pengguna ini.",
        "toast.userAddedToRoom" to "{userName} telah ditambahkan ke ruang.",
        "toast.userRemovedFromRoom" to "{userId} telah dikeluarkan dari ruang.",
        "toast.usersAddedSuccess" to "Pengguna berhasil ditambahkan!",
        "toast.welcomeBack" to "Selamat datang kembali!",
        "translation.enableToggleDisclaimer" to "Jika terjemahan sebelumnya tidak aktif, hanya pesan baru yang dikirim mulai sekarang yang akan diterjemahkan.",
        "translation.enableToggleLabel" to "Terjemahkan pesan saya",
        "translation.failed" to "Tidak dapat menerjemahkan",
        "translation.machineNotice" to "Terjemahan mesin · mungkin mengandung kesalahan",
        "translation.modeAuto" to "Otomatis",
        "translation.modeLabel" to "Tampilan terjemahan",
        "translation.modeManual" to "Manual",
        "translation.translating" to "Menerjemahkan…",
        "ts.age.cancel" to "Batal", // SDK-only
        "ts.age.confirm" to "Konfirmasi", // SDK-only
        "ts.age.dateOfBirth" to "Tanggal lahir", // SDK-only
        "ts.age.description" to "Sebagian konten hanya untuk orang dewasa. Masukkan tanggal lahir untuk melanjutkan. Hanya tahun lahir yang disimpan.", // SDK-only
        "ts.age.error" to "Tidak dapat menyimpan tanggal lahir. Coba lagi.", // SDK-only
        "ts.age.invalid" to "Masukkan tanggal lahir yang valid.", // SDK-only
        "ts.age.locked" to "Usia Anda sudah ditetapkan dan tidak dapat diubah di sini. Hubungi administrator.", // SDK-only
        "ts.age.title" to "Konfirmasi usia Anda", // SDK-only
        "ts.media.removed" to "Dihapus oleh moderator", // SDK-only
        "ts.message.blurred" to "Disembunyikan: mungkin menyinggung. Ketuk untuk melihat", // SDK-only
        "ts.message.blurredPersonal" to "Disembunyikan: mungkin berisi informasi pribadi atau kesehatan. Ketuk untuk melihat", // SDK-only
        "ts.message.blurredPersonalShort" to "Disembunyikan: mungkin berisi informasi pribadi atau kesehatan", // SDK-only
        "ts.message.blurredShort" to "Disembunyikan: mungkin menyinggung", // SDK-only
        "ts.message.hidden" to "Pesan disembunyikan oleh moderator", // SDK-only
        "ts.sensitive.checking" to "Memeriksa...", // SDK-only
        "ts.sensitive.hide" to "Sembunyikan", // SDK-only
        "ts.sensitive.overlay" to "Konten sensitif. Ketuk untuk melihat", // SDK-only
        "ts.sensitive.unavailable" to "Konten ini tidak tersedia untuk akun Anda.", // SDK-only
        "ts.upload.blocked" to "File ini tidak dapat dikirim karena mungkin berisi konten eksplisit.", // SDK-only
        "ts.upload.blockedTitle" to "File tidak terkirim", // SDK-only
        "user.suspendedAccount" to "Akun ditangguhkan", // SDK-only
        "user.unknown" to "Pengguna tidak dikenal",
        "validation.invalidEmail" to "Format email tidak valid",
        "validation.passwordTooShort" to "Kata sandi minimal 6 karakter",
        "validation.wrongCredentials" to "Data yang Anda masukkan salah. Coba lagi",
        "video.cantPlay" to "Video ini tidak dapat diputar",
        "video.cantPlayHint" to "Ketuk ikon simpan di atas untuk mengunduhnya.",
    )

    fun italian(): Map<String, String> = mapOf(
        "account.archived.description" to "Questo account non è più attivo.", // SDK-only
        "account.archived.title" to "Account non disponibile", // SDK-only
        "account.blocked.signOut" to "Esci", // SDK-only
        "account.suspended.description" to "Questo account è stato sospeso.", // SDK-only
        "account.suspended.descriptionUntil" to "Questo account è sospeso fino al {date}.", // SDK-only
        "account.suspended.messageLabel" to "Messaggio dell'amministratore", // SDK-only
        "account.suspended.reason.child_safety" to "Sicurezza dei minori", // SDK-only
        "account.suspended.reason.other" to "Altro", // SDK-only
        "account.suspended.reason.security" to "Motivi di sicurezza", // SDK-only
        "account.suspended.reason.spam" to "Spam o abuso", // SDK-only
        "account.suspended.reason.terms_violation" to "Violazione dei Termini di servizio", // SDK-only
        "account.suspended.reasonLabel" to "Motivo", // SDK-only
        "account.suspended.supportLabel" to "Contatta l'assistenza", // SDK-only
        "account.suspended.title" to "Account sospeso", // SDK-only
        "action.account" to "Account",
        "action.add" to "Aggiungi",
        "action.addMembers" to "Aggiungi membri",
        "action.addMoreUsers" to "Aggiungi altri utenti",
        "action.addNewShare" to "Aggiungi link",
        "action.addPhoto" to "Aggiungi foto", // SDK-only
        "action.addUsers" to "Aggiungi utenti",
        "action.appointAsAdmin" to "Nomina amministratore",
        "action.audioCall" to "Chiamata audio",
        "action.back" to "Torna indietro",
        "action.backToCreation" to "Torna alla creazione",
        "action.block" to "Blocca utente",
        "action.call" to "Chiama",
        "action.cancel" to "Annulla",
        "action.changePhoto" to "Cambia foto", // SDK-only
        "action.close" to "Chiudi",
        "action.copyUserId" to "Copia ID utente",
        "action.create" to "Crea",
        "action.delete" to "Elimina",
        "action.deleteAndLeave" to "Elimina ed esci",
        "action.deleteChat" to "Elimina chat",
        "action.deleteMyAccount" to "Elimina il mio account",
        "action.edit" to "Modifica",
        "action.editProfile" to "Modifica profilo", // SDK-only
        "action.encryptedMessage" to "Messaggio crittografato",
        "action.jumpToLatest" to "Vai ai messaggi più recenti",
        "action.leave" to "Esci dalla chat",
        "action.logOut" to "Esci",
        "action.message" to "Messaggio",
        "action.moreOptions" to "Altre opzioni",
        "action.mute" to "Disattiva notifiche",
        "action.muted" to "Notifiche disattivate",
        "action.newChat" to "Nuova chat",
        "action.no" to "No",
        "action.openSettings" to "Apri Impostazioni",
        "action.removePhoto" to "Rimuovi foto", // SDK-only
        "action.reply" to "Rispondi",
        "action.report" to "Segnala",
        "action.retry" to "Riprova",
        "action.save" to "Salva",
        "action.search" to "Cerca",
        "action.send" to "Invia",
        "action.share" to "Condividi",
        "action.showOriginal" to "Mostra originale",
        "action.submit" to "Conferma",
        "action.translate" to "Traduci",
        "action.unban" to "Rimuovi ban",
        "action.unblock" to "Sblocca",
        "action.unmute" to "Attiva notifiche",
        "action.unmuted" to "Notifiche attivate",
        "action.videoCall" to "Videochiamata",
        "action.yes" to "Sì",
        "attach.photosAndVideos" to "Foto e video",
        "attach.takePhoto" to "Scatta foto",
        "attach.uploadFile" to "Carica un file",
        "attach.viewLibrary" to "Apri libreria",
        "attachment.count" to "Allegati: {count}",
        "attachment.limit" to "Puoi allegare fino a {count} file per messaggio",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "Altri file: {count}",
        "attachment.next" to "File successivo",
        "attachment.position" to "{index} di {total}",
        "attachment.previous" to "File precedente",
        "attachment.remove" to "Rimuovi file",
        "attachment.retryUpload" to "Riprova",
        "attachment.tooLarge" to "\"{name}\" supera il limite di {max}",
        "attachment.uploadFailed" to "Caricamento non riuscito",
        "auth.anonymousLoginMessage" to "Hai effettuato l'accesso in modo anonimo!",
        "auth.anonymousTextOnly" to "Permette di inviare solo messaggi di testo",
        "auth.loginAnonymously" to "Accedi in modo anonimo",
        "auth.loginButton" to "Accedi a Ethora Chat",
        "auth.loginWithGoogle" to "Accedi con Google",
        "auth.noAccount" to "Non hai un account?",
        "auth.orDelimiter" to "oppure",
        "auth.signUp" to "Registrati a Ethora",
        "booking.a11y.earlier" to "Prima",
        "booking.a11y.later" to "Dopo",
        "booking.a11y.nextDay" to "Giorno successivo",
        "booking.a11y.previousDay" to "Giorno precedente",
        "booking.action.cancelCall" to "Annulla chiamata",
        "booking.action.close" to "Chiudi",
        "booking.action.create" to "Programma",
        "booking.action.edit" to "Modifica",
        "booking.action.join" to "Partecipa",
        "booking.action.keepCall" to "Mantieni chiamata",
        "booking.action.save" to "Salva",
        "booking.action.schedule" to "Programma una chiamata",
        "booking.calendar.add" to "Aggiungi al calendario",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "File .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Puoi partecipare dalle {time}",
        "booking.card.starts" to "{date} alle {time}",
        "booking.confirm.cancelMessage" to "Tutti nella chat vedranno che è stata annullata.",
        "booking.confirm.cancelTitle" to "Annullare questa chiamata?",
        "booking.duration.minutes" to "{n} min",
        "booking.error.busy" to "Termina prima la chiamata in corso",
        "booking.error.callsOff" to "Le chiamate sono disattivate",
        "booking.error.cancel" to "Impossibile annullare la chiamata",
        "booking.error.cancelled" to "Questa chiamata è stata annullata",
        "booking.error.failed" to "Impossibile caricare la chiamata. Riprova.",
        "booking.error.joinFailed" to "Impossibile avviare la chiamata",
        "booking.error.notFound" to "Chiamata non trovata",
        "booking.error.notMember" to "Non fai parte di questa chat",
        "booking.error.openLink" to "Impossibile aprire il link",
        "booking.error.pastTime" to "Scegli un orario futuro",
        "booking.error.save" to "Impossibile salvare la chiamata",
        "booking.field.date" to "Data",
        "booking.field.duration" to "Durata",
        "booking.field.kind" to "Tipo",
        "booking.field.notes" to "Note",
        "booking.field.notesPlaceholder" to "Facoltative",
        "booking.field.time" to "Ora",
        "booking.field.title" to "Titolo",
        "booking.prejoin.hint" to "La chiamata inizia solo quando tocchi Partecipa.",
        "booking.prejoin.joinFrom" to "Potrai partecipare dalle {time}",
        "booking.prejoin.title" to "Chiamata programmata",
        "booking.scheduleCallLabel" to "Programma una chiamata",
        "booking.sheet.createTitle" to "Programma una chiamata",
        "booking.sheet.editTitle" to "Modifica chiamata programmata",
        "booking.state.cancelled" to "Annullata",
        "booking.state.ended" to "Terminata",
        "booking.state.inProgress" to "In corso",
        "booking.state.startingSoon" to "Sta per iniziare",
        "booking.state.upcoming" to "Programmata",
        "booking.state.updated" to "Aggiornata",
        "booking.toast.cancelled" to "Chiamata annullata",
        "booking.toast.scheduled" to "Chiamata programmata",
        "booking.toast.updated" to "Chiamata aggiornata",
        "call.action.accept" to "Accetta",
        "call.action.cancel" to "Annulla",
        "call.action.decline" to "Rifiuta",
        "call.action.dismiss" to "Chiudi",
        "call.action.expand" to "Espandi chiamata",
        "call.action.fillVideo" to "Adatta video allo schermo",
        "call.action.fitVideo" to "Mostra video intero",
        "call.action.hangUp" to "Riaggancia",
        "call.action.minimize" to "Riduci chiamata",
        "call.action.muteMic" to "Disattiva microfono",
        "call.action.speakerOff" to "Disattiva vivavoce",
        "call.action.speakerOn" to "Attiva vivavoce",
        "call.action.startAudioCall" to "Avvia chiamata audio",
        "call.action.startCamera" to "Attiva fotocamera",
        "call.action.startVideoCall" to "Avvia videochiamata",
        "call.action.stopCamera" to "Disattiva fotocamera",
        "call.action.swapVideo" to "Scambia i video",
        "call.action.switchCamera" to "Cambia fotocamera",
        "call.action.unmuteMic" to "Attiva microfono",
        "call.audioCall" to "Chiamata audio",
        "call.calling" to "Chiamata in corso...",
        "call.callingIn" to "{caller} sta chiamando in {room}",
        "call.connecting" to "Connessione...",
        "call.connectingToRoom" to "Connessione alla chiamata",
        "call.declined" to "Rifiutata",
        "call.durationMin" to "{n} min",
        "call.durationMinSec" to "{m} min e {s} sec",
        "call.durationSec" to "{n} sec",
        "call.error.connectFailed" to "Impossibile connettersi alla chiamata",
        "call.error.deviceBlocked" to "L'accesso alla fotocamera o al microfono è bloccato. Consentilo nelle Impostazioni e riprova.",
        "call.error.deviceGeneric" to "Impossibile accedere alla fotocamera o al microfono.",
        "call.error.deviceInUse" to "La fotocamera o il microfono sono già in uso da un'altra app.",
        "call.error.deviceNotFound" to "Nessuna fotocamera o nessun microfono trovato su questo dispositivo.",
        "call.error.missingConfig" to "Chiamate non disponibili: manca il token della chiamata o l'URL del server.",
        "call.error.missingLivekitUrl" to "Chiamate non disponibili: manca livekitUrl in config.videoCalls",
        "call.error.noAnswerTimeout" to "Nessuna risposta, tempo di attesa scaduto",
        "call.error.p2pConnect" to "Impossibile connettere la chiamata",
        "call.error.p2pConnectionLost" to "Connessione persa",
        "call.error.p2pNoPeer" to "Impossibile raggiungere l'altro partecipante",
        "call.error.p2pPeerMedia" to "L'altra persona non è riuscita ad accedere alla fotocamera o al microfono",
        "call.error.p2pSetup" to "Impossibile preparare la chiamata",
        "call.error.sdkMissing" to "Chiamate non disponibili: i pacchetti LiveKit non sono installati in questa app.",
        "call.failed" to "Chiamata non riuscita",
        "call.groupAudioCall" to "Chiamata audio di gruppo",
        "call.groupVideoCall" to "Videochiamata di gruppo",
        "call.incoming" to "Chiamata in arrivo",
        "call.incomingAudio" to "Chiamata audio in arrivo",
        "call.incomingGroupAudio" to "Chiamata audio di gruppo in arrivo",
        "call.incomingGroupVideo" to "Videochiamata di gruppo in arrivo",
        "call.incomingNeutral" to "Chiamata in arrivo",
        "call.incomingVideo" to "Videochiamata in arrivo",
        "call.missed" to "Chiamata persa",
        "call.noAnswer" to "Nessuna risposta",
        "call.notification.cameraOff" to "Disattiva fotocamera",
        "call.notification.cameraOn" to "Attiva fotocamera",
        "call.notification.mute" to "Disattiva microfono",
        "call.notification.ongoing" to "Chiamata in corso",
        "call.notification.ongoingVideo" to "Videochiamata in corso",
        "call.notification.unmute" to "Attiva microfono",
        "call.outgoing" to "Chiamata in uscita",
        "call.participant.default" to "Partecipante",
        "call.participant.micOff" to "Il microfono è disattivato",
        "call.participant.you" to "Tu",
        "call.peerMuted" to "{name} ha il microfono disattivato",
        "call.selfMuted" to "Il tuo microfono è disattivato",
        "call.status.cameraOff" to "La fotocamera è disattivata",
        "call.status.connecting" to "Connessione...",
        "call.status.inCall" to "In chiamata",
        "call.status.participants" to "Partecipanti: {count}",
        "call.status.reconnecting" to "Riconnessione...",
        "call.status.speaking" to "Sta parlando: {names}",
        "call.status.waitingForOthers" to "In attesa degli altri...",
        "call.status.waitingForPeer" to "In attesa dell'altra persona",
        "call.title" to "Chiamata",
        "call.tryAgainLater" to "Riprova più tardi",
        "call.unknownCaller" to "Chiamante sconosciuto",
        "call.videoCall" to "Videochiamata",
        "common.or" to "oppure", // SDK-only
        "connection.connecting" to "Connessione…",
        "connection.errorBody" to "Qualcosa è andato storto durante la connessione alla chat.",
        "connection.errorTitle" to "Errore di connessione",
        "connection.retrying" to "Connessione persa. Nuovo tentativo...",
        "connection.updating" to "Aggiornamento…",
        "date.today" to "Oggi",
        "date.yesterday" to "Ieri",
        "e2ee.devices.copied" to "Impronta della chiave copiata",
        "e2ee.devices.hint" to "Confronta l'impronta della chiave con quella mostrata sul dispositivo dell'altra persona. Contrassegnala come verificata solo se coincidono.",
        "e2ee.devices.loading" to "Caricamento dei dispositivi…",
        "e2ee.devices.none" to "Non ha ancora aperto una chat crittografata",
        "e2ee.devices.noneOwn" to "Nessun altro dispositivo",
        "e2ee.devices.otherDevices" to "Altri dispositivi",
        "e2ee.devices.thisDevice" to "Questo dispositivo",
        "e2ee.devices.title" to "Crittografia end-to-end",
        "e2ee.devices.unavailable" to "Al momento la crittografia non è attiva su questo dispositivo",
        "e2ee.notEncrypted" to "Non crittografato",
        "e2ee.notEncryptedHint" to "Inviato senza crittografia end-to-end, perché nessun destinatario ha ancora pubblicato una chiave.",
        "e2ee.otherDevice" to "Crittografato per un altro dispositivo",
        "e2ee.roomEncrypted" to "Crittografia end-to-end",
        "e2ee.sendUnavailable" to "Questa chat è protetta dalla crittografia end-to-end. L'invio dall'app mobile non è ancora disponibile.",
        "e2ee.trust.blind" to "Non verificato",
        "e2ee.trust.distrust" to "Non considerare più attendibile",
        "e2ee.trust.prompt" to "Dispositivo {id}",
        "e2ee.trust.reset" to "Rimuovi contrassegno",
        "e2ee.trust.untrusted" to "Non attendibile",
        "e2ee.trust.verified" to "Verificato",
        "e2ee.trust.verify" to "Contrassegna come verificato",
        "e2ee.undecryptable" to "Impossibile decifrare questo messaggio",
        "e2ee.unsupportedMessage" to "Messaggio crittografato. Questa versione dell'app non può ancora leggerlo.",
        "error.boundary.retry" to "Riprova", // SDK-only
        "field.additionalDetails" to "Ulteriori dettagli",
        "field.email" to "Email",
        "field.firstName" to "Nome",
        "field.lastName" to "Cognome",
        "field.password" to "Password",
        "field.referralCode" to "Il tuo codice referral",
        "files.action.delete" to "Elimina", // SDK-only
        "files.action.retry" to "Riprova", // SDK-only
        "files.filter.documents" to "Documenti", // SDK-only
        "files.filter.media" to "Foto e video", // SDK-only
        "header.action.back" to "Indietro", // SDK-only
        "header.action.startAudioCall" to "Avvia chiamata audio", // SDK-only
        "header.action.startVideoCall" to "Avvia videochiamata", // SDK-only
        "header.chatMenu" to "Menu chat", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} utenti",
        "header.userCountSingular" to "{count} utente",
        "input.placeholder" to "Scrivi un messaggio",
        "input.recording" to "Registrazione…",
        "language.select" to "Seleziona lingua",
        "lastMessage.voice" to "Messaggio vocale",
        "login.defaultAccount" to "Accedi con l'account predefinito",
        "login.loadFailed" to "Impossibile caricare la chat. Riprova più tardi",
        "login.or" to "Oppure",
        "media.audioPause" to "Metti in pausa il messaggio vocale",
        "media.audioPlay" to "Riproduci messaggio vocale",
        "media.audioSpeed" to "Velocità di riproduzione",
        "media.audioUnavailable" to "Audio non disponibile",
        "media.retry" to "Riprova", // SDK-only
        "media.sealedDownload" to "Scarica e decifra",
        "media.sealedDownloadFailed" to "Download non riuscito — tocca per riprovare",
        "media.sealedDownloading" to "Decifratura…",
        "media.sealedFile" to "File crittografato",
        "media.sealedUnavailable" to "Impossibile aprire l'allegato crittografato",
        "media.sealedUnsupported" to "Non è ancora possibile aprirlo in questa versione dell'app",
        "media.unsupported" to "Tipo di contenuto non supportato",
        "media.uploading" to "Caricamento...",
        "media.videoPlay" to "Riproduci video",
        "menu.logout" to "Esci",
        "menu.logoutConfirm" to "Vuoi davvero uscire dal tuo account?",
        "menu.newChat" to "Nuova chat",
        "menu.profile" to "Profilo",
        "menu.settings" to "Impostazioni",
        "message.blockedUser" to "Sblocca per vedere i messaggi.",
        "message.blockedUserName" to "Utente bloccato",
        "message.deleted" to "Messaggio eliminato",
        "message.deletedNotice" to "Questo messaggio è stato eliminato",
        "message.editTitle" to "Modifica messaggio",
        "message.edited" to "modificato",
        "message.failedRetry" to "! Non inviato — tocca per riprovare",
        "message.newMessages" to "Nuovi messaggi",
        "message.receipt.delivered" to "Consegnato",
        "message.receipt.deliveredTo" to "Consegnato a {names}",
        "message.receipt.read" to "Letto",
        "message.receipt.readBy" to "Letto da {names}",
        "message.receipt.sent" to "Inviato",
        "message.remove" to "Rimuovi", // SDK-only
        "message.retry" to "Riprova", // SDK-only
        "message.retryAriaLabel" to "Riprova a inviare questo messaggio",
        "message.sending" to "invio...",
        "modal.addMembers.title" to "Aggiungi nuovo membro",
        "modal.addMembers.userIdPlaceholder" to "Inserisci l'ID utente",
        "modal.block.message" to "Non vedrai più i suoi messaggi e le tue chat private con questo utente verranno nascoste. I moderatori di questa app riceveranno una notifica per esaminare i suoi contenuti.",
        "modal.block.title" to "Bloccare questo utente?",
        "modal.chatProfile.aboutSection" to "Informazioni", // SDK-only
        "modal.chatProfile.addMembers" to "Aggiungi membri",
        "modal.chatProfile.chatName" to "Nome della chat", // SDK-only
        "modal.chatProfile.chatType" to "Tipo di chat",
        "modal.chatProfile.description" to "Descrizione",
        "modal.chatProfile.media" to "Foto e video",
        "modal.chatProfile.mediaEmpty" to "Ancora nessuna foto o video",
        "modal.chatProfile.memberCountPlural" to "{count} membri",
        "modal.chatProfile.memberCountSingular" to "{count} membro",
        "modal.chatProfile.memberListUnavailable" to "Elenco dei membri non disponibile",
        "modal.chatProfile.membersLabel" to "Membri: {count}",
        "modal.chatProfile.membersLoadingAll" to "Caricamento di tutti i membri...",
        "modal.chatProfile.membersUnavailable" to "Elenco dei membri non disponibile",
        "modal.chatProfile.notifications" to "Notifiche", // SDK-only
        "modal.chatProfile.removeMember" to "Rimuovere da questa chat?",
        "modal.chatProfile.removePhoto" to "Rimuovi foto",
        "modal.chatProfile.searchMembers" to "Cerca membri", // SDK-only
        "modal.chatProfile.title" to "Profilo della chat",
        "modal.deleteChat.title" to "Eliminare questa chat?",
        "modal.deleteMessage.description" to "Vuoi davvero eliminare questo messaggio?",
        "modal.deleteMessage.title" to "Elimina messaggio",
        "modal.filePreview.close" to "Chiudi", // SDK-only
        "modal.filePreview.retry" to "Riprova", // SDK-only
        "modal.filePreview.title" to "Anteprima del file",
        "modal.leaveChat.description" to "Vuoi davvero uscire da questa chat?",
        "modal.leaveChat.descriptionNamed" to "Vuoi davvero uscire da {name}?",
        "modal.leaveChat.title" to "Esci dalla chat",
        "modal.newChat.chatTypePlaceholder" to "Seleziona il tipo di chat",
        "modal.newChat.createButton" to "Crea nuova chat",
        "modal.newChat.descriptionPlaceholder" to "Descrizione (facoltativa)",
        "modal.newChat.nameTooShort" to "Il nome della chat deve contenere almeno 3 caratteri.",
        "modal.newChat.roomNamePlaceholder" to "Nome della chat",
        "modal.newChat.selectUsersTitle" to "Seleziona gli utenti da aggiungere alla chat",
        "modal.newChat.title" to "Crea nuova chat",
        "modal.profile.about" to "Informazioni",
        "modal.profile.documents" to "Documenti",
        "modal.profile.language" to "Lingua",
        "modal.profile.languageHint" to "Lingua dell'interfaccia e della traduzione dei messaggi", // SDK-only
        "modal.profile.media" to "Foto e video",
        "modal.profile.noDescription" to "Nessuna descrizione",
        "modal.profile.noFiles" to "Ancora niente qui",
        "modal.profile.preferences" to "Preferenze", // SDK-only
        "modal.profile.title" to "Profilo",
        "modal.report.chatTitle" to "Segnala chat",
        "modal.report.messageTitle" to "Segnala messaggio",
        "modal.report.otherDetails" to "Inserisci ulteriori dettagli utili per la tua segnalazione.",
        "modal.selectUsers.searchPlaceholder" to "Cerca utenti...",
        "modal.selectUsers.title" to "Seleziona utenti (max 20)",
        "notification.attachments" to "Allegati: {count}", // SDK-only
        "notification.audio" to "Messaggio vocale", // SDK-only
        "notification.newMessage" to "Nuovo messaggio", // SDK-only
        "notification.saved" to "Salvato",
        "notification.senderFallback" to "Nuovo messaggio",
        "peer.suspended.badge" to "Sospeso", // SDK-only
        "peer.suspended.notDelivered" to "Non consegnato: questo account è sospeso", // SDK-only
        "peer.suspended.notice" to "Questo account è sospeso. Non puoi scrivergli né chiamarlo.", // SDK-only
        "permission.camera" to "Per scattare foto e registrare video serve l'accesso alla fotocamera.",
        "permission.deniedTitle" to "Autorizzazione negata",
        "permission.gallery" to "Per selezionare foto e video serve l'accesso alla galleria.",
        "permission.microphone" to "Per registrare messaggi vocali serve l'accesso al microfono.",
        "permission.photoLibrary" to "Per selezionare le immagini serve l'accesso alla libreria foto.",
        "permission.requiredTitle" to "Autorizzazione necessaria",
        "permission.saveFile" to "Per salvare il file serve l'accesso alla memoria.",
        "permission.saveToGallery" to "Per salvare i file nella galleria serve l'accesso alla memoria.",
        "presence.offline" to "offline",
        "presence.online" to "online",
        "presence.onlineCount" to "Online: {count}",
        "preview.document" to "Documento",
        "preview.documentHint" to "Impossibile mostrare l'anteprima. Tocca l'icona di salvataggio in alto per scaricare il file.",
        "preview.pdfFailed" to "Impossibile caricare il PDF:",
        "preview.unknownType" to "tipo sconosciuto",
        "preview.unsupportedHint" to "Questo formato di file non può essere visualizzato qui. Tocca l'icona di salvataggio in alto per scaricarlo.",
        "publicChats.empty" to "Nessuna chat pubblica da mostrare",
        "publicChats.emptyFilterMore" to "Nessuna corrispondenza tra le chat caricate finora. Mostrane altre per continuare a cercare.",
        "publicChats.error" to "Impossibile caricare le chat pubbliche.",
        "publicChats.filter" to "Filtra chat",
        "publicChats.join" to "Partecipa",
        "publicChats.loading" to "Caricamento delle chat...",
        "publicChats.open" to "Apri",
        "publicChats.title" to "Scopri chat",
        "report.category.childAbuse" to "Abuso di minori",
        "report.category.illegalDrugs" to "Droghe illegali",
        "report.category.other" to "Altro",
        "report.category.personalDetails" to "Dati personali",
        "report.category.pornography" to "Pornografia",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Violenza",
        "room.choose.hint" to "Scegli una chat per iniziare a scrivere.",
        "room.choose.title" to "Inizia una conversazione",
        "room.created" to "Stanza creata",
        "room.empty" to "Questa chat è vuota",
        "room.empty.hint" to "Inizia tu la conversazione.",
        "roomList.title" to "Chat",
        "rooms.empty" to "Ancora nessuna chat", // SDK-only
        "rooms.noResults" to "Nessuna chat trovata", // SDK-only
        "scheduledCall.action.cancel" to "Annulla chiamata", // SDK-only
        "scheduledCall.action.edit" to "Modifica", // SDK-only
        "scheduledCall.action.join" to "Partecipa", // SDK-only
        "scheduledCall.action.joinCall" to "Partecipa", // SDK-only
        "scheduledCall.action.schedule" to "Programma una chiamata", // SDK-only
        "scheduledCall.calendar.add" to "Aggiungi al calendario", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "File .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Annulla chiamata", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Tutti nella chat vedranno che è stata annullata.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Mantieni chiamata", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Annullare questa chiamata?", // SDK-only
        "scheduledCall.default.title" to "Chiamata", // SDK-only
        "scheduledCall.duration.hour" to "{n} h", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} h {m} min", // SDK-only
        "scheduledCall.duration.min" to "{n} min", // SDK-only
        "scheduledCall.error.cancelled" to "Questa chiamata è stata annullata", // SDK-only
        "scheduledCall.error.forbidden" to "Solo chi ha programmato la chiamata o il proprietario della chat può modificarla.", // SDK-only
        "scheduledCall.error.network" to "Impossibile caricare la chiamata. Riprova.", // SDK-only
        "scheduledCall.error.notFound" to "Chiamata non trovata", // SDK-only
        "scheduledCall.error.notMember" to "Non fai parte di questa chat", // SDK-only
        "scheduledCall.form.date" to "Data", // SDK-only
        "scheduledCall.form.description" to "Descrizione (facoltativa)", // SDK-only
        "scheduledCall.form.duration" to "Durata", // SDK-only
        "scheduledCall.form.error.description" to "La descrizione è troppo lunga.", // SDK-only
        "scheduledCall.form.error.duration" to "Scegli una durata tra 5 minuti e 8 ore.", // SDK-only
        "scheduledCall.form.error.save" to "Impossibile salvare la chiamata", // SDK-only
        "scheduledCall.form.error.start" to "Scegli una data e un'ora valide.", // SDK-only
        "scheduledCall.form.error.startPast" to "Scegli un orario futuro", // SDK-only
        "scheduledCall.form.error.title" to "Il titolo è troppo lungo.", // SDK-only
        "scheduledCall.form.submitCreate" to "Programma", // SDK-only
        "scheduledCall.form.submitEdit" to "Salva", // SDK-only
        "scheduledCall.form.time" to "Ora", // SDK-only
        "scheduledCall.form.timezone" to "Il tuo fuso orario: {tz}", // SDK-only
        "scheduledCall.form.title" to "Titolo", // SDK-only
        "scheduledCall.form.titleCreate" to "Programma una chiamata", // SDK-only
        "scheduledCall.form.titleEdit" to "Modifica chiamata programmata", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Chiamata", // SDK-only
        "scheduledCall.form.type" to "Tipo", // SDK-only
        "scheduledCall.joinOpensAt" to "Puoi partecipare dalle {time}", // SDK-only
        "scheduledCall.kind.audio" to "Chiamata audio", // SDK-only
        "scheduledCall.kind.video" to "Videochiamata", // SDK-only
        "scheduledCall.prejoin.busy" to "C'è già un'altra chiamata in corso.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Questa chiamata è stata annullata", // SDK-only
        "scheduledCall.prejoin.chat" to "In {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Questa chiamata è terminata.", // SDK-only
        "scheduledCall.prejoin.hint" to "La chiamata inizia solo quando tocchi Partecipa.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Puoi partecipare dalle {time}", // SDK-only
        "scheduledCall.prejoin.title" to "Chiamata programmata", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Le chiamate non sono disponibili in questa chat.", // SDK-only
        "scheduledCall.status.cancelled" to "Annullata", // SDK-only
        "scheduledCall.status.ended" to "Terminata", // SDK-only
        "scheduledCall.status.open" to "In corso", // SDK-only
        "scheduledCall.status.updated" to "Aggiornata", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Impossibile annullare la chiamata", // SDK-only
        "scheduledCall.toast.cancelled" to "Chiamata annullata", // SDK-only
        "scheduledCall.toast.scheduled" to "Chiamata programmata", // SDK-only
        "scheduledCall.toast.updated" to "Chiamata aggiornata", // SDK-only
        "search.clear" to "Cancella ricerca",
        "search.members" to "Cerca membri",
        "search.messages.archivedNote" to "Questo messaggio è precedente alla cronologia disponibile in questa chat, quindi non può essere mostrato nella sua posizione.",
        "search.messages.archivedTitle" to "Messaggio meno recente",
        "search.messages.chat" to "Chat",
        "search.messages.count" to "Trovati: {count}",
        "search.messages.dateOrder" to "La data di inizio è successiva a quella di fine.",
        "search.messages.empty" to "Nessun messaggio trovato",
        "search.messages.error" to "Ricerca non riuscita.",
        "search.messages.filterClear" to "Rimuovi filtro",
        "search.messages.filterClearAll" to "Rimuovi filtri",
        "search.messages.filterSender" to "Da",
        "search.messages.filterSenderPlaceholder" to "Nome del mittente",
        "search.messages.filterSince" to "Dalla data",
        "search.messages.filterUntil" to "Alla data",
        "search.messages.filters" to "Filtri",
        "search.messages.hint" to "Scrivi per cercare nella cronologia delle conversazioni",
        "search.messages.loadMore" to "Mostra altri",
        "search.messages.notFound" to "Questo messaggio è troppo indietro per essere caricato.",
        "search.messages.placeholderAll" to "Cerca in tutte le chat",
        "search.messages.placeholderChat" to "Cerca in questa chat",
        "search.messages.retry" to "Riprova",
        "search.messages.scope" to "Dove cercare",
        "search.messages.scopeAll" to "Tutte le chat",
        "search.messages.scopeChat" to "Questa chat",
        "search.messages.searching" to "Ricerca...",
        "search.messages.someone" to "Qualcuno",
        "search.messages.title" to "Cerca nei messaggi",
        "search.messages.tooShort" to "Digita almeno {count} caratteri",
        "search.messages.you" to "Tu",
        "search.noResults" to "Nessun risultato",
        "search.placeholder" to "Cerca...",
        "session.expiredBody" to "Il tuo accesso non è più valido. Accedi di nuovo per continuare.",
        "session.expiredTitle" to "Sessione scaduta",
        "settings.appearance.dark" to "Scuro",
        "settings.appearance.light" to "Chiaro",
        "settings.appearance.system" to "Sistema",
        "settings.appearance.title" to "Aspetto",
        "settings.blockedUsers.description" to "Gli utenti che hai bloccato non possono inviarti messaggi né vedere quando sei online.",
        "settings.blockedUsers.emptyState" to "Non hai ancora bloccato nessuno.",
        "settings.blockedUsers.hint" to "Gli utenti bloccati non possono contattarti nelle chat private e i loro messaggi nelle chat di gruppo sono nascosti.",
        "settings.blockedUsers.label" to "Utenti bloccati",
        "settings.blockedUsers.loadFailed" to "Impossibile caricare gli utenti bloccati.",
        "settings.blockedUsers.title" to "Utenti bloccati",
        "settings.documentShares.currentShares" to "Link ai documenti attivi",
        "settings.documentShares.description" to "Qui sotto trovi i tuoi link attivi per condividere i documenti. Puoi condividerli o eliminarli.",
        "settings.documentShares.emptyState" to "Non ci sono ancora link. Puoi aggiungerli con il pulsante \"Aggiungi link\"",
        "settings.documentShares.title" to "Link ai documenti",
        "settings.export.failed" to "Impossibile scaricare i tuoi dati. Riprova più tardi.", // SDK-only
        "settings.export.saved" to "I tuoi dati sono stati salvati.", // SDK-only
        "settings.language.app" to "Lingua dell'app",
        "settings.language.appHint" to "La lingua dell'interfaccia.",
        "settings.language.appTitle" to "Lingua dell'app", // SDK-only
        "settings.language.chat" to "Lingua della chat",
        "settings.language.chatHint" to "I messaggi vengono tradotti in questa lingua.",
        "settings.language.chatTitle" to "Lingua della chat", // SDK-only
        "settings.logout.confirmMessage" to "Dovrai accedere di nuovo per usare la chat su questo dispositivo.", // SDK-only
        "settings.logout.confirmTitle" to "Vuoi davvero uscire dal tuo account?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Il tuo account e i tuoi dati verranno eliminati definitivamente. L'operazione non può essere annullata.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Il tuo account e i tuoi dati verranno eliminati definitivamente. L'operazione non può essere annullata.",
        "settings.manageData.deleteConfirmTitle" to "Eliminare il tuo account?",
        "settings.manageData.deleteDescription" to "Usa questa opzione solo se vuoi eliminare definitivamente il tuo account e i tuoi dati dal nostro sistema.",
        "settings.manageData.deleteDisclosure" to "Data la natura immutabile della tecnologia a registro distribuito, i nodi della rete gestiti dalla community potrebbero conservare le transazioni storiche generate dal tuo account; le informazioni che ti identificano personalmente, come il nome, l'email e il tuo archivio chiave-valore, verranno comunque rimosse. Tutti i tuoi asset digitali andranno persi.",
        "settings.manageData.deleteFailed" to "Impossibile eliminare il tuo account. Riprova più tardi.",
        "settings.manageData.deleteLabel" to "Elimina il tuo account",
        "settings.manageData.deleting" to "Eliminazione...", // SDK-only
        "settings.manageData.downloadDescription" to "I tuoi dati ti appartengono. Tocca il pulsante qui sotto per scaricarne una copia",
        "settings.manageData.downloadFailed" to "Impossibile scaricare i tuoi dati. Riprova più tardi.",
        "settings.manageData.downloadLabel" to "Scarica i tuoi dati",
        "settings.manageData.rowHint" to "Scarica una copia dei tuoi dati o elimina l'account", // SDK-only
        "settings.manageData.section.export" to "I tuoi dati", // SDK-only
        "settings.manageData.title" to "Gestisci dati",
        "settings.menu.title" to "Impostazioni",
        "settings.notifications.push" to "Notifiche push",
        "settings.notifications.pushHint" to "I nuovi messaggi e le chiamate vengono notificati su questo dispositivo anche quando l'app è chiusa.",
        "settings.notifications.pushHintNoCalls" to "I nuovi messaggi vengono notificati su questo dispositivo anche quando l'app è chiusa.",
        "settings.notifications.title" to "Notifiche",
        "settings.password.again" to "Ripeti la nuova password",
        "settings.password.changed" to "Password cambiata",
        "settings.password.confirm" to "Ripeti la nuova password", // SDK-only
        "settings.password.current" to "Password attuale",
        "settings.password.failed" to "Impossibile cambiare la password",
        "settings.password.hint" to "Usa la nuova password al prossimo accesso.",
        "settings.password.mismatch" to "Le password non coincidono",
        "settings.password.new" to "Nuova password",
        "settings.password.sameAsCurrent" to "Deve essere diversa dalla password attuale",
        "settings.password.saved" to "Password cambiata", // SDK-only
        "settings.password.submit" to "Cambia password",
        "settings.password.title" to "Cambia password",
        "settings.password.tooShort" to "Almeno {min} caratteri",
        "settings.password.wrongCurrent" to "La password attuale non è corretta",
        "settings.profileShares.currentShares" to "Link al profilo attivi",
        "settings.profileShares.description" to "Qui sotto trovi i tuoi link attivi per condividere il profilo. Puoi condividerli o eliminarli.",
        "settings.profileShares.title" to "Link al profilo",
        "settings.referrals.enterReferralCode" to "Oppure inserisci il tuo codice referral per ottenere monete",
        "settings.referrals.giftPart1" to "Regala 25 agli amici",
        "settings.referrals.giftPart2" to "e ricevi 25",
        "settings.referrals.giftPart3" to "Invia agli amici un invito con il tuo codice personale.",
        "settings.referrals.title" to "Invita amici",
        "settings.referrals.yourCode" to "Il tuo codice invito",
        "settings.shares.listOfShares" to "Elenco dei link",
        "settings.visibility.documentsLabel" to "Visibilità dei documenti",
        "settings.visibility.full" to "Completa (predefinita)",
        "settings.visibility.fullDescription" to "Mostra tutti i documenti a chi può vedere il tuo profilo.",
        "settings.visibility.individual" to "Individuale",
        "settings.visibility.individualDescription" to "Devi condividere ogni documento singolarmente prima che altri possano vederlo.",
        "settings.visibility.open" to "Aperta (predefinita)",
        "settings.visibility.openDescription" to "Il tuo profilo può essere visto da chiunque apra il link o il codice QR del tuo profilo.",
        "settings.visibility.profileLabel" to "Visibilità del profilo",
        "settings.visibility.restricted" to "Limitata",
        "settings.visibility.restrictedDescription" to "Solo gli utenti con la tua autorizzazione o con un link sicuro temporaneo possono vedere il tuo profilo.",
        "settings.visibility.title" to "Visibilità",
        "sort.name" to "Nome",
        "sort.surname" to "Cognome",
        "status.banned" to "bannato",
        "status.connecting" to "Connessione…",
        "status.noInternet" to "Nessuna connessione a Internet",
        "tabs.chats" to "Chat", // SDK-only
        "thread.alsoSendTo" to "Invia anche a",
        "thread.title" to "Discussione",
        "toast.blockFailed" to "Impossibile bloccare questo utente.",
        "toast.blockedSuccess" to "Utente bloccato. Puoi sbloccarlo in Impostazioni → Utenti bloccati.",
        "toast.chatDeletedSuccess" to "Chat eliminata",
        "toast.chatInfoUpdated" to "Dettagli della chat aggiornati.", // SDK-only
        "toast.copied" to "Copiato negli appunti!",
        "toast.copyFailed" to "Copia non riuscita",
        "toast.couldNotOpenPrivateChat" to "Impossibile aprire la nuova chat privata",
        "toast.couldNotResolveRecipient" to "Impossibile identificare il destinatario",
        "toast.error" to "Errore",
        "toast.failedToAddUser" to "Impossibile aggiungere l'utente.",
        "toast.failedToCreateCall" to "Impossibile creare la chiamata",
        "toast.failedToCreatePrivateChat" to "Impossibile creare la chat privata",
        "toast.failedToCreateRoom" to "Impossibile creare la chat",
        "toast.failedToDeleteChat" to "Impossibile eliminare la chat",
        "toast.failedToDeleteUser" to "Impossibile eliminare l'utente.",
        "toast.failedToUpdateChat" to "Impossibile aggiornare i dettagli della chat. Riprova.", // SDK-only
        "toast.failedToUploadImage" to "Impossibile caricare l'immagine",
        "toast.invalidCredentials" to "Credenziali non valide",
        "toast.leaveFailed" to "Impossibile uscire da questa chat",
        "toast.loginErrorMessage" to "Si è verificato un errore durante l'accesso",
        "toast.loginErrorTitle" to "Errore di accesso",
        "toast.loginFailedTitle" to "Accesso non riuscito",
        "toast.loginSuccessfulTitle" to "Accesso effettuato",
        "toast.muteFailed" to "Impossibile aggiornare le notifiche di questa chat",
        "toast.reportAlreadySent" to "Hai già segnalato questa chat. I nostri moderatori la esamineranno.",
        "toast.reportFailed" to "Impossibile inviare la segnalazione. Riprova.",
        "toast.reportSent" to "Segnalazione inviata. Grazie.",
        "toast.roomCreatedSuccess" to "Stanza creata!",
        "toast.roomCreating" to "Creazione della stanza in corso...",
        "toast.roomCreationTitle" to "Creazione della stanza",
        "toast.roomImageUpdated" to "Immagine della chat aggiornata",
        "toast.saveFailed" to "Impossibile salvare il file.",
        "toast.saveFailedNamed" to "Impossibile salvare il file: {name}",
        "toast.saveSuccessful" to "Salvataggio riuscito",
        "toast.success" to "Operazione riuscita!",
        "toast.successTitle" to "Operazione riuscita",
        "toast.unblockFailed" to "Impossibile sbloccare questo utente.",
        "toast.userAddedToRoom" to "{userName} ora fa parte della stanza.",
        "toast.userRemovedFromRoom" to "{userId} non fa più parte della stanza.",
        "toast.usersAddedSuccess" to "Utenti aggiunti!",
        "toast.welcomeBack" to "Che piacere rivederti!",
        "translation.enableToggleDisclaimer" to "Se le traduzioni non erano attive, verranno tradotti solo i nuovi messaggi inviati da ora in poi.",
        "translation.enableToggleLabel" to "Traduci i miei messaggi",
        "translation.failed" to "Traduzione non riuscita",
        "translation.machineNotice" to "Traduzione automatica · può contenere errori",
        "translation.modeAuto" to "Automatica",
        "translation.modeLabel" to "Visualizzazione delle traduzioni",
        "translation.modeManual" to "Manuale",
        "translation.translating" to "Traduzione…",
        "ts.age.cancel" to "Annulla", // SDK-only
        "ts.age.confirm" to "Conferma", // SDK-only
        "ts.age.dateOfBirth" to "Data di nascita", // SDK-only
        "ts.age.description" to "Alcuni contenuti sono riservati agli adulti. Inserisci la data di nascita per continuare. Conserviamo solo l'anno.", // SDK-only
        "ts.age.error" to "Impossibile salvare la data di nascita. Riprova.", // SDK-only
        "ts.age.invalid" to "Inserisci una data di nascita valida.", // SDK-only
        "ts.age.locked" to "La tua età è già impostata e non può essere modificata qui. Contatta un amministratore.", // SDK-only
        "ts.age.title" to "Conferma la tua età", // SDK-only
        "ts.media.removed" to "Rimosso dai moderatori", // SDK-only
        "ts.message.blurred" to "Nascosto: potrebbe essere offensivo. Tocca per vedere", // SDK-only
        "ts.message.blurredPersonal" to "Nascosto: potrebbe contenere dati personali o sanitari. Tocca per vedere", // SDK-only
        "ts.message.blurredPersonalShort" to "Nascosto: potrebbe contenere dati personali o sanitari", // SDK-only
        "ts.message.blurredShort" to "Nascosto: potrebbe essere offensivo", // SDK-only
        "ts.message.hidden" to "Messaggio nascosto dai moderatori", // SDK-only
        "ts.sensitive.checking" to "Verifica in corso...", // SDK-only
        "ts.sensitive.hide" to "Nascondi", // SDK-only
        "ts.sensitive.overlay" to "Contenuto sensibile. Tocca per vedere", // SDK-only
        "ts.sensitive.unavailable" to "Questo contenuto non è disponibile per il tuo account.", // SDK-only
        "ts.upload.blocked" to "Impossibile inviare il file: potrebbe contenere contenuti espliciti.", // SDK-only
        "ts.upload.blockedTitle" to "File non inviato", // SDK-only
        "user.suspendedAccount" to "Account sospeso", // SDK-only
        "user.unknown" to "Utente sconosciuto",
        "validation.invalidEmail" to "Formato dell'email non valido",
        "validation.passwordTooShort" to "La password deve contenere almeno 6 caratteri",
        "validation.wrongCredentials" to "I dati inseriti sono errati. Riprova",
        "video.cantPlay" to "Impossibile riprodurre questo video",
        "video.cantPlayHint" to "Tocca l'icona di salvataggio in alto per scaricarlo.",
    )

    fun japanese(): Map<String, String> = mapOf(
        "account.archived.description" to "このアカウントは現在有効ではありません。", // SDK-only
        "account.archived.title" to "アカウントを利用できません", // SDK-only
        "account.blocked.signOut" to "ログアウト", // SDK-only
        "account.suspended.description" to "このアカウントは停止されています。", // SDK-only
        "account.suspended.descriptionUntil" to "このアカウントは{date}まで停止されています。", // SDK-only
        "account.suspended.messageLabel" to "管理者からのメッセージ", // SDK-only
        "account.suspended.reason.child_safety" to "子どもの安全", // SDK-only
        "account.suspended.reason.other" to "その他", // SDK-only
        "account.suspended.reason.security" to "セキュリティ上の理由", // SDK-only
        "account.suspended.reason.spam" to "スパムまたは迷惑行為", // SDK-only
        "account.suspended.reason.terms_violation" to "利用規約違反", // SDK-only
        "account.suspended.reasonLabel" to "理由", // SDK-only
        "account.suspended.supportLabel" to "サポートに連絡", // SDK-only
        "account.suspended.title" to "アカウント停止中", // SDK-only
        "action.account" to "アカウント",
        "action.add" to "追加",
        "action.addMembers" to "メンバーを追加",
        "action.addMoreUsers" to "ユーザーをさらに追加",
        "action.addNewShare" to "新しい共有リンクを追加",
        "action.addPhoto" to "写真を追加", // SDK-only
        "action.addUsers" to "ユーザーを追加",
        "action.appointAsAdmin" to "管理者に任命",
        "action.audioCall" to "音声通話",
        "action.back" to "戻る",
        "action.backToCreation" to "作成画面に戻る",
        "action.block" to "ユーザーをブロック",
        "action.call" to "通話",
        "action.cancel" to "キャンセル",
        "action.changePhoto" to "写真を変更", // SDK-only
        "action.close" to "閉じる",
        "action.copyUserId" to "ユーザーIDをコピー",
        "action.create" to "作成",
        "action.delete" to "削除",
        "action.deleteAndLeave" to "削除して退出",
        "action.deleteChat" to "チャットを削除",
        "action.deleteMyAccount" to "アカウントを削除",
        "action.edit" to "編集",
        "action.editProfile" to "プロフィールを編集", // SDK-only
        "action.encryptedMessage" to "暗号化メッセージ",
        "action.jumpToLatest" to "最新のメッセージに移動",
        "action.leave" to "退出",
        "action.logOut" to "ログアウト",
        "action.message" to "メッセージ",
        "action.moreOptions" to "その他のオプション",
        "action.mute" to "ミュート",
        "action.muted" to "ミュート中",
        "action.newChat" to "新しいチャット",
        "action.no" to "いいえ",
        "action.openSettings" to "設定を開く",
        "action.removePhoto" to "写真を削除", // SDK-only
        "action.reply" to "返信",
        "action.report" to "通報",
        "action.retry" to "再試行",
        "action.save" to "保存",
        "action.search" to "検索",
        "action.send" to "送信",
        "action.share" to "共有",
        "action.showOriginal" to "原文を表示",
        "action.submit" to "送信",
        "action.translate" to "翻訳",
        "action.unban" to "参加禁止を解除",
        "action.unblock" to "ブロックを解除",
        "action.unmute" to "ミュート解除",
        "action.unmuted" to "ミュート解除済み",
        "action.videoCall" to "ビデオ通話",
        "action.yes" to "はい",
        "attach.photosAndVideos" to "写真と動画",
        "attach.takePhoto" to "写真を撮る",
        "attach.uploadFile" to "ファイルをアップロード",
        "attach.viewLibrary" to "ライブラリを表示",
        "attachment.count" to "添付ファイル{count}件",
        "attachment.limit" to "1つのメッセージに添付できるファイルは{count}個までです",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "他{count}件のファイル",
        "attachment.next" to "次のファイル",
        "attachment.position" to "{index} / {total}",
        "attachment.previous" to "前のファイル",
        "attachment.remove" to "ファイルを削除",
        "attachment.retryUpload" to "再試行",
        "attachment.tooLarge" to "「{name}」は上限の{max}を超えています",
        "attachment.uploadFailed" to "アップロードできませんでした",
        "auth.anonymousLoginMessage" to "匿名でログインしています",
        "auth.anonymousTextOnly" to "送信できるのはテキストメッセージのみです",
        "auth.loginAnonymously" to "匿名でログイン",
        "auth.loginButton" to "Ethora Chatにログイン",
        "auth.loginWithGoogle" to "Googleでログイン",
        "auth.noAccount" to "アカウントをお持ちでない場合",
        "auth.orDelimiter" to "または",
        "auth.signUp" to "Ethoraに新規登録",
        "booking.a11y.earlier" to "時刻を早める",
        "booking.a11y.later" to "時刻を遅らせる",
        "booking.a11y.nextDay" to "次の日",
        "booking.a11y.previousDay" to "前の日",
        "booking.action.cancelCall" to "通話をキャンセル",
        "booking.action.close" to "閉じる",
        "booking.action.create" to "予約",
        "booking.action.edit" to "編集",
        "booking.action.join" to "参加",
        "booking.action.keepCall" to "キャンセルしない",
        "booking.action.save" to "保存",
        "booking.action.schedule" to "通話を予約",
        "booking.calendar.add" to "カレンダーに追加",
        "booking.calendar.google" to "Googleカレンダー",
        "booking.calendar.ics" to ".icsファイル",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "{time}から参加できます",
        "booking.card.starts" to "{date} {time}",
        "booking.confirm.cancelMessage" to "チャットの全員に、キャンセル済みと表示されます。",
        "booking.confirm.cancelTitle" to "この通話をキャンセルしますか？",
        "booking.duration.minutes" to "{n}分",
        "booking.error.busy" to "先に現在の通話を終了してください",
        "booking.error.callsOff" to "通話はオフになっています",
        "booking.error.cancel" to "通話をキャンセルできませんでした",
        "booking.error.cancelled" to "この通話はキャンセルされました",
        "booking.error.failed" to "通話を読み込めませんでした。もう一度お試しください。",
        "booking.error.joinFailed" to "通話を開始できませんでした",
        "booking.error.notFound" to "通話が見つかりません",
        "booking.error.notMember" to "このチャットのメンバーではありません",
        "booking.error.openLink" to "リンクを開けませんでした",
        "booking.error.pastTime" to "未来の日時を選択してください",
        "booking.error.save" to "通話を保存できませんでした",
        "booking.field.date" to "日付",
        "booking.field.duration" to "所要時間",
        "booking.field.kind" to "種類",
        "booking.field.notes" to "メモ",
        "booking.field.notesPlaceholder" to "任意",
        "booking.field.time" to "時刻",
        "booking.field.title" to "タイトル",
        "booking.prejoin.hint" to "「参加」をタップするまで、通話は始まりません。",
        "booking.prejoin.joinFrom" to "{time}から参加できます",
        "booking.prejoin.title" to "予約通話",
        "booking.scheduleCallLabel" to "通話を予約",
        "booking.sheet.createTitle" to "通話を予約",
        "booking.sheet.editTitle" to "予約通話を編集",
        "booking.state.cancelled" to "キャンセル済み",
        "booking.state.ended" to "終了",
        "booking.state.inProgress" to "進行中",
        "booking.state.startingSoon" to "まもなく開始",
        "booking.state.upcoming" to "予約済み",
        "booking.state.updated" to "更新済み",
        "booking.toast.cancelled" to "通話をキャンセルしました",
        "booking.toast.scheduled" to "通話を予約しました",
        "booking.toast.updated" to "通話を更新しました",
        "call.action.accept" to "応答",
        "call.action.cancel" to "キャンセル",
        "call.action.decline" to "拒否",
        "call.action.dismiss" to "閉じる",
        "call.action.expand" to "通話画面を拡大",
        "call.action.fillVideo" to "映像を画面いっぱいに表示",
        "call.action.fitVideo" to "映像全体を表示",
        "call.action.hangUp" to "通話を終了",
        "call.action.minimize" to "通話画面を最小化",
        "call.action.muteMic" to "マイクをミュート",
        "call.action.speakerOff" to "スピーカーをオフにする",
        "call.action.speakerOn" to "スピーカーをオンにする",
        "call.action.startAudioCall" to "音声通話を開始",
        "call.action.startCamera" to "カメラをオンにする",
        "call.action.startVideoCall" to "ビデオ通話を開始",
        "call.action.stopCamera" to "カメラをオフにする",
        "call.action.swapVideo" to "映像を入れ替え",
        "call.action.switchCamera" to "カメラを切り替え",
        "call.action.unmuteMic" to "マイクのミュートを解除",
        "call.audioCall" to "音声通話",
        "call.calling" to "呼び出し中...",
        "call.callingIn" to "{caller}さんが{room}で発信しています",
        "call.connecting" to "接続しています...",
        "call.connectingToRoom" to "ルームに接続しています",
        "call.declined" to "通話拒否",
        "call.durationMin" to "{n}分",
        "call.durationMinSec" to "{m}分{s}秒",
        "call.durationSec" to "{n}秒",
        "call.error.connectFailed" to "通話に接続できませんでした",
        "call.error.deviceBlocked" to "カメラ/マイクへのアクセスがブロックされています。「設定」で許可してから、もう一度お試しください。",
        "call.error.deviceGeneric" to "カメラまたはマイクにアクセスできませんでした。",
        "call.error.deviceInUse" to "カメラまたはマイクは別のアプリで使用中です。",
        "call.error.deviceNotFound" to "このデバイスにカメラまたはマイクが見つかりません。",
        "call.error.missingConfig" to "通話を利用できません：通話トークンまたはサーバーURLがありません。",
        "call.error.missingLivekitUrl" to "通話を利用できません：config.videoCallsにlivekitUrlがありません",
        "call.error.noAnswerTimeout" to "応答がないため、通話を終了しました",
        "call.error.p2pConnect" to "通話を接続できませんでした",
        "call.error.p2pConnectionLost" to "接続が切れました",
        "call.error.p2pNoPeer" to "相手に接続できません",
        "call.error.p2pPeerMedia" to "相手がカメラまたはマイクにアクセスできませんでした",
        "call.error.p2pSetup" to "通話を開始する準備ができませんでした",
        "call.error.sdkMissing" to "通話を利用できません：このアプリにLiveKitパッケージがインストールされていません。",
        "call.failed" to "通話できませんでした",
        "call.groupAudioCall" to "グループ音声通話",
        "call.groupVideoCall" to "グループビデオ通話",
        "call.incoming" to "着信",
        "call.incomingAudio" to "音声通話の着信",
        "call.incomingGroupAudio" to "グループ音声通話の着信",
        "call.incomingGroupVideo" to "グループビデオ通話の着信",
        "call.incomingNeutral" to "着信",
        "call.incomingVideo" to "ビデオ通話の着信",
        "call.missed" to "不在着信",
        "call.noAnswer" to "応答なし",
        "call.notification.cameraOff" to "カメラをオフ",
        "call.notification.cameraOn" to "カメラをオン",
        "call.notification.mute" to "ミュート",
        "call.notification.ongoing" to "通話中",
        "call.notification.ongoingVideo" to "ビデオ通話中",
        "call.notification.unmute" to "ミュート解除",
        "call.outgoing" to "発信",
        "call.participant.default" to "参加者",
        "call.participant.micOff" to "マイクはオフです",
        "call.participant.you" to "自分",
        "call.peerMuted" to "{name}さんはミュート中です",
        "call.selfMuted" to "マイクがミュートになっています",
        "call.status.cameraOff" to "カメラはオフです",
        "call.status.connecting" to "接続しています...",
        "call.status.inCall" to "通話中",
        "call.status.participants" to "参加者{count}人",
        "call.status.reconnecting" to "再接続しています...",
        "call.status.speaking" to "発言中：{names}",
        "call.status.waitingForOthers" to "他の参加者を待っています...",
        "call.status.waitingForPeer" to "相手の参加を待っています",
        "call.title" to "通話",
        "call.tryAgainLater" to "しばらくしてからもう一度お試しください",
        "call.unknownCaller" to "不明な発信者",
        "call.videoCall" to "ビデオ通話",
        "common.or" to "または", // SDK-only
        "connection.connecting" to "接続しています…",
        "connection.errorBody" to "チャットへの接続中に問題が発生しました。",
        "connection.errorTitle" to "接続エラー",
        "connection.retrying" to "接続が切れました。再試行しています...",
        "connection.updating" to "更新しています…",
        "date.today" to "今日",
        "date.yesterday" to "昨日",
        "e2ee.devices.copied" to "フィンガープリントをコピーしました",
        "e2ee.devices.hint" to "フィンガープリントを、相手のデバイスに表示されているものと比べてください。一致する場合にのみ、確認済みにしてください。",
        "e2ee.devices.loading" to "デバイスを読み込み中…",
        "e2ee.devices.none" to "暗号化されたチャットをまだ開いていません",
        "e2ee.devices.noneOwn" to "他のデバイスはありません",
        "e2ee.devices.otherDevices" to "他のデバイス",
        "e2ee.devices.thisDevice" to "このデバイス",
        "e2ee.devices.title" to "エンドツーエンド暗号化",
        "e2ee.devices.unavailable" to "現在、このデバイスでは暗号化が動作していません",
        "e2ee.notEncrypted" to "暗号化されていません",
        "e2ee.notEncryptedHint" to "受信者がまだ鍵を公開していないため、エンドツーエンド暗号化なしで送信されました。",
        "e2ee.otherDevice" to "別のデバイス向けに暗号化されています",
        "e2ee.roomEncrypted" to "エンドツーエンドで暗号化されています",
        "e2ee.sendUnavailable" to "このチャットはエンドツーエンドで暗号化されています。モバイルアプリからの送信にはまだ対応していません。",
        "e2ee.trust.blind" to "未確認",
        "e2ee.trust.distrust" to "信頼を取り消す",
        "e2ee.trust.prompt" to "デバイス {id}",
        "e2ee.trust.reset" to "マークを解除",
        "e2ee.trust.untrusted" to "信頼されていません",
        "e2ee.trust.verified" to "確認済み",
        "e2ee.trust.verify" to "確認済みにする",
        "e2ee.undecryptable" to "このメッセージを復号できませんでした",
        "e2ee.unsupportedMessage" to "暗号化メッセージです。このバージョンのアプリではまだ読めません。",
        "error.boundary.retry" to "もう一度試す", // SDK-only
        "field.additionalDetails" to "詳細情報",
        "field.email" to "メールアドレス",
        "field.firstName" to "名",
        "field.lastName" to "姓",
        "field.password" to "パスワード",
        "field.referralCode" to "あなたの紹介コード",
        "files.action.delete" to "削除", // SDK-only
        "files.action.retry" to "再試行", // SDK-only
        "files.filter.documents" to "ドキュメント", // SDK-only
        "files.filter.media" to "メディア", // SDK-only
        "header.action.back" to "戻る", // SDK-only
        "header.action.startAudioCall" to "音声通話を開始", // SDK-only
        "header.action.startVideoCall" to "ビデオ通話を開始", // SDK-only
        "header.chatMenu" to "チャットメニュー", // SDK-only
        "header.menu" to "メニュー", // SDK-only
        "header.userCountPlural" to "{count}人のユーザー",
        "header.userCountSingular" to "{count}人のユーザー",
        "input.placeholder" to "メッセージを入力",
        "input.recording" to "録音中…",
        "language.select" to "言語を選択",
        "lastMessage.voice" to "音声メッセージ",
        "login.defaultAccount" to "デフォルトのアカウントでログイン",
        "login.loadFailed" to "チャットを読み込めませんでした。しばらくしてからもう一度お試しください",
        "login.or" to "または",
        "media.audioPause" to "音声メッセージを一時停止",
        "media.audioPlay" to "音声メッセージを再生",
        "media.audioSpeed" to "再生速度",
        "media.audioUnavailable" to "音声を再生できません",
        "media.retry" to "もう一度試す", // SDK-only
        "media.sealedDownload" to "ダウンロードして復号",
        "media.sealedDownloadFailed" to "ダウンロードできませんでした。タップして再試行",
        "media.sealedDownloading" to "復号しています…",
        "media.sealedFile" to "暗号化されたファイル",
        "media.sealedUnavailable" to "暗号化された添付ファイルを開けませんでした",
        "media.sealedUnsupported" to "このバージョンのアプリではまだ開けません",
        "media.unsupported" to "対応していないメディア形式です",
        "media.uploading" to "アップロード中...",
        "media.videoPlay" to "動画を再生",
        "menu.logout" to "ログアウト",
        "menu.logoutConfirm" to "ログアウトしてもよろしいですか？",
        "menu.newChat" to "新しいチャット",
        "menu.profile" to "プロフィール",
        "menu.settings" to "設定",
        "message.blockedUser" to "メッセージを表示するには、ブロックを解除してください。",
        "message.blockedUserName" to "ブロックしたユーザー",
        "message.deleted" to "メッセージは削除されました",
        "message.deletedNotice" to "このメッセージは削除されました",
        "message.editTitle" to "メッセージを編集",
        "message.edited" to "編集済み",
        "message.failedRetry" to "! 送信できませんでした。タップして再試行",
        "message.newMessages" to "新着メッセージ",
        "message.receipt.delivered" to "配信済み",
        "message.receipt.deliveredTo" to "配信済み：{names}",
        "message.receipt.read" to "既読",
        "message.receipt.readBy" to "既読：{names}",
        "message.receipt.sent" to "送信済み",
        "message.remove" to "削除", // SDK-only
        "message.retry" to "再試行", // SDK-only
        "message.retryAriaLabel" to "このメッセージを再送信",
        "message.sending" to "送信中...",
        "modal.addMembers.title" to "新しいメンバーを追加",
        "modal.addMembers.userIdPlaceholder" to "ユーザーIDを入力",
        "modal.block.message" to "このユーザーのメッセージは表示されなくなり、このユーザーとのプライベートチャットは非表示になります。アプリのモデレーターに、このユーザーの投稿内容を確認するよう通知されます。",
        "modal.block.title" to "このユーザーをブロックしますか？",
        "modal.chatProfile.aboutSection" to "自己紹介", // SDK-only
        "modal.chatProfile.addMembers" to "メンバーを追加",
        "modal.chatProfile.chatName" to "チャット名", // SDK-only
        "modal.chatProfile.chatType" to "チャットの種類",
        "modal.chatProfile.description" to "説明",
        "modal.chatProfile.media" to "メディア",
        "modal.chatProfile.mediaEmpty" to "写真や動画はまだありません",
        "modal.chatProfile.memberCountPlural" to "{count}人のメンバー",
        "modal.chatProfile.memberCountSingular" to "{count}人のメンバー",
        "modal.chatProfile.memberListUnavailable" to "メンバー一覧を表示できません",
        "modal.chatProfile.membersLabel" to "メンバー：{count}人",
        "modal.chatProfile.membersLoadingAll" to "すべてのメンバーを読み込み中…",
        "modal.chatProfile.membersUnavailable" to "メンバー一覧を表示できません",
        "modal.chatProfile.notifications" to "通知", // SDK-only
        "modal.chatProfile.removeMember" to "このチャットから削除しますか？",
        "modal.chatProfile.removePhoto" to "写真を削除",
        "modal.chatProfile.searchMembers" to "メンバーを検索", // SDK-only
        "modal.chatProfile.title" to "チャットのプロフィール",
        "modal.deleteChat.title" to "このチャットを削除しますか？",
        "modal.deleteMessage.description" to "このメッセージを削除してもよろしいですか？",
        "modal.deleteMessage.title" to "メッセージを削除",
        "modal.filePreview.close" to "閉じる", // SDK-only
        "modal.filePreview.retry" to "もう一度試す", // SDK-only
        "modal.filePreview.title" to "ファイルのプレビュー",
        "modal.leaveChat.description" to "このチャットから退出してもよろしいですか？",
        "modal.leaveChat.descriptionNamed" to "「{name}」から退出してもよろしいですか？",
        "modal.leaveChat.title" to "チャットから退出",
        "modal.newChat.chatTypePlaceholder" to "チャットの種類を選択",
        "modal.newChat.createButton" to "新しいチャットを作成",
        "modal.newChat.descriptionPlaceholder" to "説明（任意）",
        "modal.newChat.nameTooShort" to "チャット名は3文字以上で入力してください。",
        "modal.newChat.roomNamePlaceholder" to "チャット名",
        "modal.newChat.selectUsersTitle" to "チャットに追加するユーザーを選択",
        "modal.newChat.title" to "新しいチャットを作成",
        "modal.profile.about" to "自己紹介",
        "modal.profile.documents" to "ドキュメント",
        "modal.profile.language" to "言語",
        "modal.profile.languageHint" to "表示とメッセージ翻訳に使う言語", // SDK-only
        "modal.profile.media" to "メディア",
        "modal.profile.noDescription" to "説明はありません",
        "modal.profile.noFiles" to "まだ何もありません",
        "modal.profile.preferences" to "設定", // SDK-only
        "modal.profile.title" to "プロフィール",
        "modal.report.chatTitle" to "チャットを通報",
        "modal.report.messageTitle" to "メッセージを通報",
        "modal.report.otherDetails" to "通報に関する詳細を入力してください。",
        "modal.selectUsers.searchPlaceholder" to "ユーザーを検索…",
        "modal.selectUsers.title" to "ユーザーを選択（最大20人）",
        "notification.attachments" to "添付ファイル{count}件", // SDK-only
        "notification.audio" to "音声メッセージ", // SDK-only
        "notification.newMessage" to "新着メッセージ", // SDK-only
        "notification.saved" to "保存しました",
        "notification.senderFallback" to "新着メッセージ",
        "peer.suspended.badge" to "停止中", // SDK-only
        "peer.suspended.notDelivered" to "未配信：このアカウントは停止中です", // SDK-only
        "peer.suspended.notice" to "このアカウントは停止中です。メッセージや通話はできません。", // SDK-only
        "permission.camera" to "写真や動画を撮影するには、カメラへのアクセスを許可してください。",
        "permission.deniedTitle" to "権限がありません",
        "permission.gallery" to "写真や動画を選択するには、ギャラリーへのアクセスを許可してください。",
        "permission.microphone" to "音声メッセージを録音するには、マイクへのアクセスを許可してください。",
        "permission.photoLibrary" to "画像を選択するには、写真ライブラリへのアクセスを許可してください。",
        "permission.requiredTitle" to "権限が必要です",
        "permission.saveFile" to "ファイルを保存するには、ストレージへのアクセスを許可してください。",
        "permission.saveToGallery" to "ファイルをギャラリーに保存するには、ストレージへのアクセスを許可してください。",
        "presence.offline" to "オフライン",
        "presence.online" to "オンライン",
        "presence.onlineCount" to "{count}人がオンライン",
        "preview.document" to "ドキュメント",
        "preview.documentHint" to "プレビューを表示できませんでした。ファイルをダウンロードするには、上の保存アイコンをタップしてください。",
        "preview.pdfFailed" to "PDFを読み込めませんでした：",
        "preview.unknownType" to "不明な形式",
        "preview.unsupportedHint" to "このファイル形式はプレビューできません。ダウンロードするには、上の保存アイコンをタップしてください。",
        "publicChats.empty" to "表示できる公開チャットはありません",
        "publicChats.emptyFilterMore" to "これまでに読み込んだチャットには一致するものがありません。さらに表示して探してください。",
        "publicChats.error" to "公開チャットを読み込めませんでした。",
        "publicChats.filter" to "チャットを絞り込む",
        "publicChats.join" to "参加",
        "publicChats.loading" to "チャットを読み込み中…",
        "publicChats.open" to "開く",
        "publicChats.title" to "チャットを探す",
        "report.category.childAbuse" to "児童虐待",
        "report.category.illegalDrugs" to "違法薬物",
        "report.category.other" to "その他",
        "report.category.personalDetails" to "個人情報",
        "report.category.pornography" to "ポルノ",
        "report.category.spam" to "スパム",
        "report.category.violence" to "暴力",
        "room.choose.hint" to "チャットを選択してメッセージを送信しましょう。",
        "room.choose.title" to "会話を始めましょう",
        "room.created" to "ルームが作成されました",
        "room.empty" to "このチャットは空です",
        "room.empty.hint" to "最初のメッセージを送ってみましょう。",
        "roomList.title" to "チャット",
        "rooms.empty" to "チャットはまだありません", // SDK-only
        "rooms.noResults" to "チャットが見つかりません", // SDK-only
        "scheduledCall.action.cancel" to "通話をキャンセル", // SDK-only
        "scheduledCall.action.edit" to "編集", // SDK-only
        "scheduledCall.action.join" to "参加", // SDK-only
        "scheduledCall.action.joinCall" to "参加", // SDK-only
        "scheduledCall.action.schedule" to "通話を予約", // SDK-only
        "scheduledCall.calendar.add" to "カレンダーに追加", // SDK-only
        "scheduledCall.calendar.google" to "Googleカレンダー", // SDK-only
        "scheduledCall.calendar.ics" to ".icsファイル", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "通話をキャンセル", // SDK-only
        "scheduledCall.cancelConfirm.description" to "チャットの全員に、キャンセル済みと表示されます。", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "キャンセルしない", // SDK-only
        "scheduledCall.cancelConfirm.title" to "この通話をキャンセルしますか？", // SDK-only
        "scheduledCall.default.title" to "通話", // SDK-only
        "scheduledCall.duration.hour" to "{n}時間", // SDK-only
        "scheduledCall.duration.hourMin" to "{h}時間{m}分", // SDK-only
        "scheduledCall.duration.min" to "{n}分", // SDK-only
        "scheduledCall.error.cancelled" to "この通話はキャンセルされました", // SDK-only
        "scheduledCall.error.forbidden" to "通話を変更できるのは、予約した人かチャットの所有者だけです。", // SDK-only
        "scheduledCall.error.network" to "通話を読み込めませんでした。もう一度お試しください。", // SDK-only
        "scheduledCall.error.notFound" to "通話が見つかりません", // SDK-only
        "scheduledCall.error.notMember" to "このチャットのメンバーではありません", // SDK-only
        "scheduledCall.form.date" to "日付", // SDK-only
        "scheduledCall.form.description" to "説明（任意）", // SDK-only
        "scheduledCall.form.duration" to "所要時間", // SDK-only
        "scheduledCall.form.error.description" to "説明が長すぎます。", // SDK-only
        "scheduledCall.form.error.duration" to "5分から8時間の間で選んでください。", // SDK-only
        "scheduledCall.form.error.save" to "通話を保存できませんでした", // SDK-only
        "scheduledCall.form.error.start" to "有効な日時を選んでください。", // SDK-only
        "scheduledCall.form.error.startPast" to "未来の日時を選択してください", // SDK-only
        "scheduledCall.form.error.title" to "タイトルが長すぎます。", // SDK-only
        "scheduledCall.form.submitCreate" to "予約", // SDK-only
        "scheduledCall.form.submitEdit" to "保存", // SDK-only
        "scheduledCall.form.time" to "時刻", // SDK-only
        "scheduledCall.form.timezone" to "あなたのタイムゾーン：{tz}", // SDK-only
        "scheduledCall.form.title" to "タイトル", // SDK-only
        "scheduledCall.form.titleCreate" to "通話を予約", // SDK-only
        "scheduledCall.form.titleEdit" to "予約通話を編集", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "通話", // SDK-only
        "scheduledCall.form.type" to "種類", // SDK-only
        "scheduledCall.joinOpensAt" to "{time}から参加できます", // SDK-only
        "scheduledCall.kind.audio" to "音声通話", // SDK-only
        "scheduledCall.kind.video" to "ビデオ通話", // SDK-only
        "scheduledCall.prejoin.busy" to "別の通話が進行中です。", // SDK-only
        "scheduledCall.prejoin.cancelled" to "この通話はキャンセルされました", // SDK-only
        "scheduledCall.prejoin.chat" to "{chat}内", // SDK-only
        "scheduledCall.prejoin.ended" to "この通話は終了しました。", // SDK-only
        "scheduledCall.prejoin.hint" to "「参加」をタップするまで、通話は始まりません。", // SDK-only
        "scheduledCall.prejoin.notOpen" to "{time}から参加できます", // SDK-only
        "scheduledCall.prejoin.title" to "予約通話", // SDK-only
        "scheduledCall.prejoin.unavailable" to "このチャットでは通話を利用できません。", // SDK-only
        "scheduledCall.status.cancelled" to "キャンセル済み", // SDK-only
        "scheduledCall.status.ended" to "終了", // SDK-only
        "scheduledCall.status.open" to "進行中", // SDK-only
        "scheduledCall.status.updated" to "更新済み", // SDK-only
        "scheduledCall.toast.cancelFailed" to "通話をキャンセルできませんでした", // SDK-only
        "scheduledCall.toast.cancelled" to "通話をキャンセルしました", // SDK-only
        "scheduledCall.toast.scheduled" to "通話を予約しました", // SDK-only
        "scheduledCall.toast.updated" to "通話を更新しました", // SDK-only
        "search.clear" to "検索をクリア",
        "search.members" to "メンバーを検索",
        "search.messages.archivedNote" to "このメッセージは、このチャットで表示できる履歴より古いため、元の位置には表示できません。",
        "search.messages.archivedTitle" to "以前のメッセージ",
        "search.messages.chat" to "チャット",
        "search.messages.count" to "{count}件見つかりました",
        "search.messages.dateOrder" to "開始日が終了日より後になっています。",
        "search.messages.empty" to "メッセージが見つかりません",
        "search.messages.error" to "検索できませんでした。",
        "search.messages.filterClear" to "フィルターを削除",
        "search.messages.filterClearAll" to "フィルターをクリア",
        "search.messages.filterSender" to "送信者",
        "search.messages.filterSenderPlaceholder" to "送信者の名前",
        "search.messages.filterSince" to "開始日",
        "search.messages.filterUntil" to "終了日",
        "search.messages.filters" to "フィルター",
        "search.messages.hint" to "入力すると会話履歴を検索します",
        "search.messages.loadMore" to "さらに表示",
        "search.messages.notFound" to "このメッセージは古すぎるため読み込めません。",
        "search.messages.placeholderAll" to "すべてのチャットを検索",
        "search.messages.placeholderChat" to "このチャットを検索",
        "search.messages.retry" to "もう一度試す",
        "search.messages.scope" to "検索範囲",
        "search.messages.scopeAll" to "すべてのチャット",
        "search.messages.scopeChat" to "このチャット",
        "search.messages.searching" to "検索しています…",
        "search.messages.someone" to "誰か",
        "search.messages.title" to "メッセージを検索",
        "search.messages.tooShort" to "{count}文字以上入力してください",
        "search.messages.you" to "自分",
        "search.noResults" to "該当するユーザーが見つかりません",
        "search.placeholder" to "検索…",
        "session.expiredBody" to "ログインの有効期限が切れました。続けるには、もう一度ログインしてください。",
        "session.expiredTitle" to "セッションの有効期限切れ",
        "settings.appearance.dark" to "ダーク",
        "settings.appearance.light" to "ライト",
        "settings.appearance.system" to "システム",
        "settings.appearance.title" to "外観",
        "settings.blockedUsers.description" to "ブロックしたユーザーは、あなたにメッセージを送信したり、あなたのオンライン状態を確認したりできません。",
        "settings.blockedUsers.emptyState" to "ブロックしたユーザーはまだいません。",
        "settings.blockedUsers.hint" to "ブロックしたユーザーはプライベートチャットであなたに連絡できません。グループチャットでのメッセージも非表示になります。",
        "settings.blockedUsers.label" to "ブロックしたユーザー",
        "settings.blockedUsers.loadFailed" to "ブロックしたユーザーを読み込めませんでした。",
        "settings.blockedUsers.title" to "ブロックしたユーザー",
        "settings.documentShares.currentShares" to "現在のドキュメントの共有リンク",
        "settings.documentShares.description" to "現在有効なドキュメントの共有リンクの一覧です。共有または削除できます。",
        "settings.documentShares.emptyState" to "共有リンクはまだありません。「新しい共有リンクを追加」ボタンをクリックすると追加できます",
        "settings.documentShares.title" to "ドキュメントの共有リンク",
        "settings.export.failed" to "データをダウンロードできませんでした。しばらくしてからもう一度お試しください。", // SDK-only
        "settings.export.saved" to "データを保存しました。", // SDK-only
        "settings.language.app" to "アプリの言語",
        "settings.language.appHint" to "画面の表示に使用する言語です。",
        "settings.language.appTitle" to "アプリの言語", // SDK-only
        "settings.language.chat" to "チャットの言語",
        "settings.language.chatHint" to "メッセージはこの言語に翻訳されます。",
        "settings.language.chatTitle" to "チャットの言語", // SDK-only
        "settings.logout.confirmMessage" to "この端末でチャットを使うには再度サインインが必要です。", // SDK-only
        "settings.logout.confirmTitle" to "ログアウトしてもよろしいですか？", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "アカウントとデータが完全に削除されます。この操作は取り消せません。", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "アカウントとデータが完全に削除されます。この操作は取り消せません。",
        "settings.manageData.deleteConfirmTitle" to "アカウントを削除しますか？",
        "settings.manageData.deleteDescription" to "アカウントとデータをシステムから完全に削除する場合にのみ使用してください。",
        "settings.manageData.deleteDisclosure" to "分散型台帳技術の性質上、データは変更できないため、コミュニティが運営するネットワークノードには、あなたのアカウントによる過去のトランザクションが残る場合があります。ただし、名前、メールアドレス、キーバリューストレージなど、個人を特定できる情報は削除されます。デジタルアセットはすべて失われます。",
        "settings.manageData.deleteFailed" to "アカウントを削除できませんでした。しばらくしてからもう一度お試しください。",
        "settings.manageData.deleteLabel" to "アカウントの削除",
        "settings.manageData.deleting" to "削除中...", // SDK-only
        "settings.manageData.downloadDescription" to "あなたのデータはあなたのものです。下のボタンをタップすると、データのコピーをダウンロードできます",
        "settings.manageData.downloadFailed" to "データをダウンロードできませんでした。しばらくしてからもう一度お試しください。",
        "settings.manageData.downloadLabel" to "データのダウンロード",
        "settings.manageData.rowHint" to "データのコピーをダウンロード、またはアカウントを削除", // SDK-only
        "settings.manageData.section.export" to "あなたのデータ", // SDK-only
        "settings.manageData.title" to "データの管理",
        "settings.menu.title" to "設定",
        "settings.notifications.push" to "プッシュ通知",
        "settings.notifications.pushHint" to "アプリを閉じていても、新着メッセージや着信をこのデバイスに通知します。",
        "settings.notifications.pushHintNoCalls" to "アプリを閉じていても、新着メッセージをこのデバイスに通知します。",
        "settings.notifications.title" to "通知",
        "settings.password.again" to "新しいパスワード（確認）",
        "settings.password.changed" to "パスワードを変更しました",
        "settings.password.confirm" to "新しいパスワード（確認）", // SDK-only
        "settings.password.current" to "現在のパスワード",
        "settings.password.failed" to "パスワードを変更できませんでした",
        "settings.password.hint" to "次回のログインから新しいパスワードを使用してください。",
        "settings.password.mismatch" to "パスワードが一致しません",
        "settings.password.new" to "新しいパスワード",
        "settings.password.sameAsCurrent" to "現在のパスワードとは異なるものにしてください",
        "settings.password.saved" to "パスワードを変更しました", // SDK-only
        "settings.password.submit" to "パスワードを変更",
        "settings.password.title" to "パスワードを変更",
        "settings.password.tooShort" to "{min}文字以上",
        "settings.password.wrongCurrent" to "現在のパスワードが正しくありません",
        "settings.profileShares.currentShares" to "現在のプロフィールの共有リンク",
        "settings.profileShares.description" to "現在有効なプロフィールの共有リンクの一覧です。共有または削除できます。",
        "settings.profileShares.title" to "プロフィールの共有リンク",
        "settings.referrals.enterReferralCode" to "または紹介コードを入力してコインを獲得",
        "settings.referrals.giftPart1" to "友達にプレゼント 25",
        "settings.referrals.giftPart2" to "あなたも獲得 25",
        "settings.referrals.giftPart3" to "あなた専用の招待コードを添えて、友達に招待を送りましょう。",
        "settings.referrals.title" to "友達紹介",
        "settings.referrals.yourCode" to "あなたの招待コード",
        "settings.shares.listOfShares" to "共有リンク一覧",
        "settings.visibility.documentsLabel" to "ドキュメントの公開範囲",
        "settings.visibility.full" to "すべて（デフォルト）",
        "settings.visibility.fullDescription" to "プロフィールを閲覧できる人に、すべてのドキュメントを表示します。",
        "settings.visibility.individual" to "個別",
        "settings.visibility.individualDescription" to "他の人が閲覧できるようにするには、ドキュメントを1つずつ共有する必要があります。",
        "settings.visibility.open" to "公開（デフォルト）",
        "settings.visibility.openDescription" to "プロフィールのリンクまたはQRコードを開いた人なら誰でも、あなたのプロフィールを閲覧できます。",
        "settings.visibility.profileLabel" to "プロフィールの公開範囲",
        "settings.visibility.restricted" to "制限付き",
        "settings.visibility.restrictedDescription" to "あなたが許可したユーザー、または一時的なセキュアリンクを持つユーザーだけが、プロフィールを閲覧できます。",
        "settings.visibility.title" to "公開範囲",
        "sort.name" to "名",
        "sort.surname" to "姓",
        "status.banned" to "参加禁止",
        "status.connecting" to "接続しています…",
        "status.noInternet" to "インターネットに接続されていません",
        "tabs.chats" to "チャット", // SDK-only
        "thread.alsoSendTo" to "次にも送信：",
        "thread.title" to "スレッド",
        "toast.blockFailed" to "このユーザーをブロックできませんでした。",
        "toast.blockedSuccess" to "ユーザーをブロックしました。「設定」→「ブロックしたユーザー」でブロックを解除できます。",
        "toast.chatDeletedSuccess" to "チャットを削除しました",
        "toast.chatInfoUpdated" to "チャットの詳細を更新しました。", // SDK-only
        "toast.copied" to "クリップボードにコピーしました",
        "toast.copyFailed" to "コピーできませんでした",
        "toast.couldNotOpenPrivateChat" to "新しいプライベートチャットを開けませんでした",
        "toast.couldNotResolveRecipient" to "受信者を特定できませんでした",
        "toast.error" to "エラー",
        "toast.failedToAddUser" to "ユーザーを追加できませんでした。",
        "toast.failedToCreateCall" to "通話を作成できませんでした",
        "toast.failedToCreatePrivateChat" to "プライベートチャットを作成できませんでした",
        "toast.failedToCreateRoom" to "ルームを作成できませんでした",
        "toast.failedToDeleteChat" to "チャットを削除できませんでした",
        "toast.failedToDeleteUser" to "ユーザーを削除できませんでした。",
        "toast.failedToUpdateChat" to "チャットの詳細を更新できませんでした。もう一度お試しください。", // SDK-only
        "toast.failedToUploadImage" to "画像をアップロードできませんでした",
        "toast.invalidCredentials" to "認証情報が正しくありません",
        "toast.leaveFailed" to "このチャットから退出できませんでした",
        "toast.loginErrorMessage" to "ログイン中にエラーが発生しました",
        "toast.loginErrorTitle" to "ログインエラー",
        "toast.loginFailedTitle" to "ログインできませんでした",
        "toast.loginSuccessfulTitle" to "ログインしました",
        "toast.muteFailed" to "このチャットの通知設定を更新できませんでした",
        "toast.reportAlreadySent" to "このチャットはすでに通報済みです。モデレーターが確認します。",
        "toast.reportFailed" to "通報を送信できませんでした。もう一度お試しください。",
        "toast.reportSent" to "通報を送信しました。ご協力ありがとうございます。",
        "toast.roomCreatedSuccess" to "ルームを作成しました",
        "toast.roomCreating" to "ルームを作成しています…",
        "toast.roomCreationTitle" to "ルームの作成",
        "toast.roomImageUpdated" to "ルームの画像を更新しました",
        "toast.saveFailed" to "ファイルを保存できませんでした。",
        "toast.saveFailedNamed" to "ファイルを保存できませんでした：{name}",
        "toast.saveSuccessful" to "保存しました",
        "toast.success" to "完了しました",
        "toast.successTitle" to "完了しました",
        "toast.unblockFailed" to "このユーザーのブロックを解除できませんでした。",
        "toast.userAddedToRoom" to "{userName}さんをルームに追加しました。",
        "toast.userRemovedFromRoom" to "{userId}さんをルームから削除しました。",
        "toast.usersAddedSuccess" to "ユーザーを追加しました",
        "toast.welcomeBack" to "おかえりなさい！",
        "translation.enableToggleDisclaimer" to "翻訳が有効になっていなかった場合は、今後送信される新しいメッセージのみが翻訳されます。",
        "translation.enableToggleLabel" to "メッセージを翻訳する",
        "translation.failed" to "翻訳できませんでした",
        "translation.machineNotice" to "機械翻訳 · 誤りが含まれる場合があります",
        "translation.modeAuto" to "自動",
        "translation.modeLabel" to "翻訳の表示",
        "translation.modeManual" to "手動",
        "translation.translating" to "翻訳しています…",
        "ts.age.cancel" to "キャンセル", // SDK-only
        "ts.age.confirm" to "確認", // SDK-only
        "ts.age.dateOfBirth" to "生年月日", // SDK-only
        "ts.age.description" to "一部のコンテンツは成人向けです。続けるには生年月日を入力してください。保存されるのは生まれた年だけです。", // SDK-only
        "ts.age.error" to "生年月日を保存できませんでした。もう一度お試しください。", // SDK-only
        "ts.age.invalid" to "有効な生年月日を入力してください。", // SDK-only
        "ts.age.locked" to "年齢は設定済みで、ここでは変更できません。管理者にお問い合わせください。", // SDK-only
        "ts.age.title" to "年齢の確認", // SDK-only
        "ts.media.removed" to "モデレーターが削除しました", // SDK-only
        "ts.message.blurred" to "非表示：不快な内容の可能性があります。タップで表示", // SDK-only
        "ts.message.blurredPersonal" to "非表示：個人情報や健康情報を含む可能性があります。タップで表示", // SDK-only
        "ts.message.blurredPersonalShort" to "非表示：個人情報や健康情報を含む可能性があります", // SDK-only
        "ts.message.blurredShort" to "非表示：不快な内容の可能性があります", // SDK-only
        "ts.message.hidden" to "モデレーターがメッセージを非表示にしました", // SDK-only
        "ts.sensitive.checking" to "確認中...", // SDK-only
        "ts.sensitive.hide" to "隠す", // SDK-only
        "ts.sensitive.overlay" to "センシティブな内容です。タップで表示", // SDK-only
        "ts.sensitive.unavailable" to "このコンテンツはお使いのアカウントでは利用できません。", // SDK-only
        "ts.upload.blocked" to "露骨な内容を含む可能性があるため、このファイルは送信できません。", // SDK-only
        "ts.upload.blockedTitle" to "ファイルは送信されませんでした", // SDK-only
        "user.suspendedAccount" to "停止中のアカウント", // SDK-only
        "user.unknown" to "不明なユーザー",
        "validation.invalidEmail" to "メールアドレスの形式が無効です",
        "validation.passwordTooShort" to "パスワードは6文字以上で入力してください",
        "validation.wrongCredentials" to "入力内容が正しくありません。もう一度お試しください",
        "video.cantPlay" to "この動画は再生できません",
        "video.cantPlayHint" to "ダウンロードするには、上の保存アイコンをタップしてください。",
    )

    fun korean(): Map<String, String> = mapOf(
        "account.archived.description" to "이 계정은 더 이상 활성 상태가 아닙니다.", // SDK-only
        "account.archived.title" to "계정을 사용할 수 없음", // SDK-only
        "account.blocked.signOut" to "로그아웃", // SDK-only
        "account.suspended.description" to "이 계정은 정지되었습니다.", // SDK-only
        "account.suspended.descriptionUntil" to "이 계정은 {date}까지 정지되었습니다.", // SDK-only
        "account.suspended.messageLabel" to "관리자 메시지", // SDK-only
        "account.suspended.reason.child_safety" to "아동 안전", // SDK-only
        "account.suspended.reason.other" to "기타", // SDK-only
        "account.suspended.reason.security" to "보안상의 이유", // SDK-only
        "account.suspended.reason.spam" to "스팸 또는 악용", // SDK-only
        "account.suspended.reason.terms_violation" to "서비스 약관 위반", // SDK-only
        "account.suspended.reasonLabel" to "사유", // SDK-only
        "account.suspended.supportLabel" to "지원팀에 문의", // SDK-only
        "account.suspended.title" to "계정 정지됨", // SDK-only
        "action.account" to "계정",
        "action.add" to "추가",
        "action.addMembers" to "멤버 추가",
        "action.addMoreUsers" to "사용자 더 추가",
        "action.addNewShare" to "새 공유 링크 추가",
        "action.addPhoto" to "사진 추가", // SDK-only
        "action.addUsers" to "사용자 추가",
        "action.appointAsAdmin" to "관리자로 지정",
        "action.audioCall" to "음성 통화",
        "action.back" to "뒤로 가기",
        "action.backToCreation" to "채팅 만들기로 돌아가기",
        "action.block" to "사용자 차단",
        "action.call" to "통화",
        "action.cancel" to "취소",
        "action.changePhoto" to "사진 변경", // SDK-only
        "action.close" to "닫기",
        "action.copyUserId" to "사용자 ID 복사",
        "action.create" to "만들기",
        "action.delete" to "삭제",
        "action.deleteAndLeave" to "삭제하고 나가기",
        "action.deleteChat" to "채팅 삭제",
        "action.deleteMyAccount" to "내 계정 삭제",
        "action.edit" to "수정",
        "action.editProfile" to "프로필 편집", // SDK-only
        "action.encryptedMessage" to "암호화된 메시지",
        "action.jumpToLatest" to "최신 메시지로 이동",
        "action.leave" to "나가기",
        "action.logOut" to "로그아웃",
        "action.message" to "메시지",
        "action.moreOptions" to "더 많은 옵션",
        "action.mute" to "알림 끄기",
        "action.muted" to "알림 꺼짐",
        "action.newChat" to "새 채팅",
        "action.no" to "아니요",
        "action.openSettings" to "설정 열기",
        "action.removePhoto" to "사진 제거", // SDK-only
        "action.reply" to "답장",
        "action.report" to "신고",
        "action.retry" to "다시 시도",
        "action.save" to "저장",
        "action.search" to "검색",
        "action.send" to "보내기",
        "action.share" to "공유",
        "action.showOriginal" to "원문 보기",
        "action.submit" to "제출",
        "action.translate" to "번역",
        "action.unban" to "참여 금지 해제",
        "action.unblock" to "차단 해제",
        "action.unmute" to "알림 켜기",
        "action.unmuted" to "알림 켜짐",
        "action.videoCall" to "영상 통화",
        "action.yes" to "예",
        "attach.photosAndVideos" to "사진 및 동영상",
        "attach.takePhoto" to "사진 촬영",
        "attach.uploadFile" to "파일 업로드",
        "attach.viewLibrary" to "보관함 보기",
        "attachment.count" to "첨부파일 {count}개",
        "attachment.limit" to "메시지당 파일을 최대 {count}개까지 첨부할 수 있습니다",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "파일 {count}개 더 있음",
        "attachment.next" to "다음 파일",
        "attachment.position" to "{index} / {total}",
        "attachment.previous" to "이전 파일",
        "attachment.remove" to "파일 제거",
        "attachment.retryUpload" to "다시 시도",
        "attachment.tooLarge" to "\"{name}\" 파일이 크기 제한({max})을 초과합니다",
        "attachment.uploadFailed" to "업로드하지 못했습니다",
        "auth.anonymousLoginMessage" to "익명으로 로그인했습니다!",
        "auth.anonymousTextOnly" to "텍스트 메시지만 보낼 수 있습니다",
        "auth.loginAnonymously" to "익명으로 로그인",
        "auth.loginButton" to "Ethora Chat에 로그인",
        "auth.loginWithGoogle" to "Google로 로그인",
        "auth.noAccount" to "계정이 없으신가요?",
        "auth.orDelimiter" to "또는",
        "auth.signUp" to "Ethora에 가입하기",
        "booking.a11y.earlier" to "더 이른 시간",
        "booking.a11y.later" to "더 늦은 시간",
        "booking.a11y.nextDay" to "다음 날짜",
        "booking.a11y.previousDay" to "이전 날짜",
        "booking.action.cancelCall" to "통화 취소",
        "booking.action.close" to "닫기",
        "booking.action.create" to "예약",
        "booking.action.edit" to "수정",
        "booking.action.join" to "참여",
        "booking.action.keepCall" to "통화 유지",
        "booking.action.save" to "저장",
        "booking.action.schedule" to "통화 예약",
        "booking.calendar.add" to "캘린더에 추가",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to ".ics 파일",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "{time}부터 참여할 수 있습니다",
        "booking.card.starts" to "{date} {time}",
        "booking.confirm.cancelMessage" to "채팅의 모든 사람에게 취소된 통화로 표시됩니다.",
        "booking.confirm.cancelTitle" to "이 통화를 취소하시겠습니까?",
        "booking.duration.minutes" to "{n}분",
        "booking.error.busy" to "먼저 현재 통화를 종료하세요",
        "booking.error.callsOff" to "통화 기능이 꺼져 있습니다",
        "booking.error.cancel" to "통화를 취소하지 못했습니다",
        "booking.error.cancelled" to "취소된 통화입니다",
        "booking.error.failed" to "통화를 불러오지 못했습니다. 다시 시도하세요.",
        "booking.error.joinFailed" to "통화를 시작하지 못했습니다",
        "booking.error.notFound" to "통화를 찾을 수 없습니다",
        "booking.error.notMember" to "이 채팅의 멤버가 아닙니다",
        "booking.error.openLink" to "링크를 열지 못했습니다",
        "booking.error.pastTime" to "현재 이후의 시간을 선택하세요",
        "booking.error.save" to "통화를 저장하지 못했습니다",
        "booking.field.date" to "날짜",
        "booking.field.duration" to "통화 시간",
        "booking.field.kind" to "유형",
        "booking.field.notes" to "메모",
        "booking.field.notesPlaceholder" to "선택 사항",
        "booking.field.time" to "시간",
        "booking.field.title" to "제목",
        "booking.prejoin.hint" to "참여를 탭해야 통화가 시작됩니다.",
        "booking.prejoin.joinFrom" to "{time}부터 참여할 수 있습니다",
        "booking.prejoin.title" to "예약 통화",
        "booking.scheduleCallLabel" to "통화 예약",
        "booking.sheet.createTitle" to "통화 예약",
        "booking.sheet.editTitle" to "예약 통화 수정",
        "booking.state.cancelled" to "취소됨",
        "booking.state.ended" to "종료됨",
        "booking.state.inProgress" to "진행 중",
        "booking.state.startingSoon" to "곧 시작",
        "booking.state.upcoming" to "예약됨",
        "booking.state.updated" to "업데이트됨",
        "booking.toast.cancelled" to "통화를 취소했습니다",
        "booking.toast.scheduled" to "통화를 예약했습니다",
        "booking.toast.updated" to "통화를 업데이트했습니다",
        "call.action.accept" to "받기",
        "call.action.cancel" to "취소",
        "call.action.decline" to "거절",
        "call.action.dismiss" to "닫기",
        "call.action.expand" to "통화 화면 확대",
        "call.action.fillVideo" to "영상을 화면에 꽉 채우기",
        "call.action.fitVideo" to "영상 전체 보기",
        "call.action.hangUp" to "전화 끊기",
        "call.action.minimize" to "통화 화면 최소화",
        "call.action.muteMic" to "마이크 음소거",
        "call.action.speakerOff" to "스피커 끄기",
        "call.action.speakerOn" to "스피커 켜기",
        "call.action.startAudioCall" to "음성 통화 시작",
        "call.action.startCamera" to "카메라 켜기",
        "call.action.startVideoCall" to "영상 통화 시작",
        "call.action.stopCamera" to "카메라 끄기",
        "call.action.swapVideo" to "영상 위치 바꾸기",
        "call.action.switchCamera" to "카메라 전환",
        "call.action.unmuteMic" to "마이크 음소거 해제",
        "call.audioCall" to "음성 통화",
        "call.calling" to "전화 거는 중...",
        "call.callingIn" to "{caller} 님이 {room}에서 전화를 걸고 있습니다",
        "call.connecting" to "연결하는 중...",
        "call.connectingToRoom" to "채팅방에 연결하는 중",
        "call.declined" to "거절됨",
        "call.durationMin" to "{n}분",
        "call.durationMinSec" to "{m}분 {s}초",
        "call.durationSec" to "{n}초",
        "call.error.connectFailed" to "통화에 연결하지 못했습니다",
        "call.error.deviceBlocked" to "카메라/마이크 접근이 차단되어 있습니다. 설정에서 허용한 후 다시 시도하세요.",
        "call.error.deviceGeneric" to "카메라 또는 마이크에 접근하지 못했습니다.",
        "call.error.deviceInUse" to "다른 앱에서 카메라 또는 마이크를 이미 사용 중입니다.",
        "call.error.deviceNotFound" to "이 기기에서 카메라 또는 마이크를 찾을 수 없습니다.",
        "call.error.missingConfig" to "통화를 사용할 수 없습니다: 통화 토큰 또는 서버 URL이 없습니다.",
        "call.error.missingLivekitUrl" to "통화를 사용할 수 없습니다: config.videoCalls에 livekitUrl이 없습니다",
        "call.error.noAnswerTimeout" to "응답이 없어 통화가 종료되었습니다",
        "call.error.p2pConnect" to "통화를 연결하지 못했습니다",
        "call.error.p2pConnectionLost" to "연결이 끊어졌습니다",
        "call.error.p2pNoPeer" to "상대방에게 연결할 수 없습니다",
        "call.error.p2pPeerMedia" to "상대방이 카메라 또는 마이크에 접근하지 못했습니다",
        "call.error.p2pSetup" to "통화를 준비하지 못했습니다",
        "call.error.sdkMissing" to "통화를 사용할 수 없습니다: 이 앱에 LiveKit 패키지가 설치되어 있지 않습니다.",
        "call.failed" to "통화 실패",
        "call.groupAudioCall" to "그룹 음성 통화",
        "call.groupVideoCall" to "그룹 영상 통화",
        "call.incoming" to "수신 통화",
        "call.incomingAudio" to "음성 통화 수신",
        "call.incomingGroupAudio" to "그룹 음성 통화 수신",
        "call.incomingGroupVideo" to "그룹 영상 통화 수신",
        "call.incomingNeutral" to "수신 통화",
        "call.incomingVideo" to "영상 통화 수신",
        "call.missed" to "부재중 통화",
        "call.noAnswer" to "응답 없음",
        "call.notification.cameraOff" to "카메라 끄기",
        "call.notification.cameraOn" to "카메라 켜기",
        "call.notification.mute" to "음소거",
        "call.notification.ongoing" to "통화 중",
        "call.notification.ongoingVideo" to "영상 통화 중",
        "call.notification.unmute" to "음소거 해제",
        "call.outgoing" to "발신 통화",
        "call.participant.default" to "참여자",
        "call.participant.micOff" to "마이크가 꺼져 있습니다",
        "call.participant.you" to "나",
        "call.peerMuted" to "{name} 님이 음소거 중입니다",
        "call.selfMuted" to "내 마이크가 음소거되어 있습니다",
        "call.status.cameraOff" to "카메라가 꺼져 있습니다",
        "call.status.connecting" to "연결하는 중...",
        "call.status.inCall" to "통화 중",
        "call.status.participants" to "참여자 {count}명",
        "call.status.reconnecting" to "다시 연결하는 중...",
        "call.status.speaking" to "말하는 중: {names}",
        "call.status.waitingForOthers" to "다른 참여자를 기다리는 중...",
        "call.status.waitingForPeer" to "상대방을 기다리는 중",
        "call.title" to "통화",
        "call.tryAgainLater" to "나중에 다시 시도하세요",
        "call.unknownCaller" to "알 수 없는 발신자",
        "call.videoCall" to "영상 통화",
        "common.or" to "또는", // SDK-only
        "connection.connecting" to "연결하는 중…",
        "connection.errorBody" to "채팅에 연결하는 중 문제가 발생했습니다.",
        "connection.errorTitle" to "연결 오류",
        "connection.retrying" to "연결이 끊어졌습니다. 다시 시도하는 중...",
        "connection.updating" to "업데이트하는 중…",
        "date.today" to "오늘",
        "date.yesterday" to "어제",
        "e2ee.devices.copied" to "키 지문을 복사했습니다",
        "e2ee.devices.hint" to "키 지문을 상대방 기기에 표시된 키 지문과 비교하세요. 일치하는 경우에만 확인됨으로 표시하세요.",
        "e2ee.devices.loading" to "기기를 불러오는 중…",
        "e2ee.devices.none" to "아직 암호화된 채팅을 연 적이 없습니다",
        "e2ee.devices.noneOwn" to "다른 기기가 없습니다",
        "e2ee.devices.otherDevices" to "다른 기기",
        "e2ee.devices.thisDevice" to "이 기기",
        "e2ee.devices.title" to "종단간 암호화",
        "e2ee.devices.unavailable" to "현재 이 기기에서 암호화가 작동하지 않습니다",
        "e2ee.notEncrypted" to "암호화되지 않음",
        "e2ee.notEncryptedHint" to "아직 키를 게시한 수신자가 없어 종단간 암호화 없이 전송되었습니다.",
        "e2ee.otherDevice" to "다른 기기용으로 암호화됨",
        "e2ee.roomEncrypted" to "종단간 암호화됨",
        "e2ee.sendUnavailable" to "이 채팅은 종단간 암호화되어 있습니다. 모바일 앱에서는 아직 메시지를 보낼 수 없습니다.",
        "e2ee.trust.blind" to "확인되지 않음",
        "e2ee.trust.distrust" to "신뢰 취소",
        "e2ee.trust.prompt" to "기기 {id}",
        "e2ee.trust.reset" to "표시 지우기",
        "e2ee.trust.untrusted" to "신뢰하지 않음",
        "e2ee.trust.verified" to "확인됨",
        "e2ee.trust.verify" to "확인됨으로 표시",
        "e2ee.undecryptable" to "이 메시지를 복호화하지 못했습니다",
        "e2ee.unsupportedMessage" to "암호화된 메시지입니다. 이 버전의 앱에서는 아직 읽을 수 없습니다.",
        "error.boundary.retry" to "다시 시도", // SDK-only
        "field.additionalDetails" to "추가 정보",
        "field.email" to "이메일",
        "field.firstName" to "이름",
        "field.lastName" to "성",
        "field.password" to "비밀번호",
        "field.referralCode" to "내 추천 코드",
        "files.action.delete" to "삭제", // SDK-only
        "files.action.retry" to "다시 시도", // SDK-only
        "files.filter.documents" to "문서", // SDK-only
        "files.filter.media" to "미디어", // SDK-only
        "header.action.back" to "뒤로", // SDK-only
        "header.action.startAudioCall" to "음성 통화 시작", // SDK-only
        "header.action.startVideoCall" to "영상 통화 시작", // SDK-only
        "header.chatMenu" to "채팅 메뉴", // SDK-only
        "header.menu" to "메뉴", // SDK-only
        "header.userCountPlural" to "사용자 {count}명",
        "header.userCountSingular" to "사용자 {count}명",
        "input.placeholder" to "메시지 입력",
        "input.recording" to "녹음 중…",
        "language.select" to "언어 선택",
        "lastMessage.voice" to "음성 메시지",
        "login.defaultAccount" to "기본 계정으로 로그인",
        "login.loadFailed" to "채팅을 불러오지 못했습니다. 나중에 다시 시도하세요",
        "login.or" to "또는",
        "media.audioPause" to "음성 메시지 일시중지",
        "media.audioPlay" to "음성 메시지 재생",
        "media.audioSpeed" to "재생 속도",
        "media.audioUnavailable" to "오디오를 사용할 수 없음",
        "media.retry" to "다시 시도", // SDK-only
        "media.sealedDownload" to "다운로드 및 복호화",
        "media.sealedDownloadFailed" to "다운로드 실패 — 탭하여 다시 시도",
        "media.sealedDownloading" to "복호화하는 중…",
        "media.sealedFile" to "암호화된 파일",
        "media.sealedUnavailable" to "암호화된 첨부파일을 열지 못했습니다",
        "media.sealedUnsupported" to "이 버전의 앱에서는 아직 열 수 없습니다",
        "media.unsupported" to "지원되지 않는 미디어 형식입니다",
        "media.uploading" to "업로드 중...",
        "media.videoPlay" to "동영상 재생",
        "menu.logout" to "로그아웃",
        "menu.logoutConfirm" to "로그아웃하시겠습니까?",
        "menu.newChat" to "새 채팅",
        "menu.profile" to "프로필",
        "menu.settings" to "설정",
        "message.blockedUser" to "메시지를 보려면 차단을 해제하세요.",
        "message.blockedUserName" to "차단한 사용자",
        "message.deleted" to "삭제된 메시지입니다",
        "message.deletedNotice" to "삭제된 메시지입니다",
        "message.editTitle" to "메시지 수정",
        "message.edited" to "수정됨",
        "message.failedRetry" to "! 전송 실패 — 탭하여 다시 시도",
        "message.newMessages" to "새 메시지",
        "message.receipt.delivered" to "전달됨",
        "message.receipt.deliveredTo" to "전달됨: {names}",
        "message.receipt.read" to "읽음",
        "message.receipt.readBy" to "읽음: {names}",
        "message.receipt.sent" to "보냄",
        "message.remove" to "제거", // SDK-only
        "message.retry" to "다시 시도", // SDK-only
        "message.retryAriaLabel" to "이 메시지 다시 보내기",
        "message.sending" to "보내는 중...",
        "modal.addMembers.title" to "새 멤버 추가",
        "modal.addMembers.userIdPlaceholder" to "사용자 ID 입력",
        "modal.block.message" to "이 사용자의 메시지가 더 이상 표시되지 않으며, 이 사용자와의 비공개 채팅이 숨겨집니다. 앱 관리자에게 이 사용자의 콘텐츠를 검토하도록 알림이 전송됩니다.",
        "modal.block.title" to "이 사용자를 차단하시겠습니까?",
        "modal.chatProfile.aboutSection" to "소개", // SDK-only
        "modal.chatProfile.addMembers" to "멤버 추가",
        "modal.chatProfile.chatName" to "채팅 이름", // SDK-only
        "modal.chatProfile.chatType" to "채팅 유형",
        "modal.chatProfile.description" to "설명",
        "modal.chatProfile.media" to "미디어",
        "modal.chatProfile.mediaEmpty" to "아직 사진이나 동영상이 없습니다",
        "modal.chatProfile.memberCountPlural" to "멤버 {count}명",
        "modal.chatProfile.memberCountSingular" to "멤버 {count}명",
        "modal.chatProfile.memberListUnavailable" to "멤버 목록을 볼 수 없습니다",
        "modal.chatProfile.membersLabel" to "멤버: {count}명",
        "modal.chatProfile.membersLoadingAll" to "모든 멤버를 불러오는 중...",
        "modal.chatProfile.membersUnavailable" to "멤버 목록을 볼 수 없습니다",
        "modal.chatProfile.notifications" to "알림", // SDK-only
        "modal.chatProfile.removeMember" to "이 채팅에서 제거하시겠습니까?",
        "modal.chatProfile.removePhoto" to "사진 제거",
        "modal.chatProfile.searchMembers" to "멤버 검색", // SDK-only
        "modal.chatProfile.title" to "채팅 프로필",
        "modal.deleteChat.title" to "이 채팅을 삭제하시겠습니까?",
        "modal.deleteMessage.description" to "이 메시지를 삭제하시겠습니까?",
        "modal.deleteMessage.title" to "메시지 삭제",
        "modal.filePreview.close" to "닫기", // SDK-only
        "modal.filePreview.retry" to "다시 시도", // SDK-only
        "modal.filePreview.title" to "파일 미리보기",
        "modal.leaveChat.description" to "이 채팅에서 나가시겠습니까?",
        "modal.leaveChat.descriptionNamed" to "{name} 채팅에서 나가시겠습니까?",
        "modal.leaveChat.title" to "채팅 나가기",
        "modal.newChat.chatTypePlaceholder" to "채팅 유형 선택",
        "modal.newChat.createButton" to "새 채팅 만들기",
        "modal.newChat.descriptionPlaceholder" to "설명(선택 사항)",
        "modal.newChat.nameTooShort" to "채팅 이름은 3자 이상이어야 합니다.",
        "modal.newChat.roomNamePlaceholder" to "채팅 이름",
        "modal.newChat.selectUsersTitle" to "채팅에 추가할 사용자 선택",
        "modal.newChat.title" to "새 채팅 만들기",
        "modal.profile.about" to "소개",
        "modal.profile.documents" to "문서",
        "modal.profile.language" to "언어",
        "modal.profile.languageHint" to "인터페이스와 메시지 번역에 사용하는 언어", // SDK-only
        "modal.profile.media" to "미디어",
        "modal.profile.noDescription" to "소개 없음",
        "modal.profile.noFiles" to "아직 아무것도 없습니다",
        "modal.profile.preferences" to "환경설정", // SDK-only
        "modal.profile.title" to "프로필",
        "modal.report.chatTitle" to "채팅 신고",
        "modal.report.messageTitle" to "메시지 신고",
        "modal.report.otherDetails" to "신고와 관련된 추가 정보를 입력하세요.",
        "modal.selectUsers.searchPlaceholder" to "사용자 검색...",
        "modal.selectUsers.title" to "사용자 선택(최대 20명)",
        "notification.attachments" to "첨부파일 {count}개", // SDK-only
        "notification.audio" to "음성 메시지", // SDK-only
        "notification.newMessage" to "새 메시지", // SDK-only
        "notification.saved" to "저장했습니다",
        "notification.senderFallback" to "새 메시지",
        "peer.suspended.badge" to "정지됨", // SDK-only
        "peer.suspended.notDelivered" to "전달되지 않음: 정지된 계정입니다", // SDK-only
        "peer.suspended.notice" to "정지된 계정입니다. 메시지를 보내거나 전화할 수 없습니다.", // SDK-only
        "permission.camera" to "사진과 동영상을 촬영하려면 카메라 접근 권한이 필요합니다.",
        "permission.deniedTitle" to "권한 거부됨",
        "permission.gallery" to "사진과 동영상을 선택하려면 갤러리 접근 권한이 필요합니다.",
        "permission.microphone" to "음성 메시지를 녹음하려면 마이크 접근 권한이 필요합니다.",
        "permission.photoLibrary" to "이미지를 선택하려면 사진 보관함 접근 권한이 필요합니다.",
        "permission.requiredTitle" to "권한 필요",
        "permission.saveFile" to "파일을 저장하려면 저장공간 접근 권한이 필요합니다.",
        "permission.saveToGallery" to "파일을 갤러리에 저장하려면 저장공간 접근 권한이 필요합니다.",
        "presence.offline" to "오프라인",
        "presence.online" to "온라인",
        "presence.onlineCount" to "온라인 {count}명",
        "preview.document" to "문서",
        "preview.documentHint" to "미리보기를 표시하지 못했습니다. 위의 저장 아이콘을 탭하여 파일을 다운로드하세요.",
        "preview.pdfFailed" to "PDF를 불러오지 못했습니다:",
        "preview.unknownType" to "알 수 없는 형식",
        "preview.unsupportedHint" to "이 파일 형식은 미리보기를 지원하지 않습니다. 위의 저장 아이콘을 탭하여 다운로드하세요.",
        "publicChats.empty" to "표시할 공개 채팅이 없습니다",
        "publicChats.emptyFilterMore" to "지금까지 불러온 채팅 중 일치하는 항목이 없습니다. 계속 찾으려면 더 보기를 누르세요.",
        "publicChats.error" to "공개 채팅을 불러오지 못했습니다.",
        "publicChats.filter" to "채팅 필터링",
        "publicChats.join" to "참여",
        "publicChats.loading" to "채팅을 불러오는 중...",
        "publicChats.open" to "열기",
        "publicChats.title" to "채팅 둘러보기",
        "report.category.childAbuse" to "아동 학대",
        "report.category.illegalDrugs" to "불법 약물",
        "report.category.other" to "기타",
        "report.category.personalDetails" to "개인정보",
        "report.category.pornography" to "음란물",
        "report.category.spam" to "스팸",
        "report.category.violence" to "폭력",
        "room.choose.hint" to "메시지를 보낼 채팅을 선택하세요.",
        "room.choose.title" to "대화를 시작하세요",
        "room.created" to "채팅방이 생성되었습니다",
        "room.empty" to "채팅이 비어 있습니다",
        "room.empty.hint" to "첫 메시지를 보내 보세요.",
        "roomList.title" to "채팅",
        "rooms.empty" to "아직 채팅이 없습니다", // SDK-only
        "rooms.noResults" to "채팅을 찾을 수 없습니다", // SDK-only
        "scheduledCall.action.cancel" to "통화 취소", // SDK-only
        "scheduledCall.action.edit" to "수정", // SDK-only
        "scheduledCall.action.join" to "참여", // SDK-only
        "scheduledCall.action.joinCall" to "참여", // SDK-only
        "scheduledCall.action.schedule" to "통화 예약", // SDK-only
        "scheduledCall.calendar.add" to "캘린더에 추가", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to ".ics 파일", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "통화 취소", // SDK-only
        "scheduledCall.cancelConfirm.description" to "채팅의 모든 사람에게 취소된 통화로 표시됩니다.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "통화 유지", // SDK-only
        "scheduledCall.cancelConfirm.title" to "이 통화를 취소하시겠습니까?", // SDK-only
        "scheduledCall.default.title" to "통화", // SDK-only
        "scheduledCall.duration.hour" to "{n}시간", // SDK-only
        "scheduledCall.duration.hourMin" to "{h}시간 {m}분", // SDK-only
        "scheduledCall.duration.min" to "{n}분", // SDK-only
        "scheduledCall.error.cancelled" to "취소된 통화입니다", // SDK-only
        "scheduledCall.error.forbidden" to "통화를 예약한 사람이나 채팅 소유자만 변경할 수 있습니다.", // SDK-only
        "scheduledCall.error.network" to "통화를 불러오지 못했습니다. 다시 시도하세요.", // SDK-only
        "scheduledCall.error.notFound" to "통화를 찾을 수 없습니다", // SDK-only
        "scheduledCall.error.notMember" to "이 채팅의 멤버가 아닙니다", // SDK-only
        "scheduledCall.form.date" to "날짜", // SDK-only
        "scheduledCall.form.description" to "설명(선택 사항)", // SDK-only
        "scheduledCall.form.duration" to "통화 시간", // SDK-only
        "scheduledCall.form.error.description" to "설명이 너무 깁니다.", // SDK-only
        "scheduledCall.form.error.duration" to "5분에서 8시간 사이로 선택하세요.", // SDK-only
        "scheduledCall.form.error.save" to "통화를 저장하지 못했습니다", // SDK-only
        "scheduledCall.form.error.start" to "올바른 날짜와 시간을 선택하세요.", // SDK-only
        "scheduledCall.form.error.startPast" to "현재 이후의 시간을 선택하세요", // SDK-only
        "scheduledCall.form.error.title" to "제목이 너무 깁니다.", // SDK-only
        "scheduledCall.form.submitCreate" to "예약", // SDK-only
        "scheduledCall.form.submitEdit" to "저장", // SDK-only
        "scheduledCall.form.time" to "시간", // SDK-only
        "scheduledCall.form.timezone" to "내 시간대: {tz}", // SDK-only
        "scheduledCall.form.title" to "제목", // SDK-only
        "scheduledCall.form.titleCreate" to "통화 예약", // SDK-only
        "scheduledCall.form.titleEdit" to "예약 통화 수정", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "통화", // SDK-only
        "scheduledCall.form.type" to "유형", // SDK-only
        "scheduledCall.joinOpensAt" to "{time}부터 참여할 수 있습니다", // SDK-only
        "scheduledCall.kind.audio" to "음성 통화", // SDK-only
        "scheduledCall.kind.video" to "영상 통화", // SDK-only
        "scheduledCall.prejoin.busy" to "다른 통화가 진행 중입니다.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "취소된 통화입니다", // SDK-only
        "scheduledCall.prejoin.chat" to "{chat}에서", // SDK-only
        "scheduledCall.prejoin.ended" to "통화가 종료되었습니다.", // SDK-only
        "scheduledCall.prejoin.hint" to "참여를 탭해야 통화가 시작됩니다.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "{time}부터 참여할 수 있습니다", // SDK-only
        "scheduledCall.prejoin.title" to "예약 통화", // SDK-only
        "scheduledCall.prejoin.unavailable" to "이 채팅에서는 통화를 사용할 수 없습니다.", // SDK-only
        "scheduledCall.status.cancelled" to "취소됨", // SDK-only
        "scheduledCall.status.ended" to "종료됨", // SDK-only
        "scheduledCall.status.open" to "진행 중", // SDK-only
        "scheduledCall.status.updated" to "업데이트됨", // SDK-only
        "scheduledCall.toast.cancelFailed" to "통화를 취소하지 못했습니다", // SDK-only
        "scheduledCall.toast.cancelled" to "통화를 취소했습니다", // SDK-only
        "scheduledCall.toast.scheduled" to "통화를 예약했습니다", // SDK-only
        "scheduledCall.toast.updated" to "통화를 업데이트했습니다", // SDK-only
        "search.clear" to "검색어 지우기",
        "search.members" to "멤버 검색",
        "search.messages.archivedNote" to "이 채팅에서 볼 수 있는 기록보다 오래된 메시지여서 원래 위치에 표시할 수 없습니다.",
        "search.messages.archivedTitle" to "이전 메시지",
        "search.messages.chat" to "채팅",
        "search.messages.count" to "{count}개 찾음",
        "search.messages.dateOrder" to "시작일이 종료일보다 늦습니다.",
        "search.messages.empty" to "메시지를 찾을 수 없습니다",
        "search.messages.error" to "검색하지 못했습니다.",
        "search.messages.filterClear" to "필터 제거",
        "search.messages.filterClearAll" to "필터 지우기",
        "search.messages.filterSender" to "보낸 사람",
        "search.messages.filterSenderPlaceholder" to "보낸 사람 이름",
        "search.messages.filterSince" to "시작일",
        "search.messages.filterUntil" to "종료일",
        "search.messages.filters" to "필터",
        "search.messages.hint" to "검색어를 입력하여 대화 기록을 검색하세요",
        "search.messages.loadMore" to "더 보기",
        "search.messages.notFound" to "너무 오래된 메시지라 불러올 수 없습니다.",
        "search.messages.placeholderAll" to "모든 채팅에서 검색",
        "search.messages.placeholderChat" to "이 채팅에서 검색",
        "search.messages.retry" to "다시 시도",
        "search.messages.scope" to "검색 범위",
        "search.messages.scopeAll" to "모든 채팅",
        "search.messages.scopeChat" to "이 채팅",
        "search.messages.searching" to "검색하는 중...",
        "search.messages.someone" to "다른 사용자",
        "search.messages.title" to "메시지 검색",
        "search.messages.tooShort" to "{count}자 이상 입력하세요",
        "search.messages.you" to "나",
        "search.noResults" to "일치하는 사용자가 없습니다",
        "search.placeholder" to "검색...",
        "session.expiredBody" to "로그인이 더 이상 유효하지 않습니다. 계속하려면 다시 로그인하세요.",
        "session.expiredTitle" to "세션 만료",
        "settings.appearance.dark" to "다크",
        "settings.appearance.light" to "라이트",
        "settings.appearance.system" to "시스템",
        "settings.appearance.title" to "디자인",
        "settings.blockedUsers.description" to "차단한 사용자는 나에게 메시지를 보내거나 내 온라인 상태를 볼 수 없습니다.",
        "settings.blockedUsers.emptyState" to "아직 차단한 사용자가 없습니다.",
        "settings.blockedUsers.hint" to "차단한 사용자는 비공개 채팅으로 나에게 연락할 수 없으며, 그룹 채팅에서 보낸 메시지는 숨겨집니다.",
        "settings.blockedUsers.label" to "차단한 사용자",
        "settings.blockedUsers.loadFailed" to "차단한 사용자를 불러오지 못했습니다.",
        "settings.blockedUsers.title" to "차단한 사용자",
        "settings.documentShares.currentShares" to "현재 문서 공유 링크",
        "settings.documentShares.description" to "현재 활성화된 문서 공유 링크 목록입니다. 링크를 공유하거나 삭제할 수 있습니다.",
        "settings.documentShares.emptyState" to "아직 공유 링크가 없습니다. \"새 공유 링크 추가\" 버튼을 클릭하여 추가할 수 있습니다",
        "settings.documentShares.title" to "문서 공유 링크",
        "settings.export.failed" to "데이터를 다운로드하지 못했습니다. 나중에 다시 시도하세요.", // SDK-only
        "settings.export.saved" to "데이터가 저장되었습니다.", // SDK-only
        "settings.language.app" to "앱 언어",
        "settings.language.appHint" to "화면에 표시되는 언어입니다.",
        "settings.language.appTitle" to "앱 언어", // SDK-only
        "settings.language.chat" to "채팅 언어",
        "settings.language.chatHint" to "메시지가 이 언어로 번역됩니다.",
        "settings.language.chatTitle" to "채팅 언어", // SDK-only
        "settings.logout.confirmMessage" to "이 기기에서 채팅을 사용하려면 다시 로그인해야 합니다.", // SDK-only
        "settings.logout.confirmTitle" to "로그아웃하시겠습니까?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "계정과 데이터가 영구적으로 삭제됩니다. 되돌릴 수 없습니다.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "계정과 데이터가 영구적으로 삭제됩니다. 되돌릴 수 없습니다.",
        "settings.manageData.deleteConfirmTitle" to "계정을 삭제하시겠습니까?",
        "settings.manageData.deleteDescription" to "시스템에서 계정과 데이터를 영구적으로 삭제하려는 경우에만 사용하세요.",
        "settings.manageData.deleteDisclosure" to "분산 원장 기술의 변경 불가능한 특성상 커뮤니티가 운영하는 네트워크 노드에는 계정에서 생성된 과거 트랜잭션이 남아 있을 수 있습니다. 단, 이름, 이메일, 키-값 저장소 등 개인을 식별할 수 있는 정보는 제거됩니다. 모든 디지털 자산은 사라집니다.",
        "settings.manageData.deleteFailed" to "계정을 삭제하지 못했습니다. 나중에 다시 시도하세요.",
        "settings.manageData.deleteLabel" to "내 계정 삭제",
        "settings.manageData.deleting" to "삭제 중...", // SDK-only
        "settings.manageData.downloadDescription" to "데이터의 주인은 회원님입니다. 아래 버튼을 눌러 내 데이터 사본을 다운로드하세요",
        "settings.manageData.downloadFailed" to "데이터를 다운로드하지 못했습니다. 나중에 다시 시도하세요.",
        "settings.manageData.downloadLabel" to "내 데이터 다운로드",
        "settings.manageData.rowHint" to "데이터 사본을 다운로드하거나 계정을 삭제하세요", // SDK-only
        "settings.manageData.section.export" to "내 데이터", // SDK-only
        "settings.manageData.title" to "데이터 관리",
        "settings.menu.title" to "설정",
        "settings.notifications.push" to "푸시 알림",
        "settings.notifications.pushHint" to "앱을 닫아도 새 메시지와 전화가 오면 이 기기에 알림이 표시됩니다.",
        "settings.notifications.pushHintNoCalls" to "앱을 닫아도 새 메시지가 오면 이 기기에 알림이 표시됩니다.",
        "settings.notifications.title" to "알림",
        "settings.password.again" to "새 비밀번호 확인",
        "settings.password.changed" to "비밀번호를 변경했습니다",
        "settings.password.confirm" to "새 비밀번호 확인", // SDK-only
        "settings.password.current" to "현재 비밀번호",
        "settings.password.failed" to "비밀번호를 변경하지 못했습니다",
        "settings.password.hint" to "다음에 로그인할 때 새 비밀번호를 사용하세요.",
        "settings.password.mismatch" to "비밀번호가 일치하지 않습니다",
        "settings.password.new" to "새 비밀번호",
        "settings.password.sameAsCurrent" to "현재 비밀번호와 달라야 합니다",
        "settings.password.saved" to "비밀번호를 변경했습니다", // SDK-only
        "settings.password.submit" to "비밀번호 변경",
        "settings.password.title" to "비밀번호 변경",
        "settings.password.tooShort" to "{min}자 이상",
        "settings.password.wrongCurrent" to "현재 비밀번호가 올바르지 않습니다",
        "settings.profileShares.currentShares" to "현재 프로필 공유 링크",
        "settings.profileShares.description" to "현재 활성화된 프로필 공유 링크 목록입니다. 링크를 공유하거나 삭제할 수 있습니다.",
        "settings.profileShares.title" to "프로필 공유 링크",
        "settings.referrals.enterReferralCode" to "또는 추천 코드를 입력하고 코인을 받으세요",
        "settings.referrals.giftPart1" to "친구에게 선물 25",
        "settings.referrals.giftPart2" to "나도 받기 25",
        "settings.referrals.giftPart3" to "내 초대 코드로 친구에게 초대장을 보내 보세요.",
        "settings.referrals.title" to "친구 추천",
        "settings.referrals.yourCode" to "내 초대 코드",
        "settings.shares.listOfShares" to "공유 링크 목록",
        "settings.visibility.documentsLabel" to "문서 공개 범위",
        "settings.visibility.full" to "전체(기본값)",
        "settings.visibility.fullDescription" to "내 프로필을 볼 수 있는 사람에게 모든 문서를 표시합니다.",
        "settings.visibility.individual" to "개별",
        "settings.visibility.individualDescription" to "문서를 하나씩 공유해야 다른 사람이 볼 수 있습니다.",
        "settings.visibility.open" to "공개(기본값)",
        "settings.visibility.openDescription" to "프로필 링크나 QR 코드를 이용하는 누구나 내 프로필을 볼 수 있습니다.",
        "settings.visibility.profileLabel" to "프로필 공개 범위",
        "settings.visibility.restricted" to "제한",
        "settings.visibility.restrictedDescription" to "내가 허용했거나 임시 보안 링크가 있는 사용자만 내 프로필을 볼 수 있습니다.",
        "settings.visibility.title" to "공개 범위",
        "sort.name" to "이름",
        "sort.surname" to "성",
        "status.banned" to "참여 금지됨",
        "status.connecting" to "연결하는 중…",
        "status.noInternet" to "인터넷에 연결되어 있지 않습니다",
        "tabs.chats" to "채팅", // SDK-only
        "thread.alsoSendTo" to "다음에도 보내기:",
        "thread.title" to "스레드",
        "toast.blockFailed" to "이 사용자를 차단하지 못했습니다.",
        "toast.blockedSuccess" to "사용자를 차단했습니다. 설정 → 차단한 사용자에서 차단을 해제할 수 있습니다.",
        "toast.chatDeletedSuccess" to "채팅을 삭제했습니다",
        "toast.chatInfoUpdated" to "채팅 정보가 업데이트되었습니다.", // SDK-only
        "toast.copied" to "클립보드에 복사했습니다!",
        "toast.copyFailed" to "복사하지 못했습니다",
        "toast.couldNotOpenPrivateChat" to "새 비공개 채팅을 열지 못했습니다",
        "toast.couldNotResolveRecipient" to "수신자를 확인하지 못했습니다",
        "toast.error" to "오류",
        "toast.failedToAddUser" to "사용자를 추가하지 못했습니다.",
        "toast.failedToCreateCall" to "통화를 만들지 못했습니다",
        "toast.failedToCreatePrivateChat" to "비공개 채팅을 만들지 못했습니다",
        "toast.failedToCreateRoom" to "채팅방을 만들지 못했습니다",
        "toast.failedToDeleteChat" to "채팅을 삭제하지 못했습니다",
        "toast.failedToDeleteUser" to "사용자를 삭제하지 못했습니다.",
        "toast.failedToUpdateChat" to "채팅 정보를 업데이트할 수 없습니다. 다시 시도하세요.", // SDK-only
        "toast.failedToUploadImage" to "이미지를 업로드하지 못했습니다",
        "toast.invalidCredentials" to "로그인 정보가 올바르지 않습니다",
        "toast.leaveFailed" to "이 채팅에서 나가지 못했습니다",
        "toast.loginErrorMessage" to "로그인하는 중 오류가 발생했습니다",
        "toast.loginErrorTitle" to "로그인 오류",
        "toast.loginFailedTitle" to "로그인 실패",
        "toast.loginSuccessfulTitle" to "로그인 완료",
        "toast.muteFailed" to "이 채팅의 알림 설정을 업데이트하지 못했습니다",
        "toast.reportAlreadySent" to "이미 신고한 채팅입니다. 관리자가 검토할 예정입니다.",
        "toast.reportFailed" to "신고를 보내지 못했습니다. 다시 시도하세요.",
        "toast.reportSent" to "신고를 보냈습니다. 감사합니다.",
        "toast.roomCreatedSuccess" to "채팅방을 만들었습니다!",
        "toast.roomCreating" to "채팅방을 만드는 중...",
        "toast.roomCreationTitle" to "채팅방 만들기",
        "toast.roomImageUpdated" to "채팅방 이미지를 업데이트했습니다",
        "toast.saveFailed" to "파일을 저장하지 못했습니다.",
        "toast.saveFailedNamed" to "파일을 저장하지 못했습니다: {name}",
        "toast.saveSuccessful" to "저장했습니다",
        "toast.success" to "완료되었습니다!",
        "toast.successTitle" to "완료되었습니다",
        "toast.unblockFailed" to "이 사용자의 차단을 해제하지 못했습니다.",
        "toast.userAddedToRoom" to "{userName} 님을 채팅방에 추가했습니다.",
        "toast.userRemovedFromRoom" to "{userId} 님을 채팅방에서 제거했습니다.",
        "toast.usersAddedSuccess" to "사용자를 추가했습니다!",
        "toast.welcomeBack" to "다시 오신 것을 환영합니다!",
        "translation.enableToggleDisclaimer" to "번역이 켜져 있지 않았다면 지금부터 보내는 새 메시지만 번역됩니다.",
        "translation.enableToggleLabel" to "내 메시지 번역",
        "translation.failed" to "번역하지 못했습니다",
        "translation.machineNotice" to "기계 번역 · 오류가 있을 수 있습니다",
        "translation.modeAuto" to "자동",
        "translation.modeLabel" to "번역 표시",
        "translation.modeManual" to "수동",
        "translation.translating" to "번역하는 중…",
        "ts.age.cancel" to "취소", // SDK-only
        "ts.age.confirm" to "확인", // SDK-only
        "ts.age.dateOfBirth" to "생년월일", // SDK-only
        "ts.age.description" to "일부 콘텐츠는 성인에게만 표시됩니다. 계속하려면 생년월일을 입력하세요. 출생 연도만 저장됩니다.", // SDK-only
        "ts.age.error" to "생년월일을 저장할 수 없습니다. 다시 시도하세요.", // SDK-only
        "ts.age.invalid" to "올바른 생년월일을 입력하세요.", // SDK-only
        "ts.age.locked" to "나이가 이미 설정되어 여기서 변경할 수 없습니다. 관리자에게 문의하세요.", // SDK-only
        "ts.age.title" to "나이 확인", // SDK-only
        "ts.media.removed" to "운영자가 삭제함", // SDK-only
        "ts.message.blurred" to "숨김: 불쾌할 수 있음. 탭하여 보기", // SDK-only
        "ts.message.blurredPersonal" to "숨김: 개인 또는 건강 정보가 포함될 수 있음. 탭하여 보기", // SDK-only
        "ts.message.blurredPersonalShort" to "숨김: 개인 또는 건강 정보가 포함될 수 있음", // SDK-only
        "ts.message.blurredShort" to "숨김: 불쾌할 수 있음", // SDK-only
        "ts.message.hidden" to "운영자가 메시지를 숨김", // SDK-only
        "ts.sensitive.checking" to "확인 중...", // SDK-only
        "ts.sensitive.hide" to "숨기기", // SDK-only
        "ts.sensitive.overlay" to "민감한 콘텐츠. 탭하여 보기", // SDK-only
        "ts.sensitive.unavailable" to "이 콘텐츠는 귀하의 계정에서 사용할 수 없습니다.", // SDK-only
        "ts.upload.blocked" to "노골적인 콘텐츠가 포함될 수 있어 이 파일을 보낼 수 없습니다.", // SDK-only
        "ts.upload.blockedTitle" to "파일이 전송되지 않음", // SDK-only
        "user.suspendedAccount" to "정지된 계정", // SDK-only
        "user.unknown" to "알 수 없는 사용자",
        "validation.invalidEmail" to "이메일 형식이 올바르지 않습니다",
        "validation.passwordTooShort" to "비밀번호는 6자 이상이어야 합니다",
        "validation.wrongCredentials" to "입력한 정보가 올바르지 않습니다. 다시 시도하세요",
        "video.cantPlay" to "이 동영상을 재생할 수 없습니다",
        "video.cantPlayHint" to "위의 저장 아이콘을 탭하여 다운로드하세요.",
    )

    fun turkish(): Map<String, String> = mapOf(
        "account.archived.description" to "Bu hesap artık etkin değil.", // SDK-only
        "account.archived.title" to "Hesap kullanılamıyor", // SDK-only
        "account.blocked.signOut" to "Çıkış yap", // SDK-only
        "account.suspended.description" to "Bu hesap askıya alındı.", // SDK-only
        "account.suspended.descriptionUntil" to "Bu hesap {date} tarihine kadar askıya alındı.", // SDK-only
        "account.suspended.messageLabel" to "Yöneticiden mesaj", // SDK-only
        "account.suspended.reason.child_safety" to "Çocuk güvenliği", // SDK-only
        "account.suspended.reason.other" to "Diğer", // SDK-only
        "account.suspended.reason.security" to "Güvenlik nedenleri", // SDK-only
        "account.suspended.reason.spam" to "Spam veya kötüye kullanım", // SDK-only
        "account.suspended.reason.terms_violation" to "Hizmet Şartları ihlali", // SDK-only
        "account.suspended.reasonLabel" to "Neden", // SDK-only
        "account.suspended.supportLabel" to "Destekle iletişime geç", // SDK-only
        "account.suspended.title" to "Hesap askıya alındı", // SDK-only
        "action.account" to "Hesap",
        "action.add" to "Ekle",
        "action.addMembers" to "Üye ekle",
        "action.addMoreUsers" to "Daha fazla kullanıcı ekle",
        "action.addNewShare" to "Yeni paylaşım bağlantısı ekle",
        "action.addPhoto" to "Fotoğraf ekle", // SDK-only
        "action.addUsers" to "Kullanıcı ekle",
        "action.appointAsAdmin" to "Yönetici yap",
        "action.audioCall" to "Sesli arama",
        "action.back" to "Geri dön",
        "action.backToCreation" to "Oluşturma ekranına dön",
        "action.block" to "Kullanıcıyı engelle",
        "action.call" to "Ara",
        "action.cancel" to "İptal",
        "action.changePhoto" to "Fotoğrafı değiştir", // SDK-only
        "action.close" to "Kapat",
        "action.copyUserId" to "Kullanıcı kimliğini kopyala",
        "action.create" to "Oluştur",
        "action.delete" to "Sil",
        "action.deleteAndLeave" to "Sil ve ayrıl",
        "action.deleteChat" to "Sohbeti sil",
        "action.deleteMyAccount" to "Hesabımı sil",
        "action.edit" to "Düzenle",
        "action.editProfile" to "Profili düzenle", // SDK-only
        "action.encryptedMessage" to "Şifreli mesaj",
        "action.jumpToLatest" to "En son mesajlara git",
        "action.leave" to "Ayrıl",
        "action.logOut" to "Çıkış yap",
        "action.message" to "Mesaj gönder",
        "action.moreOptions" to "Diğer seçenekler",
        "action.mute" to "Sessize al",
        "action.muted" to "Sessize alındı",
        "action.newChat" to "Yeni sohbet",
        "action.no" to "Hayır",
        "action.openSettings" to "Ayarları aç",
        "action.removePhoto" to "Fotoğrafı kaldır", // SDK-only
        "action.reply" to "Yanıtla",
        "action.report" to "Şikâyet et",
        "action.retry" to "Yeniden dene",
        "action.save" to "Kaydet",
        "action.search" to "Ara",
        "action.send" to "Gönder",
        "action.share" to "Paylaş",
        "action.showOriginal" to "Orijinali göster",
        "action.submit" to "Gönder",
        "action.translate" to "Çevir",
        "action.unban" to "Yasağı kaldır",
        "action.unblock" to "Engeli kaldır",
        "action.unmute" to "Sesini aç",
        "action.unmuted" to "Sesi açıldı",
        "action.videoCall" to "Görüntülü arama",
        "action.yes" to "Evet",
        "attach.photosAndVideos" to "Fotoğraflar ve videolar",
        "attach.takePhoto" to "Fotoğraf çek",
        "attach.uploadFile" to "Dosya yükle",
        "attach.viewLibrary" to "Arşivi görüntüle",
        "attachment.count" to "{count} ek",
        "attachment.limit" to "Bir mesaja en fazla {count} dosya ekleyebilirsiniz",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} dosya daha",
        "attachment.next" to "Sonraki dosya",
        "attachment.position" to "{index} / {total}",
        "attachment.previous" to "Önceki dosya",
        "attachment.remove" to "Dosyayı kaldır",
        "attachment.retryUpload" to "Yeniden dene",
        "attachment.tooLarge" to "“{name}” boyut sınırını aşıyor ({max})",
        "attachment.uploadFailed" to "Yüklenemedi",
        "auth.anonymousLoginMessage" to "Anonim olarak giriş yaptınız!",
        "auth.anonymousTextOnly" to "Yalnızca metin mesajı gönderebilirsiniz",
        "auth.loginAnonymously" to "Anonim giriş yap",
        "auth.loginButton" to "Ethora Chat hesabına giriş yap",
        "auth.loginWithGoogle" to "Google ile giriş yap",
        "auth.noAccount" to "Hesabınız yok mu?",
        "auth.orDelimiter" to "veya",
        "auth.signUp" to "Ethora’ya kaydol",
        "booking.a11y.earlier" to "Daha erken",
        "booking.a11y.later" to "Daha geç",
        "booking.a11y.nextDay" to "Sonraki gün",
        "booking.a11y.previousDay" to "Önceki gün",
        "booking.action.cancelCall" to "Aramayı iptal et",
        "booking.action.close" to "Kapat",
        "booking.action.create" to "Planla",
        "booking.action.edit" to "Düzenle",
        "booking.action.join" to "Katıl",
        "booking.action.keepCall" to "Aramayı koru",
        "booking.action.save" to "Kaydet",
        "booking.action.schedule" to "Arama planla",
        "booking.calendar.add" to "Takvime ekle",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to ".ics dosyası",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Katılım başlangıcı: {time}",
        "booking.card.starts" to "{date}, {time}",
        "booking.confirm.cancelMessage" to "Sohbetteki herkes aramayı iptal edilmiş olarak görecek.",
        "booking.confirm.cancelTitle" to "Bu arama iptal edilsin mi?",
        "booking.duration.minutes" to "{n} dk",
        "booking.error.busy" to "Önce mevcut aramanızı bitirin",
        "booking.error.callsOff" to "Aramalar kapalı",
        "booking.error.cancel" to "Arama iptal edilemedi",
        "booking.error.cancelled" to "Bu arama iptal edildi",
        "booking.error.failed" to "Arama yüklenemedi. Yeniden deneyin.",
        "booking.error.joinFailed" to "Arama başlatılamadı",
        "booking.error.notFound" to "Arama bulunamadı",
        "booking.error.notMember" to "Bu sohbetin üyesi değilsiniz",
        "booking.error.openLink" to "Bağlantı açılamadı",
        "booking.error.pastTime" to "Gelecekte bir zaman seçin",
        "booking.error.save" to "Arama kaydedilemedi",
        "booking.field.date" to "Tarih",
        "booking.field.duration" to "Süre",
        "booking.field.kind" to "Tür",
        "booking.field.notes" to "Notlar",
        "booking.field.notesPlaceholder" to "İsteğe bağlı",
        "booking.field.time" to "Saat",
        "booking.field.title" to "Başlık",
        "booking.prejoin.hint" to "Arama yalnızca Katıl düğmesine dokunduğunuzda başlar.",
        "booking.prejoin.joinFrom" to "Katılım açılışı: {time}",
        "booking.prejoin.title" to "Planlanmış arama",
        "booking.scheduleCallLabel" to "Arama planla",
        "booking.sheet.createTitle" to "Arama planla",
        "booking.sheet.editTitle" to "Planlanmış aramayı düzenle",
        "booking.state.cancelled" to "İptal edildi",
        "booking.state.ended" to "Sona erdi",
        "booking.state.inProgress" to "Devam ediyor",
        "booking.state.startingSoon" to "Birazdan başlıyor",
        "booking.state.upcoming" to "Planlandı",
        "booking.state.updated" to "Güncellendi",
        "booking.toast.cancelled" to "Arama iptal edildi",
        "booking.toast.scheduled" to "Arama planlandı",
        "booking.toast.updated" to "Arama güncellendi",
        "call.action.accept" to "Kabul et",
        "call.action.cancel" to "İptal",
        "call.action.decline" to "Reddet",
        "call.action.dismiss" to "Kapat",
        "call.action.expand" to "Aramayı büyüt",
        "call.action.fillVideo" to "Görüntüyü ekrana yay",
        "call.action.fitVideo" to "Görüntünün tamamını göster",
        "call.action.hangUp" to "Aramayı bitir",
        "call.action.minimize" to "Aramayı küçült",
        "call.action.muteMic" to "Mikrofonu kapat",
        "call.action.speakerOff" to "Hoparlörü kapat",
        "call.action.speakerOn" to "Hoparlörü aç",
        "call.action.startAudioCall" to "Sesli arama başlat",
        "call.action.startCamera" to "Kamerayı aç",
        "call.action.startVideoCall" to "Görüntülü arama başlat",
        "call.action.stopCamera" to "Kamerayı kapat",
        "call.action.swapVideo" to "Görüntülerin yerini değiştir",
        "call.action.switchCamera" to "Kamerayı değiştir",
        "call.action.unmuteMic" to "Mikrofonu aç",
        "call.audioCall" to "Sesli arama",
        "call.calling" to "Aranıyor...",
        "call.callingIn" to "{room} sohbetinde {caller} arıyor",
        "call.connecting" to "Bağlanıyor...",
        "call.connectingToRoom" to "Odaya bağlanıyor",
        "call.declined" to "Reddedilen arama",
        "call.durationMin" to "{n} dk",
        "call.durationMinSec" to "{m} dk {s} sn",
        "call.durationSec" to "{n} sn",
        "call.error.connectFailed" to "Aramaya bağlanılamadı",
        "call.error.deviceBlocked" to "Kamera/mikrofon erişimi engellenmiş. Ayarlar’dan izin verin, ardından yeniden deneyin.",
        "call.error.deviceGeneric" to "Kameranıza veya mikrofonunuza erişilemedi.",
        "call.error.deviceInUse" to "Kameranız veya mikrofonunuz başka bir uygulama tarafından kullanılıyor.",
        "call.error.deviceNotFound" to "Bu cihazda kamera veya mikrofon bulunamadı.",
        "call.error.missingConfig" to "Aramalar kullanılamıyor: arama token’ı veya sunucu URL’si eksik.",
        "call.error.missingLivekitUrl" to "Aramalar kullanılamıyor: config.videoCalls içinde livekitUrl eksik",
        "call.error.noAnswerTimeout" to "Yanıt yok, arama zaman aşımına uğradı",
        "call.error.p2pConnect" to "Arama bağlanamadı",
        "call.error.p2pConnectionLost" to "Bağlantı kesildi",
        "call.error.p2pNoPeer" to "Diğer katılımcıya ulaşılamıyor",
        "call.error.p2pPeerMedia" to "Diğer kişi kamerasına veya mikrofonuna erişemedi",
        "call.error.p2pSetup" to "Arama kurulamadı",
        "call.error.sdkMissing" to "Aramalar kullanılamıyor: LiveKit paketleri bu uygulamada yüklü değil.",
        "call.failed" to "Arama başarısız oldu",
        "call.groupAudioCall" to "Sesli grup araması",
        "call.groupVideoCall" to "Görüntülü grup araması",
        "call.incoming" to "Gelen arama",
        "call.incomingAudio" to "Gelen sesli arama",
        "call.incomingGroupAudio" to "Gelen sesli grup araması",
        "call.incomingGroupVideo" to "Gelen görüntülü grup araması",
        "call.incomingNeutral" to "Gelen arama",
        "call.incomingVideo" to "Gelen görüntülü arama",
        "call.missed" to "Cevapsız arama",
        "call.noAnswer" to "Yanıt yok",
        "call.notification.cameraOff" to "Kamerayı kapat",
        "call.notification.cameraOn" to "Kamerayı aç",
        "call.notification.mute" to "Sesi kapat",
        "call.notification.ongoing" to "Devam eden arama",
        "call.notification.ongoingVideo" to "Devam eden görüntülü arama",
        "call.notification.unmute" to "Sesi aç",
        "call.outgoing" to "Giden arama",
        "call.participant.default" to "Katılımcı",
        "call.participant.micOff" to "Mikrofon kapalı",
        "call.participant.you" to "Siz",
        "call.peerMuted" to "{name} sessizde",
        "call.selfMuted" to "Mikrofonunuz kapalı",
        "call.status.cameraOff" to "Kamera kapalı",
        "call.status.connecting" to "Bağlanıyor...",
        "call.status.inCall" to "Aramada",
        "call.status.participants" to "{count} katılımcı",
        "call.status.reconnecting" to "Yeniden bağlanıyor...",
        "call.status.speaking" to "Konuşan: {names}",
        "call.status.waitingForOthers" to "Diğerleri bekleniyor...",
        "call.status.waitingForPeer" to "Diğer kişi bekleniyor",
        "call.title" to "Arama",
        "call.tryAgainLater" to "Lütfen daha sonra yeniden deneyin",
        "call.unknownCaller" to "Bilinmeyen arayan",
        "call.videoCall" to "Görüntülü arama",
        "common.or" to "veya", // SDK-only
        "connection.connecting" to "Bağlanıyor…",
        "connection.errorBody" to "Sohbete bağlanırken bir sorun oluştu.",
        "connection.errorTitle" to "Bağlantı hatası",
        "connection.retrying" to "Bağlantı kesildi. Yeniden deneniyor...",
        "connection.updating" to "Güncelleniyor…",
        "date.today" to "Bugün",
        "date.yesterday" to "Dün",
        "e2ee.devices.copied" to "Parmak izi kopyalandı",
        "e2ee.devices.hint" to "Parmak izini diğer kişinin cihazında gösterilenle karşılaştırın. Yalnızca eşleşiyorsa doğrulanmış olarak işaretleyin.",
        "e2ee.devices.loading" to "Cihazlar yükleniyor…",
        "e2ee.devices.none" to "Henüz şifreli bir sohbet açmadı",
        "e2ee.devices.noneOwn" to "Başka cihaz yok",
        "e2ee.devices.otherDevices" to "Diğer cihazlar",
        "e2ee.devices.thisDevice" to "Bu cihaz",
        "e2ee.devices.title" to "Uçtan uca şifreleme",
        "e2ee.devices.unavailable" to "Şifreleme şu anda bu cihazda çalışmıyor",
        "e2ee.notEncrypted" to "Şifrelenmedi",
        "e2ee.notEncryptedHint" to "Hiçbir alıcı henüz anahtar yayımlamadığı için uçtan uca şifreleme olmadan gönderildi.",
        "e2ee.otherDevice" to "Başka bir cihaz için şifrelendi",
        "e2ee.roomEncrypted" to "Uçtan uca şifreli",
        "e2ee.sendUnavailable" to "Bu sohbet uçtan uca şifreli. Mobil uygulamadan gönderim henüz kullanılamıyor.",
        "e2ee.trust.blind" to "Doğrulanmadı",
        "e2ee.trust.distrust" to "Güvenmeyi bırak",
        "e2ee.trust.prompt" to "Cihaz {id}",
        "e2ee.trust.reset" to "İşareti kaldır",
        "e2ee.trust.untrusted" to "Güvenilmiyor",
        "e2ee.trust.verified" to "Doğrulandı",
        "e2ee.trust.verify" to "Doğrulanmış olarak işaretle",
        "e2ee.undecryptable" to "Bu mesajın şifresi çözülemedi",
        "e2ee.unsupportedMessage" to "Şifreli mesaj. Uygulamanın bu sürümü mesajı henüz okuyamıyor.",
        "error.boundary.retry" to "Yeniden dene", // SDK-only
        "field.additionalDetails" to "Ek bilgiler",
        "field.email" to "E-posta",
        "field.firstName" to "Ad",
        "field.lastName" to "Soyad",
        "field.password" to "Parola",
        "field.referralCode" to "Referans kodunuz",
        "files.action.delete" to "Sil", // SDK-only
        "files.action.retry" to "Yeniden dene", // SDK-only
        "files.filter.documents" to "Belgeler", // SDK-only
        "files.filter.media" to "Medya", // SDK-only
        "header.action.back" to "Geri", // SDK-only
        "header.action.startAudioCall" to "Sesli arama başlat", // SDK-only
        "header.action.startVideoCall" to "Görüntülü arama başlat", // SDK-only
        "header.chatMenu" to "Sohbet menüsü", // SDK-only
        "header.menu" to "Menü", // SDK-only
        "header.userCountPlural" to "{count} kullanıcı",
        "header.userCountSingular" to "{count} kullanıcı",
        "input.placeholder" to "Mesaj yazın",
        "input.recording" to "Kaydediliyor…",
        "language.select" to "Dil seçin",
        "lastMessage.voice" to "Sesli mesaj",
        "login.defaultAccount" to "Varsayılan hesapla giriş yap",
        "login.loadFailed" to "Sohbet yüklenirken hata oluştu. Lütfen daha sonra yeniden deneyin",
        "login.or" to "Veya",
        "media.audioPause" to "Sesli mesajı duraklat",
        "media.audioPlay" to "Sesli mesajı oynat",
        "media.audioSpeed" to "Oynatma hızı",
        "media.audioUnavailable" to "Ses kullanılamıyor",
        "media.retry" to "Yeniden dene", // SDK-only
        "media.sealedDownload" to "İndir ve şifresini çöz",
        "media.sealedDownloadFailed" to "İndirilemedi: yeniden denemek için dokunun",
        "media.sealedDownloading" to "Şifre çözülüyor…",
        "media.sealedFile" to "Şifreli dosya",
        "media.sealedUnavailable" to "Şifreli ek açılamadı",
        "media.sealedUnsupported" to "Uygulamanın bu sürümünde henüz açılamıyor",
        "media.unsupported" to "Desteklenmeyen medya türü",
        "media.uploading" to "Yükleniyor...",
        "media.videoPlay" to "Videoyu oynat",
        "menu.logout" to "Çıkış yap",
        "menu.logoutConfirm" to "Çıkış yapmak istediğinizden emin misiniz?",
        "menu.newChat" to "Yeni sohbet",
        "menu.profile" to "Profil",
        "menu.settings" to "Ayarlar",
        "message.blockedUser" to "Mesajları görmek için engeli kaldırın.",
        "message.blockedUserName" to "Engellenen kullanıcı",
        "message.deleted" to "Mesaj silindi",
        "message.deletedNotice" to "Bu mesaj silindi",
        "message.editTitle" to "Mesajı düzenle",
        "message.edited" to "düzenlendi",
        "message.failedRetry" to "! Gönderilemedi: yeniden denemek için dokunun",
        "message.newMessages" to "Yeni mesajlar",
        "message.receipt.delivered" to "Teslim edildi",
        "message.receipt.deliveredTo" to "Teslim edilenler: {names}",
        "message.receipt.read" to "Okundu",
        "message.receipt.readBy" to "Okuyanlar: {names}",
        "message.receipt.sent" to "Gönderildi",
        "message.remove" to "Kaldır", // SDK-only
        "message.retry" to "Yeniden dene", // SDK-only
        "message.retryAriaLabel" to "Bu mesajı yeniden göndermeyi dene",
        "message.sending" to "gönderiliyor...",
        "modal.addMembers.title" to "Yeni üye ekle",
        "modal.addMembers.userIdPlaceholder" to "Kullanıcı kimliğini girin",
        "modal.block.message" to "Artık bu kişinin mesajlarını görmeyeceksiniz ve onunla özel sohbetleriniz gizlenecek. İçeriklerini incelemeleri için bu uygulamanın moderatörlerine bildirim gönderilecek.",
        "modal.block.title" to "Bu kullanıcı engellensin mi?",
        "modal.chatProfile.aboutSection" to "Hakkında", // SDK-only
        "modal.chatProfile.addMembers" to "Üye ekle",
        "modal.chatProfile.chatName" to "Sohbet adı", // SDK-only
        "modal.chatProfile.chatType" to "Sohbet türü",
        "modal.chatProfile.description" to "Açıklama",
        "modal.chatProfile.media" to "Medya",
        "modal.chatProfile.mediaEmpty" to "Henüz fotoğraf veya video yok",
        "modal.chatProfile.memberCountPlural" to "{count} üye",
        "modal.chatProfile.memberCountSingular" to "{count} üye",
        "modal.chatProfile.memberListUnavailable" to "Üye listesi kullanılamıyor",
        "modal.chatProfile.membersLabel" to "Üyeler: {count}",
        "modal.chatProfile.membersLoadingAll" to "Tüm üyeler yükleniyor...",
        "modal.chatProfile.membersUnavailable" to "Üye listesi kullanılamıyor",
        "modal.chatProfile.notifications" to "Bildirimler", // SDK-only
        "modal.chatProfile.removeMember" to "Bu sohbetten çıkarılsın mı?",
        "modal.chatProfile.removePhoto" to "Fotoğrafı kaldır",
        "modal.chatProfile.searchMembers" to "Üye ara", // SDK-only
        "modal.chatProfile.title" to "Sohbet profili",
        "modal.deleteChat.title" to "Bu sohbet silinsin mi?",
        "modal.deleteMessage.description" to "Bu mesajı silmek istediğinizden emin misiniz?",
        "modal.deleteMessage.title" to "Mesajı sil",
        "modal.filePreview.close" to "Kapat", // SDK-only
        "modal.filePreview.retry" to "Yeniden dene", // SDK-only
        "modal.filePreview.title" to "Dosya önizleme",
        "modal.leaveChat.description" to "Bu sohbetten ayrılmak istediğinizden emin misiniz?",
        "modal.leaveChat.descriptionNamed" to "“{name}” sohbetinden ayrılmak istediğinizden emin misiniz?",
        "modal.leaveChat.title" to "Sohbetten ayrıl",
        "modal.newChat.chatTypePlaceholder" to "Sohbet türünü seçin",
        "modal.newChat.createButton" to "Yeni sohbet oluştur",
        "modal.newChat.descriptionPlaceholder" to "Açıklama (isteğe bağlı)",
        "modal.newChat.nameTooShort" to "Sohbet adı en az 3 karakter olmalıdır.",
        "modal.newChat.roomNamePlaceholder" to "Sohbet adı",
        "modal.newChat.selectUsersTitle" to "Sohbete eklenecek kullanıcıları seçin",
        "modal.newChat.title" to "Yeni sohbet oluştur",
        "modal.profile.about" to "Hakkında",
        "modal.profile.documents" to "Belgeler",
        "modal.profile.language" to "Dil",
        "modal.profile.languageHint" to "Arayüz ve mesaj çevirisi için kullanılan dil", // SDK-only
        "modal.profile.media" to "Medya",
        "modal.profile.noDescription" to "Açıklama yok",
        "modal.profile.noFiles" to "Burada henüz bir şey yok",
        "modal.profile.preferences" to "Tercihler", // SDK-only
        "modal.profile.title" to "Profil",
        "modal.report.chatTitle" to "Sohbeti şikâyet et",
        "modal.report.messageTitle" to "Mesajı şikâyet et",
        "modal.report.otherDetails" to "Lütfen şikâyetinizle ilgili ek bilgileri girin.",
        "modal.selectUsers.searchPlaceholder" to "Kullanıcı ara...",
        "modal.selectUsers.title" to "Kullanıcıları seçin (en fazla 20)",
        "notification.attachments" to "{count} ek", // SDK-only
        "notification.audio" to "Sesli mesaj", // SDK-only
        "notification.newMessage" to "Yeni mesaj", // SDK-only
        "notification.saved" to "Kaydedildi",
        "notification.senderFallback" to "Yeni mesaj",
        "peer.suspended.badge" to "Askıda", // SDK-only
        "peer.suspended.notDelivered" to "Teslim edilmedi: bu hesap askıda", // SDK-only
        "peer.suspended.notice" to "Bu hesap askıya alındı. Mesaj gönderemez veya arayamazsınız.", // SDK-only
        "permission.camera" to "Fotoğraf ve video çekmek için kamera izni gerekiyor.",
        "permission.deniedTitle" to "İzin reddedildi",
        "permission.gallery" to "Fotoğraf ve video seçmek için galeri izni gerekiyor.",
        "permission.microphone" to "Sesli mesaj kaydetmek için mikrofon izni gerekiyor.",
        "permission.photoLibrary" to "Görsel seçmek için fotoğraf arşivi izni gerekiyor.",
        "permission.requiredTitle" to "İzin gerekiyor",
        "permission.saveFile" to "Dosyayı kaydetmek için depolama izni gerekiyor.",
        "permission.saveToGallery" to "Dosyaları galeriye kaydetmek için depolama izni gerekiyor.",
        "presence.offline" to "çevrimdışı",
        "presence.online" to "çevrimiçi",
        "presence.onlineCount" to "{count} çevrimiçi",
        "preview.document" to "Belge",
        "preview.documentHint" to "Önizleme burada gösterilemedi. Dosyayı indirmek için yukarıdaki kaydet simgesine dokunun.",
        "preview.pdfFailed" to "PDF yüklenemedi:",
        "preview.unknownType" to "bilinmeyen tür",
        "preview.unsupportedHint" to "Bu dosya biçimi burada önizlenemiyor. İndirmek için yukarıdaki kaydet simgesine dokunun.",
        "publicChats.empty" to "Gösterilecek herkese açık sohbet yok",
        "publicChats.emptyFilterMore" to "Şu ana kadar yüklenen sohbetlerde eşleşme yok. Aramaya devam etmek için daha fazla gösterin.",
        "publicChats.error" to "Herkese açık sohbetler yüklenemedi.",
        "publicChats.filter" to "Sohbetleri filtrele",
        "publicChats.join" to "Katıl",
        "publicChats.loading" to "Sohbetler yükleniyor...",
        "publicChats.open" to "Aç",
        "publicChats.title" to "Sohbetleri keşfedin",
        "report.category.childAbuse" to "Çocuk istismarı",
        "report.category.illegalDrugs" to "Yasa dışı uyuşturucu",
        "report.category.other" to "Diğer",
        "report.category.personalDetails" to "Kişisel bilgiler",
        "report.category.pornography" to "Pornografi",
        "report.category.spam" to "Spam",
        "report.category.violence" to "Şiddet",
        "room.choose.hint" to "Mesajlaşmaya başlamak için bir sohbet seçin.",
        "room.choose.title" to "Bir konuşma başlatın",
        "room.created" to "Oda oluşturuldu",
        "room.empty" to "Bu sohbet boş",
        "room.empty.hint" to "İlk mesajı siz yazın.",
        "roomList.title" to "Sohbetler",
        "rooms.empty" to "Henüz sohbet yok", // SDK-only
        "rooms.noResults" to "Sohbet bulunamadı", // SDK-only
        "scheduledCall.action.cancel" to "Aramayı iptal et", // SDK-only
        "scheduledCall.action.edit" to "Düzenle", // SDK-only
        "scheduledCall.action.join" to "Katıl", // SDK-only
        "scheduledCall.action.joinCall" to "Katıl", // SDK-only
        "scheduledCall.action.schedule" to "Arama planla", // SDK-only
        "scheduledCall.calendar.add" to "Takvime ekle", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to ".ics dosyası", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Aramayı iptal et", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Sohbetteki herkes aramayı iptal edilmiş olarak görecek.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Aramayı koru", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Bu arama iptal edilsin mi?", // SDK-only
        "scheduledCall.default.title" to "Arama", // SDK-only
        "scheduledCall.duration.hour" to "{n} sa", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} sa {m} dk", // SDK-only
        "scheduledCall.duration.min" to "{n} dk", // SDK-only
        "scheduledCall.error.cancelled" to "Bu arama iptal edildi", // SDK-only
        "scheduledCall.error.forbidden" to "Aramayı yalnızca planlayan kişi veya sohbet sahibi değiştirebilir.", // SDK-only
        "scheduledCall.error.network" to "Arama yüklenemedi. Yeniden deneyin.", // SDK-only
        "scheduledCall.error.notFound" to "Arama bulunamadı", // SDK-only
        "scheduledCall.error.notMember" to "Bu sohbetin üyesi değilsiniz", // SDK-only
        "scheduledCall.form.date" to "Tarih", // SDK-only
        "scheduledCall.form.description" to "Açıklama (isteğe bağlı)", // SDK-only
        "scheduledCall.form.duration" to "Süre", // SDK-only
        "scheduledCall.form.error.description" to "Açıklama çok uzun.", // SDK-only
        "scheduledCall.form.error.duration" to "5 dakika ile 8 saat arasında bir süre seçin.", // SDK-only
        "scheduledCall.form.error.save" to "Arama kaydedilemedi", // SDK-only
        "scheduledCall.form.error.start" to "Geçerli bir tarih ve saat seçin.", // SDK-only
        "scheduledCall.form.error.startPast" to "Gelecekte bir zaman seçin", // SDK-only
        "scheduledCall.form.error.title" to "Başlık çok uzun.", // SDK-only
        "scheduledCall.form.submitCreate" to "Planla", // SDK-only
        "scheduledCall.form.submitEdit" to "Kaydet", // SDK-only
        "scheduledCall.form.time" to "Saat", // SDK-only
        "scheduledCall.form.timezone" to "Saat diliminiz: {tz}", // SDK-only
        "scheduledCall.form.title" to "Başlık", // SDK-only
        "scheduledCall.form.titleCreate" to "Arama planla", // SDK-only
        "scheduledCall.form.titleEdit" to "Planlanmış aramayı düzenle", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Arama", // SDK-only
        "scheduledCall.form.type" to "Tür", // SDK-only
        "scheduledCall.joinOpensAt" to "Katılım başlangıcı: {time}", // SDK-only
        "scheduledCall.kind.audio" to "Sesli arama", // SDK-only
        "scheduledCall.kind.video" to "Görüntülü arama", // SDK-only
        "scheduledCall.prejoin.busy" to "Başka bir arama sürüyor.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Bu arama iptal edildi", // SDK-only
        "scheduledCall.prejoin.chat" to "{chat} içinde", // SDK-only
        "scheduledCall.prejoin.ended" to "Bu arama sona erdi.", // SDK-only
        "scheduledCall.prejoin.hint" to "Arama yalnızca Katıl düğmesine dokunduğunuzda başlar.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Katılım başlangıcı: {time}", // SDK-only
        "scheduledCall.prejoin.title" to "Planlanmış arama", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Bu sohbette arama kullanılamıyor.", // SDK-only
        "scheduledCall.status.cancelled" to "İptal edildi", // SDK-only
        "scheduledCall.status.ended" to "Sona erdi", // SDK-only
        "scheduledCall.status.open" to "Devam ediyor", // SDK-only
        "scheduledCall.status.updated" to "Güncellendi", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Arama iptal edilemedi", // SDK-only
        "scheduledCall.toast.cancelled" to "Arama iptal edildi", // SDK-only
        "scheduledCall.toast.scheduled" to "Arama planlandı", // SDK-only
        "scheduledCall.toast.updated" to "Arama güncellendi", // SDK-only
        "search.clear" to "Aramayı temizle",
        "search.members" to "Üye ara",
        "search.messages.archivedNote" to "Bu mesaj, sohbette görüntülenebilen geçmişten daha eski olduğu için yerinde gösterilemiyor.",
        "search.messages.archivedTitle" to "Eski mesaj",
        "search.messages.chat" to "Sohbet",
        "search.messages.count" to "{count} sonuç bulundu",
        "search.messages.dateOrder" to "Başlangıç tarihi bitiş tarihinden sonra.",
        "search.messages.empty" to "Mesaj bulunamadı",
        "search.messages.error" to "Arama başarısız oldu.",
        "search.messages.filterClear" to "Filtreyi kaldır",
        "search.messages.filterClearAll" to "Filtreleri temizle",
        "search.messages.filterSender" to "Gönderen",
        "search.messages.filterSenderPlaceholder" to "Gönderenin adı",
        "search.messages.filterSince" to "Başlangıç tarihi",
        "search.messages.filterUntil" to "Bitiş tarihi",
        "search.messages.filters" to "Filtreler",
        "search.messages.hint" to "Konuşma geçmişinde aramak için yazın",
        "search.messages.loadMore" to "Daha fazla göster",
        "search.messages.notFound" to "Bu mesaj yüklenemeyecek kadar eski.",
        "search.messages.placeholderAll" to "Tüm sohbetlerde ara",
        "search.messages.placeholderChat" to "Bu sohbette ara",
        "search.messages.retry" to "Yeniden dene",
        "search.messages.scope" to "Aranacak yer",
        "search.messages.scopeAll" to "Tüm sohbetler",
        "search.messages.scopeChat" to "Bu sohbet",
        "search.messages.searching" to "Aranıyor...",
        "search.messages.someone" to "Biri",
        "search.messages.title" to "Mesajlarda ara",
        "search.messages.tooShort" to "En az {count} karakter yazın",
        "search.messages.you" to "Siz",
        "search.noResults" to "Kimse bulunamadı",
        "search.placeholder" to "Ara...",
        "session.expiredBody" to "Oturumunuz artık geçerli değil. Devam etmek için yeniden giriş yapın.",
        "session.expiredTitle" to "Oturumun süresi doldu",
        "settings.appearance.dark" to "Koyu",
        "settings.appearance.light" to "Açık",
        "settings.appearance.system" to "Sistem",
        "settings.appearance.title" to "Görünüm",
        "settings.blockedUsers.description" to "Engellediğiniz kullanıcılar size mesaj gönderemez ve çevrimiçi olduğunuzu göremez.",
        "settings.blockedUsers.emptyState" to "Henüz kimseyi engellemediniz.",
        "settings.blockedUsers.hint" to "Engellenen kullanıcılar size özel sohbetlerden ulaşamaz ve grup sohbetlerindeki mesajları gizlenir.",
        "settings.blockedUsers.label" to "Engellenen kullanıcılar",
        "settings.blockedUsers.loadFailed" to "Engellenen kullanıcılar yüklenemedi.",
        "settings.blockedUsers.title" to "Engellenen kullanıcılar",
        "settings.documentShares.currentShares" to "Mevcut belge paylaşım bağlantıları",
        "settings.documentShares.description" to "Şu anda etkin olan belge paylaşım bağlantılarınız aşağıda listelenir. Bunları paylaşabilir veya silebilirsiniz.",
        "settings.documentShares.emptyState" to "Henüz paylaşım bağlantısı yok. “Yeni paylaşım bağlantısı ekle” düğmesine dokunarak ekleyebilirsiniz",
        "settings.documentShares.title" to "Belge paylaşım bağlantıları",
        "settings.export.failed" to "Verileriniz indirilemedi. Lütfen daha sonra yeniden deneyin.", // SDK-only
        "settings.export.saved" to "Verileriniz kaydedildi.", // SDK-only
        "settings.language.app" to "Uygulama dili",
        "settings.language.appHint" to "Arayüzün dili.",
        "settings.language.appTitle" to "Uygulama dili", // SDK-only
        "settings.language.chat" to "Sohbet dili",
        "settings.language.chatHint" to "Mesajlar bu dile çevrilir.",
        "settings.language.chatTitle" to "Sohbet dili", // SDK-only
        "settings.logout.confirmMessage" to "Bu cihazda sohbeti kullanmak için yeniden giriş yapmanız gerekir.", // SDK-only
        "settings.logout.confirmTitle" to "Çıkış yapmak istediğinizden emin misiniz?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Hesabınız ve verileriniz kalıcı olarak silinir. Bu işlem geri alınamaz.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Hesabınız ve verileriniz kalıcı olarak silinir. Bu işlem geri alınamaz.",
        "settings.manageData.deleteConfirmTitle" to "Hesabınız silinsin mi?",
        "settings.manageData.deleteDescription" to "Bunu yalnızca hesabınızı ve verilerinizi sistemimizden kalıcı olarak silmek istiyorsanız kullanın.",
        "settings.manageData.deleteDisclosure" to "Dağıtık defter teknolojisinin değiştirilemez yapısı nedeniyle, topluluk tarafından işletilen ağ düğümleri hesabınızın oluşturduğu geçmiş işlemleri saklamaya devam edebilir. Ancak adınız, e-postanız ve anahtar-değer deponuz gibi kimliğinizi belirleyebilecek bilgiler kaldırılır. Tüm dijital varlıklarınız kaybolur.",
        "settings.manageData.deleteFailed" to "Hesabınız silinemedi. Lütfen daha sonra yeniden deneyin.",
        "settings.manageData.deleteLabel" to "Hesabınızı silin",
        "settings.manageData.deleting" to "Siliniyor...", // SDK-only
        "settings.manageData.downloadDescription" to "Verileriniz size aittir. Bir kopyasını indirmek için aşağıdaki düğmeye dokunun",
        "settings.manageData.downloadFailed" to "Verileriniz indirilemedi. Lütfen daha sonra yeniden deneyin.",
        "settings.manageData.downloadLabel" to "Verilerinizi indirin",
        "settings.manageData.rowHint" to "Verilerinizin bir kopyasını indirin veya hesabınızı silin", // SDK-only
        "settings.manageData.section.export" to "Verileriniz", // SDK-only
        "settings.manageData.title" to "Verileri yönet",
        "settings.menu.title" to "Ayarlar",
        "settings.notifications.push" to "Anlık bildirimler",
        "settings.notifications.pushHint" to "Yeni mesajlar ve aramalar, uygulama kapalıyken bile bu cihazı uyandırır.",
        "settings.notifications.pushHintNoCalls" to "Yeni mesajlar, uygulama kapalıyken bile bu cihazı uyandırır.",
        "settings.notifications.title" to "Bildirimler",
        "settings.password.again" to "Yeni parolayı tekrarlayın",
        "settings.password.changed" to "Parola değiştirildi",
        "settings.password.confirm" to "Yeni parolayı tekrarlayın", // SDK-only
        "settings.password.current" to "Mevcut parola",
        "settings.password.failed" to "Parola değiştirilemedi",
        "settings.password.hint" to "Bir sonraki girişinizde yeni parolayı kullanın.",
        "settings.password.mismatch" to "Parolalar eşleşmiyor",
        "settings.password.new" to "Yeni parola",
        "settings.password.sameAsCurrent" to "Mevcut paroladan farklı olmalıdır",
        "settings.password.saved" to "Parola değiştirildi", // SDK-only
        "settings.password.submit" to "Parolayı değiştir",
        "settings.password.title" to "Parolayı değiştir",
        "settings.password.tooShort" to "En az {min} karakter",
        "settings.password.wrongCurrent" to "Mevcut parola doğru değil",
        "settings.profileShares.currentShares" to "Mevcut profil paylaşım bağlantıları",
        "settings.profileShares.description" to "Şu anda etkin olan profil paylaşım bağlantılarınız aşağıda listelenir. Bunları paylaşabilir veya silebilirsiniz.",
        "settings.profileShares.title" to "Profil paylaşım bağlantıları",
        "settings.referrals.enterReferralCode" to "Veya jeton kazanmak için referans kodunuzu girin",
        "settings.referrals.giftPart1" to "Arkadaşlarınıza 25 hediye edin",
        "settings.referrals.giftPart2" to "ve 25 kazanın",
        "settings.referrals.giftPart3" to "Arkadaşlarınıza kişisel davet kodunuzla davet gönderin.",
        "settings.referrals.title" to "Referanslar",
        "settings.referrals.yourCode" to "Davet kodunuz",
        "settings.shares.listOfShares" to "Paylaşım bağlantıları listesi",
        "settings.visibility.documentsLabel" to "Belge görünürlüğü",
        "settings.visibility.full" to "Tam (varsayılan)",
        "settings.visibility.fullDescription" to "Profilinizi görebilenlere tüm belgeleri gösterin.",
        "settings.visibility.individual" to "Tek tek",
        "settings.visibility.individualDescription" to "Başkalarının görebilmesi için her belgeyi ayrı ayrı paylaşmanız gerekir.",
        "settings.visibility.open" to "Açık (varsayılan)",
        "settings.visibility.openDescription" to "Profil bağlantınızı veya QR kodunuzu açan herkes profilinizi görebilir.",
        "settings.visibility.profileLabel" to "Profil görünürlüğü",
        "settings.visibility.restricted" to "Kısıtlı",
        "settings.visibility.restrictedDescription" to "Profilinizi yalnızca izin verdiğiniz veya geçici güvenli bağlantıya sahip kullanıcılar görebilir.",
        "settings.visibility.title" to "Görünürlük",
        "sort.name" to "Ad",
        "sort.surname" to "Soyad",
        "status.banned" to "yasaklı",
        "status.connecting" to "Bağlanıyor…",
        "status.noInternet" to "İnternet bağlantısı yok",
        "tabs.chats" to "Sohbetler", // SDK-only
        "thread.alsoSendTo" to "Şuraya da gönder:",
        "thread.title" to "İleti dizisi",
        "toast.blockFailed" to "Bu kullanıcı engellenemedi.",
        "toast.blockedSuccess" to "Kullanıcı engellendi. Engeli Ayarlar → Engellenen kullanıcılar bölümünden kaldırabilirsiniz.",
        "toast.chatDeletedSuccess" to "Sohbet başarıyla silindi",
        "toast.chatInfoUpdated" to "Sohbet bilgileri güncellendi.", // SDK-only
        "toast.copied" to "Panoya kopyalandı!",
        "toast.copyFailed" to "Kopyalanamadı",
        "toast.couldNotOpenPrivateChat" to "Yeni özel sohbet açılamadı",
        "toast.couldNotResolveRecipient" to "Alıcı belirlenemedi",
        "toast.error" to "Hata",
        "toast.failedToAddUser" to "Kullanıcı eklenemedi.",
        "toast.failedToCreateCall" to "Arama oluşturulamadı",
        "toast.failedToCreatePrivateChat" to "Özel sohbet oluşturulamadı",
        "toast.failedToCreateRoom" to "Oda oluşturulamadı",
        "toast.failedToDeleteChat" to "Sohbet silinemedi",
        "toast.failedToDeleteUser" to "Kullanıcı silinemedi.",
        "toast.failedToUpdateChat" to "Sohbet bilgileri güncellenemedi. Tekrar deneyin.", // SDK-only
        "toast.failedToUploadImage" to "Görsel yüklenemedi",
        "toast.invalidCredentials" to "Giriş bilgileri geçersiz",
        "toast.leaveFailed" to "Bu sohbetten ayrılınamadı",
        "toast.loginErrorMessage" to "Giriş sırasında bir hata oluştu",
        "toast.loginErrorTitle" to "Giriş hatası",
        "toast.loginFailedTitle" to "Giriş yapılamadı",
        "toast.loginSuccessfulTitle" to "Giriş yapıldı",
        "toast.muteFailed" to "Bu sohbetin bildirimleri güncellenemedi",
        "toast.reportAlreadySent" to "Bu sohbeti zaten şikâyet ettiniz. Moderatörlerimiz inceleyecek.",
        "toast.reportFailed" to "Şikâyet gönderilemedi. Lütfen yeniden deneyin.",
        "toast.reportSent" to "Şikâyet gönderildi. Teşekkür ederiz.",
        "toast.roomCreatedSuccess" to "Oda başarıyla oluşturuldu!",
        "toast.roomCreating" to "Oda oluşturuluyor...",
        "toast.roomCreationTitle" to "Oda oluşturma",
        "toast.roomImageUpdated" to "Oda görseli başarıyla güncellendi",
        "toast.saveFailed" to "Dosya kaydedilemedi.",
        "toast.saveFailedNamed" to "Dosya kaydedilemedi: {name}",
        "toast.saveSuccessful" to "Başarıyla kaydedildi",
        "toast.success" to "Başarılı!",
        "toast.successTitle" to "Başarılı",
        "toast.unblockFailed" to "Bu kullanıcının engeli kaldırılamadı.",
        "toast.userAddedToRoom" to "{userName} odaya eklendi.",
        "toast.userRemovedFromRoom" to "{userId} odadan çıkarıldı.",
        "toast.usersAddedSuccess" to "Kullanıcılar başarıyla eklendi!",
        "toast.welcomeBack" to "Yeniden hoş geldiniz!",
        "translation.enableToggleDisclaimer" to "Çeviriler daha önce açık değilse yalnızca bundan sonra gönderilen yeni mesajlar çevrilir.",
        "translation.enableToggleLabel" to "Mesajlarımı çevir",
        "translation.failed" to "Çevrilemedi",
        "translation.machineNotice" to "Makine çevirisi · hata içerebilir",
        "translation.modeAuto" to "Otomatik",
        "translation.modeLabel" to "Çeviri görünümü",
        "translation.modeManual" to "Elle",
        "translation.translating" to "Çevriliyor…",
        "ts.age.cancel" to "İptal", // SDK-only
        "ts.age.confirm" to "Onayla", // SDK-only
        "ts.age.dateOfBirth" to "Doğum tarihi", // SDK-only
        "ts.age.description" to "Bazı içerikler yalnızca yetişkinlere gösterilir. Devam etmek için doğum tarihinizi girin. Yalnızca doğum yılınız saklanır.", // SDK-only
        "ts.age.error" to "Doğum tarihiniz kaydedilemedi. Tekrar deneyin.", // SDK-only
        "ts.age.invalid" to "Geçerli bir doğum tarihi girin.", // SDK-only
        "ts.age.locked" to "Yaşınız zaten ayarlı ve buradan değiştirilemez. Bir yöneticiyle iletişime geçin.", // SDK-only
        "ts.age.title" to "Yaşınızı doğrulayın", // SDK-only
        "ts.media.removed" to "Moderatörler tarafından kaldırıldı", // SDK-only
        "ts.message.blurred" to "Gizlendi: rahatsız edici olabilir. Görmek için dokunun", // SDK-only
        "ts.message.blurredPersonal" to "Gizlendi: kişisel veya sağlık bilgisi içerebilir. Görmek için dokunun", // SDK-only
        "ts.message.blurredPersonalShort" to "Gizlendi: kişisel veya sağlık bilgisi içerebilir", // SDK-only
        "ts.message.blurredShort" to "Gizlendi: rahatsız edici olabilir", // SDK-only
        "ts.message.hidden" to "Mesaj moderatörler tarafından gizlendi", // SDK-only
        "ts.sensitive.checking" to "Kontrol ediliyor...", // SDK-only
        "ts.sensitive.hide" to "Gizle", // SDK-only
        "ts.sensitive.overlay" to "Hassas içerik. Görmek için dokunun", // SDK-only
        "ts.sensitive.unavailable" to "Bu içerik hesabınız için kullanılamıyor.", // SDK-only
        "ts.upload.blocked" to "Bu dosya müstehcen içerik barındırabileceği için gönderilemiyor.", // SDK-only
        "ts.upload.blockedTitle" to "Dosya gönderilmedi", // SDK-only
        "user.suspendedAccount" to "Askıya alınmış hesap", // SDK-only
        "user.unknown" to "Bilinmeyen kullanıcı",
        "validation.invalidEmail" to "E-posta biçimi geçersiz",
        "validation.passwordTooShort" to "Parola en az 6 karakter olmalıdır",
        "validation.wrongCredentials" to "Yanlış bilgi girdiniz. Yeniden deneyin",
        "video.cantPlay" to "Bu video oynatılamıyor",
        "video.cantPlayHint" to "İndirmek için yukarıdaki kaydet simgesine dokunun.",
    )

    fun ukrainian(): Map<String, String> = mapOf(
        "account.archived.description" to "Цей обліковий запис більше не активний.", // SDK-only
        "account.archived.title" to "Обліковий запис недоступний", // SDK-only
        "account.blocked.signOut" to "Вийти", // SDK-only
        "account.suspended.description" to "Цей обліковий запис призупинено.", // SDK-only
        "account.suspended.descriptionUntil" to "Цей обліковий запис призупинено до {date}.", // SDK-only
        "account.suspended.messageLabel" to "Повідомлення від адміністратора", // SDK-only
        "account.suspended.reason.child_safety" to "Безпека дітей", // SDK-only
        "account.suspended.reason.other" to "Інше", // SDK-only
        "account.suspended.reason.security" to "Міркування безпеки", // SDK-only
        "account.suspended.reason.spam" to "Спам або зловживання", // SDK-only
        "account.suspended.reason.terms_violation" to "Порушення Умов надання послуг", // SDK-only
        "account.suspended.reasonLabel" to "Причина", // SDK-only
        "account.suspended.supportLabel" to "Звернутися до підтримки", // SDK-only
        "account.suspended.title" to "Обліковий запис призупинено", // SDK-only
        "action.account" to "Обліковий запис",
        "action.add" to "Додати",
        "action.addMembers" to "Додати учасників",
        "action.addMoreUsers" to "Додати ще користувачів",
        "action.addNewShare" to "Додати посилання",
        "action.addPhoto" to "Додати фото", // SDK-only
        "action.addUsers" to "Додати користувачів",
        "action.appointAsAdmin" to "Призначити адміністратором",
        "action.audioCall" to "Аудіодзвінок",
        "action.back" to "Назад",
        "action.backToCreation" to "Назад до створення",
        "action.block" to "Заблокувати користувача",
        "action.call" to "Зателефонувати",
        "action.cancel" to "Скасувати",
        "action.changePhoto" to "Змінити фото", // SDK-only
        "action.close" to "Закрити",
        "action.copyUserId" to "Копіювати ID користувача",
        "action.create" to "Створити",
        "action.delete" to "Видалити",
        "action.deleteAndLeave" to "Видалити й вийти",
        "action.deleteChat" to "Видалити чат",
        "action.deleteMyAccount" to "Видалити мій обліковий запис",
        "action.edit" to "Редагувати",
        "action.editProfile" to "Редагувати профіль", // SDK-only
        "action.encryptedMessage" to "Зашифроване повідомлення",
        "action.jumpToLatest" to "Перейти до останніх повідомлень",
        "action.leave" to "Вийти",
        "action.logOut" to "Вийти",
        "action.message" to "Написати",
        "action.moreOptions" to "Більше дій",
        "action.mute" to "Вимкнути сповіщення",
        "action.muted" to "Сповіщення вимкнено",
        "action.newChat" to "Новий чат",
        "action.no" to "Ні",
        "action.openSettings" to "Відкрити налаштування",
        "action.removePhoto" to "Вилучити фото", // SDK-only
        "action.reply" to "Відповісти",
        "action.report" to "Поскаржитися",
        "action.retry" to "Повторити",
        "action.save" to "Зберегти",
        "action.search" to "Пошук",
        "action.send" to "Надіслати",
        "action.share" to "Поділитися",
        "action.showOriginal" to "Показати оригінал",
        "action.submit" to "Підтвердити",
        "action.translate" to "Перекласти",
        "action.unban" to "Розбанити",
        "action.unblock" to "Розблокувати",
        "action.unmute" to "Увімкнути сповіщення",
        "action.unmuted" to "Сповіщення ввімкнено",
        "action.videoCall" to "Відеодзвінок",
        "action.yes" to "Так",
        "attach.photosAndVideos" to "Фото й відео",
        "attach.takePhoto" to "Зробити фото",
        "attach.uploadFile" to "Завантажити файл",
        "attach.viewLibrary" to "Відкрити медіатеку",
        "attachment.count" to "Вкладення: {count}",
        "attachment.limit" to "Максимальна кількість файлів в одному повідомленні: {count}",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "Ще файли: {count}",
        "attachment.next" to "Наступний файл",
        "attachment.position" to "{index} з {total}",
        "attachment.previous" to "Попередній файл",
        "attachment.remove" to "Вилучити файл",
        "attachment.retryUpload" to "Повторити",
        "attachment.tooLarge" to "Файл «{name}» перевищує ліміт {max}",
        "attachment.uploadFailed" to "Не вдалося завантажити",
        "auth.anonymousLoginMessage" to "Ви ввійшли анонімно!",
        "auth.anonymousTextOnly" to "Можна надсилати лише текстові повідомлення",
        "auth.loginAnonymously" to "Увійти анонімно",
        "auth.loginButton" to "Увійти в Ethora Chat",
        "auth.loginWithGoogle" to "Увійти через Google",
        "auth.noAccount" to "Не маєте облікового запису?",
        "auth.orDelimiter" to "або",
        "auth.signUp" to "Зареєструватися в Ethora",
        "booking.a11y.earlier" to "Раніше",
        "booking.a11y.later" to "Пізніше",
        "booking.a11y.nextDay" to "Наступний день",
        "booking.a11y.previousDay" to "Попередній день",
        "booking.action.cancelCall" to "Скасувати дзвінок",
        "booking.action.close" to "Закрити",
        "booking.action.create" to "Запланувати",
        "booking.action.edit" to "Редагувати",
        "booking.action.join" to "Приєднатися",
        "booking.action.keepCall" to "Залишити дзвінок",
        "booking.action.save" to "Зберегти",
        "booking.action.schedule" to "Запланувати дзвінок",
        "booking.calendar.add" to "Додати до календаря",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "Файл .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Приєднатися можна з {time}",
        "booking.card.starts" to "{date}, {time}",
        "booking.confirm.cancelMessage" to "Усі в чаті побачать, що дзвінок скасовано.",
        "booking.confirm.cancelTitle" to "Скасувати цей дзвінок?",
        "booking.duration.minutes" to "{n} хв",
        "booking.error.busy" to "Спершу завершіть поточний дзвінок",
        "booking.error.callsOff" to "Дзвінки вимкнено",
        "booking.error.cancel" to "Не вдалося скасувати дзвінок",
        "booking.error.cancelled" to "Цей дзвінок скасовано",
        "booking.error.failed" to "Не вдалося завантажити дзвінок. Спробуйте ще раз.",
        "booking.error.joinFailed" to "Не вдалося почати дзвінок",
        "booking.error.notFound" to "Дзвінок не знайдено",
        "booking.error.notMember" to "Ви не учасник цього чату",
        "booking.error.openLink" to "Не вдалося відкрити посилання",
        "booking.error.pastTime" to "Виберіть час у майбутньому",
        "booking.error.save" to "Не вдалося зберегти дзвінок",
        "booking.field.date" to "Дата",
        "booking.field.duration" to "Тривалість",
        "booking.field.kind" to "Тип",
        "booking.field.notes" to "Нотатки",
        "booking.field.notesPlaceholder" to "Необов’язково",
        "booking.field.time" to "Час",
        "booking.field.title" to "Назва",
        "booking.prejoin.hint" to "Дзвінок почнеться, лише коли ви натиснете «Приєднатися».",
        "booking.prejoin.joinFrom" to "Приєднатися можна буде з {time}",
        "booking.prejoin.title" to "Запланований дзвінок",
        "booking.scheduleCallLabel" to "Запланувати дзвінок",
        "booking.sheet.createTitle" to "Запланувати дзвінок",
        "booking.sheet.editTitle" to "Редагувати запланований дзвінок",
        "booking.state.cancelled" to "Скасовано",
        "booking.state.ended" to "Завершено",
        "booking.state.inProgress" to "Триває",
        "booking.state.startingSoon" to "Скоро почнеться",
        "booking.state.upcoming" to "Заплановано",
        "booking.state.updated" to "Оновлено",
        "booking.toast.cancelled" to "Дзвінок скасовано",
        "booking.toast.scheduled" to "Дзвінок заплановано",
        "booking.toast.updated" to "Дзвінок оновлено",
        "call.action.accept" to "Прийняти",
        "call.action.cancel" to "Скасувати",
        "call.action.decline" to "Відхилити",
        "call.action.dismiss" to "Закрити",
        "call.action.expand" to "Розгорнути дзвінок",
        "call.action.fillVideo" to "Розтягнути відео",
        "call.action.fitVideo" to "Показати відео повністю",
        "call.action.hangUp" to "Завершити",
        "call.action.minimize" to "Згорнути дзвінок",
        "call.action.muteMic" to "Вимкнути мікрофон",
        "call.action.speakerOff" to "Вимкнути гучний зв’язок",
        "call.action.speakerOn" to "Увімкнути гучний зв’язок",
        "call.action.startAudioCall" to "Почати аудіодзвінок",
        "call.action.startCamera" to "Увімкнути камеру",
        "call.action.startVideoCall" to "Почати відеодзвінок",
        "call.action.stopCamera" to "Вимкнути камеру",
        "call.action.swapVideo" to "Поміняти відео місцями",
        "call.action.switchCamera" to "Перемкнути камеру",
        "call.action.unmuteMic" to "Увімкнути мікрофон",
        "call.audioCall" to "Аудіодзвінок",
        "call.calling" to "Виклик...",
        "call.callingIn" to "{caller} телефонує в чаті {room}",
        "call.connecting" to "З’єднання...",
        "call.connectingToRoom" to "Підключення до дзвінка",
        "call.declined" to "Відхилено",
        "call.durationMin" to "{n} хв",
        "call.durationMinSec" to "{m} хв {s} с",
        "call.durationSec" to "{n} с",
        "call.error.connectFailed" to "Не вдалося підключитися до дзвінка",
        "call.error.deviceBlocked" to "Доступ до камери або мікрофона заблоковано. Дозвольте його в налаштуваннях і спробуйте ще раз.",
        "call.error.deviceGeneric" to "Не вдалося отримати доступ до камери або мікрофона.",
        "call.error.deviceInUse" to "Камеру або мікрофон уже використовує інший застосунок.",
        "call.error.deviceNotFound" to "На цьому пристрої не знайдено камери або мікрофона.",
        "call.error.missingConfig" to "Дзвінки недоступні: бракує токена дзвінка або URL-адреси сервера.",
        "call.error.missingLivekitUrl" to "Дзвінки недоступні: у config.videoCalls бракує livekitUrl",
        "call.error.noAnswerTimeout" to "Немає відповіді, час очікування вичерпано",
        "call.error.p2pConnect" to "Не вдалося встановити з’єднання для дзвінка",
        "call.error.p2pConnectionLost" to "З’єднання втрачено",
        "call.error.p2pNoPeer" to "Не вдається зв’язатися з іншим учасником",
        "call.error.p2pPeerMedia" to "Співрозмовник не зміг отримати доступ до камери або мікрофона",
        "call.error.p2pSetup" to "Не вдалося підготувати дзвінок",
        "call.error.sdkMissing" to "Дзвінки недоступні: у цьому застосунку не встановлено пакети LiveKit.",
        "call.failed" to "Не вдалося зателефонувати",
        "call.groupAudioCall" to "Груповий аудіодзвінок",
        "call.groupVideoCall" to "Груповий відеодзвінок",
        "call.incoming" to "Вхідний дзвінок",
        "call.incomingAudio" to "Вхідний аудіодзвінок",
        "call.incomingGroupAudio" to "Вхідний груповий аудіодзвінок",
        "call.incomingGroupVideo" to "Вхідний груповий відеодзвінок",
        "call.incomingNeutral" to "Вхідний дзвінок",
        "call.incomingVideo" to "Вхідний відеодзвінок",
        "call.missed" to "Пропущений дзвінок",
        "call.noAnswer" to "Немає відповіді",
        "call.notification.cameraOff" to "Вимкнути камеру",
        "call.notification.cameraOn" to "Увімкнути камеру",
        "call.notification.mute" to "Вимкнути мікрофон",
        "call.notification.ongoing" to "Триває дзвінок",
        "call.notification.ongoingVideo" to "Триває відеодзвінок",
        "call.notification.unmute" to "Увімкнути мікрофон",
        "call.outgoing" to "Вихідний дзвінок",
        "call.participant.default" to "Учасник",
        "call.participant.micOff" to "Мікрофон вимкнено",
        "call.participant.you" to "Ви",
        "call.peerMuted" to "{name}: мікрофон вимкнено",
        "call.selfMuted" to "Ваш мікрофон вимкнено",
        "call.status.cameraOff" to "Камеру вимкнено",
        "call.status.connecting" to "З’єднання...",
        "call.status.inCall" to "Триває дзвінок",
        "call.status.participants" to "Учасники: {count}",
        "call.status.reconnecting" to "Відновлення з’єднання...",
        "call.status.speaking" to "Говорять: {names}",
        "call.status.waitingForOthers" to "Очікування інших учасників...",
        "call.status.waitingForPeer" to "Очікування співрозмовника",
        "call.title" to "Дзвінок",
        "call.tryAgainLater" to "Спробуйте пізніше",
        "call.unknownCaller" to "Невідомий абонент",
        "call.videoCall" to "Відеодзвінок",
        "common.or" to "або", // SDK-only
        "connection.connecting" to "З’єднання…",
        "connection.errorBody" to "Під час з’єднання з чатом щось пішло не так.",
        "connection.errorTitle" to "Помилка з’єднання",
        "connection.retrying" to "З’єднання втрачено. Повторна спроба...",
        "connection.updating" to "Оновлення…",
        "date.today" to "Сьогодні",
        "date.yesterday" to "Учора",
        "e2ee.devices.copied" to "Відбиток ключа скопійовано",
        "e2ee.devices.hint" to "Порівняйте відбиток ключа з тим, що показано на пристрої співрозмовника. Позначайте його як перевірений, лише якщо вони збігаються.",
        "e2ee.devices.loading" to "Завантаження пристроїв…",
        "e2ee.devices.none" to "Зашифрованих чатів ще не відкрито",
        "e2ee.devices.noneOwn" to "Інших пристроїв немає",
        "e2ee.devices.otherDevices" to "Інші пристрої",
        "e2ee.devices.thisDevice" to "Цей пристрій",
        "e2ee.devices.title" to "Наскрізне шифрування",
        "e2ee.devices.unavailable" to "Шифрування зараз не працює на цьому пристрої",
        "e2ee.notEncrypted" to "Не зашифровано",
        "e2ee.notEncryptedHint" to "Надіслано без наскрізного шифрування, оскільки жоден одержувач ще не опублікував ключ.",
        "e2ee.otherDevice" to "Зашифровано для іншого пристрою",
        "e2ee.roomEncrypted" to "Наскрізне шифрування",
        "e2ee.sendUnavailable" to "Цей чат захищено наскрізним шифруванням. Надсилати повідомлення з мобільного застосунку поки що не можна.",
        "e2ee.trust.blind" to "Не перевірено",
        "e2ee.trust.distrust" to "Більше не довіряти",
        "e2ee.trust.prompt" to "Пристрій {id}",
        "e2ee.trust.reset" to "Зняти позначку",
        "e2ee.trust.untrusted" to "Недовірений",
        "e2ee.trust.verified" to "Перевірено",
        "e2ee.trust.verify" to "Позначити як перевірений",
        "e2ee.undecryptable" to "Не вдалося розшифрувати це повідомлення",
        "e2ee.unsupportedMessage" to "Зашифроване повідомлення. Ця версія застосунку ще не може його прочитати.",
        "error.boundary.retry" to "Спробувати ще раз", // SDK-only
        "field.additionalDetails" to "Додаткові відомості",
        "field.email" to "Електронна адреса",
        "field.firstName" to "Ім’я",
        "field.lastName" to "Прізвище",
        "field.password" to "Пароль",
        "field.referralCode" to "Ваш реферальний код",
        "files.action.delete" to "Видалити", // SDK-only
        "files.action.retry" to "Повторити", // SDK-only
        "files.filter.documents" to "Документи", // SDK-only
        "files.filter.media" to "Медіафайли", // SDK-only
        "header.action.back" to "Назад", // SDK-only
        "header.action.startAudioCall" to "Почати аудіодзвінок", // SDK-only
        "header.action.startVideoCall" to "Почати відеодзвінок", // SDK-only
        "header.chatMenu" to "Меню чату", // SDK-only
        "header.menu" to "Меню", // SDK-only
        "header.userCountPlural" to "Користувачі: {count}",
        "header.userCountSingular" to "Користувачі: {count}",
        "input.placeholder" to "Введіть повідомлення",
        "input.recording" to "Запис…",
        "language.select" to "Виберіть мову",
        "lastMessage.voice" to "Голосове повідомлення",
        "login.defaultAccount" to "Увійти зі стандартним обліковим записом",
        "login.loadFailed" to "Не вдалося завантажити чат. Спробуйте пізніше",
        "login.or" to "Або",
        "media.audioPause" to "Призупинити голосове повідомлення",
        "media.audioPlay" to "Відтворити голосове повідомлення",
        "media.audioSpeed" to "Швидкість відтворення",
        "media.audioUnavailable" to "Аудіо недоступне",
        "media.retry" to "Спробувати ще раз", // SDK-only
        "media.sealedDownload" to "Завантажити й розшифрувати",
        "media.sealedDownloadFailed" to "Не вдалося завантажити — торкніться, щоб повторити",
        "media.sealedDownloading" to "Розшифрування…",
        "media.sealedFile" to "Зашифрований файл",
        "media.sealedUnavailable" to "Не вдалося відкрити зашифроване вкладення",
        "media.sealedUnsupported" to "У цій версії застосунку це поки що не можна відкрити",
        "media.unsupported" to "Непідтримуваний тип медіафайлу",
        "media.uploading" to "Завантаження...",
        "media.videoPlay" to "Відтворити відео",
        "menu.logout" to "Вийти",
        "menu.logoutConfirm" to "Справді вийти з облікового запису?",
        "menu.newChat" to "Новий чат",
        "menu.profile" to "Профіль",
        "menu.settings" to "Налаштування",
        "message.blockedUser" to "Розблокуйте, щоб бачити повідомлення.",
        "message.blockedUserName" to "Заблокований користувач",
        "message.deleted" to "Повідомлення видалено",
        "message.deletedNotice" to "Це повідомлення видалено",
        "message.editTitle" to "Редагувати повідомлення",
        "message.edited" to "змінено",
        "message.failedRetry" to "! Не надіслано — торкніться, щоб повторити",
        "message.newMessages" to "Нові повідомлення",
        "message.receipt.delivered" to "Доставлено",
        "message.receipt.deliveredTo" to "Доставлено: {names}",
        "message.receipt.read" to "Прочитано",
        "message.receipt.readBy" to "Прочитано: {names}",
        "message.receipt.sent" to "Надіслано",
        "message.remove" to "Прибрати", // SDK-only
        "message.retry" to "Повторити", // SDK-only
        "message.retryAriaLabel" to "Повторити надсилання цього повідомлення",
        "message.sending" to "надсилання...",
        "modal.addMembers.title" to "Додати нового учасника",
        "modal.addMembers.userIdPlaceholder" to "Введіть ID користувача",
        "modal.block.message" to "Ви більше не бачитимете повідомлень цього користувача, а ваші приватні чати з ним буде приховано. Модератори застосунку отримають сповіщення, щоб перевірити його вміст.",
        "modal.block.title" to "Заблокувати цього користувача?",
        "modal.chatProfile.aboutSection" to "Про себе", // SDK-only
        "modal.chatProfile.addMembers" to "Додати учасників",
        "modal.chatProfile.chatName" to "Назва чату", // SDK-only
        "modal.chatProfile.chatType" to "Тип чату",
        "modal.chatProfile.description" to "Опис",
        "modal.chatProfile.media" to "Медіафайли",
        "modal.chatProfile.mediaEmpty" to "Фото й відео ще немає",
        "modal.chatProfile.memberCountPlural" to "Учасники: {count}",
        "modal.chatProfile.memberCountSingular" to "Учасники: {count}",
        "modal.chatProfile.memberListUnavailable" to "Список учасників недоступний",
        "modal.chatProfile.membersLabel" to "Учасники: {count}",
        "modal.chatProfile.membersLoadingAll" to "Завантажуємо всіх учасників...",
        "modal.chatProfile.membersUnavailable" to "Список учасників недоступний",
        "modal.chatProfile.notifications" to "Сповіщення", // SDK-only
        "modal.chatProfile.removeMember" to "Вилучити з цього чату?",
        "modal.chatProfile.removePhoto" to "Вилучити фото",
        "modal.chatProfile.searchMembers" to "Пошук учасників", // SDK-only
        "modal.chatProfile.title" to "Профіль чату",
        "modal.deleteChat.title" to "Видалити цей чат?",
        "modal.deleteMessage.description" to "Справді видалити це повідомлення?",
        "modal.deleteMessage.title" to "Видалити повідомлення",
        "modal.filePreview.close" to "Закрити", // SDK-only
        "modal.filePreview.retry" to "Спробувати ще раз", // SDK-only
        "modal.filePreview.title" to "Перегляд файлу",
        "modal.leaveChat.description" to "Справді вийти з цього чату?",
        "modal.leaveChat.descriptionNamed" to "Справді вийти з чату {name}?",
        "modal.leaveChat.title" to "Вийти з чату",
        "modal.newChat.chatTypePlaceholder" to "Виберіть тип чату",
        "modal.newChat.createButton" to "Створити новий чат",
        "modal.newChat.descriptionPlaceholder" to "Опис (необов’язково)",
        "modal.newChat.nameTooShort" to "Назва чату має містити щонайменше 3 символи.",
        "modal.newChat.roomNamePlaceholder" to "Назва чату",
        "modal.newChat.selectUsersTitle" to "Виберіть користувачів, яких потрібно додати до чату",
        "modal.newChat.title" to "Створити новий чат",
        "modal.profile.about" to "Про себе",
        "modal.profile.documents" to "Документи",
        "modal.profile.language" to "Мова",
        "modal.profile.languageHint" to "Мова інтерфейсу та перекладу повідомлень", // SDK-only
        "modal.profile.media" to "Медіафайли",
        "modal.profile.noDescription" to "Немає опису",
        "modal.profile.noFiles" to "Тут ще нічого немає",
        "modal.profile.preferences" to "Налаштування", // SDK-only
        "modal.profile.title" to "Профіль",
        "modal.report.chatTitle" to "Поскаржитися на чат",
        "modal.report.messageTitle" to "Поскаржитися на повідомлення",
        "modal.report.otherDetails" to "Додайте подробиці, які стосуються вашої скарги.",
        "modal.selectUsers.searchPlaceholder" to "Пошук користувачів...",
        "modal.selectUsers.title" to "Виберіть користувачів (щонайбільше 20)",
        "notification.attachments" to "Вкладення: {count}", // SDK-only
        "notification.audio" to "Голосове повідомлення", // SDK-only
        "notification.newMessage" to "Нове повідомлення", // SDK-only
        "notification.saved" to "Збережено",
        "notification.senderFallback" to "Нове повідомлення",
        "peer.suspended.badge" to "Призупинено", // SDK-only
        "peer.suspended.notDelivered" to "Не доставлено: обліковий запис призупинено", // SDK-only
        "peer.suspended.notice" to "Обліковий запис призупинено. Ви не можете писати або телефонувати.", // SDK-only
        "permission.camera" to "Щоб знімати фото й відео, потрібен доступ до камери.",
        "permission.deniedTitle" to "Доступ заборонено",
        "permission.gallery" to "Щоб вибирати фото й відео, потрібен доступ до галереї.",
        "permission.microphone" to "Щоб записувати голосові повідомлення, потрібен доступ до мікрофона.",
        "permission.photoLibrary" to "Щоб вибирати зображення, потрібен доступ до фото.",
        "permission.requiredTitle" to "Потрібен дозвіл",
        "permission.saveFile" to "Щоб зберегти файл, потрібен доступ до сховища.",
        "permission.saveToGallery" to "Щоб зберігати файли в галереї, потрібен доступ до сховища.",
        "presence.offline" to "не в мережі",
        "presence.online" to "у мережі",
        "presence.onlineCount" to "у мережі: {count}",
        "preview.document" to "Документ",
        "preview.documentHint" to "Не вдалося показати попередній перегляд. Щоб завантажити файл, торкніться значка збереження вгорі.",
        "preview.pdfFailed" to "Не вдалося завантажити PDF:",
        "preview.unknownType" to "невідомий тип",
        "preview.unsupportedHint" to "Файли цього формату не можна переглянути тут. Щоб завантажити файл, торкніться значка збереження вгорі.",
        "publicChats.empty" to "Публічних чатів немає",
        "publicChats.emptyFilterMore" to "Серед завантажених чатів збігів немає. Щоб шукати далі, покажіть більше.",
        "publicChats.error" to "Не вдалося завантажити публічні чати.",
        "publicChats.filter" to "Фільтрувати чати",
        "publicChats.join" to "Приєднатися",
        "publicChats.loading" to "Завантаження чатів...",
        "publicChats.open" to "Відкрити",
        "publicChats.title" to "Знайти чати",
        "report.category.childAbuse" to "Насильство над дітьми",
        "report.category.illegalDrugs" to "Наркотики",
        "report.category.other" to "Інше",
        "report.category.personalDetails" to "Персональні дані",
        "report.category.pornography" to "Порнографія",
        "report.category.spam" to "Спам",
        "report.category.violence" to "Насильство",
        "room.choose.hint" to "Виберіть чат, щоб почати листування.",
        "room.choose.title" to "Почніть розмову",
        "room.created" to "Кімнату створено",
        "room.empty" to "Цей чат порожній",
        "room.empty.hint" to "Почніть розмову першими.",
        "roomList.title" to "Чати",
        "rooms.empty" to "Чатів ще немає", // SDK-only
        "rooms.noResults" to "Чатів не знайдено", // SDK-only
        "scheduledCall.action.cancel" to "Скасувати дзвінок", // SDK-only
        "scheduledCall.action.edit" to "Редагувати", // SDK-only
        "scheduledCall.action.join" to "Приєднатися", // SDK-only
        "scheduledCall.action.joinCall" to "Приєднатися", // SDK-only
        "scheduledCall.action.schedule" to "Запланувати дзвінок", // SDK-only
        "scheduledCall.calendar.add" to "Додати до календаря", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "Файл .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Скасувати дзвінок", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Усі в чаті побачать, що дзвінок скасовано.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Залишити дзвінок", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Скасувати цей дзвінок?", // SDK-only
        "scheduledCall.default.title" to "Дзвінок", // SDK-only
        "scheduledCall.duration.hour" to "{n} год", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} год {m} хв", // SDK-only
        "scheduledCall.duration.min" to "{n} хв", // SDK-only
        "scheduledCall.error.cancelled" to "Цей дзвінок скасовано", // SDK-only
        "scheduledCall.error.forbidden" to "Змінити дзвінок може лише той, хто його запланував, або власник чату.", // SDK-only
        "scheduledCall.error.network" to "Не вдалося завантажити дзвінок. Спробуйте ще раз.", // SDK-only
        "scheduledCall.error.notFound" to "Дзвінок не знайдено", // SDK-only
        "scheduledCall.error.notMember" to "Ви не учасник цього чату", // SDK-only
        "scheduledCall.form.date" to "Дата", // SDK-only
        "scheduledCall.form.description" to "Опис (необов’язково)", // SDK-only
        "scheduledCall.form.duration" to "Тривалість", // SDK-only
        "scheduledCall.form.error.description" to "Опис задовгий.", // SDK-only
        "scheduledCall.form.error.duration" to "Виберіть тривалість від 5 хвилин до 8 годин.", // SDK-only
        "scheduledCall.form.error.save" to "Не вдалося зберегти дзвінок", // SDK-only
        "scheduledCall.form.error.start" to "Виберіть правильні дату й час.", // SDK-only
        "scheduledCall.form.error.startPast" to "Виберіть час у майбутньому", // SDK-only
        "scheduledCall.form.error.title" to "Назва задовга.", // SDK-only
        "scheduledCall.form.submitCreate" to "Запланувати", // SDK-only
        "scheduledCall.form.submitEdit" to "Зберегти", // SDK-only
        "scheduledCall.form.time" to "Час", // SDK-only
        "scheduledCall.form.timezone" to "Ваш часовий пояс: {tz}", // SDK-only
        "scheduledCall.form.title" to "Назва", // SDK-only
        "scheduledCall.form.titleCreate" to "Запланувати дзвінок", // SDK-only
        "scheduledCall.form.titleEdit" to "Редагувати запланований дзвінок", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Дзвінок", // SDK-only
        "scheduledCall.form.type" to "Тип", // SDK-only
        "scheduledCall.joinOpensAt" to "Приєднатися можна з {time}", // SDK-only
        "scheduledCall.kind.audio" to "Аудіодзвінок", // SDK-only
        "scheduledCall.kind.video" to "Відеодзвінок", // SDK-only
        "scheduledCall.prejoin.busy" to "Уже триває інший дзвінок.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Цей дзвінок скасовано", // SDK-only
        "scheduledCall.prejoin.chat" to "У чаті {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Цей дзвінок завершено.", // SDK-only
        "scheduledCall.prejoin.hint" to "Дзвінок почнеться, лише коли ви натиснете «Приєднатися».", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Приєднатися можна з {time}", // SDK-only
        "scheduledCall.prejoin.title" to "Запланований дзвінок", // SDK-only
        "scheduledCall.prejoin.unavailable" to "У цьому чаті дзвінки недоступні.", // SDK-only
        "scheduledCall.status.cancelled" to "Скасовано", // SDK-only
        "scheduledCall.status.ended" to "Завершено", // SDK-only
        "scheduledCall.status.open" to "Триває", // SDK-only
        "scheduledCall.status.updated" to "Оновлено", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Не вдалося скасувати дзвінок", // SDK-only
        "scheduledCall.toast.cancelled" to "Дзвінок скасовано", // SDK-only
        "scheduledCall.toast.scheduled" to "Дзвінок заплановано", // SDK-only
        "scheduledCall.toast.updated" to "Дзвінок оновлено", // SDK-only
        "search.clear" to "Очистити пошук",
        "search.members" to "Пошук учасників",
        "search.messages.archivedNote" to "Це повідомлення старіше за доступну в цьому чаті історію, тому його не можна показати на своєму місці.",
        "search.messages.archivedTitle" to "Давнє повідомлення",
        "search.messages.chat" to "Чат",
        "search.messages.count" to "Знайдено: {count}",
        "search.messages.dateOrder" to "Початкова дата пізніша за кінцеву.",
        "search.messages.empty" to "Повідомлень не знайдено",
        "search.messages.error" to "Не вдалося виконати пошук.",
        "search.messages.filterClear" to "Вилучити фільтр",
        "search.messages.filterClearAll" to "Очистити фільтри",
        "search.messages.filterSender" to "Від",
        "search.messages.filterSenderPlaceholder" to "Ім’я відправника",
        "search.messages.filterSince" to "Від дати",
        "search.messages.filterUntil" to "До дати",
        "search.messages.filters" to "Фільтри",
        "search.messages.hint" to "Введіть текст, щоб шукати в історії розмов",
        "search.messages.loadMore" to "Показати більше",
        "search.messages.notFound" to "Це повідомлення задалеко в історії, щоб його завантажити.",
        "search.messages.placeholderAll" to "Пошук у всіх чатах",
        "search.messages.placeholderChat" to "Пошук у цьому чаті",
        "search.messages.retry" to "Спробувати ще раз",
        "search.messages.scope" to "Де шукати",
        "search.messages.scopeAll" to "Усі чати",
        "search.messages.scopeChat" to "Цей чат",
        "search.messages.searching" to "Пошук...",
        "search.messages.someone" to "Хтось",
        "search.messages.title" to "Пошук повідомлень",
        "search.messages.tooShort" to "Мінімальна кількість символів: {count}",
        "search.messages.you" to "Ви",
        "search.noResults" to "Нікого не знайдено",
        "search.placeholder" to "Пошук...",
        "session.expiredBody" to "Ваш вхід більше не дійсний. Щоб продовжити, увійдіть знову.",
        "session.expiredTitle" to "Сеанс завершився",
        "settings.appearance.dark" to "Темна",
        "settings.appearance.light" to "Світла",
        "settings.appearance.system" to "Як у системі",
        "settings.appearance.title" to "Вигляд",
        "settings.blockedUsers.description" to "Заблоковані вами користувачі не можуть надсилати вам повідомлення й бачити, коли ви в мережі.",
        "settings.blockedUsers.emptyState" to "Ви ще нікого не заблокували.",
        "settings.blockedUsers.hint" to "Заблоковані користувачі не можуть писати вам у приватних чатах, а їхні повідомлення в групових чатах приховано.",
        "settings.blockedUsers.label" to "Заблоковані користувачі",
        "settings.blockedUsers.loadFailed" to "Не вдалося завантажити заблокованих користувачів.",
        "settings.blockedUsers.title" to "Заблоковані користувачі",
        "settings.documentShares.currentShares" to "Чинні посилання на документи",
        "settings.documentShares.description" to "Нижче наведено ваші активні посилання на документи. Ними можна поділитися або видалити їх.",
        "settings.documentShares.emptyState" to "Посилань ще немає. Щоб додати, натисніть кнопку «Додати посилання»",
        "settings.documentShares.title" to "Посилання на документи",
        "settings.export.failed" to "Не вдалося завантажити ваші дані. Спробуйте пізніше.", // SDK-only
        "settings.export.saved" to "Ваші дані збережено.", // SDK-only
        "settings.language.app" to "Мова застосунку",
        "settings.language.appHint" to "Мова інтерфейсу.",
        "settings.language.appTitle" to "Мова застосунку", // SDK-only
        "settings.language.chat" to "Мова чату",
        "settings.language.chatHint" to "Повідомлення перекладаються цією мовою.",
        "settings.language.chatTitle" to "Мова чату", // SDK-only
        "settings.logout.confirmMessage" to "Щоб користуватися чатом на цьому пристрої, доведеться увійти знову.", // SDK-only
        "settings.logout.confirmTitle" to "Справді вийти з облікового запису?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Ваш обліковий запис і дані буде видалено назавжди. Цю дію не можна скасувати.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Ваш обліковий запис і дані буде видалено назавжди. Цю дію не можна скасувати.",
        "settings.manageData.deleteConfirmTitle" to "Видалити обліковий запис?",
        "settings.manageData.deleteDescription" to "Скористайтеся цим, лише якщо хочете назавжди видалити свій обліковий запис і дані з нашої системи.",
        "settings.manageData.deleteDisclosure" to "Через незмінність технології розподіленого реєстру вузли мережі, якими керує спільнота, можуть і далі зберігати минулі транзакції вашого облікового запису. Проте персональні дані, як-от ім’я, електронна адреса, сховище «ключ – значення» тощо, буде вилучено. Усі ваші цифрові активи буде втрачено.",
        "settings.manageData.deleteFailed" to "Не вдалося видалити обліковий запис. Спробуйте пізніше.",
        "settings.manageData.deleteLabel" to "Видалення облікового запису",
        "settings.manageData.deleting" to "Видалення...", // SDK-only
        "settings.manageData.downloadDescription" to "Ваші дані належать вам. Натисніть кнопку нижче, щоб завантажити їхню копію",
        "settings.manageData.downloadFailed" to "Не вдалося завантажити ваші дані. Спробуйте пізніше.",
        "settings.manageData.downloadLabel" to "Завантаження ваших даних",
        "settings.manageData.rowHint" to "Завантажте копію своїх даних або видаліть обліковий запис", // SDK-only
        "settings.manageData.section.export" to "Ваші дані", // SDK-only
        "settings.manageData.title" to "Керування даними",
        "settings.menu.title" to "Налаштування",
        "settings.notifications.push" to "Push-сповіщення",
        "settings.notifications.pushHint" to "Сповіщення про нові повідомлення та дзвінки надходять на цей пристрій, навіть коли застосунок закрито.",
        "settings.notifications.pushHintNoCalls" to "Сповіщення про нові повідомлення надходять на цей пристрій, навіть коли застосунок закрито.",
        "settings.notifications.title" to "Сповіщення",
        "settings.password.again" to "Повторіть новий пароль",
        "settings.password.changed" to "Пароль змінено",
        "settings.password.confirm" to "Повторіть новий пароль", // SDK-only
        "settings.password.current" to "Поточний пароль",
        "settings.password.failed" to "Не вдалося змінити пароль",
        "settings.password.hint" to "Наступного разу входьте з новим паролем.",
        "settings.password.mismatch" to "Паролі не збігаються",
        "settings.password.new" to "Новий пароль",
        "settings.password.sameAsCurrent" to "Має відрізнятися від поточного пароля",
        "settings.password.saved" to "Пароль змінено", // SDK-only
        "settings.password.submit" to "Змінити пароль",
        "settings.password.title" to "Зміна пароля",
        "settings.password.tooShort" to "Мінімальна кількість символів: {min}",
        "settings.password.wrongCurrent" to "Поточний пароль неправильний",
        "settings.profileShares.currentShares" to "Чинні посилання на профіль",
        "settings.profileShares.description" to "Нижче наведено ваші активні посилання на профіль. Ними можна поділитися або видалити їх.",
        "settings.profileShares.title" to "Посилання на профіль",
        "settings.referrals.enterReferralCode" to "Або введіть реферальний код, щоб отримати монети",
        "settings.referrals.giftPart1" to "Подаруйте друзям 25",
        "settings.referrals.giftPart2" to "і отримайте 25",
        "settings.referrals.giftPart3" to "Надішліть друзям запрошення зі своїм персональним кодом.",
        "settings.referrals.title" to "Запрошення друзів",
        "settings.referrals.yourCode" to "Ваш код запрошення",
        "settings.shares.listOfShares" to "Список посилань",
        "settings.visibility.documentsLabel" to "Видимість документів",
        "settings.visibility.full" to "Повна (типово)",
        "settings.visibility.fullDescription" to "Показувати всі документи тим, хто може бачити ваш профіль.",
        "settings.visibility.individual" to "Вибіркова",
        "settings.visibility.individualDescription" to "Щоб інші бачили документ, потрібно надати доступ до кожного окремо.",
        "settings.visibility.open" to "Відкритий (типово)",
        "settings.visibility.openDescription" to "Ваш профіль може переглянути будь-хто, хто перейде за посиланням на нього або QR-кодом.",
        "settings.visibility.profileLabel" to "Видимість профілю",
        "settings.visibility.restricted" to "Обмежений",
        "settings.visibility.restrictedDescription" to "Ваш профіль бачать лише користувачі, які мають ваш дозвіл або тимчасове захищене посилання.",
        "settings.visibility.title" to "Видимість",
        "sort.name" to "Ім’я",
        "sort.surname" to "Прізвище",
        "status.banned" to "забанено",
        "status.connecting" to "З’єднання…",
        "status.noInternet" to "Немає з’єднання з інтернетом",
        "tabs.chats" to "Чати", // SDK-only
        "thread.alsoSendTo" to "Також надіслати в",
        "thread.title" to "Гілка",
        "toast.blockFailed" to "Не вдалося заблокувати цього користувача.",
        "toast.blockedSuccess" to "Користувача заблоковано. Розблокувати можна в розділі «Налаштування» → «Заблоковані користувачі».",
        "toast.chatDeletedSuccess" to "Чат видалено",
        "toast.chatInfoUpdated" to "Дані чату оновлено.", // SDK-only
        "toast.copied" to "Скопійовано в буфер обміну!",
        "toast.copyFailed" to "Не вдалося скопіювати",
        "toast.couldNotOpenPrivateChat" to "Не вдалося відкрити новий приватний чат",
        "toast.couldNotResolveRecipient" to "Не вдалося визначити одержувача",
        "toast.error" to "Помилка",
        "toast.failedToAddUser" to "Не вдалося додати користувача.",
        "toast.failedToCreateCall" to "Не вдалося створити дзвінок",
        "toast.failedToCreatePrivateChat" to "Не вдалося створити приватний чат",
        "toast.failedToCreateRoom" to "Не вдалося створити чат",
        "toast.failedToDeleteChat" to "Не вдалося видалити чат",
        "toast.failedToDeleteUser" to "Не вдалося видалити користувача.",
        "toast.failedToUpdateChat" to "Не вдалося оновити дані чату. Спробуйте ще раз.", // SDK-only
        "toast.failedToUploadImage" to "Не вдалося завантажити зображення",
        "toast.invalidCredentials" to "Неправильні дані для входу",
        "toast.leaveFailed" to "Не вдалося вийти з цього чату",
        "toast.loginErrorMessage" to "Під час входу сталася помилка",
        "toast.loginErrorTitle" to "Помилка входу",
        "toast.loginFailedTitle" to "Не вдалося ввійти",
        "toast.loginSuccessfulTitle" to "Вхід виконано",
        "toast.muteFailed" to "Не вдалося змінити сповіщення цього чату",
        "toast.reportAlreadySent" to "Ви вже поскаржилися на цей чат. Наші модератори розглянуть скаргу.",
        "toast.reportFailed" to "Не вдалося надіслати скаргу. Спробуйте ще раз.",
        "toast.reportSent" to "Скаргу надіслано. Дякуємо.",
        "toast.roomCreatedSuccess" to "Кімнату створено!",
        "toast.roomCreating" to "Створюємо кімнату...",
        "toast.roomCreationTitle" to "Створення кімнати",
        "toast.roomImageUpdated" to "Зображення чату оновлено",
        "toast.saveFailed" to "Не вдалося зберегти файл.",
        "toast.saveFailedNamed" to "Не вдалося зберегти файл: {name}",
        "toast.saveSuccessful" to "Збережено",
        "toast.success" to "Готово!",
        "toast.successTitle" to "Готово",
        "toast.unblockFailed" to "Не вдалося розблокувати цього користувача.",
        "toast.userAddedToRoom" to "Користувача {userName} додано до кімнати.",
        "toast.userRemovedFromRoom" to "Користувача {userId} вилучено з кімнати.",
        "toast.usersAddedSuccess" to "Користувачів додано!",
        "toast.welcomeBack" to "З поверненням!",
        "translation.enableToggleDisclaimer" to "Якщо переклад не було ввімкнено, перекладатимуться лише нові повідомлення, надіслані відтепер.",
        "translation.enableToggleLabel" to "Перекладати мої повідомлення",
        "translation.failed" to "Не вдалося перекласти",
        "translation.machineNotice" to "Машинний переклад · можливі помилки",
        "translation.modeAuto" to "Автоматично",
        "translation.modeLabel" to "Показ перекладу",
        "translation.modeManual" to "Вручну",
        "translation.translating" to "Переклад…",
        "ts.age.cancel" to "Скасувати", // SDK-only
        "ts.age.confirm" to "Підтвердити", // SDK-only
        "ts.age.dateOfBirth" to "Дата народження", // SDK-only
        "ts.age.description" to "Деякий вміст призначений лише для дорослих. Вкажіть дату народження, щоб продовжити. Зберігається лише рік.", // SDK-only
        "ts.age.error" to "Не вдалося зберегти дату народження. Спробуйте ще раз.", // SDK-only
        "ts.age.invalid" to "Введіть правильну дату народження.", // SDK-only
        "ts.age.locked" to "Ваш вік уже вказано, і змінити його тут не можна. Зверніться до адміністратора.", // SDK-only
        "ts.age.title" to "Підтвердьте свій вік", // SDK-only
        "ts.media.removed" to "Видалено модераторами", // SDK-only
        "ts.message.blurred" to "Приховано: може бути образливим. Торкніться, щоб переглянути", // SDK-only
        "ts.message.blurredPersonal" to "Приховано: може містити особисті або медичні дані. Торкніться, щоб переглянути", // SDK-only
        "ts.message.blurredPersonalShort" to "Приховано: може містити особисті або медичні дані", // SDK-only
        "ts.message.blurredShort" to "Приховано: може бути образливим", // SDK-only
        "ts.message.hidden" to "Повідомлення приховано модераторами", // SDK-only
        "ts.sensitive.checking" to "Перевірка...", // SDK-only
        "ts.sensitive.hide" to "Приховати", // SDK-only
        "ts.sensitive.overlay" to "Чутливий вміст. Торкніться, щоб переглянути", // SDK-only
        "ts.sensitive.unavailable" to "Цей вміст недоступний для вашого облікового запису.", // SDK-only
        "ts.upload.blocked" to "Файл не можна надіслати: він може містити відвертий вміст.", // SDK-only
        "ts.upload.blockedTitle" to "Файл не надіслано", // SDK-only
        "user.suspendedAccount" to "Призупинений обліковий запис", // SDK-only
        "user.unknown" to "Невідомий користувач",
        "validation.invalidEmail" to "Неправильний формат електронної адреси",
        "validation.passwordTooShort" to "Пароль має містити щонайменше 6 символів",
        "validation.wrongCredentials" to "Введено неправильні дані. Спробуйте ще раз",
        "video.cantPlay" to "Це відео не можна відтворити",
        "video.cantPlayHint" to "Щоб завантажити його, торкніться значка збереження вгорі.",
    )

    fun vietnamese(): Map<String, String> = mapOf(
        "account.archived.description" to "Tài khoản này không còn hoạt động.", // SDK-only
        "account.archived.title" to "Tài khoản không khả dụng", // SDK-only
        "account.blocked.signOut" to "Đăng xuất", // SDK-only
        "account.suspended.description" to "Tài khoản này đã bị tạm ngưng.", // SDK-only
        "account.suspended.descriptionUntil" to "Tài khoản này bị tạm ngưng đến {date}.", // SDK-only
        "account.suspended.messageLabel" to "Tin nhắn từ quản trị viên", // SDK-only
        "account.suspended.reason.child_safety" to "An toàn trẻ em", // SDK-only
        "account.suspended.reason.other" to "Khác", // SDK-only
        "account.suspended.reason.security" to "Lý do bảo mật", // SDK-only
        "account.suspended.reason.spam" to "Spam hoặc lạm dụng", // SDK-only
        "account.suspended.reason.terms_violation" to "Vi phạm Điều khoản dịch vụ", // SDK-only
        "account.suspended.reasonLabel" to "Lý do", // SDK-only
        "account.suspended.supportLabel" to "Liên hệ hỗ trợ", // SDK-only
        "account.suspended.title" to "Tài khoản bị tạm ngưng", // SDK-only
        "action.account" to "Tài khoản",
        "action.add" to "Thêm",
        "action.addMembers" to "Thêm thành viên",
        "action.addMoreUsers" to "Thêm người dùng khác",
        "action.addNewShare" to "Thêm liên kết chia sẻ",
        "action.addPhoto" to "Thêm ảnh", // SDK-only
        "action.addUsers" to "Thêm người dùng",
        "action.appointAsAdmin" to "Chỉ định làm quản trị viên",
        "action.audioCall" to "Gọi thoại",
        "action.back" to "Quay lại",
        "action.backToCreation" to "Quay lại phần tạo",
        "action.block" to "Chặn người dùng",
        "action.call" to "Gọi",
        "action.cancel" to "Hủy",
        "action.changePhoto" to "Đổi ảnh", // SDK-only
        "action.close" to "Đóng",
        "action.copyUserId" to "Sao chép ID người dùng",
        "action.create" to "Tạo",
        "action.delete" to "Xóa",
        "action.deleteAndLeave" to "Xóa và rời khỏi",
        "action.deleteChat" to "Xóa cuộc trò chuyện",
        "action.deleteMyAccount" to "Xóa tài khoản của tôi",
        "action.edit" to "Chỉnh sửa",
        "action.editProfile" to "Chỉnh sửa hồ sơ", // SDK-only
        "action.encryptedMessage" to "Tin nhắn mã hóa",
        "action.jumpToLatest" to "Đến tin nhắn mới nhất",
        "action.leave" to "Rời khỏi",
        "action.logOut" to "Đăng xuất",
        "action.message" to "Nhắn tin",
        "action.moreOptions" to "Tùy chọn khác",
        "action.mute" to "Tắt thông báo",
        "action.muted" to "Đã tắt thông báo",
        "action.newChat" to "Cuộc trò chuyện mới",
        "action.no" to "Không",
        "action.openSettings" to "Mở Cài đặt",
        "action.removePhoto" to "Gỡ ảnh", // SDK-only
        "action.reply" to "Trả lời",
        "action.report" to "Báo cáo",
        "action.retry" to "Thử lại",
        "action.save" to "Lưu",
        "action.search" to "Tìm kiếm",
        "action.send" to "Gửi",
        "action.share" to "Chia sẻ",
        "action.showOriginal" to "Hiện bản gốc",
        "action.submit" to "Gửi",
        "action.translate" to "Dịch",
        "action.unban" to "Bỏ cấm",
        "action.unblock" to "Bỏ chặn",
        "action.unmute" to "Bật thông báo",
        "action.unmuted" to "Đã bật thông báo",
        "action.videoCall" to "Gọi video",
        "action.yes" to "Có",
        "attach.photosAndVideos" to "Ảnh & video",
        "attach.takePhoto" to "Chụp ảnh",
        "attach.uploadFile" to "Tải tệp lên",
        "attach.viewLibrary" to "Xem thư viện",
        "attachment.count" to "{count} tệp đính kèm",
        "attachment.limit" to "Bạn có thể đính kèm tối đa {count} tệp cho một tin nhắn",
        "attachment.moreCount" to "+{count}",
        "attachment.moreLabel" to "{count} tệp khác",
        "attachment.next" to "Tệp sau",
        "attachment.position" to "{index} trong số {total}",
        "attachment.previous" to "Tệp trước",
        "attachment.remove" to "Gỡ tệp",
        "attachment.retryUpload" to "Thử lại",
        "attachment.tooLarge" to "\"{name}\" vượt quá giới hạn {max}",
        "attachment.uploadFailed" to "Tải lên không thành công",
        "auth.anonymousLoginMessage" to "Bạn đã đăng nhập ẩn danh!",
        "auth.anonymousTextOnly" to "Chỉ có thể gửi tin nhắn văn bản",
        "auth.loginAnonymously" to "Đăng nhập ẩn danh",
        "auth.loginButton" to "Đăng nhập vào Ethora Chat",
        "auth.loginWithGoogle" to "Đăng nhập bằng Google",
        "auth.noAccount" to "Bạn chưa có tài khoản?",
        "auth.orDelimiter" to "hoặc",
        "auth.signUp" to "Đăng ký Ethora",
        "booking.a11y.earlier" to "Sớm hơn",
        "booking.a11y.later" to "Muộn hơn",
        "booking.a11y.nextDay" to "Ngày sau",
        "booking.a11y.previousDay" to "Ngày trước",
        "booking.action.cancelCall" to "Hủy cuộc gọi",
        "booking.action.close" to "Đóng",
        "booking.action.create" to "Lên lịch",
        "booking.action.edit" to "Chỉnh sửa",
        "booking.action.join" to "Tham gia",
        "booking.action.keepCall" to "Giữ cuộc gọi",
        "booking.action.save" to "Lưu",
        "booking.action.schedule" to "Lên lịch cuộc gọi",
        "booking.calendar.add" to "Thêm vào lịch",
        "booking.calendar.google" to "Google Calendar",
        "booking.calendar.ics" to "Tệp .ics",
        "booking.calendar.outlook" to "Outlook",
        "booking.card.opensAt" to "Bạn có thể tham gia từ {time}",
        "booking.card.starts" to "{date} lúc {time}",
        "booking.confirm.cancelMessage" to "Mọi người trong cuộc trò chuyện sẽ thấy cuộc gọi đã bị hủy.",
        "booking.confirm.cancelTitle" to "Hủy cuộc gọi này?",
        "booking.duration.minutes" to "{n} phút",
        "booking.error.busy" to "Hãy kết thúc cuộc gọi hiện tại trước",
        "booking.error.callsOff" to "Tính năng gọi đang tắt",
        "booking.error.cancel" to "Không hủy được cuộc gọi",
        "booking.error.cancelled" to "Cuộc gọi này đã bị hủy",
        "booking.error.failed" to "Không tải được cuộc gọi. Hãy thử lại.",
        "booking.error.joinFailed" to "Không bắt đầu được cuộc gọi",
        "booking.error.notFound" to "Không tìm thấy cuộc gọi",
        "booking.error.notMember" to "Bạn không phải thành viên của cuộc trò chuyện này",
        "booking.error.openLink" to "Không mở được liên kết",
        "booking.error.pastTime" to "Chọn một thời điểm trong tương lai",
        "booking.error.save" to "Không lưu được cuộc gọi",
        "booking.field.date" to "Ngày",
        "booking.field.duration" to "Thời lượng",
        "booking.field.kind" to "Loại",
        "booking.field.notes" to "Ghi chú",
        "booking.field.notesPlaceholder" to "Tùy chọn",
        "booking.field.time" to "Giờ",
        "booking.field.title" to "Tiêu đề",
        "booking.prejoin.hint" to "Cuộc gọi chỉ bắt đầu khi bạn nhấn Tham gia.",
        "booking.prejoin.joinFrom" to "Có thể tham gia từ {time}",
        "booking.prejoin.title" to "Cuộc gọi đã lên lịch",
        "booking.scheduleCallLabel" to "Lên lịch cuộc gọi",
        "booking.sheet.createTitle" to "Lên lịch cuộc gọi",
        "booking.sheet.editTitle" to "Chỉnh sửa cuộc gọi đã lên lịch",
        "booking.state.cancelled" to "Đã hủy",
        "booking.state.ended" to "Đã kết thúc",
        "booking.state.inProgress" to "Đang diễn ra",
        "booking.state.startingSoon" to "Sắp bắt đầu",
        "booking.state.upcoming" to "Đã lên lịch",
        "booking.state.updated" to "Đã cập nhật",
        "booking.toast.cancelled" to "Đã hủy cuộc gọi",
        "booking.toast.scheduled" to "Đã lên lịch cuộc gọi",
        "booking.toast.updated" to "Đã cập nhật cuộc gọi",
        "call.action.accept" to "Chấp nhận",
        "call.action.cancel" to "Hủy",
        "call.action.decline" to "Từ chối",
        "call.action.dismiss" to "Đóng",
        "call.action.expand" to "Mở rộng cuộc gọi",
        "call.action.fillVideo" to "Phóng video đầy khung",
        "call.action.fitVideo" to "Hiện toàn bộ video",
        "call.action.hangUp" to "Gác máy",
        "call.action.minimize" to "Thu nhỏ cuộc gọi",
        "call.action.muteMic" to "Tắt micrô",
        "call.action.speakerOff" to "Tắt loa ngoài",
        "call.action.speakerOn" to "Bật loa ngoài",
        "call.action.startAudioCall" to "Bắt đầu cuộc gọi thoại",
        "call.action.startCamera" to "Bật camera",
        "call.action.startVideoCall" to "Bắt đầu cuộc gọi video",
        "call.action.stopCamera" to "Tắt camera",
        "call.action.swapVideo" to "Hoán đổi video",
        "call.action.switchCamera" to "Đổi camera",
        "call.action.unmuteMic" to "Bật micrô",
        "call.audioCall" to "Cuộc gọi thoại",
        "call.calling" to "Đang gọi...",
        "call.callingIn" to "{caller} đang gọi trong {room}",
        "call.connecting" to "Đang kết nối...",
        "call.connectingToRoom" to "Đang kết nối với phòng",
        "call.declined" to "Đã từ chối",
        "call.durationMin" to "{n} phút",
        "call.durationMinSec" to "{m} phút {s} giây",
        "call.durationSec" to "{n} giây",
        "call.error.connectFailed" to "Không kết nối được với cuộc gọi",
        "call.error.deviceBlocked" to "Quyền truy cập camera/micrô đang bị chặn. Hãy cho phép trong Cài đặt rồi thử lại.",
        "call.error.deviceGeneric" to "Không truy cập được camera hoặc micrô của bạn.",
        "call.error.deviceInUse" to "Camera hoặc micrô của bạn đang được ứng dụng khác sử dụng.",
        "call.error.deviceNotFound" to "Không tìm thấy camera hoặc micrô trên thiết bị này.",
        "call.error.missingConfig" to "Không thể gọi: thiếu token cuộc gọi hoặc URL máy chủ.",
        "call.error.missingLivekitUrl" to "Không thể gọi: thiếu livekitUrl trong config.videoCalls",
        "call.error.noAnswerTimeout" to "Không trả lời, cuộc gọi đã hết thời gian chờ",
        "call.error.p2pConnect" to "Không kết nối được cuộc gọi",
        "call.error.p2pConnectionLost" to "Mất kết nối",
        "call.error.p2pNoPeer" to "Không liên lạc được với người tham gia kia",
        "call.error.p2pPeerMedia" to "Người kia không truy cập được camera hoặc micrô của họ",
        "call.error.p2pSetup" to "Không thiết lập được cuộc gọi",
        "call.error.sdkMissing" to "Không thể gọi: các gói LiveKit chưa được cài đặt trong ứng dụng này.",
        "call.failed" to "Cuộc gọi không thành công",
        "call.groupAudioCall" to "Cuộc gọi thoại nhóm",
        "call.groupVideoCall" to "Cuộc gọi video nhóm",
        "call.incoming" to "Cuộc gọi đến",
        "call.incomingAudio" to "Cuộc gọi thoại đến",
        "call.incomingGroupAudio" to "Cuộc gọi thoại nhóm đến",
        "call.incomingGroupVideo" to "Cuộc gọi video nhóm đến",
        "call.incomingNeutral" to "Cuộc gọi đến",
        "call.incomingVideo" to "Cuộc gọi video đến",
        "call.missed" to "Cuộc gọi nhỡ",
        "call.noAnswer" to "Không trả lời",
        "call.notification.cameraOff" to "Tắt camera",
        "call.notification.cameraOn" to "Bật camera",
        "call.notification.mute" to "Tắt tiếng",
        "call.notification.ongoing" to "Cuộc gọi đang diễn ra",
        "call.notification.ongoingVideo" to "Cuộc gọi video đang diễn ra",
        "call.notification.unmute" to "Bật tiếng",
        "call.outgoing" to "Cuộc gọi đi",
        "call.participant.default" to "Người tham gia",
        "call.participant.micOff" to "Micrô đang tắt",
        "call.participant.you" to "Bạn",
        "call.peerMuted" to "{name} đang tắt micrô",
        "call.selfMuted" to "Micrô của bạn đang tắt",
        "call.status.cameraOff" to "Camera đang tắt",
        "call.status.connecting" to "Đang kết nối...",
        "call.status.inCall" to "Đang trong cuộc gọi",
        "call.status.participants" to "{count} người tham gia",
        "call.status.reconnecting" to "Đang kết nối lại...",
        "call.status.speaking" to "Đang nói: {names}",
        "call.status.waitingForOthers" to "Đang chờ những người khác...",
        "call.status.waitingForPeer" to "Đang chờ người kia",
        "call.title" to "Cuộc gọi",
        "call.tryAgainLater" to "Vui lòng thử lại sau",
        "call.unknownCaller" to "Người gọi không xác định",
        "call.videoCall" to "Cuộc gọi video",
        "common.or" to "hoặc", // SDK-only
        "connection.connecting" to "Đang kết nối…",
        "connection.errorBody" to "Đã xảy ra lỗi khi kết nối với chat.",
        "connection.errorTitle" to "Lỗi kết nối",
        "connection.retrying" to "Mất kết nối. Đang thử lại...",
        "connection.updating" to "Đang cập nhật…",
        "date.today" to "Hôm nay",
        "date.yesterday" to "Hôm qua",
        "e2ee.devices.copied" to "Đã sao chép mã vân tay",
        "e2ee.devices.hint" to "So sánh mã vân tay với mã hiển thị trên thiết bị của người kia. Chỉ đánh dấu là đã xác minh nếu hai mã khớp nhau.",
        "e2ee.devices.loading" to "Đang tải thiết bị…",
        "e2ee.devices.none" to "Chưa mở cuộc trò chuyện mã hóa nào",
        "e2ee.devices.noneOwn" to "Không có thiết bị nào khác",
        "e2ee.devices.otherDevices" to "Thiết bị khác",
        "e2ee.devices.thisDevice" to "Thiết bị này",
        "e2ee.devices.title" to "Mã hóa đầu cuối",
        "e2ee.devices.unavailable" to "Mã hóa hiện không hoạt động trên thiết bị này",
        "e2ee.notEncrypted" to "Không mã hóa",
        "e2ee.notEncryptedHint" to "Đã gửi không có mã hóa đầu cuối vì chưa có người nhận nào công bố khóa.",
        "e2ee.otherDevice" to "Được mã hóa cho thiết bị khác",
        "e2ee.roomEncrypted" to "Mã hóa đầu cuối",
        "e2ee.sendUnavailable" to "Cuộc trò chuyện này được mã hóa đầu cuối. Chưa thể gửi tin nhắn từ ứng dụng di động.",
        "e2ee.trust.blind" to "Chưa xác minh",
        "e2ee.trust.distrust" to "Ngừng tin cậy",
        "e2ee.trust.prompt" to "Thiết bị {id}",
        "e2ee.trust.reset" to "Bỏ đánh dấu",
        "e2ee.trust.untrusted" to "Không tin cậy",
        "e2ee.trust.verified" to "Đã xác minh",
        "e2ee.trust.verify" to "Đánh dấu là đã xác minh",
        "e2ee.undecryptable" to "Không thể giải mã tin nhắn này",
        "e2ee.unsupportedMessage" to "Tin nhắn mã hóa. Phiên bản ứng dụng này chưa đọc được.",
        "error.boundary.retry" to "Thử lại", // SDK-only
        "field.additionalDetails" to "Thông tin bổ sung",
        "field.email" to "Email",
        "field.firstName" to "Tên",
        "field.lastName" to "Họ",
        "field.password" to "Mật khẩu",
        "field.referralCode" to "Mã giới thiệu của bạn",
        "files.action.delete" to "Xóa", // SDK-only
        "files.action.retry" to "Thử lại", // SDK-only
        "files.filter.documents" to "Tài liệu", // SDK-only
        "files.filter.media" to "Ảnh và video", // SDK-only
        "header.action.back" to "Quay lại", // SDK-only
        "header.action.startAudioCall" to "Bắt đầu cuộc gọi thoại", // SDK-only
        "header.action.startVideoCall" to "Bắt đầu cuộc gọi video", // SDK-only
        "header.chatMenu" to "Menu trò chuyện", // SDK-only
        "header.menu" to "Menu", // SDK-only
        "header.userCountPlural" to "{count} người dùng",
        "header.userCountSingular" to "{count} người dùng",
        "input.placeholder" to "Nhập tin nhắn",
        "input.recording" to "Đang ghi âm…",
        "language.select" to "Chọn ngôn ngữ",
        "lastMessage.voice" to "Tin nhắn thoại",
        "login.defaultAccount" to "Vào bằng tài khoản mặc định",
        "login.loadFailed" to "Lỗi khi tải chat. Vui lòng thử lại sau",
        "login.or" to "Hoặc",
        "media.audioPause" to "Tạm dừng tin nhắn thoại",
        "media.audioPlay" to "Phát tin nhắn thoại",
        "media.audioSpeed" to "Tốc độ phát",
        "media.audioUnavailable" to "Âm thanh không khả dụng",
        "media.retry" to "Thử lại", // SDK-only
        "media.sealedDownload" to "Tải xuống và giải mã",
        "media.sealedDownloadFailed" to "Tải xuống không thành công — nhấn để thử lại",
        "media.sealedDownloading" to "Đang giải mã…",
        "media.sealedFile" to "Tệp mã hóa",
        "media.sealedUnavailable" to "Không mở được tệp đính kèm mã hóa",
        "media.sealedUnsupported" to "Chưa mở được trong phiên bản ứng dụng này",
        "media.unsupported" to "Loại nội dung đa phương tiện không được hỗ trợ",
        "media.uploading" to "Đang tải lên...",
        "media.videoPlay" to "Phát video",
        "menu.logout" to "Đăng xuất",
        "menu.logoutConfirm" to "Bạn có chắc chắn muốn đăng xuất không?",
        "menu.newChat" to "Cuộc trò chuyện mới",
        "menu.profile" to "Hồ sơ",
        "menu.settings" to "Cài đặt",
        "message.blockedUser" to "Bỏ chặn để xem tin nhắn.",
        "message.blockedUserName" to "Người dùng bị chặn",
        "message.deleted" to "Tin nhắn đã bị xóa",
        "message.deletedNotice" to "Tin nhắn này đã bị xóa",
        "message.editTitle" to "Chỉnh sửa tin nhắn",
        "message.edited" to "đã chỉnh sửa",
        "message.failedRetry" to "! Không gửi được — nhấn để thử lại",
        "message.newMessages" to "Tin nhắn mới",
        "message.receipt.delivered" to "Đã nhận",
        "message.receipt.deliveredTo" to "{names} đã nhận",
        "message.receipt.read" to "Đã xem",
        "message.receipt.readBy" to "{names} đã xem",
        "message.receipt.sent" to "Đã gửi",
        "message.remove" to "Xóa", // SDK-only
        "message.retry" to "Thử lại", // SDK-only
        "message.retryAriaLabel" to "Thử gửi lại tin nhắn này",
        "message.sending" to "đang gửi...",
        "modal.addMembers.title" to "Thêm thành viên mới",
        "modal.addMembers.userIdPlaceholder" to "Nhập ID người dùng",
        "modal.block.message" to "Bạn sẽ không còn thấy tin nhắn của họ, và các cuộc trò chuyện riêng của bạn với họ sẽ bị ẩn. Người kiểm duyệt của ứng dụng này sẽ được thông báo để xem xét nội dung của họ.",
        "modal.block.title" to "Chặn người dùng này?",
        "modal.chatProfile.aboutSection" to "Giới thiệu", // SDK-only
        "modal.chatProfile.addMembers" to "Thêm thành viên",
        "modal.chatProfile.chatName" to "Tên cuộc trò chuyện", // SDK-only
        "modal.chatProfile.chatType" to "Loại cuộc trò chuyện",
        "modal.chatProfile.description" to "Mô tả",
        "modal.chatProfile.media" to "Ảnh và video",
        "modal.chatProfile.mediaEmpty" to "Chưa có ảnh hoặc video nào",
        "modal.chatProfile.memberCountPlural" to "{count} thành viên",
        "modal.chatProfile.memberCountSingular" to "{count} thành viên",
        "modal.chatProfile.memberListUnavailable" to "Danh sách thành viên không khả dụng",
        "modal.chatProfile.membersLabel" to "Thành viên: {count}",
        "modal.chatProfile.membersLoadingAll" to "Đang tải tất cả thành viên...",
        "modal.chatProfile.membersUnavailable" to "Danh sách thành viên không khả dụng",
        "modal.chatProfile.notifications" to "Thông báo", // SDK-only
        "modal.chatProfile.removeMember" to "Gỡ khỏi cuộc trò chuyện này?",
        "modal.chatProfile.removePhoto" to "Gỡ ảnh",
        "modal.chatProfile.searchMembers" to "Tìm thành viên", // SDK-only
        "modal.chatProfile.title" to "Thông tin cuộc trò chuyện",
        "modal.deleteChat.title" to "Xóa cuộc trò chuyện này?",
        "modal.deleteMessage.description" to "Bạn có chắc chắn muốn xóa tin nhắn này không?",
        "modal.deleteMessage.title" to "Xóa tin nhắn",
        "modal.filePreview.close" to "Đóng", // SDK-only
        "modal.filePreview.retry" to "Thử lại", // SDK-only
        "modal.filePreview.title" to "Xem trước tệp",
        "modal.leaveChat.description" to "Bạn có chắc chắn muốn rời khỏi cuộc trò chuyện này không?",
        "modal.leaveChat.descriptionNamed" to "Bạn có chắc chắn muốn rời khỏi {name} không?",
        "modal.leaveChat.title" to "Rời khỏi cuộc trò chuyện",
        "modal.newChat.chatTypePlaceholder" to "Chọn loại cuộc trò chuyện",
        "modal.newChat.createButton" to "Tạo cuộc trò chuyện mới",
        "modal.newChat.descriptionPlaceholder" to "Mô tả (tùy chọn)",
        "modal.newChat.nameTooShort" to "Tên cuộc trò chuyện phải có ít nhất 3 ký tự.",
        "modal.newChat.roomNamePlaceholder" to "Tên cuộc trò chuyện",
        "modal.newChat.selectUsersTitle" to "Chọn người dùng để thêm vào cuộc trò chuyện",
        "modal.newChat.title" to "Tạo cuộc trò chuyện mới",
        "modal.profile.about" to "Giới thiệu",
        "modal.profile.documents" to "Tài liệu",
        "modal.profile.language" to "Ngôn ngữ",
        "modal.profile.languageHint" to "Ngôn ngữ dùng cho giao diện và dịch tin nhắn", // SDK-only
        "modal.profile.media" to "Ảnh và video",
        "modal.profile.noDescription" to "Không có mô tả",
        "modal.profile.noFiles" to "Chưa có gì ở đây",
        "modal.profile.preferences" to "Tùy chọn", // SDK-only
        "modal.profile.title" to "Hồ sơ",
        "modal.report.chatTitle" to "Báo cáo cuộc trò chuyện",
        "modal.report.messageTitle" to "Báo cáo tin nhắn",
        "modal.report.otherDetails" to "Vui lòng nhập thông tin bổ sung liên quan đến báo cáo của bạn.",
        "modal.selectUsers.searchPlaceholder" to "Tìm người dùng...",
        "modal.selectUsers.title" to "Chọn người dùng (tối đa 20)",
        "notification.attachments" to "{count} tệp đính kèm", // SDK-only
        "notification.audio" to "Tin nhắn thoại", // SDK-only
        "notification.newMessage" to "Tin nhắn mới", // SDK-only
        "notification.saved" to "Đã lưu",
        "notification.senderFallback" to "Tin nhắn mới",
        "peer.suspended.badge" to "Bị tạm ngưng", // SDK-only
        "peer.suspended.notDelivered" to "Chưa gửi được: tài khoản này bị tạm ngưng", // SDK-only
        "peer.suspended.notice" to "Tài khoản này bị tạm ngưng. Bạn không thể nhắn tin hoặc gọi.", // SDK-only
        "permission.camera" to "Cần quyền truy cập camera để chụp ảnh và quay video.",
        "permission.deniedTitle" to "Quyền bị từ chối",
        "permission.gallery" to "Cần quyền truy cập thư viện để chọn ảnh và video.",
        "permission.microphone" to "Cần quyền truy cập micrô để ghi tin nhắn thoại.",
        "permission.photoLibrary" to "Cần quyền truy cập thư viện ảnh để chọn ảnh.",
        "permission.requiredTitle" to "Cần cấp quyền",
        "permission.saveFile" to "Cần quyền truy cập bộ nhớ để lưu tệp.",
        "permission.saveToGallery" to "Cần quyền truy cập bộ nhớ để lưu tệp vào thư viện.",
        "presence.offline" to "ngoại tuyến",
        "presence.online" to "trực tuyến",
        "presence.onlineCount" to "{count} trực tuyến",
        "preview.document" to "Tài liệu",
        "preview.documentHint" to "Không hiển thị được bản xem trước. Nhấn vào biểu tượng lưu ở trên để tải tệp xuống.",
        "preview.pdfFailed" to "Không tải được PDF:",
        "preview.unknownType" to "loại không xác định",
        "preview.unsupportedHint" to "Không thể xem trước định dạng tệp này tại đây. Nhấn vào biểu tượng lưu ở trên để tải tệp xuống.",
        "publicChats.empty" to "Không có cuộc trò chuyện công khai nào để hiển thị",
        "publicChats.emptyFilterMore" to "Không có kết quả khớp trong số các cuộc trò chuyện đã tải. Hiện thêm để tiếp tục tìm.",
        "publicChats.error" to "Không tải được các cuộc trò chuyện công khai.",
        "publicChats.filter" to "Lọc cuộc trò chuyện",
        "publicChats.join" to "Tham gia",
        "publicChats.loading" to "Đang tải cuộc trò chuyện...",
        "publicChats.open" to "Mở",
        "publicChats.title" to "Khám phá cuộc trò chuyện",
        "report.category.childAbuse" to "Xâm hại trẻ em",
        "report.category.illegalDrugs" to "Ma túy bất hợp pháp",
        "report.category.other" to "Khác",
        "report.category.personalDetails" to "Thông tin cá nhân",
        "report.category.pornography" to "Nội dung khiêu dâm",
        "report.category.spam" to "Nội dung rác",
        "report.category.violence" to "Bạo lực",
        "room.choose.hint" to "Chọn một cuộc trò chuyện để bắt đầu nhắn tin.",
        "room.choose.title" to "Bắt đầu trò chuyện",
        "room.created" to "Đã tạo phòng",
        "room.empty" to "Cuộc trò chuyện này đang trống",
        "room.empty.hint" to "Hãy là người đầu tiên bắt chuyện.",
        "roomList.title" to "Trò chuyện",
        "rooms.empty" to "Chưa có cuộc trò chuyện", // SDK-only
        "rooms.noResults" to "Không tìm thấy cuộc trò chuyện", // SDK-only
        "scheduledCall.action.cancel" to "Hủy cuộc gọi", // SDK-only
        "scheduledCall.action.edit" to "Chỉnh sửa", // SDK-only
        "scheduledCall.action.join" to "Tham gia", // SDK-only
        "scheduledCall.action.joinCall" to "Tham gia", // SDK-only
        "scheduledCall.action.schedule" to "Lên lịch cuộc gọi", // SDK-only
        "scheduledCall.calendar.add" to "Thêm vào lịch", // SDK-only
        "scheduledCall.calendar.google" to "Google Calendar", // SDK-only
        "scheduledCall.calendar.ics" to "Tệp .ics", // SDK-only
        "scheduledCall.calendar.outlook" to "Outlook", // SDK-only
        "scheduledCall.cancelConfirm.confirm" to "Hủy cuộc gọi", // SDK-only
        "scheduledCall.cancelConfirm.description" to "Mọi người trong cuộc trò chuyện sẽ thấy cuộc gọi đã bị hủy.", // SDK-only
        "scheduledCall.cancelConfirm.keep" to "Giữ cuộc gọi", // SDK-only
        "scheduledCall.cancelConfirm.title" to "Hủy cuộc gọi này?", // SDK-only
        "scheduledCall.default.title" to "Cuộc gọi", // SDK-only
        "scheduledCall.duration.hour" to "{n} giờ", // SDK-only
        "scheduledCall.duration.hourMin" to "{h} giờ {m} phút", // SDK-only
        "scheduledCall.duration.min" to "{n} phút", // SDK-only
        "scheduledCall.error.cancelled" to "Cuộc gọi này đã bị hủy", // SDK-only
        "scheduledCall.error.forbidden" to "Chỉ người đặt lịch hoặc chủ cuộc trò chuyện mới có thể thay đổi.", // SDK-only
        "scheduledCall.error.network" to "Không tải được cuộc gọi. Hãy thử lại.", // SDK-only
        "scheduledCall.error.notFound" to "Không tìm thấy cuộc gọi", // SDK-only
        "scheduledCall.error.notMember" to "Bạn không phải thành viên của cuộc trò chuyện này", // SDK-only
        "scheduledCall.form.date" to "Ngày", // SDK-only
        "scheduledCall.form.description" to "Mô tả (tùy chọn)", // SDK-only
        "scheduledCall.form.duration" to "Thời lượng", // SDK-only
        "scheduledCall.form.error.description" to "Mô tả quá dài.", // SDK-only
        "scheduledCall.form.error.duration" to "Chọn thời lượng từ 5 phút đến 8 giờ.", // SDK-only
        "scheduledCall.form.error.save" to "Không lưu được cuộc gọi", // SDK-only
        "scheduledCall.form.error.start" to "Chọn ngày và giờ hợp lệ.", // SDK-only
        "scheduledCall.form.error.startPast" to "Chọn một thời điểm trong tương lai", // SDK-only
        "scheduledCall.form.error.title" to "Tiêu đề quá dài.", // SDK-only
        "scheduledCall.form.submitCreate" to "Lên lịch", // SDK-only
        "scheduledCall.form.submitEdit" to "Lưu", // SDK-only
        "scheduledCall.form.time" to "Giờ", // SDK-only
        "scheduledCall.form.timezone" to "Múi giờ của bạn: {tz}", // SDK-only
        "scheduledCall.form.title" to "Tiêu đề", // SDK-only
        "scheduledCall.form.titleCreate" to "Lên lịch cuộc gọi", // SDK-only
        "scheduledCall.form.titleEdit" to "Chỉnh sửa cuộc gọi đã lên lịch", // SDK-only
        "scheduledCall.form.titlePlaceholder" to "Cuộc gọi", // SDK-only
        "scheduledCall.form.type" to "Loại", // SDK-only
        "scheduledCall.joinOpensAt" to "Bạn có thể tham gia từ {time}", // SDK-only
        "scheduledCall.kind.audio" to "Cuộc gọi thoại", // SDK-only
        "scheduledCall.kind.video" to "Cuộc gọi video", // SDK-only
        "scheduledCall.prejoin.busy" to "Đang có một cuộc gọi khác.", // SDK-only
        "scheduledCall.prejoin.cancelled" to "Cuộc gọi này đã bị hủy", // SDK-only
        "scheduledCall.prejoin.chat" to "Trong {chat}", // SDK-only
        "scheduledCall.prejoin.ended" to "Cuộc gọi này đã kết thúc.", // SDK-only
        "scheduledCall.prejoin.hint" to "Cuộc gọi chỉ bắt đầu khi bạn nhấn Tham gia.", // SDK-only
        "scheduledCall.prejoin.notOpen" to "Bạn có thể tham gia từ {time}", // SDK-only
        "scheduledCall.prejoin.title" to "Cuộc gọi đã lên lịch", // SDK-only
        "scheduledCall.prejoin.unavailable" to "Không thể gọi trong cuộc trò chuyện này.", // SDK-only
        "scheduledCall.status.cancelled" to "Đã hủy", // SDK-only
        "scheduledCall.status.ended" to "Đã kết thúc", // SDK-only
        "scheduledCall.status.open" to "Đang diễn ra", // SDK-only
        "scheduledCall.status.updated" to "Đã cập nhật", // SDK-only
        "scheduledCall.toast.cancelFailed" to "Không hủy được cuộc gọi", // SDK-only
        "scheduledCall.toast.cancelled" to "Đã hủy cuộc gọi", // SDK-only
        "scheduledCall.toast.scheduled" to "Đã lên lịch cuộc gọi", // SDK-only
        "scheduledCall.toast.updated" to "Đã cập nhật cuộc gọi", // SDK-only
        "search.clear" to "Xóa tìm kiếm",
        "search.members" to "Tìm thành viên",
        "search.messages.archivedNote" to "Tin nhắn này cũ hơn phần lịch sử có trong cuộc trò chuyện nên không thể hiển thị tại vị trí của nó.",
        "search.messages.archivedTitle" to "Tin nhắn cũ hơn",
        "search.messages.chat" to "Cuộc trò chuyện",
        "search.messages.count" to "Tìm thấy {count}",
        "search.messages.dateOrder" to "Ngày bắt đầu sau ngày kết thúc.",
        "search.messages.empty" to "Không tìm thấy tin nhắn nào",
        "search.messages.error" to "Tìm kiếm không thành công.",
        "search.messages.filterClear" to "Bỏ bộ lọc",
        "search.messages.filterClearAll" to "Xóa bộ lọc",
        "search.messages.filterSender" to "Người gửi",
        "search.messages.filterSenderPlaceholder" to "Tên người gửi",
        "search.messages.filterSince" to "Từ ngày",
        "search.messages.filterUntil" to "Đến ngày",
        "search.messages.filters" to "Bộ lọc",
        "search.messages.hint" to "Nhập để tìm trong lịch sử trò chuyện",
        "search.messages.loadMore" to "Hiện thêm",
        "search.messages.notFound" to "Tin nhắn đó quá cũ nên không tải được.",
        "search.messages.placeholderAll" to "Tìm trong tất cả cuộc trò chuyện",
        "search.messages.placeholderChat" to "Tìm trong cuộc trò chuyện này",
        "search.messages.retry" to "Thử lại",
        "search.messages.scope" to "Phạm vi tìm kiếm",
        "search.messages.scopeAll" to "Tất cả cuộc trò chuyện",
        "search.messages.scopeChat" to "Cuộc trò chuyện này",
        "search.messages.searching" to "Đang tìm...",
        "search.messages.someone" to "Ai đó",
        "search.messages.title" to "Tìm tin nhắn",
        "search.messages.tooShort" to "Nhập ít nhất {count} ký tự",
        "search.messages.you" to "Bạn",
        "search.noResults" to "Không tìm thấy ai",
        "search.placeholder" to "Tìm kiếm...",
        "session.expiredBody" to "Phiên đăng nhập của bạn không còn hiệu lực. Hãy đăng nhập lại để tiếp tục.",
        "session.expiredTitle" to "Phiên đã hết hạn",
        "settings.appearance.dark" to "Tối",
        "settings.appearance.light" to "Sáng",
        "settings.appearance.system" to "Theo hệ thống",
        "settings.appearance.title" to "Giao diện",
        "settings.blockedUsers.description" to "Người dùng bị bạn chặn không thể gửi tin nhắn cho bạn hoặc thấy khi bạn trực tuyến.",
        "settings.blockedUsers.emptyState" to "Bạn chưa chặn ai.",
        "settings.blockedUsers.hint" to "Người dùng bị chặn không thể liên hệ với bạn trong cuộc trò chuyện riêng, và tin nhắn của họ trong nhóm sẽ bị ẩn.",
        "settings.blockedUsers.label" to "Người dùng bị chặn",
        "settings.blockedUsers.loadFailed" to "Không tải được danh sách người dùng bị chặn.",
        "settings.blockedUsers.title" to "Người dùng bị chặn",
        "settings.documentShares.currentShares" to "Liên kết chia sẻ tài liệu hiện có",
        "settings.documentShares.description" to "Dưới đây là các liên kết chia sẻ tài liệu đang hoạt động của bạn. Bạn có thể chia sẻ hoặc xóa chúng.",
        "settings.documentShares.emptyState" to "Chưa có liên kết chia sẻ nào. Bạn có thể thêm bằng cách nhấn nút \"Thêm liên kết chia sẻ\"",
        "settings.documentShares.title" to "Liên kết chia sẻ tài liệu",
        "settings.export.failed" to "Không tải được dữ liệu của bạn xuống. Vui lòng thử lại sau.", // SDK-only
        "settings.export.saved" to "Dữ liệu của bạn đã được lưu.", // SDK-only
        "settings.language.app" to "Ngôn ngữ ứng dụng",
        "settings.language.appHint" to "Ngôn ngữ của giao diện.",
        "settings.language.appTitle" to "Ngôn ngữ ứng dụng", // SDK-only
        "settings.language.chat" to "Ngôn ngữ trò chuyện",
        "settings.language.chatHint" to "Tin nhắn được dịch sang ngôn ngữ này.",
        "settings.language.chatTitle" to "Ngôn ngữ trò chuyện", // SDK-only
        "settings.logout.confirmMessage" to "Bạn sẽ cần đăng nhập lại để dùng trò chuyện trên thiết bị này.", // SDK-only
        "settings.logout.confirmTitle" to "Bạn có chắc chắn muốn đăng xuất không?", // SDK-only
        "settings.manageData.deleteConfirmDescription" to "Thao tác này xóa vĩnh viễn tài khoản và dữ liệu của bạn. Không thể hoàn tác.", // SDK-only
        "settings.manageData.deleteConfirmMessage" to "Thao tác này xóa vĩnh viễn tài khoản và dữ liệu của bạn. Không thể hoàn tác.",
        "settings.manageData.deleteConfirmTitle" to "Xóa tài khoản của bạn?",
        "settings.manageData.deleteDescription" to "Chỉ dùng mục này nếu bạn muốn xóa vĩnh viễn tài khoản và dữ liệu của mình khỏi hệ thống của chúng tôi.",
        "settings.manageData.deleteDisclosure" to "Do bản chất không thể thay đổi của công nghệ sổ cái phân tán, các nút mạng do cộng đồng vận hành có thể vẫn lưu các giao dịch trước đây do tài khoản của bạn tạo ra. Tuy nhiên, thông tin nhận dạng cá nhân như tên, email, kho lưu trữ khóa-giá trị, v.v. sẽ bị xóa. Mọi tài sản số của bạn sẽ bị mất.",
        "settings.manageData.deleteFailed" to "Không xóa được tài khoản của bạn. Vui lòng thử lại sau.",
        "settings.manageData.deleteLabel" to "Xóa tài khoản của bạn",
        "settings.manageData.deleting" to "Đang xóa...", // SDK-only
        "settings.manageData.downloadDescription" to "Dữ liệu thuộc về bạn. Nhấn nút bên dưới để tải xuống một bản sao dữ liệu của bạn",
        "settings.manageData.downloadFailed" to "Không tải được dữ liệu của bạn xuống. Vui lòng thử lại sau.",
        "settings.manageData.downloadLabel" to "Tải dữ liệu của bạn xuống",
        "settings.manageData.rowHint" to "Tải bản sao dữ liệu hoặc xóa tài khoản", // SDK-only
        "settings.manageData.section.export" to "Dữ liệu của bạn", // SDK-only
        "settings.manageData.title" to "Quản lý dữ liệu",
        "settings.menu.title" to "Cài đặt",
        "settings.notifications.push" to "Thông báo đẩy",
        "settings.notifications.pushHint" to "Tin nhắn và cuộc gọi mới sẽ đánh thức thiết bị này ngay cả khi ứng dụng đã đóng.",
        "settings.notifications.pushHintNoCalls" to "Tin nhắn mới sẽ đánh thức thiết bị này ngay cả khi ứng dụng đã đóng.",
        "settings.notifications.title" to "Thông báo",
        "settings.password.again" to "Nhập lại mật khẩu mới",
        "settings.password.changed" to "Đã đổi mật khẩu",
        "settings.password.confirm" to "Nhập lại mật khẩu mới", // SDK-only
        "settings.password.current" to "Mật khẩu hiện tại",
        "settings.password.failed" to "Không đổi được mật khẩu",
        "settings.password.hint" to "Hãy dùng mật khẩu mới trong lần đăng nhập tiếp theo.",
        "settings.password.mismatch" to "Mật khẩu không khớp",
        "settings.password.new" to "Mật khẩu mới",
        "settings.password.sameAsCurrent" to "Phải khác mật khẩu hiện tại",
        "settings.password.saved" to "Đã đổi mật khẩu", // SDK-only
        "settings.password.submit" to "Đổi mật khẩu",
        "settings.password.title" to "Đổi mật khẩu",
        "settings.password.tooShort" to "Ít nhất {min} ký tự",
        "settings.password.wrongCurrent" to "Mật khẩu hiện tại không đúng",
        "settings.profileShares.currentShares" to "Liên kết chia sẻ hồ sơ hiện có",
        "settings.profileShares.description" to "Dưới đây là các liên kết chia sẻ hồ sơ đang hoạt động của bạn. Bạn có thể chia sẻ hoặc xóa chúng.",
        "settings.profileShares.title" to "Liên kết chia sẻ hồ sơ",
        "settings.referrals.enterReferralCode" to "Hoặc nhập mã giới thiệu của bạn để nhận xu",
        "settings.referrals.giftPart1" to "Tặng bạn bè 25",
        "settings.referrals.giftPart2" to "và nhận 25",
        "settings.referrals.giftPart3" to "Gửi lời mời cho bạn bè kèm mã mời cá nhân của bạn.",
        "settings.referrals.title" to "Giới thiệu bạn bè",
        "settings.referrals.yourCode" to "Mã mời của bạn",
        "settings.shares.listOfShares" to "Danh sách liên kết chia sẻ",
        "settings.visibility.documentsLabel" to "Chế độ hiển thị tài liệu",
        "settings.visibility.full" to "Toàn bộ (mặc định)",
        "settings.visibility.fullDescription" to "Hiển thị tất cả tài liệu cho những người xem được hồ sơ của bạn.",
        "settings.visibility.individual" to "Từng tài liệu",
        "settings.visibility.individualDescription" to "Bạn cần chia sẻ riêng từng tài liệu thì người khác mới xem được.",
        "settings.visibility.open" to "Mở (mặc định)",
        "settings.visibility.openDescription" to "Bất kỳ ai mở liên kết hồ sơ hoặc mã QR của bạn đều có thể xem hồ sơ.",
        "settings.visibility.profileLabel" to "Chế độ hiển thị hồ sơ",
        "settings.visibility.restricted" to "Hạn chế",
        "settings.visibility.restrictedDescription" to "Chỉ người dùng được bạn cho phép hoặc có liên kết bảo mật tạm thời mới xem được hồ sơ của bạn.",
        "settings.visibility.title" to "Chế độ hiển thị",
        "sort.name" to "Tên",
        "sort.surname" to "Họ",
        "status.banned" to "bị cấm",
        "status.connecting" to "Đang kết nối…",
        "status.noInternet" to "Không có kết nối internet",
        "tabs.chats" to "Trò chuyện", // SDK-only
        "thread.alsoSendTo" to "Đồng thời gửi đến",
        "thread.title" to "Chuỗi tin nhắn",
        "toast.blockFailed" to "Không chặn được người dùng này.",
        "toast.blockedSuccess" to "Đã chặn người dùng. Bạn có thể bỏ chặn trong Cài đặt → Người dùng bị chặn.",
        "toast.chatDeletedSuccess" to "Đã xóa cuộc trò chuyện",
        "toast.chatInfoUpdated" to "Đã cập nhật thông tin trò chuyện.", // SDK-only
        "toast.copied" to "Đã sao chép vào bộ nhớ tạm!",
        "toast.copyFailed" to "Không sao chép được",
        "toast.couldNotOpenPrivateChat" to "Không mở được cuộc trò chuyện riêng mới",
        "toast.couldNotResolveRecipient" to "Không xác định được người nhận",
        "toast.error" to "Lỗi",
        "toast.failedToAddUser" to "Không thêm được người dùng.",
        "toast.failedToCreateCall" to "Không tạo được cuộc gọi",
        "toast.failedToCreatePrivateChat" to "Không tạo được cuộc trò chuyện riêng",
        "toast.failedToCreateRoom" to "Không tạo được phòng",
        "toast.failedToDeleteChat" to "Không xóa được cuộc trò chuyện",
        "toast.failedToDeleteUser" to "Không xóa được người dùng.",
        "toast.failedToUpdateChat" to "Không thể cập nhật thông tin trò chuyện. Hãy thử lại.", // SDK-only
        "toast.failedToUploadImage" to "Không tải được ảnh lên",
        "toast.invalidCredentials" to "Thông tin đăng nhập không hợp lệ",
        "toast.leaveFailed" to "Không rời khỏi được cuộc trò chuyện này",
        "toast.loginErrorMessage" to "Đã xảy ra lỗi khi đăng nhập",
        "toast.loginErrorTitle" to "Lỗi đăng nhập",
        "toast.loginFailedTitle" to "Đăng nhập không thành công",
        "toast.loginSuccessfulTitle" to "Đăng nhập thành công",
        "toast.muteFailed" to "Không cập nhật được thông báo của cuộc trò chuyện này",
        "toast.reportAlreadySent" to "Bạn đã báo cáo cuộc trò chuyện này rồi. Người kiểm duyệt của chúng tôi sẽ xem xét.",
        "toast.reportFailed" to "Không gửi được báo cáo. Vui lòng thử lại.",
        "toast.reportSent" to "Đã gửi báo cáo. Cảm ơn bạn.",
        "toast.roomCreatedSuccess" to "Đã tạo phòng!",
        "toast.roomCreating" to "Đang tạo phòng...",
        "toast.roomCreationTitle" to "Tạo phòng",
        "toast.roomImageUpdated" to "Đã cập nhật ảnh phòng",
        "toast.saveFailed" to "Không lưu được tệp.",
        "toast.saveFailedNamed" to "Không lưu được tệp: {name}",
        "toast.saveSuccessful" to "Đã lưu",
        "toast.success" to "Thành công!",
        "toast.successTitle" to "Thành công",
        "toast.unblockFailed" to "Không bỏ chặn được người dùng này.",
        "toast.userAddedToRoom" to "Đã thêm {userName} vào phòng.",
        "toast.userRemovedFromRoom" to "Đã gỡ {userId} khỏi phòng.",
        "toast.usersAddedSuccess" to "Đã thêm người dùng!",
        "toast.welcomeBack" to "Chào mừng bạn trở lại!",
        "translation.enableToggleDisclaimer" to "Nếu trước đó chưa bật dịch, chỉ những tin nhắn mới gửi từ bây giờ mới được dịch.",
        "translation.enableToggleLabel" to "Dịch tin nhắn của tôi",
        "translation.failed" to "Không dịch được",
        "translation.machineNotice" to "Bản dịch máy · có thể có lỗi",
        "translation.modeAuto" to "Tự động",
        "translation.modeLabel" to "Hiển thị bản dịch",
        "translation.modeManual" to "Thủ công",
        "translation.translating" to "Đang dịch…",
        "ts.age.cancel" to "Hủy", // SDK-only
        "ts.age.confirm" to "Xác nhận", // SDK-only
        "ts.age.dateOfBirth" to "Ngày sinh", // SDK-only
        "ts.age.description" to "Một số nội dung chỉ dành cho người lớn. Nhập ngày sinh để tiếp tục. Chỉ năm sinh được lưu.", // SDK-only
        "ts.age.error" to "Không thể lưu ngày sinh. Hãy thử lại.", // SDK-only
        "ts.age.invalid" to "Nhập ngày sinh hợp lệ.", // SDK-only
        "ts.age.locked" to "Tuổi của bạn đã được đặt và không thể đổi tại đây. Hãy liên hệ quản trị viên.", // SDK-only
        "ts.age.title" to "Xác nhận tuổi của bạn", // SDK-only
        "ts.media.removed" to "Đã bị người kiểm duyệt gỡ", // SDK-only
        "ts.message.blurred" to "Đã ẩn: có thể gây khó chịu. Nhấn để xem", // SDK-only
        "ts.message.blurredPersonal" to "Đã ẩn: có thể chứa thông tin cá nhân hoặc sức khỏe. Nhấn để xem", // SDK-only
        "ts.message.blurredPersonalShort" to "Đã ẩn: có thể chứa thông tin cá nhân hoặc sức khỏe", // SDK-only
        "ts.message.blurredShort" to "Đã ẩn: có thể gây khó chịu", // SDK-only
        "ts.message.hidden" to "Tin nhắn đã bị người kiểm duyệt ẩn", // SDK-only
        "ts.sensitive.checking" to "Đang kiểm tra...", // SDK-only
        "ts.sensitive.hide" to "Ẩn", // SDK-only
        "ts.sensitive.overlay" to "Nội dung nhạy cảm. Nhấn để xem", // SDK-only
        "ts.sensitive.unavailable" to "Nội dung này không khả dụng cho tài khoản của bạn.", // SDK-only
        "ts.upload.blocked" to "Không thể gửi tệp này vì có thể chứa nội dung phản cảm.", // SDK-only
        "ts.upload.blockedTitle" to "Chưa gửi được tệp", // SDK-only
        "user.suspendedAccount" to "Tài khoản bị tạm ngưng", // SDK-only
        "user.unknown" to "Người dùng không xác định",
        "validation.invalidEmail" to "Định dạng email không hợp lệ",
        "validation.passwordTooShort" to "Mật khẩu phải có ít nhất 6 ký tự",
        "validation.wrongCredentials" to "Bạn đã nhập sai thông tin. Hãy thử lại",
        "video.cantPlay" to "Không phát được video này",
        "video.cantPlayHint" to "Nhấn vào biểu tượng lưu ở trên để tải video xuống.",
    )
}
