package dev.nova.launcher.core.log

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.io.RandomAccessFile

/**
 * Oyun ":game" surecinde calistigi icin LogBus'i dogrudan paylasamaz.
 * Bu sinif oyunun yazdigi log dosyasini "tail" edip LogBus'a aktarir.
 */
class LogFileTailer(
    private val file: File,
    private val tag: String,
    private val scope: CoroutineScope,
) {
    private var job: Job? = null

    fun start() {
        stop()
        job = scope.launch(Dispatchers.IO) {
            var pos = 0L
            while (isActive) {
                val len = if (file.exists()) file.length() else 0L
                if (len < pos) pos = 0L // dosya yeniden olusturuldu
                if (len > pos) {
                    RandomAccessFile(file, "r").use { raf ->
                        raf.seek(pos)
                        while (true) {
                            val line = raf.readLine() ?: break
                            LogBus.log(LogLevel.GAME, tag, line)
                        }
                        pos = raf.filePointer
                    }
                }
                delay(400)
            }
        }
    }

    fun stop() {
        job?.cancel()
        job = null
    }
}
