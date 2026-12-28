package com.tveasy.app

import com.tveasy.app.data.PpvApiClient
import org.junit.Assert.assertEquals
import org.junit.Test

class PpvApiClientTest {

    @Test
    fun parsesPpvStreamsJsonAndPrioritizesFootball() {
        val sampleJson = """
            {
              "success": true,
              "streams": [
                {
                  "category": "Basketball",
                  "streams": [
                    {
                      "id": 10,
                      "name": "NBA Game",
                      "tag": "Live",
                      "source_tag": "HD | ESPN",
                      "poster": "https://static.ppvservices.st/b.jpg",
                      "category_name": "Basketball",
                      "iframe": "https://streamer.st/embed/nba",
                      "viewers": "50",
                      "substreams": []
                    }
                  ]
                },
                {
                  "category": "Football",
                  "streams": [
                    {
                      "id": 20,
                      "name": "Arsenal vs Chelsea",
                      "tag": "Live",
                      "source_tag": "HD | Sky Sports",
                      "poster": "https://static.ppvservices.st/f.jpg",
                      "category_name": "Football",
                      "iframe": "https://streamer.st/embed/ars-che",
                      "viewers": "420",
                      "substreams": [
                        {
                          "name": "Backup SD",
                          "source_tag": "SD | Backup",
                          "iframe": "https://streamer.st/embed/ars-che-sd"
                        }
                      ]
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val events = PpvApiClient.parseStreamsJson(sampleJson)
        assertEquals(2, events.size)
        // Football MUST appear before Basketball
        assertEquals("Arsenal vs Chelsea", events[0].name)
        assertEquals("https://streamer.st/embed/ars-che", events[0].iframeUrl)
        assertEquals(1, events[0].substreams.size)
        assertEquals("NBA Game", events[1].name)
    }

    @Test
    fun detectsLiveEventsAndSortsLiveFirst() {
        val nowSec = System.currentTimeMillis() / 1000L
        val sampleJson = """
            {
              "streams": [
                {
                  "category": "Football",
                  "streams": [
                    {
                      "id": 1,
                      "name": "Upcoming Derby",
                      "iframe": "https://streamer.st/embed/up",
                      "always_live": 0,
                      "starts_at": ${nowSec + 7200},
                      "ends_at": ${nowSec + 10800},
                      "viewers": "0"
                    },
                    {
                      "id": 2,
                      "name": "24/7 Sports",
                      "iframe": "https://streamer.st/embed/247",
                      "always_live": 1,
                      "starts_at": 0,
                      "ends_at": 0,
                      "viewers": "5"
                    }
                  ]
                },
                {
                  "category": "Basketball",
                  "streams": [
                    {
                      "id": 3,
                      "name": "Live NBA",
                      "iframe": "https://streamer.st/embed/nba-live",
                      "always_live": 0,
                      "starts_at": ${nowSec - 600},
                      "ends_at": ${nowSec + 3600},
                      "viewers": "0"
                    }
                  ]
                }
              ]
            }
        """.trimIndent()

        val events = PpvApiClient.parseStreamsJson(sampleJson)
        assertEquals(3, events.size)
        assertEquals(true, events[0].isLiveNow(nowSec))
        assertEquals("24/7 Sports", events[0].name)
        assertEquals(true, events[1].isLiveNow(nowSec))
        assertEquals("Live NBA", events[1].name)
        assertEquals(false, events[2].isLiveNow(nowSec))
        assertEquals("Upcoming Derby", events[2].name)
    }
}
