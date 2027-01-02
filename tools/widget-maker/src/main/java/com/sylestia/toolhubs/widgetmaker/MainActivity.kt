package com.sylestia.toolhubs.widgetmaker

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.appwidget.updateAll
import com.sylestia.toolhubs.widgetmaker.data.WidgetStore
import com.sylestia.toolhubs.widgetmaker.data.WidgetZipImporter
import com.sylestia.toolhubs.widgetmaker.model.WidgetBlock
import com.sylestia.toolhubs.widgetmaker.widget.WidgetMakerWidget
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF9BE5CC),
                    onPrimary = Color(0xFF09251D),
                    background = Color(0xFF0C1117),
                    surface = Color(0xFF171F28),
                    onSurface = Color(0xFFE7EEF2)
                )
            ) { WidgetMakerScreen(this) }
        }
    }
}

@Composable
private fun WidgetMakerScreen(context: ComponentActivity) {
    val blocks = remember { mutableStateListOf<WidgetBlock>().apply { addAll(WidgetStore.read(context)) } }
    var selectedType by remember { mutableStateOf("text") }
    var status by remember { mutableStateOf("Import a widget ZIP or start with a blank design.") }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching { WidgetZipImporter.import(context, uri) }
                .onSuccess { imported ->
                    blocks.clear()
                    blocks.addAll(imported)
                    WidgetStore.save(context, imported)
                    status = "Imported ${imported.size} top-level blocks. Save or pin your widget."
                }
                .onFailure { error -> status = error.message ?: "Could not import this ZIP." }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0C1117)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("TOOL HUBS  /  WIDGET STUDIO", color = Color(0xFF9BE5CC), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Widget Maker", color = Color(0xFFE7EEF2), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Import a cascade. Make it yours.", color = Color(0xFF9AAAB5), fontSize = 14.sp)
            }

            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171F28)), shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LIVE PREVIEW", color = Color(0xFF9BE5CC), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    blocks.forEach { block -> PreviewBlock(block) }
                    Text("Android home-screen widget preview", color = Color(0xFF82929D), fontSize = 11.sp)
                }
            }

            Text("BLOCKS", color = Color(0xFFE7EEF2), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(blocks, key = { _, block -> block.id }) { index, block ->
                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF171F28)), shape = RoundedCornerShape(18.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(block.type.uppercase(), color = Color(0xFF9BE5CC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { blocks.removeAt(index) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove block", tint = Color(0xFFB8C5CC))
                                }
                            }
                            OutlinedTextField(value = block.text, onValueChange = { blocks[index] = block.copy(text = it) }, modifier = Modifier.fillMaxWidth(), singleLine = true, label = { Text("Block content") })
                            if (block.children.isNotEmpty()) Text("${block.children.size} nested child blocks · preserved from cascade", color = Color(0xFF82929D), fontSize = 11.sp)
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("text", "button", "progress", "spacer").forEach { type ->
                        FilterChip(selected = selectedType == type, onClick = { selectedType = type }, label = { Text(type.replaceFirstChar { it.uppercase() }) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { importLauncher.launch(arrayOf("application/zip", "application/x-zip-compressed", "application/octet-stream")) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263B38), contentColor = Color(0xFFB9F3DD))) {
                        Text("Open .CASW / ZIP")
                    }
                    Button(onClick = { blocks.add(WidgetBlock(type = selectedType, text = if (selectedType == "spacer") "" else "New $selectedType")) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263B38), contentColor = Color(0xFFB9F3DD))) {
                        Text("Add block")
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = {
                        WidgetStore.save(context, blocks.toList())
                        MainScope().launch { WidgetMakerWidget().updateAll(context) }
                        status = "Saved · existing Widget Maker widgets refreshed."
                    }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9BE5CC), contentColor = Color(0xFF09251D))) { Text("Save changes") }
                    Button(onClick = {
                        WidgetStore.save(context, blocks.toList())
                        status = if (pinWidget(context)) "Android opened the home-screen pin request. Confirm placement in your launcher." else "Your launcher does not support the native pin-widget request."
                    }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263B38), contentColor = Color(0xFFB9F3DD))) { Text("Add to Home") }
                }
                Button(onClick = { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF202020), contentColor = Color(0xFFE7EEF2))) { Text("Enable music controls") }
                Text(status, color = Color(0xFF82929D), fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun PreviewBlock(block: WidgetBlock) {
    when (block.type) {
        "music-player" -> Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF101010)), shape = RoundedCornerShape(20.dp)) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(block.text.substringBefore('|').uppercase(), color = Color(0xFF999999), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Text("NOT PLAYING", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text("Play music on your phone", color = Color(0xFF999999), fontSize = 11.sp)
                Text("Ⅱ◀        ▶        ▶Ⅱ", color = Color.White, fontSize = 13.sp)
            }
        }
        "spacer" -> Spacer(Modifier.height(8.dp))
        "container", "list" -> Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (block.text.isNotBlank()) Text(block.text, color = Color(0xFF9BE5CC), fontSize = 13.sp)
            block.children.forEach { PreviewBlock(it) }
        }
        else -> Text(if (block.type == "button") "●  ${block.text}" else block.text, color = Color(0xFFE7EEF2), fontSize = 15.sp)
    }
}

private fun pinWidget(context: Context): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val manager = AppWidgetManager.getInstance(context)
    if (!manager.isRequestPinAppWidgetSupported) return false
    val provider = ComponentName(context, com.sylestia.toolhubs.widgetmaker.widget.WidgetMakerWidgetReceiver::class.java)
    return manager.requestPinAppWidget(provider, null, null)
}
