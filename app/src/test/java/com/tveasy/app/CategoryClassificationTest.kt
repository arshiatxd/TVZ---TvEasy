package com.tveasy.app

import com.tveasy.app.model.ChannelCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class CategoryClassificationTest {

    @Test
    fun classifiesPersianAndTurkishMoviesSeriesAndMusicAccurately() {
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("Classic;Music", "Persiana Nostalgia"))
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("Undefined", "PMC"))
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("General", "Avang TV"))
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("General", "TRT Müzik"))
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("Undefined", "Kral Pop"))

        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("Entertainment", "Namayesh TV"))
        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("Series", "Afra Series"))
        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("Movies", "Persiana Cinema"))
        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("Undefined", "iFilm Persian"))
        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("General", "GEM Series"))

        assertEquals(ChannelCategory.GENERAL, ChannelCategory.classify("General", "IRIB 3")) // General unless tagged Sports or Varzesh
        assertEquals(ChannelCategory.SPORTS, ChannelCategory.classify("Sports", "IRIB 3"))
        assertEquals(ChannelCategory.SPORTS, ChannelCategory.classify("Undefined", "IRIB Varzesh"))
        assertEquals(ChannelCategory.SPORTS, ChannelCategory.classify("Sports", "TRT Spor"))

        // Prevent false positives ("International" shouldn't override Music/Movies)
        assertEquals(ChannelCategory.MOVIES, ChannelCategory.classify("Movies", "International Cinema TV"))
        assertEquals(ChannelCategory.MUSIC, ChannelCategory.classify("Music", "Express Music TV"))
        assertEquals(ChannelCategory.NEWS, ChannelCategory.classify("News", "Iran International"))
    }
}
