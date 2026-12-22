package dev.nova.launcher.core.engine

import dev.nova.launcher.core.log.LogBus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Native kutuphane yokken UI/akis testi icin sahte engine. Oyun BASLATMAZ. */
class DemoEngine : LauncherEngine {
    override val id = "demo"
    private val _state = MutableStateFlow<EngineState>(EngineState.Idle)
    override val state: StateFlow<EngineState> = _state.asStateFlow()

    override suspend fun prepare(config: LaunchConfig): Result<Unit> {
        val steps = listOf("Surum dosyalari", "Kutuphaneler", "Asset'ler", "Renderer")
        steps.forEachIndexed { i, s ->
            _state.value = EngineState.Preparing(s, (i + 1f) / steps.size)
            LogBus.i("demo", "[DEMO] $s hazirlaniyor...")
            delay(500)
        }
        return Result.success(Unit)
    }

    override suspend fun launch(config: LaunchConfig): Result<Unit> {
        _state.value = EngineState.Running
        LogBus.w("demo", "[DEMO] libnova_bridge.so bulunamadi; oyun baslatilmadi.")
        LogBus.i("demo", "[DEMO] java=${config.runtime.label} ram=${config.profile.ramMb}MB hesap=${config.account.username}")
        delay(1500)
        _state.value = EngineState.Exited(0)
        return Result.success(Unit)
    }

    override fun stop() { _state.value = EngineState.Idle }
}
