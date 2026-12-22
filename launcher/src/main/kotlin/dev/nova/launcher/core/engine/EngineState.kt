package dev.nova.launcher.core.engine

sealed interface EngineState {
    data object Idle : EngineState
    data class Preparing(val phase: String, val progress: Float? = null) : EngineState
    data object Running : EngineState
    data class Exited(val code: Int) : EngineState
    data class Failed(val reason: String) : EngineState
}
