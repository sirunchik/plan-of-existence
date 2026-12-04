package com.poe.app.data.web

import org.jsoup.nodes.Document
import java.net.URLEncoder

/** Подробный рецепт, полученный с внешнего сайта. */
data class WebRecipe(
    val title: String,
    val url: String,
    val sourceName: String,
    val ingredients: List<String>,
    val steps: List<String>
)

/**
 * Источник подробных рецептов. Чтобы добавить новый сайт, реализуйте этот
 * интерфейс и добавьте реализацию в список в AppContainer.
 */
interface RecipeSite {
    val name: String
    val baseUrl: String

    /** URL поисковой выдачи по запросу. */
    fun searchUrl(query: String): String =
        "$baseUrl/search/?q=" + URLEncoder.encode(query, "UTF-8")

    /** Абсолютные ссылки на страницы рецептов из выдачи (лучшие первыми). */
    fun parseSearchResults(doc: Document, query: String): List<String>

    /** Разбор страницы рецепта; null — если структура не распознана. */
    fun parseRecipe(doc: Document, url: String): WebRecipe?
}
