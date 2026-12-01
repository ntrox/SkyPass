package com.v2ray.ang.ui.mobile.main.component

import androidx.compose.foundation.Canvas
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.v2ray.ang.R
import com.v2ray.ang.util.flagInServerName
import com.v2ray.ang.ui.mobile.main.MainAction

@Composable
internal fun IndigoPaste(onClick: () -> Unit) {
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable(role = Role.Button, onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        Canvas(Modifier.size(40.dp)) {
            val arm = 12.dp.toPx()
            val line = Color(0xFFD9D9D9)
            drawLine(line, center - Offset(arm, 0f), center + Offset(arm, 0f), 2.dp.toPx())
            drawLine(line, center - Offset(0f, arm), center + Offset(0f, arm), 2.dp.toPx())
        }
        Text(stringResource(R.string.indigo_paste), color = Color.White, fontSize = 16.sp,
            fontFamily = IndigoFont, fontWeight = FontWeight.Medium)
    }
}

@Composable
internal fun IndigoServerSummary(server: ServerRowUiModel) {
    val flag = remember(server.remarks) { flagInServerName(server.remarks) }
    val title = remember(server.remarks, flag) {
        server.remarks.removePrefix(flag.orEmpty()).trim().ifBlank { server.profile.configType.name }
    }
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(40.dp).clip(CircleShape), contentAlignment = Alignment.Center) {
            when (flag) {
                "🇳🇱" -> Image(painterResource(R.drawable.indigo_nl), null, Modifier.fillMaxSize())
                null -> Image(painterResource(R.drawable.ic_skypass), null, Modifier.size(32.dp))
                else -> Text(flag, Modifier.clearAndSetSemantics {}, fontSize = 29.sp)
            }
        }
        Text(title, Modifier.weight(1f), color = Color.White, fontFamily = IndigoFont, fontSize = 16.sp,
            fontWeight = FontWeight.Medium, lineHeight = 20.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (server.testDelayMillis > 0) {
                Text(stringResource(R.string.server_test_delay_value, server.testDelayMillis),
                    color = Color(0xFF85E53C), fontFamily = IndigoFont, fontSize = 14.sp, lineHeight = 17.sp)
            } else if (server.testDelayMillis < 0) {
                Text(stringResource(R.string.indigo_unreachable), color = Color(0xFFFFB4AB),
                    fontFamily = IndigoFont, fontSize = 14.sp, lineHeight = 17.sp)
            }
            Text(server.profile.configType.name, Modifier.background(Color(0xFFBE991B), CircleShape)
                .padding(horizontal = 10.dp, vertical = 2.dp), color = Color.White, fontFamily = IndigoFont,
                fontSize = 12.sp, lineHeight = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun IndigoServerPicker(
    home: IndigoHomeState,
    selectedGuid: String?,
    query: String,
    onQuery: (String) -> Unit,
    onAction: (MainAction) -> Unit,
    wide: Boolean,
    select: (String) -> Unit,
) {
    LazyColumn(Modifier.fillMaxSize().navigationBarsPadding().imePadding(),
        contentPadding = PaddingValues(bottom = 16.dp)) {
        item(key = "picker-header") {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(stringResource(R.string.indigo_servers), color = Color.White, fontFamily = IndigoFont,
                    fontSize = 24.sp, lineHeight = 31.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(24.dp))
                val hint = stringResource(R.string.indigo_search)
                val field = RoundedCornerShape(16.dp)
                BasicTextField(query, onQuery, Modifier.padding(horizontal = 24.dp).widthIn(max = 327.dp).fillMaxWidth()
                    .heightIn(min = 52.dp).clip(field).background(Color.White.copy(alpha = .10f))
                    .border(1.dp, Color.White, field).semantics { contentDescription = hint },
                    singleLine = true, keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    cursorBrush = SolidColor(Color.White), textStyle = TextStyle(
                        color = Color.White, fontSize = 16.sp, fontFamily = IndigoFont),
                    decorationBox = { edit ->
                        Box(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp),
                            contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) Text(hint, Modifier.clearAndSetSemantics {}, color = Color.White,
                                fontFamily = IndigoFont, fontSize = 16.sp, fontWeight = FontWeight.Light)
                            edit()
                        }
                    })
                Spacer(Modifier.height(24.dp))
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).fillMaxWidth().selectableGroup(),
                    horizontalArrangement = if (wide) Arrangement.Center else Arrangement.Start) {
                    home.groups.forEach { group -> key(group.id) {
                        val selected = group.id == home.groupId
                        Column(Modifier.width(IntrinsicSize.Max).selectable(selected = selected, role = Role.Tab,
                            onClick = { onAction(MainAction.SelectGroup(group.id)) }),
                            horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.heightIn(min = 47.dp).padding(horizontal = 24.dp),
                                contentAlignment = Alignment.Center) {
                                Text(group.indigoTabTitle(), color = Color.White, fontFamily = IndigoFont,
                                    fontSize = 16.sp, fontWeight = FontWeight.Medium)
                            }
                            Spacer(Modifier.fillMaxWidth().height(3.dp)
                                .background(if (selected) Color(0xFFC365E3) else Color.Transparent))
                        }
                    } }
                }
                Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color.White.copy(alpha = .50f)))
                Spacer(Modifier.height(if (wide) 24.dp else 14.dp))
            }
        }
        if (home.matches.isEmpty() && !home.loading) {
            item(key = "picker-empty") {
                Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.indigo_no_results), color = Color.White, fontFamily = IndigoFont)
                }
                if (query.isEmpty()) IndigoPaste { onAction(MainAction.ImportClipboard) }
            }
        }
        items(home.matches, key = { it.guid }) { server ->
            Box(Modifier.fillMaxWidth().selectable(selected = server.guid == selectedGuid,
                role = Role.RadioButton, onClick = { select(server.guid) })
                .padding(horizontal = 24.dp, vertical = 10.dp)) { IndigoServerSummary(server) }
        }
    }
}
