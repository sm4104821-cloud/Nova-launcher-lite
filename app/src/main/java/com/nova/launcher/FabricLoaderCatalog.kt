package com.nova.launcher

import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executor
import java.util.concurrent.Executors

/**
 * Reads available Fabric Loader versions for a Minecraft version.
 *
 * This is a metadata lookup only. It does not download or install Fabric.
 */
class FabricLoaderCatalog(
    private val worker: Executor = Executors.newSingleThreadExecutor()
) {
    fun fetchVersions(
        minecraftVersion: String,
        callback: (Result<List<String>>) -> Unit
    ) {
        require(minecraftVersion.matches(Regex("\\d+\\.\\d+(\\.\\d+)?"))) {
            "Invalid Minecraft version"
        }

        worker.execute {
            val result = runCatching {
                val encodedVersion = minecraftVersion
                val connection = (URL(
                    "https://meta.fabricmc.net/v2/versions/loader/$encodedVersion"
                ).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 10_000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "NOVA-Launcher-Lite/0.1.0")
                }

                try {
                    val status = connection.responseCode
                    if (status !in 200..299) {
                        throw IllegalStateException("Fabric metadata request failed: HTTP $status")
                    }

                    val body = connection.inputStream.bufferedReader(Charsets.UTF_8).use {
                        it.readText()
                    }
                    val entries = JSONArray(body)
                    buildList {
                        for (index in 0 until entries.length()) {
                            val loader = entries.optJSONObject(index)
                                ?.optJSONObject("loader")
                                ?.optString("version")
                                ?.takeIf { it.isNotBlank() }
                            if (loader != null && loader !in this) add(loader)
                        }
                    }
                } finally {
                    connection.disconnect()
                }
            }
            callback(result)
        }
    }
}
