package com.poe.app.data.web

import org.jsoup.nodes.Document

/**
 * Парсер russianfood.com.
 * Поиск: /search/simple/index.php?keys=... → ссылки /recipes/recipe.php?rid=...
 * Страница рецепта (windows-1251, jsoup определяет по meta):
 *   название — h1.title
 *   ингредиенты — tr[class^=ingr_tr] td span ("Название - количество")
 *   шаги — div.step_images_n > div.step_n > p
 */
class RussianFoodSite : RecipeSite {
    override val name = "russianfood.com"
    override val baseUrl = "https://www.russianfood.com"

    override fun searchUrl(query: String): String =
        "$baseUrl/search/simple/index.php?keys=" + java.net.URLEncoder.encode(query, "UTF-8")

    override fun parseSearchResults(doc: Document, query: String): List<String> {
        val words = query.lowercase()
            .split(Regex("[^а-яёa-z0-9]+"))
            .filter { it.length > 2 }
        return doc.select("a[href*=/recipes/recipe.php?rid=]")
            .map { a ->
                val text = a.text().lowercase()
                val score = words.count { text.contains(it) }
                a.attr("abs:href") to score
            }
            .filter { it.first.isNotBlank() }
            .groupBy({ it.first }, { it.second })
            .map { (url, scores) -> url to (scores.maxOrNull() ?: 0) }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(3)
    }

    override fun parseRecipe(doc: Document, url: String): WebRecipe? {
        val title = doc.selectFirst("h1.title")?.text()?.trim().orEmpty()
        val ingredients = doc.select("tr[class^=ingr_tr] td span")
            .map { it.text().trim() }
            .filter { it.isNotBlank() }
        val steps = doc.select("div.step_images_n > div.step_n")
            .mapNotNull { step -> step.selectFirst("p")?.text()?.trim() }
            .filter { it.isNotBlank() }
        if (title.isEmpty() || (ingredients.isEmpty() && steps.isEmpty())) return null
        return WebRecipe(
            title = title,
            url = url,
            sourceName = name,
            ingredients = ingredients,
            steps = steps
        )
    }
}
