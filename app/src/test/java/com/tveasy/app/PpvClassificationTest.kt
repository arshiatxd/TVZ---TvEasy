package com.tveasy.app

import com.tveasy.app.data.PpvApiClient
import com.tveasy.app.data.PpvStreamBucket
import org.junit.Assert.assertEquals
import org.junit.Test

class PpvClassificationTest {

    @Test
    fun classifiesPpvStreamsIntoSportsCartoonsAndOther() {
        assertEquals(PpvStreamBucket.CARTOONS, PpvApiClient.classifyStream("24/7 Streams", "24/7 South Park"))
        assertEquals(PpvStreamBucket.CARTOONS, PpvApiClient.classifyStream("24/7 Streams", "24/7 SpongeBob Squarepants"))
        assertEquals(PpvStreamBucket.CARTOONS, PpvApiClient.classifyStream("24/7 Streams", "24/7 The Simpsons"))
        assertEquals(PpvStreamBucket.CARTOONS, PpvApiClient.classifyStream("24/7 Streams", "24/7 Family Guy"))

        assertEquals(PpvStreamBucket.OTHER, PpvApiClient.classifyStream("24/7 Streams", "CNN"))
        assertEquals(PpvStreamBucket.OTHER, PpvApiClient.classifyStream("24/7 Streams", "Fox News"))
        assertEquals(PpvStreamBucket.OTHER, PpvApiClient.classifyStream("24/7 Streams", "24/7 COWS"))
        assertEquals(PpvStreamBucket.OTHER, PpvApiClient.classifyStream("Miscellaneous", "Kill Tony LIVE New Year's Eve 2026"))

        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("Football", "Fulham vs. Arsenal"))
        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("24/7 Streams", "Rally TV"))
        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("Wrestling", "WWE Friday Night Smackdown"))
        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("Basketball", "Golden State Warriors vs. Phoenix Suns"))
        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("Darts", "World Championships"))
        assertEquals(PpvStreamBucket.SPORTS, PpvApiClient.classifyStream("Australian Football", "Fox Footy"))
    }
}
