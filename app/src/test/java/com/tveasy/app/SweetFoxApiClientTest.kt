package com.tveasy.app

import com.tveasy.app.data.SweetFoxApiClient
import org.junit.Assert.assertEquals
import org.junit.Test

class SweetFoxApiClientTest {

    @Test
    fun parsesCatalogJsArrayAndBuildsTmdbPosterUrl() {
        val rawJs = """
            const catalog=[{"id": 0, "title": "Apocalypse Z", "img": "abc123.jpg", "rating": "6.9", "type": "Movie", "year": "2026", "logo": "", "flag": "HD"}, {"id": 1, "title": "Dexter: Resurrection", "img": "def456.jpg", "rating": "8.5", "type": "Series", "year": "2025", "logo": "", "flag": ""}];
        """.trimIndent()

        val items = SweetFoxApiClient.parseCatalogJs(rawJs)
        assertEquals(2, items.size)
        assertEquals("Apocalypse Z", items[0].title)
        assertEquals("https://image.tmdb.org/t/p/w342/abc123.jpg", items[0].posterUrl)
        assertEquals("Series", items[1].type)
    }
}
