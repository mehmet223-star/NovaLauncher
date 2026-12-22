package dev.nova.launcher.core.engine

import kotlinx.coroutines.flow.StateFlow

/**
 * Launcher UI ile mobil JVM/renderer koprusu arasindaki TEK sozlesme.
 * UI ve is mantigi yalnizca bu arayuzu bilir; PojavLauncher benzeri, ICE benzeri
 * ya da ileride baska bir native yigin burada degistirilebilir.
 *
 * Akis: validate (LaunchValidator) -> [prepare] -> [launch] -> (oyun) -> Exited/Failed
 */
interface LauncherEngine {
    val id: String
    val state: StateFlow<EngineState>

    /** Sürüm dosyalari, kutuphaneler, asset'ler, renderer/native kontrolu. */
    suspend fun prepare(config: LaunchConfig): Result<Unit>

    /** JVM'i baslatir. Oyun ayri surecte calisiyorsa hemen doner; durum [state]'ten izlenir. */
    suspend fun launch(config: LaunchConfig): Result<Unit>

    /** Oyunu sonlandirir. */
    fun stop()
}
