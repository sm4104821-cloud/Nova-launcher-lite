package com.nova.launcher

import android.annotation.SuppressLint
import android.app.Activity
import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.webkit.DownloadListener
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.webkit.WebViewAssetLoader

class MainActivity : Activity() {
    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/assets/", WebViewAssetLoader.AssetsPathHandler(this))
            .build()
        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.allowFileAccess = false
            settings.allowContentAccess = false
            webChromeClient = WebChromeClient()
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
            }
        }
        setContentView(webView)
        webView.loadUrl("https://appassets.androidplatform.net/assets/index.html")
    }

    override fun onDestroy() {
        webView.destroy()
        super.onDestroy()
    }
}
