package io.github.aedev.flow.data.contentfilter

import io.github.aedev.flow.data.model.Video

object AdultContentFilter {
    private val blockedPattern =
        Regex(
            "(?i)\b(" +
                "porn|pornhub|xvideos|xnxx|xhamster|redtube|youporn|brazzers|bangbros|naughtyamerica|" +
                "onlyfans|chaturbate|stripchat|camgirl|livecam|hentai|nsfw|xxx|18\+|adult\s*video|" +
                "sex\s*video|sexy\s*video|hot\s*bhabhi|desi\s*sex|desi\s*mms|mms\s*leak|" +
                "nude|naked|boobs|tits|pussy|dick|cock|fuck|fucking|blowjob|handjob|milf|stepmom|stepsis|" +
                "erotic|softcore|hardcore|ullu\s*hot|altbalaji\s*hot|kamasutra|suhagrat|chudai|randi|" +
                "stripper|lap\s*dance|bikini\s*try\s*on|transparent\s*try\s*on|see\s*through\s*haul" +
                ")\b",
        )

    private val musicSafeIslamicPattern =
        Regex("(?i)\b(naat|hamd|quran|tilawat|bayan|islamic|nasheed|qawwali|manqabat|seerat)\b")

    private val musicBlockedPattern =
        Regex(
            "(?i)\b(" +
                "official\s*music\s*video|official\s*video\s*song|full\s*video\s*song|full\s*audio\s*song|" +
                "lyrical\s*video|lyrics\s*video|jukebox|bollywood\s*songs|punjabi\s*songs|hindi\s*songs|" +
                "t-series|tseries|saregama|zee\s*music|sony\s*music|tips\s*official|yrf\s*music|" +
                "speed\s*records|desi\s*music\s*factory|vevo|cokestudio|coke\s*studio|dj\s*remix|mashup\s*song" +
                ")\b",
        )

    fun isBlockedText(text: String?): Boolean = !text.isNullOrBlank() && blockedPattern.containsMatchIn(text)

    fun isMusicVideo(video: Video): Boolean {
        val combined = "${video.title} ${video.channelName}"
        if (musicSafeIslamicPattern.containsMatchIn(combined)) return false
        return musicBlockedPattern.containsMatchIn(combined)
    }

    fun isBlockedVideo(video: Video): Boolean =
        isBlockedText(video.title) ||
            isBlockedText(video.channelName) ||
            isBlockedText(video.description) ||
            isMusicVideo(video)
}

fun Video.isAdultContent(): Boolean = AdultContentFilter.isBlockedVideo(this)
