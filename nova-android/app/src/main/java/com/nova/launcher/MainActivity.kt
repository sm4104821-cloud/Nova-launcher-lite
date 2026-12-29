package com.nova.launcher

import android.app.Activity
import android.app.AlertDialog
import android.graphics.Typeface
import android.content.Intent
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import android.os.Handler
import android.os.Looper
import org.json.JSONObject
import java.net.URL
import java.net.HttpURLConnection
import java.io.File
import java.util.concurrent.Executors

class MainActivity : Activity() {
    private val bg = 0xFF0B0A14.toInt()
    private val panel = 0xFF171426.toInt()
    private val muted = 0xFFAAA4BD.toInt()
    private val purple = 0xFF9B72FF.toInt()
    private val cyan = 0xFF63E6E2.toInt()
    private lateinit var profileValue: TextView
    private lateinit var versionValue: TextView
    private var selectedVersion = "1.21.1"
    private val folderPickerRequest = 4102
    private val networkExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        )
        selectedVersion = getPreferences(0).getString("version", "1.21.1") ?: "1.21.1"
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackgroundColor(bg)
            setPadding(dp(18), dp(14), dp(18), dp(14))
        }
        val sidebar = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.TOP
            setPadding(dp(14), dp(16), dp(14), dp(14))
            background = rounded(panel, 20)
        }
        sidebar.addView(label("NOVA", 27f, purple, true))
        sidebar.addView(label("LAUNCHER LITE", 10f, muted, true))
        gap(sidebar, 25)
        listOf("HOME", "VERSIONS", "MODS", "SETTINGS").forEach { item ->
            val b = Button(this).apply {
                text = item
                isAllCaps = false
                textSize = 11f
                setTextColor(if (item == "HOME") cyan else muted)
                background = rounded(0xFF211D32.toInt(), 10)
                setOnClickListener { openSection(item) }
            }
            val p = LinearLayout.LayoutParams(-1, dp(40)).apply { bottomMargin = dp(8) }
            sidebar.addView(b, p)
        }
        sidebar.addView(View(this), LinearLayout.LayoutParams(1, 0, 1f))
        sidebar.addView(label("INDEPENDENT BUILD", 9f, muted, true))
        root.addView(sidebar, LinearLayout.LayoutParams(dp(145), -1))

        val main = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(5), dp(4), dp(2))
        }
        val top = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER_VERTICAL }
        val heading = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        heading.addView(label("WELCOME BACK", 11f, muted, true))
        heading.addView(label("Ready for your next world?", 23f, 0xFFFFFFFF.toInt(), true))
        top.addView(heading, LinearLayout.LayoutParams(0, -2, 1f))
        top.addView(label("PROFILE  •  LOCAL", 11f, cyan, true))
        main.addView(top)
        gap(main, 18)

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(dp(22), dp(16), dp(22), dp(16))
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(0xFF282044.toInt(), 0xFF17172B.toInt(), 0xFF10232B.toInt()))
                .apply { cornerRadius = dp(22).toFloat() }
        }
        hero.addView(label("NOVA  /  JAVA EDITION", 11f, cyan, true))
        hero.addView(label("Your game.\nYour way.", 29f, 0xFFFFFFFF.toInt(), true))
        hero.addView(label("A lightweight home for Minecraft Java on Android.", 12f, muted, false))
        main.addView(hero, LinearLayout.LayoutParams(-1, 0, 1.15f))
        gap(main, 12)

        val lower = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        val version = card("GAME VERSION", selectedVersion, "Tap to choose a profile version")
        versionValue = version.getChildAt(1) as TextView
        version.setOnClickListener { chooseVersion() }
        lower.addView(version, LinearLayout.LayoutParams(0, -1, 1f))
        val account = card("PLAYER PROFILE", getSavedProfile(), "Tap to edit local username")
        profileValue = account.getChildAt(1) as TextView
        account.setOnClickListener { editProfile() }
        lower.addView(account, LinearLayout.LayoutParams(0, -1, 1f).apply { leftMargin = dp(12) })
        main.addView(lower, LinearLayout.LayoutParams(-1, 0, 0.85f))
        gap(main, 12)

        val play = Button(this).apply {
            text = "OPEN AMETHYST JAVA ENGINE"
            isAllCaps = false
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
            background = rounded(0xFF6742C5.toInt(), 14)
            setOnClickListener { openAmethystEngine() }
        }
        main.addView(play, LinearLayout.LayoutParams(-1, dp(48)))
        root.addView(main, LinearLayout.LayoutParams(0, -1, 1f))
        setContentView(root)
    }

    private fun openAmethystEngine() {
        val packages = listOf("org.angelauramc.amethyst", "org.angelauramc.amethyst.debug")
        val launchIntent = packages.firstNotNullOfOrNull { packageName ->
            packageManager.getLaunchIntentForPackage(packageName)
        }
        if (launchIntent != null) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(launchIntent)
        } else {
            AlertDialog.Builder(this)
                .setTitle("Amethyst engine not installed")
                .setMessage("NOVA ka engine bridge ready hai, lekin Amethyst Android app is device par installed nahi hai. Abhi NOVA ke andar engine embedded nahi hai; yeh button installed Amethyst ko open karta hai.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun getSavedProfile(): String =
        getPreferences(0).getString("profile", "NOVA_Player") ?: "NOVA_Player"

    private fun editProfile() {
        val input = EditText(this).apply {
            setText(getSavedProfile())
            setSingleLine(true)
            hint = "Minecraft username"
        }
        AlertDialog.Builder(this).setTitle("Local player profile")
            .setMessage("This saves a local profile name only. It does not authenticate online-mode servers.")
            .setView(input)
            .setNegativeButton("CANCEL", null)
            .setPositiveButton("SAVE") { _, _ ->
                val name = input.text.toString().trim()
                if (name.matches(Regex("[A-Za-z0-9_]{3,16}"))) {
                    getPreferences(0).edit().putString("profile", name).apply()
                    profileValue.text = name
                } else {
                    Toast.makeText(this, "Use 3–16 letters, numbers or underscore.", Toast.LENGTH_LONG).show()
                }
            }.show()
    }

    private fun chooseVersion() {
        Toast.makeText(this, "Fetching official Minecraft version list…", Toast.LENGTH_SHORT).show()
        networkExecutor.execute {
            try {
                val connection = (URL("https://piston-meta.mojang.com/mc/game/version_manifest_v2.json")
                    .openConnection() as HttpURLConnection).apply {
                    connectTimeout = 12000
                    readTimeout = 12000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "NOVA-Launcher/0.1")
                }
                val json = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val versionsArray = JSONObject(json).getJSONArray("versions")
                val ids = ArrayList<String>()
                val metadataUrls = HashMap<String, String>()
                for (i in 0 until versionsArray.length()) {
                    val item = versionsArray.getJSONObject(i)
                    if (item.optString("type") == "release") {
                        val id = item.getString("id")
                        ids.add(id)
                        metadataUrls[id] = item.getString("url")
                    }
                    if (ids.size >= 80) break
                }
                mainHandler.post {
                    if (isFinishing || isDestroyed) return@post
                    if (ids.isEmpty()) {
                        Toast.makeText(this, "No release versions were returned.", Toast.LENGTH_LONG).show()
                        return@post
                    }
                    AlertDialog.Builder(this).setTitle("Official Minecraft releases")
                        .setSingleChoiceItems(ids.toTypedArray(), ids.indexOf(selectedVersion)) { dialog, which ->
                            selectedVersion = ids[which]
                            getPreferences(0).edit().putString("version", selectedVersion).apply()
                            versionValue.text = selectedVersion
                            dialog.dismiss()
                            downloadVersionMetadata(selectedVersion, metadataUrls[selectedVersion])
                        }.setNegativeButton("CLOSE", null).show()
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        Toast.makeText(this, "Could not load official version list: " + (error.message ?: "network error"), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun downloadVersionMetadata(version: String, metadataUrl: String?) {
        if (metadataUrl.isNullOrBlank()) {
            Toast.makeText(this, "Version metadata URL missing.", Toast.LENGTH_LONG).show()
            return
        }
        Toast.makeText(this, "Downloading $version metadata…", Toast.LENGTH_SHORT).show()
        networkExecutor.execute {
            try {
                val connection = (URL(metadataUrl).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15000
                    readTimeout = 20000
                    requestMethod = "GET"
                    setRequestProperty("User-Agent", "NOVA-Launcher/0.1")
                }
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                connection.disconnect()
                val metadata = JSONObject(body)
                require(metadata.optString("id") == version) { "Version metadata ID mismatch" }
                val directory = File(filesDir, "minecraft/versions/$version").apply { mkdirs() }
                File(directory, "$version.json").writeText(body)
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        Toast.makeText(this, "$version metadata saved. Game files and Java runtime are still required.", Toast.LENGTH_LONG).show()
                    }
                }
            } catch (error: Exception) {
                mainHandler.post {
                    if (!isFinishing && !isDestroyed) {
                        Toast.makeText(this, "Metadata download failed: " + (error.message ?: "network error"), Toast.LENGTH_LONG).show()
                    }
                }
            }
        }
    }

    private fun openSection(section: String) {
        when (section) {
            "HOME" -> Toast.makeText(this, "Home", Toast.LENGTH_SHORT).show()
            "VERSIONS" -> chooseVersion()
            "MODS" -> chooseModsFolder()
            "SETTINGS" -> chooseMemory()
        }
    }

    private fun chooseMemory() {
        val choices = arrayOf("512 MB", "768 MB", "1024 MB", "1536 MB", "2048 MB", "3072 MB")
        val values = intArrayOf(512, 768, 1024, 1536, 2048, 3072)
        val saved = getPreferences(0).getInt("memory_mb", 1024)
        val selected = values.indexOf(saved).coerceAtLeast(2)
        AlertDialog.Builder(this)
            .setTitle("Memory allocation")
            .setMessage("Choose the maximum memory NOVA may request. Actual available memory depends on your device and Android.")
            .setSingleChoiceItems(choices, selected) { dialog, which ->
                getPreferences(0).edit().putInt("memory_mb", values[which]).apply()
                dialog.dismiss()
                Toast.makeText(this, "Memory preference saved: ${values[which]} MB", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    private fun chooseModsFolder() {
        val saved = getPreferences(0).getString("mods_folder", null)
        val message = if (saved == null) {
            "Choose the folder where you keep Java mod files. Folder selection is saved locally; loading mods requires the Minecraft runtime and loader integration."
        } else {
            "Selected folder:\\n$saved\\n\\nYou can choose a different folder. Mod loading is not connected yet."
        }
        AlertDialog.Builder(this)
            .setTitle("Mods directory")
            .setMessage(message)
            .setPositiveButton("CHOOSE FOLDER") { _, _ ->
                val intent = Intent(Intent.ACTION_OPEN_DOCUMENT_TREE).addFlags(
                    Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION or
                    Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION
                )
                startActivityForResult(intent, folderPickerRequest)
            }
            .setNegativeButton("CLOSE", null)
            .show()
    }

    @Deprecated("Deprecated for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == folderPickerRequest && resultCode == RESULT_OK) {
            val uri = data?.data ?: return
            val flags = data.flags and (Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            contentResolver.takePersistableUriPermission(uri, flags)
            getPreferences(0).edit().putString("mods_folder", uri.toString()).apply()
            Toast.makeText(this, "Mods folder saved", Toast.LENGTH_SHORT).show()
        }
    }

    private fun card(title: String, value: String, note: String): LinearLayout =
        LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(14), dp(12), dp(10))
            background = rounded(panel, 16)
            addView(label(title, 10f, muted, true))
            addView(label(value, 19f, 0xFFFFFFFF.toInt(), true))
            addView(label(note, 10f, muted, false))
        }

    private fun label(value: String, size: Float, color: Int, bold: Boolean): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(typeface, Typeface.BOLD)
        }

    private fun rounded(color: Int, radius: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(radius).toFloat()
    }

    private fun gap(parent: LinearLayout, height: Int) {
        parent.addView(View(this), LinearLayout.LayoutParams(1, dp(height)))
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()
}