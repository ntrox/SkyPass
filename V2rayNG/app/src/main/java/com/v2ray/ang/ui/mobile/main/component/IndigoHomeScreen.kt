package com.v2ray.ang.ui.mobile.main.component

import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.v2ray.ang.R
import com.v2ray.ang.ui.mobile.compose.LocalDarkTheme
import com.v2ray.ang.ui.mobile.main.MainAction
import com.v2ray.ang.vm.MainViewModel
import com.v2ray.ang.vm.SubscriptionUpdateViewModel

internal val IndigoFont = FontFamily(Font(R.font.onest))
internal val IndigoNight = Color(0xFF25243C)
internal val IndigoAccent = Color(0xFFC365E3)
internal val IndigoPing = Color(0xFF85E53C)
internal val IndigoPingSlow = Color(0xFFF25742)

/** Glass centre of the 375 x 812 reference frame, where the connection button sits. */
private const val GlassCentreRatio = 494.5f / 812f

/** Distance between the glass centre and the centre of the aurora artwork. */
private val WaveGap = 94.65.dp

/** Glass centre while the picker is open; only the lower glow stays on screen. */
private val ExpandedGlassCentre = (-117.5).dp

private fun homeOpacity(pickerProgress: Float): Float = (1f - pickerProgress / .6f).coerceIn(0f, 1f)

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
    val subscriptionUpdater: SubscriptionUpdateViewModel = viewModel()
    val refreshingSubscription by subscriptionUpdater.isLoading.collectAsStateWithLifecycle()
    val artwork by mainViewModel.indigoArtwork.collectAsStateWithLifecycle()
    val tilt = rememberIndigoTilt()
    var expanded by rememberSaveable { mutableStateOf(false) }
    val search = rememberTextFieldState()
    val query = search.text.toString()
    val pickerTransition = updateTransition(expanded, label = "server picker transition")
    val pickerProgress = pickerTransition.animateFloat(
        transitionSpec = { tween(460, easing = FastOutSlowInEasing) },
        label = "server picker progress",
    ) { open -> if (open) 1f else 0f }
    val transitioning = pickerTransition.isRunning || expanded != pickerTransition.currentState
    val homeInteractive = !expanded && !transitioning
    val pickerInteractive = expanded && !transitioning
    val focusManager = LocalFocusManager.current
    val summaryFocus = remember { FocusRequester() }
    var restoreSummaryFocus by remember { mutableStateOf(false) }
    LaunchedEffect(query) { onAction(MainAction.SearchPicker(query)) }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val pickerGroupId = home.groupId
    LaunchedEffect(pickerInteractive, pickerGroupId, lifecycle) {
        if (pickerInteractive && pickerGroupId != null) {
            lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                mainViewModel.testPickerServers(pickerGroupId)
            }
        }
    }
    val closePicker = {
        focusManager.clearFocus()
        expanded = false
        restoreSummaryFocus = true
    }
    LaunchedEffect(homeInteractive, home.current?.guid) {
        if (homeInteractive && restoreSummaryFocus) {
            search.clearText()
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

    val current = home.current
    val canBrowse = home.groups.isNotEmpty() || current != null
    val openPicker = { expanded = true }
    BoxWithConstraints(Modifier.fillMaxSize().background(IndigoNight)
        .indigoSwipe(enabled = homeInteractive && canBrowse, open = true, onSwipe = openPicker)) {
        val density = LocalDensity.current
        val topInset = with(density) { WindowInsets.statusBars.getTop(this).toDp() }
        val bottomInset = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
        val layout = indigoLayout(maxWidth, maxHeight)
        val scale = layout.artScale
        val contentTop = maxOf(topInset, 60.dp * scale)
        val bottomPadding = maxOf(40.dp, bottomInset + 16.dp)
        val available = current != null
        val bottomBlock = bottomPadding + (if (canBrowse) 59.dp else 0.dp) + 42.dp
        val closedGlass = minOf(maxHeight * GlassCentreRatio, maxHeight - bottomBlock - 16.dp - 115.5.dp * scale)
        val connectionLight = animateFloatAsState(if (main.isRunning) 1f else 0f, label = "connection light")

        artwork?.let {
            IndigoScene(it, Modifier.fillMaxSize(), scale, closedGlass, pickerProgress, connectionLight, tilt, available)
        }
        if (!expanded || transitioning) {
            val more = stringResource(R.string.acc_more)
            Row(Modifier.fillMaxWidth().offset(y = contentTop).padding(start = layout.brandInset, end = 24.dp)
                .graphicsLayer {
                    val progress = pickerProgress.value
                    alpha = homeOpacity(progress)
                    translationY = -20.dp.toPx() * progress
                }, verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    Text(stringResource(R.string.indigo_brand), Modifier.clip(RoundedCornerShape(12.dp))
                        .clickable(enabled = homeInteractive, role = Role.Button, onClickLabel = more) { managing = true },
                        color = Color.White, fontSize = 44.sp, lineHeight = 56.sp, fontFamily = IndigoFont,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
                IndigoUpdateButton(R.string.update_check_for_update, enabled = homeInteractive) {
                    onNavigate(MainDestination.CheckUpdate)
                }
            }
            val toggleLabel = stringResource(if (main.isRunning) R.string.skypass_disconnect else R.string.skypass_connect)
            Box(Modifier.offset(x = maxWidth / 2 - 115.5.dp * scale, y = closedGlass - 115.5.dp * scale)
                .size(231.dp * scale).clip(RoundedCornerShape(80.dp * scale))
                .semantics { contentDescription = toggleLabel }
                .toggleable(value = main.isRunning, enabled = homeInteractive && (main.isRunning || current != null),
                    role = Role.Switch) {
                    if (!main.isRunning && current != null && current.guid != main.selectedGuid)
                        onAction(MainAction.SelectServer(current.guid))
                    onAction(MainAction.ToggleService)
                })
            Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().graphicsLayer {
                val progress = pickerProgress.value
                alpha = homeOpacity(progress)
                translationY = -28.dp.toPx() * progress
            }) {
                IndigoBottomBar(current, importing || home.loading, canBrowse, homeInteractive, bottomPadding, layout.sheetWidth,
                    summaryFocus, openPicker, { onAction(MainAction.ImportClipboard) })
            }
        }
        if (expanded || transitioning) {
            IndigoServerPicker(home, main.selectedGuid, search, onAction, layout, contentTop,
                closePicker, interactive = pickerInteractive, refreshing = importing || refreshingSubscription,
                onRefresh = { groupId ->
                    if (!subscriptionUpdater.isLoading.value) {
                        subscriptionUpdater.updateSubscriptionsOnly(groupId, onUpdated = { onAction(MainAction.RefreshGroups) })
                    }
                }, modifier = Modifier.graphicsLayer {
                    val progress = pickerProgress.value
                    alpha = ((progress - .38f) / .62f).coerceIn(0f, 1f)
                    translationY = 52.dp.toPx() * (1f - progress)
                }) { guid ->
                onAction(MainAction.SelectServer(guid))
                closePicker()
            }
        }
    }
}

@Composable
internal fun IndigoUpdateButton(description: Int, enabled: Boolean, onClick: () -> Unit) {
    val label = stringResource(description)
    TextButton(onClick = onClick, enabled = enabled,
        modifier = Modifier.semantics { contentDescription = label },
        colors = ButtonDefaults.textButtonColors(contentColor = Color.White,
            disabledContentColor = Color.White.copy(alpha = .45f))) {
        Text(stringResource(R.string.update_now), fontFamily = IndigoFont, fontSize = 14.sp)
    }
}

@Composable
private fun IndigoBottomBar(
    current: ServerRowUiModel?,
    loading: Boolean,
    canBrowse: Boolean,
    interactive: Boolean,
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
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable(enabled = interactive, role = Role.Button,
                        onClickLabel = serversLabel, onClick = onOpen)
                        .semantics { contentDescription = serversLabel },
                        contentAlignment = Alignment.Center) { IndigoChevron(up = false) }
                }
                Spacer(Modifier.height(11.dp))
            }
            when {
                current != null -> Box(Modifier.fillMaxWidth().height(42.dp).focusRequester(summaryFocus)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(enabled = interactive, role = Role.Button, onClickLabel = serversLabel, onClick = onOpen)) {
                    IndigoServerRow(current)
                }
                loading -> Box(Modifier.fillMaxWidth().height(42.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(24.dp), color = Color.White, strokeWidth = 2.dp)
                }
                else -> IndigoPaste(onImport, enabled = interactive)
            }
        }
    }
}

/** Chevron from the design: 30 x 10 path with a 4 dp round stroke. */
@Composable
internal fun IndigoChevron(up: Boolean) {
    val icon = if (up) R.drawable.indigo_up else R.drawable.indigo_down
    Image(painterResource(icon), contentDescription = null, modifier = Modifier.size(34.dp, 14.4.dp))
}

@Composable
private fun IndigoScene(
    art: IndigoArtwork,
    modifier: Modifier,
    scale: Float,
    closedGlass: Dp,
    pickerProgress: State<Float>,
    connectionLight: State<Float>,
    tilt: State<Offset>,
    available: Boolean,
) {
    val waveOff = remember(art) { BitmapPainter(art.waveOff) }
    val waveOn = remember(art) { BitmapPainter(art.waveOn) }
    val glassOff = remember(art) { BitmapPainter(art.glassOff) }
    val glassOn = remember(art) { BitmapPainter(art.glassOn) }
    val bolt = remember(art) { BitmapPainter(art.bolt) }
    val dots = remember(art) { BitmapPainter(art.dots) }
    Canvas(modifier.background(IndigoNight)) {
        val progress = pickerProgress.value
        val glassY = closedGlass + (ExpandedGlassCentre * scale - closedGlass) * progress
        val waveY = glassY - WaveGap * scale
        val light = connectionLight.value
        val lit = light + (1f - light) * progress
        val symbolOpacity = homeOpacity(progress)
        val unit = 1.dp.toPx() * scale
        val center = glassY.toPx()
        val offset = tilt.value
        val waveWidth = maxOf(895 * unit, size.width + 48 * unit)
        val waveSize = Size(waveWidth, 504 * unit)
        translate((size.width - waveWidth) / 2 + offset.x * 24 * unit,
            waveY.toPx() - waveSize.height / 2 + offset.y * 16 * unit) {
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
