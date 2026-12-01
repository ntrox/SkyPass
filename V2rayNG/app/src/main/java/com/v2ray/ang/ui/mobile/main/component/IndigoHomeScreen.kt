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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.Dp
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
        val closedHeight = minOf(maxHeight, 106.dp + maxOf(24.dp, bottomInset))
        val pickerTop = minOf(maxHeight, maxOf(48.dp, topInset))
        val sheetHeight by animateDpAsState(
            if (expanded) maxHeight - pickerTop else closedHeight,
            spring(dampingRatio = 0.88f, stiffness = 520f), label = "server sheet"
        )
        val layout = indigoLayout(maxWidth, maxHeight)
        val scale = layout.artScale
        val centerY = minOf(maxHeight * (512.5f / 812f), maxHeight - closedHeight - 135.dp * scale)
        val glassY by animateDpAsState(
            if (expanded) -117.5.dp * scale else centerY,
            spring(dampingRatio = 0.88f, stiffness = 520f), label = "glass position"
        )
        val lit by animateFloatAsState(if (expanded || main.isRunning) 1f else 0f, label = "connection light")
        val symbolOpacity by animateFloatAsState(if (expanded) 0f else 1f, label = "connection symbol")
        val waveY = maxHeight / 2 + 11.85.dp * scale
        val sheetTop = maxHeight - sheetHeight
        val centerX = maxWidth / 2
        val current = home.current
        val available = current != null
        Box(Modifier.fillMaxSize().then(if (expanded) Modifier.pointerInput(Unit) {
            detectTapGestures { closePicker() }
        } else Modifier)) {
            artwork?.let {
                IndigoScene(it, Modifier.fillMaxSize(), scale, waveY, glassY, lit, symbolOpacity, available)
            }
            if (!expanded) {
                val more = stringResource(R.string.acc_more)
                Text(stringResource(R.string.indigo_brand), Modifier.offset(x = layout.brandInset, y = maxOf(topInset, 60.dp * scale))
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
            }
        }
        val sheetShape = RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp)
        val canBrowse = home.groups.isNotEmpty() || home.current != null
        val toggleSheet = { if (expanded) closePicker() else if (canBrowse) expanded = true }
        val handleLabel = stringResource(if (expanded) R.string.acc_back else R.string.indigo_servers)
        Box(Modifier.align(Alignment.BottomCenter).width(layout.sheetWidth).height(sheetHeight).clip(sheetShape)
            .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = .37f), Color.Transparent, Color.Transparent)), sheetShape)
            .pointerInput(Unit) { detectTapGestures {} }) {
            if (expanded) artwork?.let {
                IndigoScene(it, Modifier.matchParentSize().blur(22.dp), scale, waveY - sheetTop,
                    glassY - sheetTop, lit, 0f, available)
            }
            Column(Modifier.fillMaxSize().background(Color(0xFF9050FF).copy(alpha = 0.20f))) {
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
                    IndigoServerPicker(home, main.selectedGuid, query, { query = it }, onAction, layout.wide) { guid ->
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
}

@Composable
private fun IndigoScene(
    art: IndigoArtwork,
    modifier: Modifier,
    scale: Float,
    waveY: Dp,
    glassY: Dp,
    lit: Float,
    symbolOpacity: Float,
    available: Boolean,
) {
    val waveOff = remember(art) { BitmapPainter(art.waveOff) }
    val waveOn = remember(art) { BitmapPainter(art.waveOn) }
    val glassOff = remember(art) { BitmapPainter(art.glassOff) }
    val glassOn = remember(art) { BitmapPainter(art.glassOn) }
    val bolt = remember(art) { BitmapPainter(art.bolt) }
    val dots = remember(art) { BitmapPainter(art.dots) }
    Canvas(modifier.background(IndigoNight)) {
        val unit = 1.dp.toPx() * scale
        val center = glassY.toPx()
        val waveWidth = maxOf(895 * unit, size.width)
        val waveSize = Size(waveWidth, 504 * unit)
        translate((size.width - waveWidth) / 2, waveY.toPx() - waveSize.height / 2) {
            if (lit < 1f) with(waveOff) { draw(waveSize) }
            if (lit > 0f) with(waveOn) { draw(waveSize, alpha = lit) }
        }
        translate(size.width / 2 - 240 * unit, center - 180 * unit) {
            val glassSize = Size(480 * unit, 440 * unit)
            if (lit < 1f) with(glassOff) { draw(glassSize, alpha = 1f - lit) }
            if (lit > 0f) with(glassOn) { draw(glassSize, alpha = lit) }
        }
        if (symbolOpacity > 0f && lit < 1f) translate(size.width / 2 - 52.23f * unit, center - 40.5f * unit) {
            val alpha = symbolOpacity * (1f - lit) * if (available) 1f else .35f
            with(bolt) { draw(Size(104.46f * unit, 117.625f * unit), alpha = alpha) }
        }
        if (symbolOpacity > 0f && lit > 0f) translate(size.width / 2 - 50.206f * unit, center - 40.5f * unit) {
            with(dots) { draw(Size(100.412f * unit, 114.25f * unit), alpha = lit * symbolOpacity) }
        }
    }
}
