package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.util.flagInServerName
import com.v2ray.ang.ui.mobile.main.MainAction

/** Server summary used by both the home footer and the expanded picker list. */
@Composable
internal fun IndigoServerRow(server: ServerRowUiModel, modifier: Modifier = Modifier) {
    val flag = remember(server.remarks) { flagInServerName(server.remarks) }
    val title = remember(server.remarks, flag) { server.remarks.removePrefix(flag.orEmpty()).trim() }
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(40.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
            when (flag) {
                "🇳🇱" -> Image(painterResource(R.drawable.indigo_nl), null, Modifier.fillMaxSize())
                null -> Image(painterResource(R.drawable.ic_skypass), null, Modifier.size(32.dp))
                else -> Text(flag, Modifier.clearAndSetSemantics {}, fontSize = 29.sp)
            }
        }
        Text(title.ifBlank { stringResource(R.string.indigo_unnamed_server) }, Modifier.weight(1f),
            color = Color.White, fontFamily = IndigoFont, fontSize = 16.sp,
            lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        when {
            server.testDelayMillis > 0 -> Text(
                stringResource(R.string.server_test_delay_value, server.testDelayMillis),
                color = if (indigoDelayIsSlow(server.testDelayMillis)) IndigoPingSlow else IndigoPing,
                fontFamily = IndigoFont, fontSize = 14.sp, lineHeight = 17.sp)
            server.testDelayMillis < 0 -> Text(stringResource(R.string.indigo_unreachable),
                color = IndigoPingSlow, fontFamily = IndigoFont, fontSize = 14.sp, lineHeight = 17.sp)
        }
    }
}

@Composable
internal fun IndigoPaste(onClick: () -> Unit, enabled: Boolean) {
    Row(Modifier.fillMaxWidth().heightIn(min = 42.dp).clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.indigo_add), contentDescription = null, modifier = Modifier.size(22.dp))
        Text(stringResource(R.string.indigo_paste), color = Color.White, fontSize = 16.sp,
            lineHeight = 20.sp, fontFamily = IndigoFont)
    }
}

/**
 * Full-screen server picker from the SKYPASS v1 default design: oversized left-aligned
 * title, collapse chevron, rounded search field, underlined group tabs and a 62 dp row list.
 */
@Composable
internal fun IndigoServerPicker(
    home: IndigoHomeState,
    selectedGuid: String?,
    search: TextFieldState,
    onAction: (MainAction) -> Unit,
    layout: IndigoLayout,
    titleTop: Dp,
    onClose: () -> Unit,
    interactive: Boolean,
    refreshing: Boolean,
    onRefresh: (String) -> Unit,
    modifier: Modifier = Modifier,
    select: (String) -> Unit,
) {
    val scale = layout.artScale
    val refreshGroup = home.groups.firstOrNull { it.id == home.groupId && it.canRefresh }
    val pullToClose = rememberIndigoPullToClose(interactive, onClose)
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = layout.sheetWidth).fillMaxWidth().fillMaxHeight()) {
            Column(Modifier.fillMaxWidth().indigoSwipe(enabled = interactive, open = false, onSwipe = onClose)) {
                Spacer(Modifier.height(titleTop))
                Row(Modifier.fillMaxWidth().padding(start = layout.brandInset, end = 24.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.indigo_servers), Modifier.weight(1f), color = Color.White,
                        fontFamily = IndigoFont, fontSize = 44.sp, lineHeight = 56.sp,
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    refreshGroup?.let { group ->
                        IndigoUpdateButton(R.string.title_sub_update, enabled = interactive && !refreshing) {
                            onRefresh(group.id)
                        }
                    }
                }
                Spacer(Modifier.height(21.dp * scale))
                val collapseLabel = stringResource(R.string.acc_back)
                Box(Modifier.fillMaxWidth().height(48.dp), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(48.dp).clip(CircleShape).clickable(enabled = interactive, role = Role.Button,
                        onClickLabel = collapseLabel, onClick = onClose)
                        .semantics { contentDescription = collapseLabel }, contentAlignment = Alignment.Center) {
                        IndigoChevron(up = true)
                    }
                }
            }
            Spacer(Modifier.height(11.dp * scale))
            IndigoSearchField(search, interactive, Modifier.padding(horizontal = 24.dp))
            Spacer(Modifier.height(30.dp * scale))
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).selectableGroup()) {
                home.groups.forEach { group -> key(group.id) {
                    val selected = group.id == home.groupId
                    Box(Modifier.height(48.dp)
                        .selectable(selected = selected, enabled = interactive, role = Role.Tab,
                            onClick = { onAction(MainAction.SelectGroup(group.id)) })
                        .drawBehind {
                            val line = (if (selected) IndigoAccent else Color.White.copy(alpha = .50f))
                            val height = 1.dp.toPx()
                            drawRect(line, topLeft = Offset(0f, size.height - height),
                                size = Size(size.width, height))
                        }
                        .padding(horizontal = 24.dp),
                        contentAlignment = Alignment.Center) {
                        Text(group.remarks, color = Color.White, fontFamily = IndigoFont,
                            fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal)
                    }
                } }
            }
            Spacer(Modifier.height(20.dp * scale))
            LazyColumn(Modifier.fillMaxWidth().weight(1f).navigationBarsPadding().imePadding().nestedScroll(pullToClose),
                userScrollEnabled = interactive,
                overscrollEffect = null,
                contentPadding = PaddingValues(start = 24.dp, end = 24.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (home.matches.isEmpty() && !home.loading) {
                    item(key = "picker-empty") {
                        Column(Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(stringResource(R.string.indigo_no_results), color = Color.White,
                                fontFamily = IndigoFont, fontSize = 16.sp)
                            if (search.text.isEmpty()) IndigoPaste({ onAction(MainAction.ImportClipboard) }, enabled = interactive)
                        }
                    }
                }
                items(home.matches, key = { it.guid }) { server ->
                    Box(Modifier.fillMaxWidth().height(62.dp)
                        .selectable(selected = server.guid == selectedGuid, enabled = interactive, role = Role.RadioButton,
                            onClick = { select(server.guid) })
                        .padding(vertical = 10.dp)) { IndigoServerRow(server) }
                }
            }
        }
    }
}

@Composable
private fun IndigoSearchField(state: TextFieldState, enabled: Boolean, modifier: Modifier = Modifier) {
    val hint = stringResource(R.string.indigo_search)
    val clearLabel = stringResource(R.string.action_clear)
    val shape = RoundedCornerShape(16.dp)
    BasicTextField(state, modifier.fillMaxWidth().height(52.dp).clip(shape)
        .background(Color.White.copy(alpha = .10f))
        .border(1.dp, Color.White.copy(alpha = .50f), shape)
        .semantics { contentDescription = hint },
        enabled = enabled, lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        cursorBrush = SolidColor(Color.White),
        textStyle = TextStyle(color = Color.White, fontSize = 16.sp, fontFamily = IndigoFont),
        decorator = { edit ->
            Row(Modifier.fillMaxSize().padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) {
                    if (state.text.isEmpty()) Text(hint, Modifier.clearAndSetSemantics {}, color = Color.White.copy(alpha = .50f),
                        fontFamily = IndigoFont, fontSize = 16.sp, lineHeight = 20.sp, fontWeight = FontWeight.Light)
                    edit()
                }
                if (state.text.isNotEmpty()) Box(Modifier.size(48.dp).clip(CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClickLabel = clearLabel) { state.clearText() }
                    .semantics { contentDescription = clearLabel }, contentAlignment = Alignment.Center) {
                    Image(painterResource(R.drawable.indigo_clear), contentDescription = null, modifier = Modifier.size(24.dp))
                }
            }
        })
}
