package dev.nova.launcher.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dev.nova.launcher.AppContainer
import dev.nova.launcher.core.account.Account
import dev.nova.launcher.core.engine.EngineState
import dev.nova.launcher.core.engine.RendererType
import dev.nova.launcher.core.log.LogBus
import dev.nova.launcher.core.log.LogLine
import dev.nova.launcher.core.profile.Profile
import dev.nova.launcher.core.runtime.JavaRuntime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val profiles: List<Profile> = emptyList(),
    val selected: Profile? = null,
    val account: Account? = null,
    val runtimes: List<JavaRuntime> = emptyList(),
    val maxRamMb: Int = 4096,
    val engineState: EngineState = EngineState.Idle,
    val consoleOpen: Boolean = false,
    val log: List<LogLine> = emptyList(),
) {
    val busy get() = engineState is EngineState.Preparing || engineState is EngineState.Running
}

class HomeViewModel(private val c: AppContainer) : ViewModel() {
    private val _ui = MutableStateFlow(
        HomeUiState(runtimes = c.runtimes.installed(), maxRamMb = c.device.maxGameRamMb())
    )
    val ui: StateFlow<HomeUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch {
            c.profiles.state.collect { s ->
                _ui.update { it.copy(profiles = s.profiles, selected = s.profiles.firstOrNull { p -> p.id == s.selectedId }) }
            }
        }
        viewModelScope.launch {
            c.accounts.state.collect { s ->
                _ui.update { it.copy(account = s.accounts.firstOrNull { a -> a.id == s.selectedId }) }
            }
        }
        viewModelScope.launch { c.engine.state.collect { st -> _ui.update { it.copy(engineState = st) } } }
        viewModelScope.launch {
            LogBus.lines.collect { l -> _ui.update { it.copy(log = (it.log + l).takeLast(1000)) } }
        }
    }

    fun selectProfile(id: String) = c.profiles.select(id)
    fun setRam(mb: Int) = edit { it.copy(ramMb = mb) }
    fun setRuntime(id: String?) = edit { it.copy(runtimeId = id) }
    fun setRenderer(r: RendererType) = edit { it.copy(renderer = r) }
    fun toggleConsole() = _ui.update { it.copy(consoleOpen = !it.consoleOpen) }
    fun clearLog() = _ui.update { it.copy(log = emptyList()) }
    fun stop() = c.engine.stop()

    fun play() {
        val s = _ui.value
        if (s.busy) return
        _ui.update { it.copy(consoleOpen = true) }
        viewModelScope.launch { c.launch(s.selected, s.account) } // hatalar LogBus'a yazilir
    }

    private fun edit(f: (Profile) -> Profile) {
        _ui.value.selected?.let { c.profiles.upsert(f(it)) }
    }
}
