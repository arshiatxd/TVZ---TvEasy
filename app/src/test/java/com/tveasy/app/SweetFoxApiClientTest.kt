package com.tveasy.app

import com.tveasy.app.data.SweetFoxApiClient
import com.tveasy.app.data.SweetFoxEmbedBuilder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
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
        assertEquals("movie", items[0].mediaType)
        assertEquals("Series", items[1].type)
        assertEquals("tv", items[1].mediaType)
    }

    @Test
    fun parsesTmdbResultsJsonAndFiltersPersons() {
        val json = """
            {
              "page": 1,
              "results": [
                {"id": 550, "media_type": "movie", "title": "Fight Club", "poster_path": "/pB8BM7pdSp6B6Ih7QZ4DrQ3PmJK.jpg", "release_date": "1999-10-15", "vote_average": 8.43},
                {"id": 1396, "media_type": "tv", "name": "Breaking Bad", "poster_path": "/ggFHVNu6YYI5L9pCfOacjizRGt.jpg", "first_air_date": "2008-01-20", "vote_average": 8.9},
                {"id": 999, "media_type": "person", "name": "Actor Name"}
              ]
            }
        """.trimIndent()

        val items = SweetFoxApiClient.parseTmdbResultsJson(json)
        assertEquals(2, items.size)
        assertEquals(550, items[0].tmdbId)
        assertEquals("movie", items[0].mediaType)
        assertEquals("1999", items[0].year)
        assertEquals("8.4", items[0].rating)
        assertEquals(1396, items[1].tmdbId)
        assertEquals("tv", items[1].mediaType)
        assertEquals("Breaking Bad", items[1].title)
        assertEquals("2008", items[1].year)
    }

    @Test
    fun parsesTvSeasonsAndExcludesSpecials() {
        val json = """
            {
              "seasons": [
                {"season_number": 0, "episode_count": 5, "name": "Specials"},
                {"season_number": 2, "episode_count": 13, "name": "Season 2"},
                {"season_number": 1, "episode_count": 7, "name": "Season 1"}
              ]
            }
        """.trimIndent()

        val seasons = SweetFoxApiClient.parseTvSeasonsJson(json)
        assertEquals(2, seasons.size)
        assertEquals(1, seasons[0].seasonNumber)
        assertEquals(7, seasons[0].episodeCount)
        assertEquals(2, seasons[1].seasonNumber)
        assertEquals(13, seasons[1].episodeCount)
    }

    @Test
    fun buildsAllElevenOfficialEmbedServersForMovieAndTv() {
        val movieServers = SweetFoxEmbedBuilder.buildServers("movie", 550)
        assertEquals(11, movieServers.size)
        assertEquals("VidQueen", movieServers.first().label)
        assertEquals("https://player.vidqueen.st/embed/movie/550?autoplay=true", movieServers.first().url)
        assertTrue(movieServers.any { it.url == "https://vidbolt.pro/movie/550?autoPlay=true&theme=ffffff" })
        assertTrue(movieServers.any { it.url == "https://vsembed.ru/embed/movie/550" })

        val tvServers = SweetFoxEmbedBuilder.buildServers("tv", 1396, season = 2, episode = 4)
        assertEquals(11, tvServers.size)
        assertEquals("https://player.vidqueen.st/embed/tv/1396/2/4?autoplay=true", tvServers.first().url)
        assertTrue(tvServers.any { it.url == "https://vidbolt.pro/tv/1396/2/4?autoPlay=true&theme=ffffff&nextEpisodeButton=false&episodesButton=false" })
        assertTrue(tvServers.any { it.url == "https://vidlink.pro/tv/1396/2/4?autoplay=true" })
        assertTrue(SweetFoxEmbedBuilder.buildServers("movie", 0).isEmpty())

        val legacyMovie = SweetFoxEmbedBuilder.buildServers("movie", 550, forLegacyWebView = true)
        assertEquals(11, legacyMovie.size)
        assertEquals("VsEmbed", legacyMovie[0].label)
        assertEquals("Vidora", legacyMovie[1].label)
        assertTrue(legacyMovie.indexOfFirst { it.label == "VsEmbed" } < legacyMovie.indexOfFirst { it.label == "VidQueen" })
    }
}
