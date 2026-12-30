package com.mastibaaz

import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.mainPageOf
import com.lagradost.cloudstream3.newHomePageResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.newSearchResponseList
import org.jsoup.nodes.Element

class MastibaazProvider : MainAPI() {
    override var mainUrl = "https://mastibaaz.com/"
    override var name = "Mastibaaz"
    override var lang = "hi"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override val hasMainPage = true

    // Metadata-only homepage. No iframe, download-server, or playback URL parsing.
    override val mainPage = mainPageOf(
        mainPage(name = "Latest", url = mainUrl)
    )

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse? {
        val pageUrl = if (page <= 1) mainUrl else "$mainUrl/page/$page/"
        val document = app.get(pageUrl).document
        val results = parseCards(document.select("article, .post, .item"))
        return newHomePageResponse(request.name, results, hasNext = results.isNotEmpty())
    }

    override suspend fun search(query: String): List<SearchResponse>? {
        if (query.isBlank()) return emptyList()
        val document = app.get(
            "$mainUrl? s=${query.trim().replace(" ", "+")}".replace("? s=", "?s=")
        ).document
        return parseCards(document.select("article, .post, .item"))
    }

    private fun parseCards(elements: List<Element>): List<SearchResponse> {
        val results = linkedMapOf<String, SearchResponse>()

        elements.forEach { element ->
            val anchor = element.selectFirst("a[href]") ?: return@forEach
            val href = anchor.attr("href").trim()
            if (href.isBlank() || !href.startsWith(mainUrl)) return@forEach

            val image = element.selectFirst("img")
            val title = sequenceOf(
                anchor.attr("title"),
                image?.attr("alt"),
                element.selectFirst("h1, h2, h3, .title")?.text(),
                anchor.text()
            ).firstOrNull { !it.isNullOrBlank() }?.trim() ?: return@forEach

            val poster = sequenceOf(
                image?.attr("data-src"),
                image?.attr("data-lazy-src"),
                image?.attr("src")
            ).firstOrNull { !it.isNullOrBlank() }?.let { fixUrl(it) }

            val type = if (title.contains(
                    Regex("series|season|episode|S[0-9]{1,2}\\s*E[0-9]{1,2}", RegexOption.IGNORE_CASE)
                )
            ) TvType.TvSeries else TvType.Movie

            val result = newMovieSearchResponse(title, href, type) {
                posterUrl = poster
            }
            results[href] = result
        }

        return results.values.toList()
    }
}
