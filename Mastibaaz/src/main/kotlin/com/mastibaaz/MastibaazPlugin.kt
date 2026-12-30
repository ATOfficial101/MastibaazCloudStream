package com.mastibaaz

import android.content.Context
import com.lagradost.cloudstream3.plugins.Plugin
import com.lagradost.cloudstream3.plugins.CloudstreamPlugin

@CloudstreamPlugin
class MastibaazPlugin : Plugin() {
    override fun load(context: Context) {
        registerMainAPI(MastibaazProvider())
    }
}
