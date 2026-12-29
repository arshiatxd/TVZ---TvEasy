package com.tveasy.app

import com.tveasy.app.data.MovieLandApiClient
import com.tveasy.app.data.SweetFoxItem
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovieLandApiClientTest {

    @Test
    fun parsesAndMergesWithoutDuplicatesAndLocalizesTitles() {
        val mlObj = JSONObject(
            """
            {
              "uid": "ml123",
              "slug": "inception",
              "title": "Inception",
              "secondary_title": "تلقین",
              "release_year": 2010,
              "rating": 8.8,
              "dubbed": true,
              "bilingual": true,
              "thumbnail_url": "https://cdn.example/ml.jpg",
              "country": { "name": "آمریکا" }
            }
            """.trimIndent()
        )
        val mlItem = MovieLandApiClient.parseMovieLandItem(mlObj, "movie")!!
        val sfItem = SweetFoxItem(
            id = 27205,
            title = "Inception",
            posterUrl = "https://cdn.example/sf.jpg",
            rating = "8.4",
            type = "Movie",
            year = "2010",
            flag = "",
            tmdbId = 27205,
            mediaType = "movie"
        )

        val merged = MovieLandApiClient.mergeAndDedupeMedia(listOf(sfItem), listOf(mlItem))
        assertEquals(1, merged.size)
        val only = merged.first()
        assertEquals(27205, only.tmdbId)
        assertEquals("ml123", only.mlUid)
        assertEquals("both", only.source)
        assertTrue(only.dubbed)
        assertTrue(only.bilingual)
        assertEquals("تلقین", MovieLandApiClient.pickLocalizedTitle(only, "fa"))
        assertEquals("Inception", MovieLandApiClient.pickLocalizedTitle(only, "en"))
    }
}
