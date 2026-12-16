// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

package dev.syrup.rex.pangram

import android.app.Activity
import android.app.Application
import app.reseam.runtime.Export
import dev.syrup.rex.ailabels.Checks
import dev.syrup.rex.ailabels.Detector
import dev.syrup.rex.ailabels.ImageVerdict
import dev.syrup.rex.ailabels.Post
import dev.syrup.rex.ailabels.PostImage
import dev.syrup.rex.ailabels.TextVerdict
import dev.syrup.rex.ailabels.register

internal const val NAME = "Pangram"

@Export
object Pangram : Detector {
    override val minWords = 50
    override val shortTextWords = 150
    override val shortTextUrl = "https://www.pangram.com/blog/is-pangram-accurate#short-text"
    override val text: Checks<Post, TextVerdict> = TextChecks
    override val images: Checks<PostImage, ImageVerdict> = ImageChecks

    @Export
    @JvmStatic
    fun init(application: Application) {
        Session.init(application)
        register("pangram", this)
        PangramAccount.refreshPlan()
    }

    override fun openAccount(activity: Activity) = PangramAccount.open(activity)

    override fun requestImageConsent(activity: Activity) = PangramAccount.askImageConsent(activity)
}
