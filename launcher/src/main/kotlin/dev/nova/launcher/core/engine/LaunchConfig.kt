package dev.nova.launcher.core.engine

import dev.nova.launcher.core.account.Account
import dev.nova.launcher.core.profile.Profile
import dev.nova.launcher.core.runtime.JavaRuntime
import kotlinx.serialization.Serializable

/** Dogrulanmis, engine'e verilmeye hazir baslatma bilgisi. JSON olarak GameActivity'ye gecer. */
@Serializable
data class LaunchConfig(
    val profile: Profile,
    val account: Account,
    val runtime: JavaRuntime,
    val gameDir: String,
    val nativeLibDir: String,
)
