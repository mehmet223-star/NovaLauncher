package dev.nova.launcher.core.log

import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow

enum class LogLevel { INFO, WARN, ERROR, GAME }

data class LogLine(
    val timestamp: Long = System.currentTimeMillis(),
    val level: LogLevel,
    val tag: String,
    val message: String,
)

/** Launcher + oyun loglarinin tek toplanma noktasi. UI sadece [lines]'i dinler. */
object LogBus {
    private val _lines = MutableSharedFlow<LogLine>(
        replay = 500,
        extraBufferCapacity = 256,
        onBufferOverflow = BufferOverflow.DROP_OLDEST,
    )
    val lines: SharedFlow<LogLine> = _lines

    fun log(level: LogLevel, tag: String, message: String) {
        _lines.tryEmit(LogLine(level = level, tag = tag, message = message))
    }

    fun i(tag: String, msg: String) = log(LogLevel.INFO, tag, msg)
    fun w(tag: String, msg: String) = log(LogLevel.WARN, tag, msg)
    fun e(tag: String, msg: String) = log(LogLevel.ERROR, tag, msg)
}
