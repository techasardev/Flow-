package io.github.aedev.flow.ui.components.shorts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import io.github.aedev.flow.R
import io.github.aedev.flow.ui.theme.PlayerScrimContent

@Composable
internal fun ShortsTopBar(
    visible: Boolean,
    showBackButton: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onSearch: (() -> Unit)? = null,
    onMoreClick: (() -> Unit)? = null,
) {
    if (!visible) return
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(Color.Black)
                .statusBarsPadding()
                .height(48.dp)
                .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showBackButton) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, stringResource(R.string.btn_back), tint = PlayerScrimContent, modifier = Modifier.size(26.dp))
            }
        } else {
            Spacer(Modifier.size(1.dp))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (onSearch != null) {
                IconButton(onClick = onSearch) {
                    Icon(ImageVector.vectorResource(R.drawable.ic_yt_search_outline), stringResource(R.string.search), tint = PlayerScrimContent, modifier = Modifier.size(26.dp))
                }
            }
            if (onMoreClick != null) {
                IconButton(onClick = onMoreClick) {
                    Icon(ImageVector.vectorResource(R.drawable.ic_yt_more_horiz), stringResource(R.string.cd_more_options), tint = PlayerScrimContent, modifier = Modifier.size(26.dp))
                }
            }
        }
    }
}
