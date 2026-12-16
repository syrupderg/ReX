// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-FileCopyrightText: 2026 piko <https://github.com/crimera/piko>
// SPDX-License-Identifier: GPL-3.0-only

@file:JvmName("PostMenu")

package dev.syrup.rex.x.postactions

import app.reseam.runtime.Export
import dev.syrup.rex.x.settings.XSettings

private val ACTIONS =
    mapOf(
        XSettings.hideMenuNotInterested to setOf("IDontLikeThisTweet"),
        XSettings.hideMenuFollow to setOf("Follow", "Unfollow"),
        XSettings.hideMenuLists to setOf("AddRemoveFromList"),
        XSettings.hideMenuMute to setOf("Mute", "Unmute"),
        XSettings.hideMenuMuteConversation to setOf("MuteConversation", "UnmuteConversation"),
        XSettings.hideMenuLeaveConversation to setOf("LeaveConversation"),
        XSettings.hideMenuBlock to setOf("Block", "Unblock"),
        XSettings.hideMenuReport to setOf("Report", "ReportDsa"),
        XSettings.hideMenuInteractions to setOf("ViewPostInteractions"),
        XSettings.hideMenuHiddenReplies to setOf("ViewModeratedTweets"),
        XSettings.hideMenuCommunityNote to setOf("RequestCommunityNote", "ContributeToBirdwatch"),
        XSettings.hideMenuGrok to setOf("SendToGrokBot"),
        XSettings.hideMenuPin to setOf("Pin", "Unpin"),
        XSettings.hideMenuHighlight to setOf("ToggleHighlight"),
        XSettings.hideMenuReplyControl to setOf("ChangeConversationControl"),
        XSettings.hideMenuDisclosure to setOf("ContentDisclosure"),
        XSettings.hideMenuBoost to setOf("BoostPost", "BoostPostAgain"),
        XSettings.hideMenuEdit to setOf("Edit", "EditWithTwitterBlue"),
        XSettings.hideMenuDelete to setOf("Delete"),
    )

/** The actions of one group of the post menu that stay. */
@Export
fun visibleActions(actions: List<*>): List<*> {
    val hidden = ACTIONS.hidden()
    return if (hidden.isEmpty()) actions else actions.filterNot { (it as? Enum<*>)?.name in hidden }
}

/** Leaves out the groups [visibleActions] emptied. A group is a data class, so its toString shows its actions. */
@Export
fun visibleGroups(groups: List<*>): List<*> = groups.filterNot { it.toString().endsWith("=[])") }
