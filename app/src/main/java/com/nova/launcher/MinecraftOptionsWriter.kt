package com.nova.launcher

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import org.json.JSONArray
import org.json.JSONObject

/**
 * Applies vanilla-compatible performance options to an existing Minecraft
 * .minecraft directory selected by the user.
 */
class MinecraftOptionsWriter(private val context: Context) {
    companion object {
        private const val PREFS = "nova_game_directory"
        private const val TREE_URI = "tree_uri"
    }

    fun saveDirectory(uri: Uri) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putString(TREE_URI, uri.toString()).apply()
    }

    fun directoryUri(): Uri? = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString(TREE_URI, null)?.let(Uri::parse)

    fun apply(settings: JSONObject): JSONObject {
        val uri = directoryUri()
            ?: throw IllegalStateException("Pehle apna Minecraft .minecraft folder select karo.")

        val permission = context.contentResolver.persistedUriPermissions
            .firstOrNull { it.uri == uri && it.isReadPermission && it.isWritePermission }
            ?: throw IllegalStateException("Minecraft folder ki permission expire ho gayi. Folder dobara select karo.")

        val root = DocumentFile.fromTreeUri(context, permission.uri)
            ?: throw IllegalStateException("Selected folder access nahi ho raha.")
        if (!root.isDirectory) throw IllegalStateException("Selected path folder nahi hai.")

        // Never create an options.txt in an arbitrary folder: it must already be
        // an existing Minecraft game directory.
        val options = root.findFile("options.txt")
            ?: throw IllegalStateException("Is folder me options.txt nahi mila. Minecraft ka .minecraft folder select karo.")
        if (!options.isFile || !options.canWrite()) {
            throw IllegalStateException("options.txt writable nahi hai. Sahi Minecraft folder aur permission check karo.")
        }

        val current = context.contentResolver.openInputStream(options.uri)
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readLines() }
            ?: throw IllegalStateException("options.txt read nahi ho paya.")

        val values = linkedMapOf<String, String>()
        current.forEach { line ->
            val split = line.indexOf(':')
            if (split > 0) values[line.substring(0, split)] = line.substring(split + 1)
        }

        values["renderDistance"] = settings.optInt("renderDistance", 8).coerceIn(2, 16).toString()
        values["maxFps"] = settings.optInt("fpsLimit", 60).coerceIn(30, 120).toString()
        values["graphics"] = settings.optString("graphics", "fast")
            .takeIf { it in setOf("fast", "fancy", "fabulous") } ?: "fast"
        values["enableVsync"] = settings.optBoolean("vsync", false).toString()

        context.contentResolver.openOutputStream(options.uri, "wt")
            ?.bufferedWriter(Charsets.UTF_8)?.use { writer ->
                values.forEach { (key, value) ->
                    writer.append(key).append(':').append(value).append('\n')
                }
            } ?: throw IllegalStateException("options.txt write nahi ho paya.")

        return JSONObject()
            .put("success", true)
            .put("applied", JSONArray(listOf("renderDistance", "maxFps", "graphics", "enableVsync")))
            .put("unsupported", JSONArray(listOf("resolutionScale", "renderer")))
            .put("message", "Minecraft options.txt update ho gaya. Game restart karke settings load karo.")
    }
}
