package io.github.aedev.flow.ui.screens.subscriptions

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.aedev.flow.data.innertube.SubscriptionRefreshStage

@Composable
internal fun SubscriptionsRefreshStatus(
    stage: SubscriptionRefreshStage,
    processedChannels: Int,
    totalChannels: Int,
    lastRefreshText: String?,
    lastRefreshVideoCount: Int,
    showLastRefreshVideoCount: Boolean,
    modifier: Modifier = Modifier,
) {
    // Silent background refresh
}
