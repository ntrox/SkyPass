package com.v2ray.ang.ui.mobile.main.component

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.LocalDarkTheme
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.vm.MainViewModel
import kotlin.math.abs

internal val IndigoFont = FontFamily(Font(R.font.onest))
private val IndigoNight = Color(0xFF25243C)

@Composable
fun IndigoHomeScreen(mainViewModel: MainViewModel, onAction: (MainAction) -> Unit, onNavigate: (MainDestination) -> Unit) {
    var managing by rememberSaveable { mutableStateOf(false) }
    if (managing) {
        BackHandler {
            onAction(MainAction.Search(""))
            managing = false
        }
        MainScreen(mainViewModel, onAction, onNavigate)
        return
    }

    val main by mainViewModel.uiState.collectAsStateWithLifecycle()
    val home by mainViewModel.indigoHome.collectAsStateWithLifecycle()
    val importing by mainViewModel.isLoading.collectAsStateWithLifecycle()
    val artwork by mainViewModel.indigoArtwork.collectAsStateWithLifecycle()
    var expanded by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val summaryFocus = remember { FocusRequester() }
    var restoreSummaryFocus by remember { mutableStateOf(false) }
    LaunchedEffect(query) { onAction(MainAction.SearchPicker(query)) }
    val closePicker = { expanded = false; query = ""; restoreSummaryFocus = true }
    LaunchedEffect(expanded, home.current?.guid) {
        if (!expanded && restoreSummaryFocus) {
            if (home.current != null) summaryFocus.requestFocus()
            restoreSummaryFocus = false
        }
    }
    BackHandler(enabled = expanded, onBack = closePicker)

    val view = LocalView.current
    val window = LocalActivity.current?.window
    val bars = remember(view, window) { window?.let { WindowCompat.getInsetsController(it, view) } }
    val appDark by rememberUpdatedState(LocalDarkTheme.current)
    SideEffect {
        bars?.isAppearanceLightStatusBars = false
        bars?.isAppearanceLightNavigationBars = false
    }
    DisposableEffect(bars) {
        onDispose {
            bars?.isAppearanceLightStatusBars = !appDark
            bars?.isAppearanceLightNavigationBars = !appDark
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(IndigoNight)) {
        val density = LocalDensity.current
        val topInset = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
        val bottomInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
        val closedHeight = 106.dp + maxOf(24.dp, bottomInset)
        val sheetHeight by animateDpAsState(
            if (expanded) maxHeight - maxOf(48.dp, topInset) else closedHeight,
            spring(dampingRatio = 0.88f, stiffness = 520f), label = "server sheet"
        )
        val scale = minOf(maxWidth / 375.dp, maxHeight / 812.dp)
        val centerY = minOf(maxHeight * (512.5f / 812f), maxHeight - closedHeight - 135.dp * scale)
        val centerX = maxWidth / 2
        val current = home.current
        Box(Modifier.fillMaxSize().then(if (expanded) Modifier.blur(17.dp) else Modifier)) {
            artwork?.let { IndigoArtwork(it, Modifier.fillMaxSize(), main.isRunning, current != null, scale, centerY) }
            if (!expanded) {
                val more = stringResource(R.string.acc_more)
                Text(stringResource(R.string.indigo_brand), Modifier.offset(x = 32.dp, y = maxOf(topInset, 60.dp * scale))
                    .clip(RoundedCornerShape(12.dp)).clickable(role = Role.Button, onClickLabel = more) { managing = true },
                    color = Color.White, fontSize = 48.sp, lineHeight = 59.sp, fontFamily = IndigoFont)
                val toggleLabel = stringResource(if (main.isRunning) R.string.skypass_disconnect else R.string.skypass_connect)
                Box(Modifier.offset(x = centerX - 115.5.dp * scale, y = centerY - 115.5.dp * scale)
                    .size(231.dp * scale).clip(RoundedCornerShape(80.dp * scale))
                    .semantics { contentDescription = toggleLabel }
                    .toggleable(value = main.isRunning, enabled = main.isRunning || current != null, role = Role.Switch) {
                        if (!main.isRunning && current != null && current.guid != main.selectedGuid)
                            onAction(MainAction.SelectServer(current.guid))
                        onAction(MainAction.ToggleService)
                    })
            } else {
                Text(stringResource(R.string.indigo_brand), Modifier.clearAndSetSemantics {}.offset(32.dp, maxOf(topInset, 60.dp * scale)),
                    color = Color.White, fontSize = 48.sp, fontFamily = IndigoFont)
            }
        }
        if (expanded) {
            Spacer(Modifier.fillMaxWidth().height(maxOf(48.dp, topInset)).pointerInput(Unit) {
                detectTapGestures { closePicker() }
            })
        }
        val sheetShape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)
        val canBrowse = home.groups.isNotEmpty() || home.current != null
        val toggleSheet = { if (expanded) closePicker() else if (canBrowse) expanded = true }
        val handleLabel = stringResource(if (expanded) R.string.acc_back else R.string.indigo_servers)
        Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(sheetHeight).clip(sheetShape)
            .background(Color(0xFF9050FF).copy(alpha = 0.20f))
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .37f), Color.Transparent, Color.Transparent)), sheetShape)) {
            Box(Modifier.fillMaxWidth().height(38.dp)
                .pointerInput(canBrowse, expanded) {
                    var distance = 0f
                    detectVerticalDragGestures(onDragStart = { distance = 0f }, onDragEnd = {
                        if (abs(distance) > 12.dp.toPx()) {
                            if (distance < 0 && canBrowse) expanded = true
                            if (distance > 0) closePicker()
                        }
                    }) { change, delta -> change.consume(); distance += delta }
                }
                .then(if (canBrowse || expanded) Modifier.clickable(role = Role.Button, onClick = toggleSheet)
                    .semantics { contentDescription = handleLabel } else Modifier),
                contentAlignment = Alignment.TopCenter) {
                Spacer(Modifier.padding(top = 12.dp).size(80.dp, 4.dp)
                    .background(Color.White.copy(alpha = .70f), RoundedCornerShape(5.dp)))
            }
            if (expanded) {
                IndigoServerPicker(home, main.selectedGuid, query, { query = it }, onAction) { guid ->
                    onAction(MainAction.SelectServer(guid))
                    closePicker()
                }
            } else if (current != null) {
                Box(Modifier.fillMaxWidth().focusRequester(summaryFocus).clickable(role = Role.Button, onClickLabel = stringResource(R.string.indigo_servers),
                    onClick = toggleSheet).padding(horizontal = 24.dp)) { IndigoServerSummary(current) }
            } else if (importing || home.loading) {
                Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                }
            } else {
                IndigoPaste { onAction(MainAction.ImportClipboard) }
            }
        }
    }
}

@Composable
private fun IndigoArtwork(art: IndigoArtwork, modifier: Modifier, running: Boolean, available: Boolean, scale: Float, centerY: androidx.compose.ui.unit.Dp) {
    val off = remember(art) { BitmapPainter(art.off) }
    val on = remember(art) { BitmapPainter(art.on) }
    val bolt = remember(art) { BitmapPainter(art.bolt) }
    val dots = remember(art) { BitmapPainter(art.dots) }
    val lit by animateFloatAsState(if (running) 1f else 0f, label = "connection light")
    Canvas(modifier) {
        val unit = 1.dp.toPx() * scale
        val center = centerY.toPx()
        translate(size.width / 2 - 187.5f * unit, center - 362.5f * unit) {
            with(off) { draw(Size(375 * unit, 650 * unit)) }
            if (lit > 0f) with(on) { draw(Size(375 * unit, 650 * unit), alpha = lit) }
        }
        if (lit < 1f) translate(size.width / 2 - 52.23f * unit, center - 40.5f * unit) {
            with(bolt) { draw(Size(104.46f * unit, 117.625f * unit), alpha = (1f - lit) * if (available) 1f else .35f) }
        }
        if (lit > 0f) translate(size.width / 2 - 50.206f * unit, center - 40.5f * unit) {
            with(dots) { draw(Size(100.412f * unit, 114.25f * unit), alpha = lit) }
        }
    }
}
