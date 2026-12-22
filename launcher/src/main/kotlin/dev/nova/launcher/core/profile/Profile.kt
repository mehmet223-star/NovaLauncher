package dev.nova.launcher.core.profile

import dev.nova.launcher.core.engine.RendererType
import kotlinx.serialization.Serializable

enum class LoaderType { VANILLA, FABRIC }

@Serializable
data class Profile(
    val id: String,
    val name: String,
    val mcVersion: String,
    val loader: LoaderType = LoaderType.VANILLA,
    val loaderVersion: String? = null,
    val ramMb: Int = 2048,
    /** null = otomatik (surume gore gereken Java). */
    val runtimeId: String? = null,
    val renderer: RendererType = RendererType.GL4ES,
    val jvmArgs: List<String> = emptyList(),
    /** null = <filesDir>/game/<id>. */
    val gameDir: String? = null,
)
