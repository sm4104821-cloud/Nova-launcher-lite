package com.nova.launcher

/**
 * Describes one isolated Minecraft installation.
 *
 * This model is metadata only. It does not install Minecraft or Fabric.
 */
enum class ModLoader {
    VANILLA,
    FABRIC
}

data class InstalledMod(
    val fileName: String,
    val displayName: String,
    val enabled: Boolean = true
) {
    init {
        require(fileName.endsWith(".jar", ignoreCase = true)) {
            "A mod entry must refer to a .jar file"
        }
        require(fileName.none { it == '/' || it == '\\' }) {
            "Mod file name must not contain a path"
        }
        require(displayName.isNotBlank()) {
            "Mod display name cannot be blank"
        }
    }
}

data class GameProfile(
    val id: String,
    val minecraftVersion: String,
    val loader: ModLoader = ModLoader.VANILLA,
    val fabricLoaderVersion: String? = null,
    val mods: List<InstalledMod> = emptyList()
) {
    init {
        require(id.matches(Regex("[A-Za-z0-9_-]{1,48}"))) {
            "Profile id may contain only letters, numbers, _ and -"
        }
        require(minecraftVersion.matches(Regex("\\d+\\.\\d+(\\.\\d+)?"))) {
            "Minecraft version must look like 1.21 or 1.21.4"
        }
        require(loader != ModLoader.FABRIC || !fabricLoaderVersion.isNullOrBlank()) {
            "A Fabric profile must specify its Fabric Loader version"
        }
        require(mods.map { it.fileName.lowercase() }.distinct().size == mods.size) {
            "A profile cannot contain duplicate mod file names"
        }
    }
}
