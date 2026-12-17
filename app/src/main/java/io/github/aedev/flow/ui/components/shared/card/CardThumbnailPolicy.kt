package io.github.aedev.flow.ui.components.shared.card

import io.github.aedev.flow.data.model.Video
import io.github.aedev.flow.ui.components.DeArrowLookup

internal data class CardThumbnail(
    val url: String?,
    val youTubeFrames: Boolean,
)

internal object CardThumbnailPolicy {
    fun resolve(
        video: Video,
        lookup: DeArrowLookup,
        thumbnailsOnly: Boolean,
    ): CardThumbnail =
        CardThumbnail(
            url = video.thumbnailUrl,
            youTubeFrames = false,
        )
}
