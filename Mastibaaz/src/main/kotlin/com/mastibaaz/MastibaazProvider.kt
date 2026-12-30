package com.mastibaaz

import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType

class MastibaazProvider : MainAPI() {
    override var mainUrl = "https://mastibaaz.com/"
    override var name = "Mastibaaz"
    override var lang = "hi"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override val hasMainPage = false

    // Metadata/search parsing will be implemented after verifying the site's current HTML.
    // No third-party or unauthorized video playback URLs are exposed by this starter.
    override suspend fun search(query: String): List<SearchResponse> = emptyList()
}
