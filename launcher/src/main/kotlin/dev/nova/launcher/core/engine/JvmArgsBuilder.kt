package dev.nova.launcher.core.engine

import dev.nova.launcher.core.version.ResolvedVersion
import java.io.File

object JvmArgsBuilder {
    fun build(cfg: LaunchConfig, v: ResolvedVersion): List<String> {
        val p = cfg.profile
        val ram = p.ramMb
        val args = mutableListOf(
            "-Xms${minOf(512, ram)}M",
            "-Xmx${ram}M",
            "-XX:+UseSerialGC", // mobilde en dusuk yuk; isterseniz profil.jvmArgs ile degistirin
            "-Djava.home=${cfg.runtime.path}",
            "-Duser.home=${cfg.gameDir}",
            "-Duser.language=en",
            "-Dorg.lwjgl.librarypath=${cfg.nativeLibDir}",
            "-Dfml.earlyprogresswindow=false",
        )
        args += p.jvmArgs
        args += listOf("-cp", v.classpath.joinToString(File.pathSeparator), v.mainClass)
        args += v.gameArgs + listOf(
            "--username", cfg.account.username,
            "--uuid", cfg.account.uuid,
            "--accessToken", cfg.account.accessToken ?: "0",
            "--version", p.mcVersion,
            "--gameDir", cfg.gameDir,
            "--assetsDir", File(cfg.gameDir, "assets").path,
            "--assetIndex", v.assetsIndex,
        )
        return args
    }
}
