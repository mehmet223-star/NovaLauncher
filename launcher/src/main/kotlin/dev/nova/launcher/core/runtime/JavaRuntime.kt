package dev.nova.launcher.core.runtime

import kotlinx.serialization.Serializable

@Serializable
data class JavaRuntime(
    val id: String,
    val major: Int,
    /** Runtime kok dizini (icinde `release` dosyasi bulunur). */
    val path: String,
) {
    val label: String get() = "Java $major ($id)"
}
