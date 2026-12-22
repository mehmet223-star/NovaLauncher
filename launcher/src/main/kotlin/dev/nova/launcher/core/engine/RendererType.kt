package dev.nova.launcher.core.engine

import kotlinx.serialization.Serializable

/** Native tarafta yuklenecek GL->GLES/Vulkan cevirici. Kutuphaneleri siz paketlersiniz (TODO). */
@Serializable
enum class RendererType(val label: String, val libName: String) {
    GL4ES("GL4ES (uyumlu)", "libgl4es_114.so"),
    ZINK("Zink (Vulkan)", "libOSMesa_8.so"),
    ANGLE("ANGLE", "libEGL_angle.so"),
    MOBILEGLUES("MobileGlues", "libmobileglues.so"),
}
