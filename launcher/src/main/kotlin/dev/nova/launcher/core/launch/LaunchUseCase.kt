package dev.nova.launcher.core.launch

import dev.nova.launcher.core.account.Account
import dev.nova.launcher.core.engine.LauncherEngine
import dev.nova.launcher.core.log.LogBus
import dev.nova.launcher.core.profile.Profile

/** Dogrula -> hazirla -> baslat. Her adim LogBus'a yazar, UI konsolda gorur. */
class LaunchUseCase(
    private val validator: LaunchValidator,
    private val engine: LauncherEngine,
) {
    suspend operator fun invoke(profile: Profile?, account: Account?): Result<Unit> {
        val cfg = validator.validate(profile, account).getOrElse {
            LogBus.e("launch", it.message ?: "Dogrulama hatasi")
            return Result.failure(it)
        }
        LogBus.i("launch", "Dogrulandi: ${cfg.profile.name} / ${cfg.runtime.label} / ${cfg.profile.ramMb}MB (${engine.id})")
        engine.prepare(cfg).getOrElse { return Result.failure(it) }
        return engine.launch(cfg)
    }
}
