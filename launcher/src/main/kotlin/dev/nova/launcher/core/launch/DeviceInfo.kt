package dev.nova.launcher.core.launch

import android.app.ActivityManager
import android.content.Context

class DeviceInfo(private val ctx: Context) {
    fun totalRamMb(): Int {
        val am = ctx.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val mi = ActivityManager.MemoryInfo().also(am::getMemoryInfo)
        return (mi.totalMem / (1024 * 1024)).toInt()
    }

    /** Oyuna ayrilabilecek guvenli ust sinir: toplam RAM'in ~%60'i, 128'in kati. */
    fun maxGameRamMb(): Int = ((totalRamMb() * 0.6).toInt() / 128 * 128).coerceAtLeast(1024)
}
