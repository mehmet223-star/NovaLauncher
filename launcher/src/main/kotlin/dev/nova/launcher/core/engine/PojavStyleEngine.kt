package dev.nova.launcher.core.engine

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.os.Process
import dev.nova.launcher.core.log.LogBus
import dev.nova.launcher.core.log.LogFileTailer
import dev.nova.launcher.core.version.VersionResolver
import dev.nova.launcher.game.GameActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

/**
 * PojavLauncher mimarisine benzer engine: oyun ":game" surecinde GameActivity icinde,
 * libnova_bridge.so uzerinden calisir. Bu sinif sadece orkestrasyon yapar:
 *   prepare -> GameActivity'yi baslat -> log dosyalarini tail et -> surec olunce Exited.
 */
class PojavStyleEngine(
    private val ctx: Context,
    private val resolver: VersionResolver,
) : LauncherEngine {

    override val id = "pojav-style"

    private val _state = MutableStateFlow<EngineState>(EngineState.Idle)
    override val state: StateFlow<EngineState> = _state.asStateFlow()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tailers: List<LogFileTailer> = emptyList()

    override suspend fun prepare(config: LaunchConfig): Result<Unit> = runCatching {
        _state.value = EngineState.Preparing("Surum dosyalari")
        LogBus.i("engine", "Surum dogrulaniyor: ${config.profile.mcVersion}")
        resolver.ensureInstalled(config.profile).getOrThrow()

        _state.value = EngineState.Preparing("Renderer / native")
        val renderer = File(config.nativeLibDir, config.profile.renderer.libName)
        if (!renderer.exists()) error("Renderer kutuphanesi yok: ${renderer.name} (bkz. docs/NATIVE_INTEGRATION.md)")
        if (!NativeBridge.isAvailable()) error("libnova_bridge.so yuklenemedi")
    }.onFailure {
        _state.value = EngineState.Failed(it.message ?: "prepare basarisiz")
        LogBus.e("engine", it.message ?: "prepare basarisiz")
    }

    override suspend fun launch(config: LaunchConfig): Result<Unit> = runCatching {
        val logs = File(config.gameDir, "logs").apply { mkdirs() }
        listOf("latest.log", "nova_stdout.log").forEach { File(logs, it).delete() }
        tailers = listOf("latest.log" to "mc", "nova_stdout.log" to "jvm").map { (f, tag) ->
            LogFileTailer(File(logs, f), tag, scope).also { it.start() }
        }

        val intent = Intent(ctx, GameActivity::class.java)
            .putExtra(GameActivity.EXTRA_CONFIG, Json.encodeToString(config))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
        _state.value = EngineState.Running
        LogBus.i("engine", "Oyun sureci baslatildi")

        scope.launch {
            delay(3000) // sürecin acilmasi icin bekle
            while (isGameAlive()) delay(1000)
            tailers.forEach { it.stop() }
            _state.value = EngineState.Exited(0) // TODO: gercek cikis kodunu dosyadan oku
            LogBus.i("engine", "Oyun sureci sonlandi")
        }
        Unit
    }.onFailure {
        _state.value = EngineState.Failed(it.message ?: "launch basarisiz")
        LogBus.e("engine", it.message ?: "launch basarisiz")
    }

    override fun stop() {
        gameProcessPid()?.let { Process.killProcess(it) }
    }

    private fun gameProcessPid(): Int? {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return am.runningAppProcesses?.firstOrNull { it.processName == "${ctx.packageName}:game" }?.pid
    }

    private fun isGameAlive() = gameProcessPid() != null
}
