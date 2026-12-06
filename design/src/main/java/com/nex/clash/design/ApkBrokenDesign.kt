package com.nex.clash.design

import android.content.Context
import android.view.View
import com.nex.clash.design.databinding.DesignSettingsCommonBinding
import com.nex.clash.design.preference.category
import com.nex.clash.design.preference.clickable
import com.nex.clash.design.preference.preferenceScreen
import com.nex.clash.design.preference.tips
import com.nex.clash.design.util.applyFrom
import com.nex.clash.design.util.bindAppBarElevation
import com.nex.clash.design.util.layoutInflater
import com.nex.clash.design.util.root

class ApkBrokenDesign(context: Context) : Design<ApkBrokenDesign.Request>(context) {
    data class Request(val url: String)

    private val binding = DesignSettingsCommonBinding
        .inflate(context.layoutInflater, context.root, false)

    override val root: View
        get() = binding.root

    init {
        binding.surface = surface

        binding.activityBarLayout.applyFrom(context)

        binding.scrollRoot.bindAppBarElevation(binding.activityBarLayout)

        val screen = preferenceScreen(context) {
            tips(R.string.application_broken_tips)

            category(R.string.reinstall)

            clickable(
                title = R.string.google_play,
                summary = R.string.google_play_url
            ) {
                clicked {
                    requests.trySend(Request(context.getString(R.string.google_play_url)))
                }
            }

            clickable(
                title = R.string.github_releases,
                summary = R.string.github_releases_url
            ) {
                clicked {
                    requests.trySend(Request(context.getString(R.string.github_releases_url)))
                }
            }
        }

        binding.content.addView(screen.root)
    }
}