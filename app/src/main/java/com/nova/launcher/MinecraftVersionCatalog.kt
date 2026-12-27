package com.nova.launcher

import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Reads the official Mojang Java version manifest.
 *
 * The manifest is authoritative: a version is offered only when Mojang lists
 * it. This class fetches metadata only; it does not download game files.
 */
data class MinecraftRelease(
    val id: String,
    val type: String,
    val url: String,
    val releaseTime: String
)

class MinecraftVersionCatalog(
    private val worker: Executor = Executors.newSingleThreadExecutor()
) {
    fun fetchVersions(callback: (Result<List<MinecraftRelease>>) -> Unit) {
        worker.execute {
            val result = runCatching {
                val connection = (URL(MANIFEST_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NOVA-Launcher-Lite/0.1.0")
                }

                try {
                    val status = connection.responseCode
                    if (status !in 200..299) {
                        throw IllegalStateException("Minecraft version manifest failed: HTTP $status")
                    }

                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                        it.readText()
                    }
                    val versions = JSONObject(body).getJSONArray("versions")
                    buildList {
                        for (index in 0 until versions.length()) {
                            val item = versions.getJSONObject(index)
                            val id = item.optString("id")
                            val type = item.optString("type")
                            val url = item.optString("url")
                            if (id.isNotBlank() && url.startsWith("https://") &&
                                (type == "release" || type == "snapshot")
                            ) {
                                add(
                                    MinecraftRelease(
                                        id = id,
                                        type = type,
                                        url = url,
                                        releaseTime = item.optString("releaseTime")
                                    )
                                )
                            }
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }
            callback(result)
        }
    }

    companion object {
        const val MANIFEST_URL =
            "https://piston-meta.mojang.com/mc/game/version_manifest_v2.json"
    }
}
