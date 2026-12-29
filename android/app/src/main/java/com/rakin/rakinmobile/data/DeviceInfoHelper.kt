package com.rakin.rakinmobile.data

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

object DeviceInfoHelper {

    suspend fun readMetrics(context: Context): DeviceFileMetrics = withContext(Dispatchers.IO) {
        val (totalStorage, freeStorage) = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            val total = stat.blockCountLong * stat.blockSizeLong
            val free = stat.availableBlocksLong * stat.blockSizeLong
            total to free
        }.getOrDefault(0L to 0L)

        val (totalRam, availRam) = runCatching {
            val am = context.getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val info = ActivityManager.MemoryInfo()
            am.getMemoryInfo(info)
            info.totalMem to info.availMem
        }.getOrDefault(0L to 0L)

        val apkSize = runCatching {
            val sourceDir = context.applicationInfo.sourceDir
            if (sourceDir.isNullOrBlank()) 0L else File(sourceDir).length()
        }.getOrDefault(0L)

        val cacheSize = runCatching {
            folderSize(context.cacheDir) + (context.externalCacheDir?.let { folderSize(it) } ?: 0L)
        }.getOrDefault(0L)

        val manufacturer = Build.MANUFACTURER.replaceFirstChar {
            if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
        }
        val lowerMfg = Build.MANUFACTURER.lowercase(Locale.ROOT)
        val isOppoFamily = lowerMfg.contains("oppo") ||
            lowerMfg.contains("realme") ||
            lowerMfg.contains("oneplus")

        DeviceFileMetrics(
            totalStorageBytes = totalStorage,
            freeStorageBytes = freeStorage,
            usedStorageBytes = (totalStorage - freeStorage).coerceAtLeast(0L),
            totalRamBytes = totalRam,
            availableRamBytes = availRam,
            apkSizeBytes = apkSize,
            cacheSizeBytes = cacheSize,
            manufacturer = manufacturer,
            model = Build.MODEL,
            device = Build.DEVICE,
            androidVersion = Build.VERSION.RELEASE,
            sdkInt = Build.VERSION.SDK_INT,
            buildDisplay = Build.DISPLAY,
            isOppoFamily = isOppoFamily
        )
    }

    suspend fun clearAppCache(context: Context): Long = withContext(Dispatchers.IO) {
        val before = folderSize(context.cacheDir)
        runCatching { context.cacheDir.deleteRecursively() }
        runCatching { context.cacheDir.mkdirs() }
        runCatching { context.externalCacheDir?.deleteRecursively() }
        val after = folderSize(context.cacheDir)
        (before - after).coerceAtLeast(0L)
    }

    private fun folderSize(dir: File?): Long {
        if (dir == null || !dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        var total = 0L
        dir.listFiles()?.forEach { child ->
            total += if (child.isDirectory) folderSize(child) else child.length()
        }
        return total
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 B"
        val units = arrayOf("B", "KB", "MB", "GB", "TB")
        var value = bytes.toDouble()
        var idx = 0
        while (value >= 1024.0 && idx < units.lastIndex) {
            value /= 1024.0
            idx++
        }
        return if (idx == 0) {
            String.format(Locale.US, "%d %s", value.toLong(), units[idx])
        } else {
            String.format(Locale.US, "%.1f %s", value, units[idx])
        }
    }
}
