package io.github.aedev.flow.data.contentfilter

import io.github.aedev.flow.data.model.Video

object AdultContentFilter {
    private val blockedPattern =
        Regex(
            "(?i)\\b(" +
                "porn|pornhub|xvideos|xnxx|xhamster|redtube|youporn|brazzers|bangbros|naughtyamerica|" +
                "onlyfans|chaturbate|stripchat|camgirl|livecam|hentai|nsfw|xxx|18\\+|adult\\s*video|" +
                "sex\\s*video|sexy\\s*video|hot\\s*bhabhi|desi\\s*sex|desi\\s*mms|mms\\s*leak|" +
                "nude|naked|boobs|tits|pussy|dick|cock|fuck|fucking|blowjob|handjob|milf|stepmom|stepsis|" +
                "erotic|softcore|hardcore|ullu\\s*hot|altbalaji\\s*hot|kamasutra|suhagrat|chudai|randi|" +
                "stripper|lap\\s*dance|bikini\\s*try\\s*on|transparent\\s*try\\s*on|see\\s*through\\s*haul" +
                ")\\b",
        )

    fun isBlockedText(text: String?): Boolean = !text.isNullOrBlank() && blockedPattern.containsMatchIn(text)

    fun isBlockedVideo(video: Video): Boolean =
        isBlockedText(video.title) || isBlockedText(video.channelName) || isBlockedText(video.description)
}

fun Video.isAdultContent(): Boolean = AdultContentFilter.isBlockedVideo(this)
