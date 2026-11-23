package com.v2ray.ang.ui.main

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.v2ray.ang.R
import com.v2ray.ang.util.Utils
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

@Composable
internal fun SubscriptionWelcome(onAction: (MainAction) -> Unit, modifier: Modifier = Modifier) {
    var showInput by rememberSaveable { mutableStateOf(false) }
    Box(modifier, contentAlignment = Alignment.Center) {
        Column(
            Modifier.widthIn(max = 480.dp).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.primaryContainer) {
                Column(Modifier.fillMaxWidth().padding(28.dp)) {
                    Icon(painterResource(R.drawable.ic_skypass), null, Modifier.size(48.dp))
                    Spacer(Modifier.height(24.dp))
                    Text(stringResource(R.string.acc_add_subscription), style = MaterialTheme.typography.headlineMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(stringResource(R.string.skypass_welcome_hint), style = MaterialTheme.typography.bodyLarge)
                }
            }
            Button(onClick = { showInput = true }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.skypass_enter_link))
            }
            FilledTonalButton(onClick = { onAction(MainAction.ImportQRcode) }, modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.menu_item_scan_qrcode))
            }
        }
    }
    if (showInput) {
        var link by rememberSaveable { mutableStateOf("") }
        val trimmed = link.trim()
        AlertDialog(
            onDismissRequest = { showInput = false },
            title = { Text(stringResource(R.string.acc_add_subscription)) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()).imePadding()) {
                    OutlinedTextField(
                        value = link, onValueChange = { link = it },
                        label = { Text(stringResource(R.string.skypass_enter_link)) },
                        placeholder = { Text("https://…") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = trimmed.toHttpUrlOrNull() != null && Utils.isValidSubUrl(trimmed),
                    onClick = {
                        showInput = false
                        onAction(MainAction.ImportBatchConfig(trimmed))
                    }
                ) { Text(stringResource(R.string.acc_add_subscription)) }
            },
            dismissButton = {
                TextButton(onClick = { showInput = false }) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }
}
