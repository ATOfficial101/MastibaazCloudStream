package com.mastibaaz

import com.lagradost.cloudstream3.HomePageResponse
import com.lagradost.cloudstream3.MainAPI
import com.lagradost.cloudstream3.MainPageRequest
import com.lagradost.cloudstream3.SearchResponse
import com.lagradost.cloudstream3.TvType
import com.lagradost.cloudstream3.app
import com.lagradost.cloudstream3.mainPageOf
import com.lagradost.cloudstream3.newHomePageResponse
import com.lagradost.cloudstream3.newMovieSearchResponse
import com.lagradost.cloudstream3.utils.*
import org.jsoup.nodes.Element
import java.net.URLEncoder

class MastibaazProvider : MainAPI() {
    override var mainUrl = "https://mastibaaz.com/"
    override var name = "Mastibaaz"
    override var lang = "hi"
    override val supportedTypes = setOf(TvType.Movie, TvType.TvSeries)
    override val hasMainPage = true

    // Metadata-only catalog categories; no playback-source extraction.
    override val mainPage = mainPageOf(
        "${mainUrl}movies/" to "Latest",
        "${mainUrl}category/movie/hollywood/" to "Hollywood",
        "${mainUrl}category/movie/" to "Movies",
        "${mainUrl}category/movie/south-indian/" to "Tollywood",
        "${mainUrl}category/movie/indian-movies/" to "Bollywood",
        "${mainUrl}category/movie/punjabi/" to "Punjabi",
        "${mainUrl}category/wwe/" to "WWE",
        "${mainUrl}web-series/" to "Web Series"
    )

    override suspend fun getMainPage(
        page: Int,
        request: MainPageRequest
    ): HomePageResponse? {
        val baseUrl = request.data.ifBlank { mainUrl }
        val pageUrl = if (page <= 1) baseUrl else
            "${baseUrl.trimEnd('/')}/page/$page/"
        val document = app.get(pageUrl).document
        val cardElements = document.select("article, .post, .item, .post-item, .movie-item, .movie-card, .post-box")
        // Some category templates put the clickable title inside heading tags
        // rather than the standard article/post wrappers.
        val headingCards = document.select("h2, h3, h4, .entry-title, .post-title")
            .mapNotNull { it.parent() }
        val results = parseCards(cardElements + headingCards)
        val hasNext = document.select(
            "a.next, a[rel=next], .next.page-numbers"
        ).isNotEmpty()
        return newHomePageResponse(request.name, results, hasNext = hasNext)
    }

    override suspend fun search(query: String): List<SearchResponse>? {
        if (query.isBlank()) return emptyList()
        val encodedQuery = URLEncoder.encode(query.trim(), "UTF-8")
        val document = app.get("${mainUrl}?s=$encodedQuery").document
        return parseCards(document.select("article, .post, .item"))
    }

    private fun parseCards(elements: List<Element>): List<SearchResponse> {
        val results = linkedMapOf<String, SearchResponse>()

        elements.forEach { element ->
            val anchor = element.selectFirst("a[href]") ?: return@forEach
            val href = anchor.absUrl("href").ifBlank { anchor.attr("href").trim() }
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
                image?.attr("data-original"),
                image?.attr("src")
            ).firstOrNull { !it.isNullOrBlank() }?.let { imageUrl ->
                when {
                    imageUrl.startsWith("http://") || imageUrl.startsWith("https://") -> imageUrl
                    imageUrl.startsWith("//") -> "https:$imageUrl"
                    else -> mainUrl.trimEnd('/') + "/" + imageUrl.trimStart('/')
                }
            }

            val type = if (title.contains(
                    Regex("series|season|episode|S[0-9]{1,2}\\s*E[0-9]{1,2}", RegexOption.IGNORE_CASE)
                )
            ) TvType.TvSeries else TvType.Movie

            results[href] = newMovieSearchResponse(title, href, type) {
                posterUrl = poster
            }
        }

        return results.values.toList()
    }
}
