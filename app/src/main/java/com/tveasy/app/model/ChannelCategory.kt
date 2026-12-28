package com.tveasy.app.model

import com.tveasy.app.R
import java.util.Locale

enum class ChannelCategory(val key: String, val labelRes: Int) {
    ALL("ALL", R.string.cat_all),
    MOVIES("MOVIES", R.string.cat_movies),
    MUSIC("MUSIC", R.string.cat_music),
    SPORTS("SPORTS", R.string.cat_sports),
    NEWS("NEWS", R.string.cat_news),
    ENTERTAINMENT("ENTERTAINMENT", R.string.cat_entertainment),
    KIDS("KIDS", R.string.cat_kids),
    DOCUMENTARY("DOCUMENTARY", R.string.cat_documentary),
    GENERAL("GENERAL", R.string.cat_general);

    companion object {
        private val GENERIC_GROUPS = setOf("", "undefined", "general", "culture", "religious", "education", "business", "travel", "outdoor")
        private val TOKEN_SPLIT_REGEX = Regex("""[;,/|]+""")
        private val WORD_NEWS = Regex("""\b(news|haber|irinn|khabar|akhbar|cnn|bbc|euronews|press)\b|خبر|اخبار""", RegexOption.IGNORE_CASE)
        private val WORD_SPORTS = Regex("""\b(sport|sports|spor|football|soccer|varzesh|espn|bein|dazn|eurosport|ufc|boxing|tennis|racing|f1|nba|nfl)\b|ورزش|فوتبال""", RegexOption.IGNORE_CASE)
        private val WORD_MUSIC = Regex("""\b(music|muzik|müzik|mtv|pmc|avang|radio\s*javan|4music|kral\s*pop|kral\s*tv|power\s*turk|dream\s*turk|number\s*1|nr1)\b|موسیقی|موزیک""", RegexOption.IGNORE_CASE)
        private val WORD_MOVIES = Regex("""\b(movie|movies|film|cinema|sinema|series|namayesh|tamasha|ifilm|drama|flix|hbo)\b|فیلم|سریال|سینما|نمایش|تماشا""", RegexOption.IGNORE_CASE)
        private val WORD_KIDS = Regex("""\b(kids|kid|child|children|cartoon|cocuk|çocuk|pooya|nahal|omid|junior|disney|nickelodeon|anime)\b|کودک|پویا|نهال""", RegexOption.IGNORE_CASE)
        private val WORD_DOC = Regex("""\b(doc|docs|documentary|belgesel|mostanad|nat\s*geo|national\s*geographic|discovery|history|nature|science)\b|مستند""", RegexOption.IGNORE_CASE)
        private val WORD_ENT = Regex("""\b(entertainment|comedy|nasim|lifestyle|variety|family)\b|سرگرمی|نسیم""", RegexOption.IGNORE_CASE)

        fun fromKey(key: String?): ChannelCategory {
            if (key.isNullOrBlank()) return GENERAL
            return entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: GENERAL
        }

        fun classify(groupTitle: String?, channelName: String): ChannelCategory {
            val nameLower = channelName.lowercase(Locale.ROOT).trim()

            // Tier 1: Explicit known Persian/Turkish channel overrides (prevents mis-tagged iptv-org entries)
            overrideCategory(nameLower)?.let { return it }

            // Tier 2: Authoritative group-title tokens (split on ';', ',', '/', '|')
            val tokens = groupTitle.orEmpty()
                .lowercase(Locale.ROOT)
                .split(TOKEN_SPLIT_REGEX)
                .map { it.trim() }
                .filter { it.isNotEmpty() }

            if (tokens.isNotEmpty()) {
                // Prioritize specific entertainment categories cleanly
                for (tok in tokens) {
                    when (tok) {
                        "music" -> return MUSIC
                        "movies", "movie", "series", "cinema", "film", "films" -> return MOVIES
                        "sports", "sport" -> return SPORTS
                        "news" -> return NEWS
                        "kids", "animation", "children", "cartoon" -> return KIDS
                        "documentary", "documentaries" -> return DOCUMENTARY
                        "entertainment", "comedy", "lifestyle", "classic" -> return ENTERTAINMENT
                    }
                }
            }

            // Tier 3: Word-boundary name fallback ONLY if group-title is missing or generic
            val hasOnlyGenericGroup = tokens.isEmpty() || tokens.all { it in GENERIC_GROUPS }
            if (hasOnlyGenericGroup) {
                return when {
                    WORD_MUSIC.containsMatchIn(nameLower) -> MUSIC
                    WORD_MOVIES.containsMatchIn(nameLower) -> MOVIES
                    WORD_SPORTS.containsMatchIn(nameLower) -> SPORTS
                    WORD_KIDS.containsMatchIn(nameLower) -> KIDS
                    WORD_DOC.containsMatchIn(nameLower) -> DOCUMENTARY
                    WORD_NEWS.containsMatchIn(nameLower) -> NEWS
                    WORD_ENT.containsMatchIn(nameLower) -> ENTERTAINMENT
                    else -> GENERAL
                }
            }
            return GENERAL
        }

        private fun overrideCategory(nameLower: String): ChannelCategory? {
            return when {
                // Movies & Series (Persian + Turkish)
                containsAny(
                    nameLower,
                    "irib namayesh", "namayesh tv", "irib tamasha", "ifilm", "gem series",
                    "gem bollywood", "gem river", "gem rubix", "gem film", "persiana cinema",
                    "persiana series", "persiana iranian", "persiana family", "persiana korea",
                    "persiana latino", "afra film", "afra series", "ava series", "cafe film",
                    "meta film", "newflix", "grand cinema", "bravo farsi"
                ) -> MOVIES

                // Music (Persian + Turkish)
                containsAny(
                    nameLower,
                    "pmc", "avang", "radio javan", "4music", "4 music", "afn tv", "4kurd",
                    "persiana folk", "persiana vibe", "persiana nostalgia", "trt müzik", "trt muzik",
                    "kral pop", "kral tv", "power turk", "powertürk", "powerturk", "dream turk",
                    "dream türk", "number1", "number 1", "nr1", "tmb tv", "radyo"
                ) -> MUSIC

                // Sports (Persian + Turkish + Global)
                containsAny(
                    nameLower,
                    "irib varzesh", "varzesh tv", "persiana fight", "persiana sport",
                    "trt spor", "a spor", "fb tv", "gs tv", "tjk tv", "s sport", "bein sport",
                    "eurosport", "sky sports", "fox sports", "cbs sports", "espn", "dazn"
                ) -> SPORTS

                // Kids
                containsAny(
                    nameLower,
                    "irib pooya", "pooya", "irib nahal", "irib omid", "persiana junior",
                    "persiana teen", "trt çocuk", "trt cocuk", "minika"
                ) -> KIDS

                // Documentary
                containsAny(
                    nameLower,
                    "irib mostanad", "mostanad", "persiana docs", "persiana travel",
                    "trt belgesel", "nat geo", "national geo", "discovery"
                ) -> DOCUMENTARY

                // News
                containsAny(
                    nameLower,
                    "irinn", "iran international", "bbc persian", "voa persian",
                    "iran press", "irane farda", "iranefarda", "trt haber", "a haber",
                    "cnn turk", "cnn türk", "ntv", "haberturk", "habertürk", "24 tv", "360 tv",
                    "trt world", "a news", "a para"
                ) -> NEWS

                // Entertainment
                containsAny(
                    nameLower,
                    "irib nasim", "nasim", "persiana comedy", "persiana reality",
                    "persiana turkiye", "4u tv", "247 box", "tapesh", "manoto"
                ) -> ENTERTAINMENT

                else -> null
            }
        }

        private fun containsAny(text: String, vararg terms: String): Boolean {
            return terms.any { text.contains(it) }
        }
    }
}
