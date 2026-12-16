// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.x.settings

import app.reseam.patch.settings.Choice
import app.reseam.patch.settings.SettingsGroup
import app.reseam.patch.settings.TakesEffect
import app.reseam.patch.settings.Vector
import app.reseam.patch.settings.action
import app.reseam.patch.settings.choice
import app.reseam.patch.settings.folder
import app.reseam.patch.settings.text
import app.reseam.patch.settings.toggle

object XSettings : SettingsGroup(XStrings) {
    val defaultToFollowing by toggle(default = false, icon = Vector.lucide("users"))
    val disableHomeTabSwipe by toggle(default = false, icon = Vector.lucide("move-horizontal"))
    val hideForYouTab by toggle(default = false, icon = Vector.lucide("list-x"))
    val hideFollowingTab by toggle(default = false, icon = Vector.lucide("list-minus"))
    val hideAddTab by toggle(default = false, icon = Vector.lucide("plus"))
    val hideHomeTabsBar by toggle(default = false, icon = Vector.lucide("panel-top-close"))
    val reopenPinnedTab by toggle(default = false, icon = Vector.lucide("pin"))
    val lastPinnedTab by text(default = "")
    val forYouTopics by action(icon = Vector.lucide("list-checks"))
    val knownForYouTopics by text(default = "")
    val chosenForYouTopics by text(default = "")
    val hidePromotionPrompts by toggle(default = true, icon = Vector.lucide("rocket"))
    val hideAds by toggle(default = true, icon = Vector.lucide("megaphone-off"))
    val hidePremiumUpsells by toggle(default = true, icon = Vector.lucide("gem"))
    val hideAppOpenPaywall by toggle(default = true, icon = Vector.lucide("lock"))
    val unlockPremium by toggle(default = true, icon = Vector.lucide("badge-check"))
    val downloadAnyVideo by toggle(default = true, icon = Vector.lucide("download"))
    val downloadWithoutWatermark by toggle(default = true, icon = Vector.lucide("droplet-off"))
    val downloadFolder by
        folder(
            default = "X",
            icon = Vector.lucide("folder-open"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val downloadFileName by
        text(
            default = "{username}_{post_id}_{n}",
            icon = Vector.lucide("file-pen"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val saveAllMedia by
        toggle(
            default = true,
            icon = Vector.lucide("images"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val downloadButton by toggle(default = true, icon = Vector.lucide("download"))
    val showSensitiveMedia by toggle(default = false, icon = Vector.lucide("eye"))

    val hideGrokTab by toggle(default = true, icon = Vector.lucide("bot-off"))
    val hideGrokPostButton by toggle(default = true, icon = Vector.lucide("sparkles"))
    val hideGrokDrawerEntry by toggle(default = true, icon = Vector.lucide("panel-left"))
    val hideGrokPrompts by toggle(default = true, icon = Vector.lucide("message-square-dashed"))
    val hideGrokImageTools by toggle(default = true, icon = Vector.lucide("image-off"))
    val hideGrokComposer by toggle(default = true, icon = Vector.lucide("pen-off"))
    val hideGrokTextSelection by toggle(default = true, icon = Vector.lucide("text-cursor"))
    val hideLiveBar by toggle(default = true, icon = Vector.lucide("radio"))
    val hideLiveAvatarRings by toggle(default = false, icon = Vector.lucide("circle-dot"))
    val hideRecommendations by toggle(default = false, icon = Vector.lucide("user-plus"))
    val hideVideosForYou by toggle(default = false, icon = Vector.lucide("video-off"))
    val hideDiscoverMore by toggle(default = false, icon = Vector.lucide("messages-square"))
    val hideSensitivePosts by toggle(default = false, icon = Vector.lucide("eye-off"))
    val hiddenKeywords by
        text(
            default = "",
            multiline = true,
            icon = Vector.lucide("funnel"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val hidePremiumPosts by
        toggle(
            default = false,
            icon = Vector.lucide("badge-check"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val hideBusinessPosts by
        toggle(
            default = false,
            icon = Vector.lucide("building"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val hideGovernmentPosts by
        toggle(
            default = false,
            icon = Vector.lucide("landmark"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val verifiedAccountsToKeep by
        text(
            default = "",
            multiline = true,
            icon = Vector.lucide("user-check"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val hideDeclaredAiPosts by
        toggle(
            default = false,
            icon = Vector.lucide("tag"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val hideDetectedAiPosts by
        toggle(
            default = false,
            icon = Vector.lucide("scan-eye"),
            takesEffect = TakesEffect.IMMEDIATELY,
        )
    val phoneLayout by toggle(default = false, icon = Vector.lucide("smartphone"))
    val disableVideoScrolling by toggle(default = false, icon = Vector.lucide("gallery-vertical"))
    val glassNavigationBar by toggle(default = false, icon = Vector.lucide("panel-bottom"))
    val hideNavigationBarOnScroll by toggle(default = false, icon = Vector.lucide("panel-bottom-close"))
    val hideMediaMenuPost by toggle(default = false, icon = Vector.lucide("square-pen"))
    val hideMediaMenuOfflineVideos by toggle(default = false, icon = Vector.lucide("cloud-off"))
    val hideMediaMenuGrok by toggle(default = false, icon = Vector.lucide("sparkles"))
    val showWithheldPosts by toggle(default = false, icon = Vector.lucide("eye"))
    val showPollResults by toggle(default = false, icon = Vector.lucide("chart-bar"))
    val hideViewCounts by toggle(default = false, icon = Vector.lucide("chart-no-axes-column"))
    val hideReplyCounts by toggle(default = false, icon = Vector.lucide("message-circle"))
    val hideRepostCounts by toggle(default = false, icon = Vector.lucide("repeat-2"))
    val hideLikeCounts by toggle(default = false, icon = Vector.lucide("heart"))
    val hideBookmarkCounts by toggle(default = false, icon = Vector.lucide("bookmark"))
    val hideNewPostsBanner by toggle(default = false, icon = Vector.lucide("arrow-up-to-line"))
    val disableAutoRefresh by toggle(default = false, icon = Vector.lucide("refresh-cw-off"))
    val restoreTimelinePosition by toggle(default = false, icon = Vector.lucide("bookmark-check"))
    val hideComposeButton by toggle(default = false, icon = Vector.lucide("square-plus"))
    val hidePostDividers by toggle(default = false, icon = Vector.lucide("separator-horizontal"))
    val hideReplyBar by toggle(default = false, icon = Vector.lucide("message-square-off"))
    val hideAuthorActions by toggle(default = false, icon = Vector.lucide("user-minus"))
    val hideReplyButton by toggle(default = false, icon = Vector.lucide("message-circle"))
    val hideRepostButton by toggle(default = false, icon = Vector.lucide("repeat-2"))
    val hideLikeButton by toggle(default = false, icon = Vector.lucide("heart"))
    val hideDislikeButton by toggle(default = false, icon = Vector.lucide("thumbs-down"))
    val hideBookmarkButton by toggle(default = false, icon = Vector.lucide("bookmark"))
    val hideShareButton by toggle(default = false, icon = Vector.lucide("share-2"))
    val hideMenuNotInterested by toggle(default = false, icon = Vector.lucide("face-slightly-frowning"))
    val hideMenuFollow by toggle(default = false, icon = Vector.lucide("user-plus"))
    val hideMenuLists by toggle(default = false, icon = Vector.lucide("list"))
    val hideMenuMute by toggle(default = false, icon = Vector.lucide("volume-x"))
    val hideMenuMuteConversation by toggle(default = false, icon = Vector.lucide("bell-off"))
    val hideMenuLeaveConversation by toggle(default = false, icon = Vector.lucide("log-out"))
    val hideMenuBlock by toggle(default = false, icon = Vector.lucide("ban"))
    val hideMenuReport by toggle(default = false, icon = Vector.lucide("flag"))
    val hideMenuInteractions by toggle(default = false, icon = Vector.lucide("chart-bar"))
    val hideMenuHiddenReplies by toggle(default = false, icon = Vector.lucide("message-circle-off"))
    val hideMenuCommunityNote by toggle(default = false, icon = Vector.lucide("notebook-pen"))
    val hideMenuGrok by toggle(default = false, icon = Vector.lucide("sparkles"))
    val hideMenuPin by toggle(default = false, icon = Vector.lucide("pin"))
    val hideMenuHighlight by toggle(default = false, icon = Vector.lucide("star"))
    val hideMenuReplyControl by toggle(default = false, icon = Vector.lucide("messages-square"))
    val hideMenuDisclosure by toggle(default = false, icon = Vector.lucide("tag"))
    val hideMenuBoost by toggle(default = false, icon = Vector.lucide("rocket"))
    val hideMenuEdit by toggle(default = false, icon = Vector.lucide("pencil"))
    val hideMenuDelete by toggle(default = false, icon = Vector.lucide("trash"))
    val hideDrawerPremium by toggle(default = false, icon = Vector.lucide("crown"))
    val hideDrawerMoney by toggle(default = false, icon = Vector.lucide("wallet"))
    val hideDrawerCommunities by toggle(default = false, icon = Vector.lucide("users-round"))
    val hideDrawerSports by toggle(default = false, icon = Vector.lucide("trophy"))
    val hideDrawerBookmarks by toggle(default = false, icon = Vector.lucide("bookmark"))
    val hideDrawerCommunityNotes by toggle(default = false, icon = Vector.lucide("notebook-pen"))
    val hideDrawerOffline by toggle(default = false, icon = Vector.lucide("hard-drive-download"))
    val hideDrawerLists by toggle(default = false, icon = Vector.lucide("list"))
    val hideDrawerBoost by toggle(default = false, icon = Vector.lucide("rocket"))
    val hideDrawerSpaces by toggle(default = false, icon = Vector.lucide("mic"))
    val hideDrawerMonetization by toggle(default = false, icon = Vector.lucide("badge-dollar-sign"))
    val hideDrawerCreatorStudio by toggle(default = false, icon = Vector.lucide("clapperboard"))
    val hideDrawerAnalytics by toggle(default = false, icon = Vector.lucide("chart-line"))
    val hideDrawerHelpCenter by toggle(default = false, icon = Vector.lucide("circle-question-mark"))
    val hideDrawerFeedback by toggle(default = false, icon = Vector.lucide("message-square-warning"))
    val hideRepliesTab by toggle(default = false, icon = Vector.lucide("message-circle-off"))
    val hideHighlightsTab by toggle(default = false, icon = Vector.lucide("star-off"))
    val hideArticlesTab by toggle(default = false, icon = Vector.lucide("newspaper"))
    val hideMediaTab by toggle(default = false, icon = Vector.lucide("image-off"))
    val hideRepostsTab by toggle(default = false, icon = Vector.lucide("repeat-2"))
    val hideAffiliatesTab by toggle(default = false, icon = Vector.lucide("building"))
    val hideSubscriptionsTab by toggle(default = false, icon = Vector.lucide("hand-coins"))
    val hideExtraFollowerTabs by toggle(default = false, icon = Vector.lucide("users"))
    val hideLikesTab by toggle(default = false, icon = Vector.lucide("heart-off"))
    val hideGrokStories by toggle(default = false, icon = Vector.lucide("sparkles"))
    val hideExploreTrends by toggle(default = false, icon = Vector.lucide("trending-up"))
    val hideExplorePosts by toggle(default = false, icon = Vector.lucide("layout-list"))
    val hideTrendingTab by toggle(default = false, icon = Vector.lucide("flame"))
    val hideNewsTab by toggle(default = false, icon = Vector.lucide("newspaper"))
    val hideSportsTab by toggle(default = false, icon = Vector.lucide("trophy"))
    val hideEntertainmentTab by toggle(default = false, icon = Vector.lucide("popcorn"))
    val hideNotificationPrompts by toggle(default = true, icon = Vector.lucide("bell-off"))
    val blockInstalledAppsScan by toggle(default = true, icon = Vector.lucide("scan-search"))
    val disableAdTracking by toggle(default = true, icon = Vector.lucide("eye-off"))
    val featureSwitches by action(icon = Vector.lucide("flask-conical"))
    val featureSwitchOverrides by text(default = "", multiline = true)
    val bookmarkFolders by toggle(default = false, icon = Vector.lucide("bookmark"))
    val openBookmarkFolders by action(icon = Vector.lucide("folder"))
    val savedBookmarkFolders by text(default = "")
    val showPostData by toggle(default = false, icon = Vector.lucide("braces"))
    val keepCrashLog by toggle(default = false, icon = Vector.lucide("bug"))
    val saveCrashLog by action(icon = Vector.lucide("file-down"))
    val logServerErrors by toggle(default = false, icon = Vector.lucide("server-crash"))
    val copyServerErrors by action(icon = Vector.lucide("copy"))
    val canonicalLinks by toggle(default = true, icon = Vector.lucide("link"))
    val customUrlHandling by toggle(default = true, icon = Vector.lucide("external-link"))
    val openPostLinks by toggle(default = true, icon = Vector.lucide("message-square-share"))
    val removeShareTracking by toggle(default = true, icon = Vector.lucide("link-2-off"))
    val permanentLinks by toggle(default = false, icon = Vector.lucide("pin"))
    val showImportOnLaunch by toggle(default = true, icon = Vector.lucide("download"))
    val showImportOnAddAccount by toggle(default = true, icon = Vector.lucide("user-plus"))
    val exportLogin by action(icon = Vector.lucide("copy"))

    val shareLinkProvider by
        choice(
            default = "off",
            choices =
                listOf(
                    Choice("fixvx.com", XStrings.shareLinkProviderFixvxCom),
                    Choice("fxtwitter.com", XStrings.shareLinkProviderFxtwitterCom),
                    Choice("vxtwitter.com", XStrings.shareLinkProviderVxtwitterCom),
                    Choice("fixupx.com", XStrings.shareLinkProviderFixupxCom),
                    Choice("off", XStrings.shareLinkProviderOff),
                ),
            icon = Vector.lucide("share-2"),
        )

    val doubleTapSeek by
        choice(
            default = "10",
            choices =
                listOf(
                    Choice("3", XStrings.doubleTapSeek3),
                    Choice("5", XStrings.doubleTapSeek5),
                    Choice("10", XStrings.doubleTapSeek10),
                    Choice("15", XStrings.doubleTapSeek15),
                    Choice("30", XStrings.doubleTapSeek30),
                ),
            icon = Vector.lucide("fast-forward"),
        )

    val topicSnoozeLength by
        choice(
            default = "1440",
            choices =
                listOf(
                    Choice("1440", XStrings.topicSnoozeLengthDay),
                    Choice("10080", XStrings.topicSnoozeLengthWeek),
                    Choice("43200", XStrings.topicSnoozeLengthMonth),
                    Choice("525600", XStrings.topicSnoozeLengthYear),
                ),
            icon = Vector.lucide("alarm-clock-off"),
        )

    val postTranslator by
        choice(
            default = "grok",
            choices =
                listOf(
                    Choice("none", XStrings.postTranslatorNone),
                    Choice("grok", XStrings.postTranslatorGrok),
                    Choice("reseam", XStrings.postTranslatorReseam),
                    Choice("google", XStrings.postTranslatorGoogle),
                ),
            icon = Vector.lucide("languages"),
        )

    val darkTheme by
        choice(
            default = "lights_out",
            choices =
                listOf(
                    Choice("lights_out", XStrings.darkThemeLightsOut),
                    Choice("dim", XStrings.darkThemeDim),
                ),
            icon = Vector.lucide("moon"),
        )

    val accentColor by
        choice(
            default = "x",
            choices =
                listOf(
                    Choice("x", XStrings.accentColorX),
                    Choice("material_you", XStrings.accentColorMaterialYou),
                    Choice("custom", XStrings.accentColorCustom),
                ),
            icon = Vector.lucide("palette"),
        )

    val customAccentColor by text(default = "#1D9BF0", icon = Vector.lucide("pipette"))
    val twitterBranding by toggle(default = false, icon = Vector.lucide("bird"))
    val disableBlur by toggle(default = false, icon = Vector.lucide("blend"))

    val defaultReplySort by
        choice(
            default = "off",
            choices =
                listOf(
                    Choice("off", XStrings.defaultReplySortOff),
                    Choice("relevance", XStrings.defaultReplySortRelevance),
                    Choice("recency", XStrings.defaultReplySortRecency),
                    Choice("likes", XStrings.defaultReplySortLikes),
                ),
            icon = Vector.lucide("arrow-down-up"),
        )
    val rememberReplySort by toggle(default = false, icon = Vector.lucide("pin"))

    val combineMediaTab by toggle(default = true, icon = Vector.lucide("images"))

    val expandProfileVideos by toggle(default = true, icon = Vector.lucide("maximize-2"))

    val hideMediaReplies by
        choice(
            default = "others",
            choices =
                listOf(
                    Choice("others", XStrings.hideMediaRepliesOthers),
                    Choice("all", XStrings.hideMediaRepliesAll),
                    Choice("off", XStrings.hideMediaRepliesOff),
                ),
            icon = Vector.lucide("message-circle-off"),
        )
    val accountsWithMediaReplies by text(default = "")

    val defaultMediaTab by
        choice(
            default = "off",
            choices =
                listOf(
                    Choice("photos", XStrings.defaultMediaTabPhotos),
                    Choice("videos", XStrings.defaultMediaTabVideos),
                    Choice("off", XStrings.defaultMediaTabOff),
                ),
            icon = Vector.lucide("images"),
        )

    val defaultProfileSort by
        choice(
            default = "off",
            choices =
                listOf(
                    Choice("off", XStrings.defaultProfileSortOff),
                    Choice("latest", XStrings.defaultProfileSortLatest),
                    Choice("popular", XStrings.defaultProfileSortPopular),
                ),
            icon = Vector.lucide("arrow-down-up"),
        )

    val firstTab by choice(default = "home", choices = navigationTabs, icon = Vector.lucide("panel-bottom"))
    val secondTab by choice(default = "explore", choices = navigationTabs, icon = Vector.lucide("panel-bottom"))
    val thirdTab by choice(default = "grok", choices = navigationTabs, icon = Vector.lucide("panel-bottom"))
    val fourthTab by choice(default = "notifications", choices = navigationTabs, icon = Vector.lucide("panel-bottom"))
    val fifthTab by choice(default = "dm", choices = navigationTabs, icon = Vector.lucide("panel-bottom"))
}

private val navigationTabs =
    listOf(
        Choice("home", XStrings.navigationTabHome),
        Choice("explore", XStrings.navigationTabExplore),
        Choice("grok", XStrings.navigationTabGrok),
        Choice("notifications", XStrings.navigationTabNotifications),
        Choice("dm", XStrings.navigationTabMessages),
        Choice("communities", XStrings.navigationTabCommunities),
        Choice("spaces", XStrings.navigationTabSpaces),
        Choice("none", XStrings.navigationTabNone),
    )
