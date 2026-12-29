package com.tveasy.app

import com.tveasy.app.data.KitsuAnimeClient
import com.tveasy.app.data.SportsScheduleClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SportsScheduleParserTest {

    @Test
    fun parsesEspnScoreboardEvents() {
        val json = """
        {
          "events": [{
            "id": "101",
            "date": "2026-12-30T19:00:00Z",
            "status": { "type": { "state": "in", "shortDetail": "72'" } },
            "competitions": [{
              "competitors": [
                { "homeAway": "home", "score": "2", "team": { "shortDisplayName": "Arsenal" } },
                { "homeAway": "away", "score": "1", "team": { "shortDisplayName": "Chelsea" } }
              ],
              "broadcasts": [{ "names": ["ESPN", "beIN SPORTS"] }]
            }]
          }]
        }
        """.trimIndent()
        val parsed = SportsScheduleClient.parseScoreboardJson(json, "eng.1", "Premier League", "FOOTBALL")
        assertEquals(1, parsed.size)
        assertEquals("LIVE", parsed[0].status)
        assertEquals("2 - 1", parsed[0].score)
        assertEquals("Arsenal vs Chelsea", parsed[0].title)
        assertTrue(parsed[0].broadcasters.any { it.label == "beIN SPORTS" })
    }

    @Test
    fun parsesKitsuAnimeJson() {
        val json = """
        {
          "data": [{
            "id": "7442",
            "attributes": {
              "titles": { "en": "Attack on Titan" },
              "startDate": "2013-04-07",
              "averageRating": "84.6",
              "subtype": "TV",
              "posterImage": { "medium": "https://media.kitsu.app/poster.jpg" }
            }
          }]
        }
        """.trimIndent()
        val parsed = KitsuAnimeClient.parseAnimeJson(json)
        assertEquals(1, parsed.size)
        assertEquals("Attack on Titan", parsed[0].title)
        assertEquals("8.5", parsed[0].rating)
        assertEquals("Anime", parsed[0].type)
    }
}
