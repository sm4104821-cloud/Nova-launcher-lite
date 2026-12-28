package com.nova.launcher

import android.content.Context
import android.os.Build
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.compressors.xz.XZCompressorInputStream

/** Downloads and extracts Android OpenJDK builds into app-private storage. */
class JavaRuntimeManager(context: Context) {
    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val runtimeRoot = File(appContext.filesDir, "nova-runtimes")

    data class RuntimeInfo(val javaMajor: Int, val abi: String, val directory: File)

    fun supportedAbi(): String? = Build.SUPPORTED_ABIS.firstNotNullOfOrNull { abi ->
        when (abi) {
            "arm64-v8a" -> "arm64"
            "armeabi-v7a", "armeabi" -> "arm"
            "x86" -> "x86"
            "x86_64" -> "x86_64"
            else -> null
        }
    }

    fun installedRuntimes(): List<RuntimeInfo> {
        val abi = supportedAbi() ?: return emptyList()
        return listOf(8, 17, 21, 25).mapNotNull { major ->
            val dir = File(runtimeRoot, "java-$major-$abi")
            if (File(dir, "bin/java").isFile) RuntimeInfo(major, abi, dir) else null
        }
    }

    fun install(javaMajor: Int, callback: (Result<RuntimeInfo>) -> Unit) {
        executor.execute { callback(runCatching { installBlocking(javaMajor) }) }
    }

    private fun installBlocking(javaMajor: Int): RuntimeInfo {
        require(javaMajor in listOf(8, 17, 21, 25)) { "Unsupported Java version" }
        val abi = supportedAbi() ?: error("Unsupported device ABI")
        require(!(abi == "x86" && javaMajor == 25)) { "Java 25 is unavailable for 32-bit x86" }
        if (!runtimeRoot.exists() && !runtimeRoot.mkdirs()) error("Cannot create runtime directory")
        val target = File(runtimeRoot, "java-$javaMajor-$abi")
        if (File(target, "bin/java").isFile) return RuntimeInfo(javaMajor, abi, target)

        val archiveName = "jre$javaMajor-android-$abi.tar.xz"
        val url = URL("https://github.com/AngelAuraMC/angelauramc-openjdk-build/releases/download/download_jre$javaMajor/$archiveName")
        val archive = File(runtimeRoot, "$archiveName.part")
        val staging = File(runtimeRoot, "java-$javaMajor-$abi.installing")
        try {
            val connection = url.openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 20000
                connection.readTimeout = 60000
                connection.setRequestProperty("User-Agent", "NOVA-Launcher-Lite")
                connection.connect()
                if (connection.responseCode !in 200..299) error("Runtime download failed: HTTP ${connection.responseCode}")
                connection.inputStream.use { input -> FileOutputStream(archive).use { input.copyTo(it) } }
            } finally { connection.disconnect() }

            if (staging.exists()) staging.deleteRecursively()
            if (!staging.mkdirs()) error("Cannot create installation folder")
            BufferedInputStream(archive.inputStream()).use { raw ->
                XZCompressorInputStream(raw).use { xz ->
                    TarArchiveInputStream(xz).use { tar ->
                        while (true) {
                            val entry = tar.nextTarEntry ?: break
                            val output = File(staging, entry.name).canonicalFile
                            require(output.toPath().startsWith(staging.canonicalFile.toPath())) { "Unsafe path in runtime archive" }
                            if (entry.isDirectory) {
                                if (!output.exists() && !output.mkdirs()) error("Cannot create runtime directory")
                                // TAR stores Unix permission bits; directories need execute/search permission.
                                val directoryExecutable = (entry.mode and 0x49) != 0
                                if (directoryExecutable && !output.setExecutable(true, false)) {
                                    error("Cannot set directory execute permission: ${entry.name}")
                                }
                            } else if (entry.isFile) {
                                output.parentFile?.let { if (!it.exists() && !it.mkdirs()) error("Cannot create runtime folder") }
                                FileOutputStream(output).use { tar.copyTo(it) }
                                // Preserve executable bits from the upstream Unix TAR archive.
                                val shouldBeExecutable = (entry.mode and 0x49) != 0
                                if (shouldBeExecutable && !output.setExecutable(true, false)) {
                                    error("Cannot set execute permission: ${entry.name}")
                                }
                            }
                        }
                    }
                }
            }
            val javaBinary = File(staging, "bin/java")
            require(javaBinary.isFile) { "Archive does not contain bin/java at its root" }
            if (!javaBinary.canExecute() && !javaBinary.setExecutable(true, false)) {
                error("Android refused execute permission for bin/java")
            }
            if (!javaBinary.canExecute()) {
                error("bin/java is still not executable; app storage or device policy may block execution")
            }
            verifyRuntime(javaBinary, javaMajor, staging)
            if (target.exists()) target.deleteRecursively()
            if (!staging.renameTo(target)) error("Could not finalize Java runtime installation")
            return RuntimeInfo(javaMajor, abi, target)
        } finally {
            archive.delete()
            if (staging.exists()) staging.deleteRecursively()
        }
    }

    /**
     * A runtime is not considered installed merely because its archive contains
     * bin/java. Execute the binary on-device and verify the reported major
     * version before promoting the staging directory to the installed path.
     */
    private fun verifyRuntime(javaBinary: File, expectedMajor: Int, staging: File) {
        val outputFile = File(staging, ".nova-java-version.txt")
        val process = try {
            ProcessBuilder(javaBinary.absolutePath, "-version")
                .redirectErrorStream(true)
                .redirectOutput(outputFile)
                .start()
        } catch (error: Exception) {
            throw IllegalStateException(
                "Java $expectedMajor was extracted but cannot start on this device: ${error.message ?: error.javaClass.simpleName}",
                error
            )
        }

        try {
            if (!process.waitFor(15, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                throw IllegalStateException("Java $expectedMajor runtime verification timed out")
            }
            val output = outputFile.takeIf { it.isFile }
                ?.readText()
                .orEmpty()
            if (process.exitValue() != 0) {
                throw IllegalStateException(
                    "Java $expectedMajor runtime failed to start: ${output.trim().ifBlank { "no version output" }}"
                )
            }

            val versionPattern = Regex(
                """version\s+"?(?:1\.)?$expectedMajor(?:[.+_"\s-]|$)""",
                RegexOption.IGNORE_CASE
            )
            if (!versionPattern.containsMatchIn(output)) {
                throw IllegalStateException(
                    "Runtime version mismatch. Expected Java $expectedMajor, got: ${output.trim().ifBlank { "no version output" }}"
                )
            }
        } finally {
            outputFile.delete()
        }
    }
}