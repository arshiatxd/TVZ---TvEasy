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
}
