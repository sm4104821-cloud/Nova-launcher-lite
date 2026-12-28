package com.nova.launcher

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.DownloadListener
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.webkit.WebViewAssetLoader
import androidx.documentfile.provider.DocumentFile
import java.net.HttpURLConnection
import java.net.URL

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private val versionCatalog = MinecraftVersionCatalog()
    private val javaRuntimeManager by lazy { JavaRuntimeManager(this) }
    private val performanceSettings by lazy { PerformanceSettings(this) }
    private val optionsWriter by lazy { MinecraftOptionsWriter(this) }
    private val gameFolderRequestCode = 7407

    private inner class NovaBridge {
        @JavascriptInterface
        fun getPerformanceSettings() {
            val settings = performanceSettings.read()
            runOnUiThread { webView.evaluateJavascript("window.NOVA && window.NOVA.onPerformanceSettings($settings);", null) }
        }

        @JavascriptInterface
        fun savePerformanceSettings(json: String) {
            val saved = runCatching { performanceSettings.save(org.json.JSONObject(json)) }
            runOnUiThread {
                val response = saved.getOrElse { org.json.JSONObject().put("error", it.message ?: "Invalid settings") }
                webView.evaluateJavascript("window.NOVA && window.NOVA.onPerformanceSettings($response);", null)
            }
        }


        @JavascriptInterface
        fun chooseGameDirectory() {
            runOnUiThread {
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
                startActivityForResult(intent, gameFolderRequestCode)
            }
        }

        @JavascriptInterface
        fun applyPerformanceSettings(json: String) {
            val result = runCatching { optionsWriter.apply(org.json.JSONObject(json)) }
            runOnUiThread {
                val response = result.getOrElse {
                    org.json.JSONObject().put("success", false).put("message", it.message ?: "Apply failed")
                }
                webView.evaluateJavascript("window.NOVA && window.NOVA.onPerformanceApply($response);", null)
            }
        }

        @JavascriptInterface
        fun getGameDirectoryStatus() {
            val uri = optionsWriter.directoryUri()
            val response = org.json.JSONObject().put("selected", uri != null)
            runOnUiThread {
                webView.evaluateJavascript("window.NOVA && window.NOVA.onGameDirectoryStatus($response);", null)
            }
        }

        @JavascriptInterface
        fun getRuntimeInfo() {
            val abi = javaRuntimeManager.supportedAbi() ?: "unsupported"
            val installed = org.json.JSONArray()
            javaRuntimeManager.installedRuntimes().forEach { installed.put(it.javaMajor) }
            val response = org.json.JSONObject().put("abi", abi).put("installed", installed)
            runOnUiThread {
                webView.evaluateJavascript("window.NOVA && window.NOVA.onRuntimeInfo($response);", null)
            }
        }

        @JavascriptInterface
        fun installJavaRuntime(javaMajor: Int) {
            javaRuntimeManager.install(javaMajor) { result ->
                runOnUiThread {
                    val response = org.json.JSONObject().apply {
                        put("success", result.isSuccess)
                        put("javaMajor", javaMajor)
                        put("message", result.exceptionOrNull()?.message ?: "Java $javaMajor installed")
                    }
                    webView.evaluateJavascript("window.NOVA && window.NOVA.onRuntimeInstall($response);", null)
                }
            }
        }

        @JavascriptInterface
        fun installModFromUrl(url: String, fileName: String) {
            val safeName = fileName.substringAfterLast('/').take(120)
            if (!url.startsWith("https://cdn.modrinth.com/") ||
                !safeName.endsWith(".jar", ignoreCase = true) ||
                safeName.contains("..") || safeName.any { it == '/' || it == '\\' }) {
                runOnUiThread {
                    webView.evaluateJavascript("window.NOVA && window.NOVA.onModInstall({success:false,message:'Invalid Modrinth file.'});", null)
                }
                return
            }
            Thread {
                val result = runCatching {
                    val uri = optionsWriter.directoryUri()
                        ?: throw IllegalStateException("Pehle Minecraft .minecraft folder select karo.")
                    val permission = contentResolver.persistedUriPermissions.firstOrNull {
                        it.uri == uri && it.isReadPermission && it.isWritePermission
                    } ?: throw IllegalStateException("Folder permission expire ho gayi. Dobara folder select karo.")
                    val root = DocumentFile.fromTreeUri(this@MainActivity, permission.uri)
                        ?: throw IllegalStateException("Minecraft folder access nahi ho raha.")
                    val mods = root.findFile("mods") ?: root.createDirectory("mods")
                        ?: throw IllegalStateException("mods folder create nahi hua.")
                    if (!mods.isDirectory || !mods.canWrite()) throw IllegalStateException("mods folder writable nahi hai.")
                    if (mods.findFile(safeName) != null) throw IllegalStateException("Yeh mod pehle se installed hai.")
                    val connection = (URL(url).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 15000
                        readTimeout = 30000
                        instanceFollowRedirects = false
                        setRequestProperty("User-Agent", "NOVA-Launcher-Lite")
                    }
                    try {
                        if (connection.responseCode !in 200..299) throw IllegalStateException("Download failed: HTTP " + connection.responseCode)
                        val length = connection.contentLengthLong
                        if (length > 100L * 1024L * 1024L) throw IllegalStateException("Mod file 100 MB se bada hai.")
                        val target = mods.createFile("application/java-archive", safeName)
                            ?: throw IllegalStateException("Mod file create nahi hui.")
                        try {
                            contentResolver.openOutputStream(target.uri, "w")!!.use { output ->
                                connection.inputStream.use { input ->
                                    val buffer = ByteArray(8192)
                                    var total = 0L
                                    while (true) {
                                        val count = input.read(buffer)
                                        if (count < 0) break
                                        total += count
                                        if (total > 100L * 1024L * 1024L) throw IllegalStateException("Mod file 100 MB se badi hai.")
                                        output.write(buffer, 0, count)
                                    }
                                }
                            }
                        } catch (error: Exception) {
                            target.delete()
                            throw error
                        }
                        "Installed in .minecraft/mods/$safeName"
                    } finally {
                        connection.disconnect()
                    }
                }
                runOnUiThread {
                    val payload = org.json.JSONObject().put("success", result.isSuccess)
                        .put("message", result.getOrElse { it.message ?: "Mod install failed" })
                    webView.evaluateJavascript("window.NOVA && window.NOVA.onModInstall($payload);", null)
                }
            }.start()
        }

        @JavascriptInterface
        fun loadOfficialVersions() {
            versionCatalog.fetchVersions { result ->
                runOnUiThread {
                    val payload = org.json.JSONArray()
                    result.getOrNull()?.forEach { version ->
                        payload.put(org.json.JSONObject().apply {
                            put("id", version.id)
                            put("type", version.type)
                            put("releaseTime", version.releaseTime)
                        })
                    }
                    val errorJson = org.json.JSONObject.quote(result.exceptionOrNull()?.message ?: "")
                    webView.evaluateJavascript(
                        "window.NOVA && window.NOVA.onVersionsLoaded($payload, $errorJson);",
                        null
                    )
                }
            }
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (
            android.view.View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or android.view.View.SYSTEM_UI_FLAG_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                or android.view.View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            )
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webChromeClient = WebChromeClient()
            addJavascriptInterface(NovaBridge(), "NOVA_ANDROID")
            setDownloadListener(DownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                val uri = runCatching { Uri.parse(url) }.getOrNull()
                if (uri == null || uri.scheme != "https" || uri.host != "cdn.modrinth.com") {
                    Toast.makeText(this@MainActivity, "Only Modrinth CDN downloads are allowed.", Toast.LENGTH_LONG).show()
                    return@DownloadListener
                }
                val fileName = android.webkit.URLUtil.guessFileName(url, contentDisposition, mimeType)
                if (!fileName.endsWith(".jar", ignoreCase = true)) {
                    Toast.makeText(this@MainActivity, "Only .jar files are allowed.", Toast.LENGTH_LONG).show()
                    return@DownloadListener
                }
                val request = DownloadManager.Request(uri).apply {
                    setTitle(fileName)
                    setDescription("NOVA Fabric mod download")
                    setMimeType("application/java-archive")
                    setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                    setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "NOVA-Mods/$fileName")
                    addRequestHeader("User-Agent", userAgent ?: "NOVA-Launcher-Lite")
                }
                (getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager).enqueue(request)
                Toast.makeText(this@MainActivity, "Download started: Downloads/NOVA-Mods", Toast.LENGTH_LONG).show()
            })
            webViewClient = object : WebViewClient() {
                override fun shouldInterceptRequest(view: WebView, request: android.webkit.WebResourceRequest): android.webkit.WebResourceResponse? {
                    return assetLoader.shouldInterceptRequest(request.url)
                }

                override fun shouldOverrideUrlLoading(view: WebView, request: android.webkit.WebResourceRequest): Boolean {
                    return request.url.host != "appassets.androidplatform.net"
                }
            }
        }
        setContentView(webView)
        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }


    @Deprecated("Deprecated in Android, retained for broad device compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == gameFolderRequestCode && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            runCatching {
                contentResolver.takePersistableUriPermission(uri, flags)
                optionsWriter.saveDirectory(uri)
            }.onSuccess {
                webView.evaluateJavascript("window.NOVA && window.NOVA.onGameDirectoryStatus({selected:true});", null)
            }.onFailure {
                val message = org.json.JSONObject.quote(it.message ?: "Folder permission failed")
                webView.evaluateJavascript("window.NOVA && window.NOVA.onGameDirectoryError($message);", null)
            }
        }
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
