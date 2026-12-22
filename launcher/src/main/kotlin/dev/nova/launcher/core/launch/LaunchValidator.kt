package dev.nova.launcher.core.launch

import dev.nova.launcher.core.account.Account
import dev.nova.launcher.core.engine.LaunchConfig
import dev.nova.launcher.core.profile.LoaderType
import dev.nova.launcher.core.profile.Profile
import dev.nova.launcher.core.runtime.RuntimeManager
import java.io.File

/** "Oyna"ya basilinca ilk calisan adim. Hatalar kullaniciya dogrudan gosterilecek Turkce mesajlardir. */
class LaunchValidator(
    private val runtimes: RuntimeManager,
    private val device: DeviceInfo,
    private val filesDir: File,
    private val nativeLibDir: String,
) {
    private val versionRegex = Regex("^(\\d+\\.\\d+(\\.\\d+)?|\\d{2}w\\d{2}[a-z])$")

    fun validate(profile: Profile?, account: Account?): Result<LaunchConfig> = runCatching {
        requireNotNull(profile) { "Profil secilmedi" }
        requireNotNull(account) { "Hesap secilmedi (Hesaplar ekranindan ekleyin)" }

        require(versionRegex.matches(profile.mcVersion)) { "Gecersiz surum: ${profile.mcVersion}" }
        if (profile.loader == LoaderType.FABRIC)
            require(!profile.loaderVersion.isNullOrBlank()) { "Fabric loader surumu girilmemis" }

        val max = device.maxGameRamMb()
        require(profile.ramMb in 512..max) { "RAM 512-$max MB araliginda olmali (secili: ${profile.ramMb})" }

        val runtime = runtimes.resolve(profile)
            ?: error("Java ${RuntimeManager.requiredMajor(profile.mcVersion)} runtime kurulu degil")

        val gameDir = profile.gameDir ?: File(filesDir, "game/${profile.id}").path
        File(gameDir).mkdirs()

        LaunchConfig(profile, account, runtime, gameDir, nativeLibDir)
    }
}
