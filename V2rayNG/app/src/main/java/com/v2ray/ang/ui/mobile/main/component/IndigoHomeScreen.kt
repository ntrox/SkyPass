package com.v2ray.ang.ui.mobile.main.component

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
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

internal val IndigoFont = FontFamily(Font(R.font.onest))
internal val IndigoNight = Color(0xFF25243C)
internal val IndigoAccent = Color(0xFFC365E3)
internal val IndigoPing = Color(0xFF85E53C)
internal val IndigoPingSlow = Color(0xFFF25742)
internal val IndigoBadge = Color(0xFFBE991B)

/** Glass centre of the 375 x 812 reference frame, where the connection button sits. */
private const val GlassCentreRatio = 494.5f / 812f

/** Distance between the glass centre and the centre of the aurora artwork. */
private val WaveGap = 94.65.dp

/** Glass centre while the picker is open; only the lower glow stays on screen. */
private val ExpandedGlassCentre = (-117.5).dp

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
        val layout = indigoLayout(maxWidth, maxHeight)
        val scale = layout.artScale
        val contentTop = maxOf(topInset, 60.dp * scale)
        val bottomPadding = maxOf(40.dp, bottomInset + 16.dp)
        val current = home.current
        val available = current != null
        val canBrowse = home.groups.isNotEmpty() || current != null
        val bottomBlock = bottomPadding + (if (canBrowse) 59.dp else 0.dp) + 42.dp
        val closedGlass = minOf(maxHeight * GlassCentreRatio, maxHeight - bottomBlock - 16.dp - 115.5.dp * scale)
        val glassY by animateDpAsState(if (expanded) ExpandedGlassCentre * scale else closedGlass,
            spring(dampingRatio = 0.88f, stiffness = 520f), label = "glass position")
        val waveY = glassY - WaveGap * scale
        val lit by animateFloatAsState(if (expanded || main.isRunning) 1f else 0f, label = "connection light")
        val symbolOpacity by animateFloatAsState(if (expanded) 0f else 1f, label = "connection symbol")
        val pickerProgress by animateFloatAsState(if (expanded) 1f else 0f, tween(220), label = "server picker")

        artwork?.let {
            IndigoScene(it, Modifier.fillMaxSize(), scale, waveY, glassY, lit, symbolOpacity, available)
        }
        if (pickerProgress < 1f) {
            val more = stringResource(R.string.acc_more)
            Text(stringResource(R.string.indigo_brand), Modifier.alpha(1f - pickerProgress)
                .offset(x = layout.brandInset, y = contentTop)
                .clip(RoundedCornerShape(12.dp))
                .clickable(enabled = !expanded, role = Role.Button, onClickLabel = more) { managing = true },
                color = Color.White, fontSize = 44.sp, lineHeight = 56.sp, fontFamily = IndigoFont)
            val toggleLabel = stringResource(if (main.isRunning) R.string.skypass_disconnect else R.string.skypass_connect)
            Box(Modifier.alpha(1f - pickerProgress)
                .offset(x = maxWidth / 2 - 115.5.dp * scale, y = glassY - 115.5.dp * scale)
                .size(231.dp * scale).clip(RoundedCornerShape(80.dp * scale))
                .semantics { contentDescription = toggleLabel }
                .toggleable(value = main.isRunning, enabled = !expanded && (main.isRunning || current != null),
                    role = Role.Switch) {
                    if (!main.isRunning && current != null && current.guid != main.selectedGuid)
                        onAction(MainAction.SelectServer(current.guid))
                    onAction(MainAction.ToggleService)
                })
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().alpha(1f - pickerProgress)) {
                IndigoBottomBar(current, importing || home.loading, canBrowse, bottomPadding, layout.sheetWidth,
                    summaryFocus, { expanded = true }, { onAction(MainAction.ImportClipboard) })
            }
        }
        if (pickerProgress > 0f) {
            IndigoServerPicker(home, main.selectedGuid, query, { query = it }, onAction, layout, contentTop,
                closePicker, Modifier.alpha(pickerProgress)) { guid ->
                onAction(MainAction.SelectServer(guid))
                closePicker()
            }
        }
    }
}

@Composable
private fun IndigoBottomBar(
    current: ServerRowUiModel?,
    loading: Boolean,
    canBrowse: Boolean,
    bottomPadding: Dp,
    contentWidth: Dp,
    summaryFocus: FocusRequester,
    onOpen: () -> Unit,
    onImport: () -> Unit,
) {
    val serversLabel = stringResource(R.string.indigo_servers)
    Column(Modifier.fillMaxWidth().padding(bottom = bottomPadding),
        horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.widthIn(max = contentWidth).fillMaxWidth().padding(horizontal = 24.dp)) {
            if (canBrowse) {
                Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable(role = Role.Button,
                        onClickLabel = serversLabel, onClick = onOpen)
                        .semantics { contentDescription = serversLabel },
                        contentAlignment = Alignment.Center) { IndigoChevron(up = false) }
                }
                Spacer(Modifier.height(11.dp))
            }
            when {
                current != null -> Box(Modifier.fillMaxWidth().height(42.dp).focusRequester(summaryFocus)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(role = Role.Button, onClickLabel = serversLabel, onClick = onOpen)) {
                    IndigoServerRow(current)
                }
                loading -> Box(Modifier.fillMaxWidth().height(42.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                }
                else -> IndigoPaste(onImport)
            }
        }
    }
}

/** Chevron from the design: 30 x 10 path with a 4 dp round stroke. */
@Composable
internal fun IndigoChevron(up: Boolean) {
    Canvas(Modifier.size(34.dp, 14.dp)) {
        val stroke = 4.dp.toPx()
        val top = 2.dp.toPx()
        val bottom = 12.dp.toPx()
        val path = Path().apply {
            moveTo(2.dp.toPx(), if (up) bottom else top)
            lineTo(17.dp.toPx(), if (up) top else bottom)
            lineTo(32.dp.toPx(), if (up) bottom else top)
        }
        drawPath(path, Color.White.copy(alpha = .8f),
            style = Stroke(width = stroke, cap = StrokeCap.Round, join = StrokeJoin.Round))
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
    val wave = remember(art) { BitmapPainter(art.wave) }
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
            with(wave) { draw(waveSize) }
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
