package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp

private val SwipeDistance = 64.dp

internal fun indigoSwipeCompleted(drag: Float, threshold: Float, open: Boolean): Boolean =
    if (open) drag <= -threshold else drag >= threshold

@Composable
internal fun Modifier.indigoSwipe(enabled: Boolean, open: Boolean, onSwipe: () -> Unit): Modifier {
    val threshold = with(LocalDensity.current) { SwipeDistance.toPx() }
    val action by rememberUpdatedState(onSwipe)
    var distance by remember { mutableFloatStateOf(0f) }
    val state = rememberDraggableState { distance += it }
    return draggable(state, Orientation.Vertical, enabled = enabled,
        onDragStarted = { distance = 0f },
        onDragStopped = {
            if (indigoSwipeCompleted(distance, threshold, open)) action()
        })
}

/** A downward drag reaches this connection only after the list consumes its scroll. */
@Composable
internal fun rememberIndigoPullToClose(enabled: Boolean, onClose: () -> Unit): NestedScrollConnection {
    val threshold = with(LocalDensity.current) { SwipeDistance.toPx() }
    val action by rememberUpdatedState(onClose)
    return remember(enabled, threshold) {
        object : NestedScrollConnection {
            private var distance = 0f

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (!enabled || source != NestedScrollSource.UserInput) return Offset.Zero
                if (consumed.y != 0f || available.y < 0f) distance = 0f
                if (available.y <= 0f) return Offset.Zero
                distance += available.y
                return Offset(0f, available.y)
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                val close = enabled && indigoSwipeCompleted(distance, threshold, open = false)
                distance = 0f
                if (close) action()
                return if (close) Velocity(0f, available.y) else Velocity.Zero
            }
        }
    }
}
