package dev.nova.launcher.core.engine

import android.view.Surface

/**
 * JNI siniri. Karsiligi `libnova_bridge.so` (C/C++) icinde yazilmalidir.
 * Ayrintilar ve TODO listesi: docs/NATIVE_INTEGRATION.md
 *
 * Bu repo native kodu ICERMEZ; kutuphane yoksa [isAvailable] false doner ve
 * uygulama DemoEngine ile arayuz modunda calisir.
 */
object NativeBridge {
    @Volatile private var loaded: Boolean? = null

    fun isAvailable(): Boolean = loaded ?: synchronized(this) {
        loaded ?: runCatching { System.loadLibrary("nova_bridge"); true }
            .getOrDefault(false)
            .also { loaded = it }
    }

    /** dlopen ortami: JAVA_HOME, renderer .so, LD_LIBRARY_PATH, HOME=gameDir. 0 = basarili. */
    external fun nativeSetupEnvironment(javaHome: String, rendererLib: String, gameDir: String, nativeLibDir: String): Int

    /** EGL pencere yuzeyi (GLFW shim'in 'pencere'si). null = yuzey yok edildi. */
    external fun nativeAttachSurface(surface: Surface?, width: Int, height: Int)

    /** libjli -> JLI_Launch / JNI_CreateJavaVM. Oyun bitene kadar bloklar; cikis kodunu dondurur. */
    external fun nativeLaunchJvm(javaHome: String, args: Array<String>): Int

    /** Dokunma/tus girdisi -> GLFW shim olaylari. */
    external fun nativeSendTouch(action: Int, x: Float, y: Float, pointerId: Int)

    external fun nativeStop()
}
