package dev.nova.launcher.game

import android.os.Bundle
import android.view.MotionEvent
import android.view.SurfaceHolder
import android.view.SurfaceView
import android.view.WindowManager
import androidx.activity.ComponentActivity
import dev.nova.launcher.core.engine.JvmArgsBuilder
import dev.nova.launcher.core.engine.LaunchConfig
import dev.nova.launcher.core.engine.NativeBridge
import dev.nova.launcher.core.version.ManifestVersionResolver
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import java.io.File
import kotlin.concurrent.thread

/**
 * ":game" surecinde calisir. Surface -> native EGL penceresi; ayri thread'de JVM baslar.
 * Gercek is libnova_bridge.so icindedir; burasi ince bir kabuktur.
 */
class GameActivity : ComponentActivity(), SurfaceHolder.Callback {
    private lateinit var cfg: LaunchConfig
    private var started = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        cfg = Json.decodeFromString(intent.getStringExtra(EXTRA_CONFIG)!!)
        setContentView(SurfaceView(this).also { it.holder.addCallback(this) })
        // TODO: tam ekran (WindowInsetsControllerCompat), ekran ustu kontroller (Compose overlay), geri tusu menusu
    }

    override fun surfaceCreated(holder: SurfaceHolder) {}

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, w: Int, h: Int) {
        NativeBridge.nativeAttachSurface(holder.surface, w, h)
        if (started) return
        started = true
        thread(name = "nova-jvm") {
            val code = runCatching {
                val renderer = File(cfg.nativeLibDir, cfg.profile.renderer.libName).path
                check(NativeBridge.nativeSetupEnvironment(cfg.runtime.path, renderer, cfg.gameDir, cfg.nativeLibDir) == 0) {
                    "nativeSetupEnvironment basarisiz"
                }
                val resolved = ManifestVersionResolver(File(cfg.gameDir)).resolve(cfg.profile).getOrThrow()
                val args = JvmArgsBuilder.build(cfg, resolved).toTypedArray()
                NativeBridge.nativeLaunchJvm(cfg.runtime.path, args)
            }.getOrElse {
                File(cfg.gameDir, "logs/nova_stdout.log").appendText("HATA: ${it.message}\n")
                -1
            }
            File(cfg.gameDir, "logs/nova_stdout.log").appendText("JVM cikis kodu: $code\n")
            runOnUiThread { finishAndRemoveTask() }
            // ":game" sureci oyun bitince temiz kapansin (native durum sifirlansin)
            android.os.Process.killProcess(android.os.Process.myPid())
        }
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) = NativeBridge.nativeAttachSurface(null, 0, 0)

    override fun onTouchEvent(e: MotionEvent): Boolean {
        NativeBridge.nativeSendTouch(e.actionMasked, e.x, e.y, e.getPointerId(e.actionIndex))
        return true
    }

    companion object {
        const val EXTRA_CONFIG = "nova.launch.config"
    }
}
