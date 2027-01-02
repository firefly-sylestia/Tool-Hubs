package com.sylestia.toolhubs.widgetmaker.data

import android.content.Context
import android.net.Uri
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.sylestia.toolhubs.widgetmaker.model.WidgetBlock
import java.util.zip.ZipInputStream

/**
 * Imports a Widget Maker ZIP bundle containing cascade.json, widget.json or
 * structure.json. Entries are read in memory; archive paths are never extracted.
 */
object WidgetZipImporter {
    private const val MAX_ARCHIVE_BYTES = 12 * 1024 * 1024
    private const val MAX_JSON_BYTES = 2 * 1024 * 1024
    private const val MAX_ENTRIES = 128
    private val acceptedNames = setOf("cascade.json", "widget.json", "structure.json")

    fun import(context: Context, uri: Uri): List<WidgetBlock> {
        val json = context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var totalBytes = 0
                var count = 0
                var found: String? = null
                while (true) {
                    val entry = zip.nextEntry ?: break
                    count++
                    require(count <= MAX_ENTRIES) { "ZIP contains too many files." }
                    val safeName = entry.name.replace("\\", "/")
                    require(!safeName.startsWith("/") && safeName.split('/').none { it == ".." }) {
                        "The ZIP contains an unsafe file path."
                    }
                    if (!entry.isDirectory) {
                        val isStructure = safeName.substringAfterLast('/').lowercase() in acceptedNames
                        val limit = if (isStructure) MAX_JSON_BYTES else MAX_ARCHIVE_BYTES
                        val bytes = zip.readEntryBounded(limit)
                        totalBytes += bytes.size
                        require(totalBytes <= MAX_ARCHIVE_BYTES) { "The uncompressed ZIP content exceeds 12 MB." }
                        if (isStructure) {
                            found = bytes.toString(Charsets.UTF_8)
                            break
                        }
                    }
                    zip.closeEntry()
                }
                found ?: throw IllegalArgumentException("No cascade.json, widget.json or structure.json was found in this ZIP.")
            }
        } ?: throw IllegalArgumentException("Could not open this ZIP file.")
        val root = JsonParser.parseString(json)
        val document = root.takeIf { it.isJsonObject }?.asJsonObject
            ?: throw IllegalArgumentException("The widget structure must be a JSON object.")
        val payload = document.getAsJsonObject("widget")
            ?: document.getAsJsonObject("cascade")
            ?: document
        val nodes = payload.get("blocks") ?: payload.get("elements") ?: payload.get("children")
        val blocks = nodes?.let(::parseBlocks)
            ?: throw IllegalArgumentException("The cascade file needs a blocks, elements or children array.")
        require(blocks.isNotEmpty()) { "This widget structure does not contain any blocks." }
        return blocks
    }

    private fun ZipInputStream.readEntryBounded(limit: Int): ByteArray {
        val output = java.io.ByteArrayOutputStream()
        val buffer = ByteArray(8 * 1024)
        while (true) {
            val count = read(buffer)
            if (count < 0) break
            if (count == 0) continue
            if (output.size() + count > limit) {
                throw IllegalArgumentException("A ZIP entry exceeds the allowed size limit.")
            }
            output.write(buffer, 0, count)
        }
        return output.toByteArray()
    }

    private fun parseBlocks(arrayElement: JsonElement, depth: Int = 0): List<WidgetBlock> {
        require(depth <= 12) { "Widget nesting is limited to 12 levels." }
        require(arrayElement.isJsonArray) { "Widget blocks must be a JSON array." }
        val array: JsonArray = arrayElement.asJsonArray
        require(array.size() <= 250) { "A widget can contain at most 250 blocks." }
        return array.map { element ->
            require(element.isJsonObject) { "Each widget block must be an object." }
            val obj: JsonObject = element.asJsonObject
            val type = obj.string("type", "text").lowercase()
            require(type in setOf("text", "image", "button", "progress", "ring", "list", "spacer", "container")) {
                "Unsupported widget block type: $type"
            }
            val childElement = obj.get("children") ?: obj.get("blocks")
            WidgetBlock(
                id = obj.string("id", java.util.UUID.randomUUID().toString()).take(100),
                type = type,
                text = obj.string("text", obj.string("content", obj.string("label", ""))).take(4000),
                children = if (childElement != null && childElement.isJsonArray) parseBlocks(childElement, depth + 1) else emptyList()
            )
        }
    }

    private fun JsonObject.string(key: String, fallback: String): String {
        val value = get(key) ?: return fallback
        return if (value.isJsonPrimitive && value.asJsonPrimitive.isString) value.asString else fallback
    }
}
