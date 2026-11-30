package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.main.MainAction

@Composable
fun MainBottomBar(
    displayText: String,
    isRunning: Boolean,
    onAction: (MainAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val container by animateColorAsState(
        if (isRunning) colors.tertiaryContainer else colors.surfaceContainerHigh,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "Connection surface"
    )
    val foreground = if (isRunning) colors.onTertiaryContainer else colors.onSurface
    Surface(
        modifier = modifier.widthIn(max = 520.dp).fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars).padding(horizontal = 12.dp, vertical = 8.dp),
        shape = MaterialTheme.shapes.extraLarge,
        color = container,
        contentColor = foreground,
        shadowElevation = 2.dp
    ) {
        Row(
            Modifier.padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = { onAction(MainAction.TestCurrentServer) },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                color = container,
                contentColor = foreground,
                shape = MaterialTheme.shapes.large
            ) {
                Box(
                    Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Text(displayText, style = MaterialTheme.typography.bodyMedium)
                }
            }
            Button(onClick = { onAction(MainAction.ToggleService) }) {
                Crossfade(
                    targetState = isRunning,
                    animationSpec = MaterialTheme.motionScheme.fastEffectsSpec(),
                    label = "Connection action"
                ) { connected ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Icon(painterResource(if (connected) R.drawable.ic_stop_24dp else R.drawable.ic_play_24dp), null)
                        Text(stringResource(if (connected) R.string.skypass_disconnect else R.string.skypass_connect))
                    }
                }
            }
        }
    }
}
