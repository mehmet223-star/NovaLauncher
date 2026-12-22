package dev.nova.launcher.core.runtime

import dev.nova.launcher.core.profile.Profile
import java.io.File

/**
 * Cihazdaki Java runtime'larini yonetir.
 * Beklenen dizin: <filesDir>/runtimes/jre8, jre17, jre21 (her birinde `release` dosyasi).
 *
 * TODO: [install] -> arm64 OpenJDK paketlerini (ornegin PojavLauncher'in runtime
 * paketleri) kendi barindirdiginiz bir adresten indirip acin. Lisans/atif icin
 * docs/NATIVE_INTEGRATION.md'ye bakin.
 */
class RuntimeManager(filesDir: File) {
    private val root = File(filesDir, "runtimes")

    fun installed(): List<JavaRuntime> =
        root.listFiles { f -> f.isDirectory && File(f, "release").exists() }
            .orEmpty()
            .mapNotNull { dir ->
                val major = Regex("jre(\\d+)").matchEntire(dir.name)?.groupValues?.get(1)?.toIntOrNull()
                    ?: return@mapNotNull null
                JavaRuntime(dir.name, major, dir.absolutePath)
            }
            .sortedBy { it.major }

    /** Profilin kullanacagi runtime; yoksa null. */
    fun resolve(profile: Profile): JavaRuntime? {
        val list = installed()
        profile.runtimeId?.let { id -> return list.firstOrNull { it.id == id } }
        val need = requiredMajor(profile.mcVersion)
        return list.firstOrNull { it.major == need } ?: list.firstOrNull { it.major > need }
    }

    suspend fun install(major: Int): Result<JavaRuntime> =
        Result.failure(NotImplementedError("TODO: Java $major runtime indirme/acma"))

    companion object {
        /** 1.20.5+ -> 21, 1.17..1.20.4 -> 17, daha eskisi -> 8. */
        fun requiredMajor(mcVersion: String): Int {
            val p = mcVersion.split('.')
            val minor = p.getOrNull(1)?.toIntOrNull() ?: return 17 // snapshot vb.: TODO manifest'ten oku
            val patch = p.getOrNull(2)?.toIntOrNull() ?: 0
            return when {
                minor > 20 || (minor == 20 && patch >= 5) -> 21
                minor >= 17 -> 17
                else -> 8
            }
        }
    }
}
