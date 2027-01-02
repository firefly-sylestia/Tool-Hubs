package com.sylestia.toolhubs.widgetmaker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
private fun WidgetMakerScreen(context: Context) {
    val blocks = remember { mutableStateListOf<WidgetBlock>().apply { addAll(WidgetStore.read(context)) } }
    var selectedType by remember { mutableStateOf("text") }
    var status by remember { mutableStateOf("Your first widget is ready to edit.") }

    Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF0C1117)) {
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("TOOL HUBS  /  WIDGET STUDIO", color = Color(0xFF9BE5CC), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                Text("Widget Maker", color = Color(0xFFE7EEF2), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Text("Build a little piece of your world.", color = Color(0xFF9AAAB5), fontSize = 14.sp)
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF171F28)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("LIVE PREVIEW", color = Color(0xFF9BE5CC), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
                    blocks.forEach { block ->
                        if (block.type != "spacer") {
                            Text(
                                text = if (block.type == "button") "●  " + block.text else block.text,
                                color = Color(0xFFE7EEF2),
                                fontSize = 15.sp
                            )
                        }
                    }
                    Text("2 × 2  ·  Preview", color = Color(0xFF82929D), fontSize = 11.sp)
                }
            }

            Text("BLOCKS", color = Color(0xFFE7EEF2), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(blocks, key = { _, block -> block.id }) { index, block ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF171F28)),
                        shape = RoundedCornerShape(18.dp)
                    ) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(block.type.uppercase(), color = Color(0xFF9BE5CC), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.weight(1f))
                                IconButton(onClick = { blocks.removeAt(index) }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove block", tint = Color(0xFFB8C5CC))
                                }
                            }
                            OutlinedTextField(
                                value = block.text,
                                onValueChange = { blocks[index] = block.copy(text = it) },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true,
                                label = { Text("Block content") }
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    listOf("text", "button", "progress", "spacer").forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = { selectedType = type },
                            label = { Text(type.replaceFirstChar { it.uppercase() }) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = { blocks.add(WidgetBlock(type = selectedType, text = if (selectedType == "spacer") "" else "New $selectedType")) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263B38), contentColor = Color(0xFFB9F3DD))
                    ) { Text("Add block") }
                    Button(
                        onClick = {
                            WidgetStore.save(context, blocks.toList())
                            MainScope().launch { WidgetMakerWidget().updateAll(context) }
                            status = "Saved · refresh your home-screen widget."
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF9BE5CC), contentColor = Color(0xFF09251D))
                    ) { Text("Save widget") }
                }
                Text(status, color = Color(0xFF82929D), fontSize = 11.sp)
            }
        }
    }
}