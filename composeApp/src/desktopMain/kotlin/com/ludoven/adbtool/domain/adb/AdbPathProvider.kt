package com.ludoven.adbtool.domain.adb

import com.ludoven.adbtool.util.tr
import com.ludoven.adbtool.util.AdbPathManager

interface AdbPathProvider {
    suspend fun resolveAdbPath(): Result<String>
}

class DefaultAdbPathProvider : AdbPathProvider {
    override suspend fun resolveAdbPath(): Result<String> {
        val path = AdbPathManager.getAdbPath()
        return if (!path.isNullOrBlank()) {
            Result.success(path)
        } else {
            val msg = AdbPathManager.adbEnvironment.value.message
                ?: tr("adb_path_provider.adb_not_found_choose_an_adb_path")
            Result.failure(IllegalStateException(msg))
        }
    }
}
