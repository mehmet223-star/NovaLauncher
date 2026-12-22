package dev.nova.launcher

import android.app.Application
import dev.nova.launcher.core.account.AccountRepository
import dev.nova.launcher.core.engine.DemoEngine
import dev.nova.launcher.core.engine.LauncherEngine
import dev.nova.launcher.core.engine.NativeBridge
import dev.nova.launcher.core.engine.PojavStyleEngine
import dev.nova.launcher.core.launch.DeviceInfo
import dev.nova.launcher.core.launch.LaunchUseCase
import dev.nova.launcher.core.launch.LaunchValidator
import dev.nova.launcher.core.log.LogBus
import dev.nova.launcher.core.profile.ProfileRepository
import dev.nova.launcher.core.runtime.RuntimeManager
import dev.nova.launcher.core.version.ManifestVersionResolver
import java.io.File

/** Elle yazilmis basit DI. Hilt/Koin'e gecmek istenirse tek degisecek yer burasi. */
class AppContainer(app: App) {
    private val dataDir: File = app.filesDir
    val device = DeviceInfo(app)
    val profiles = ProfileRepository(File(dataDir, "config"))
    val accounts = AccountRepository(File(dataDir, "config"))
    val runtimes = RuntimeManager(dataDir)

    val engine: LauncherEngine =
        if (NativeBridge.isAvailable()) PojavStyleEngine(app, ManifestVersionResolver(File(dataDir, "game")))
        else DemoEngine()

    val launch = LaunchUseCase(
        LaunchValidator(runtimes, device, dataDir, app.applicationInfo.nativeLibraryDir),
        engine,
    )
}

class App : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        // ":game" sureci de bu Application'i olusturur; UI konteynerine ihtiyaci yok.
        if (packageName == currentProcessName()) {
            container = AppContainer(this)
            LogBus.i("app", "Nova Launcher hazir (engine=${container.engine.id})")
        }
    }

    private fun currentProcessName(): String =
        if (android.os.Build.VERSION.SDK_INT >= 28) getProcessName() else packageName
}
