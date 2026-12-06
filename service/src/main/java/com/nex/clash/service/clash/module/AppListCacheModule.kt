package com.nex.clash.service.clash.module

import android.app.Service
import android.content.Intent
import android.content.pm.PackageInfo
import com.nex.clash.common.log.Log
import com.nex.clash.core.Clash
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import java.util.concurrent.TimeUnit

class AppListCacheModule(service: Service) : Module<Unit>(service) {
    private fun PackageInfo.uniqueUidName(): String {
        val sharedId = sharedUserId

        return if (!sharedId.isNullOrBlank()) sharedId else packageName
    }

    private fun reload() {
        val packages = service.packageManager.getInstalledPackages(0)
            .groupBy { it.uniqueUidName() }
            .mapNotNull { (_, v) ->
                val info = v[0]
                val uid = info.applicationInfo?.uid ?: return@mapNotNull null

                if (v.size == 1) {
                    // Force use package name if only one app in a single sharedUid group
                    // Example: firefox

                    uid to info.packageName
                } else {
                    uid to info.uniqueUidName()
                }
            }

        Clash.notifyInstalledAppsChanged(packages)

        Log.d("Installed ${packages.size} packages cached")
    }

    override suspend fun run() {
        val packageChanged = receiveBroadcast(false, Channel.CONFLATED) {
            addAction(Intent.ACTION_PACKAGE_ADDED)
            addAction(Intent.ACTION_PACKAGE_REMOVED)
            addDataScheme("package")
        }

        while (true) {
            reload()

            packageChanged.receive()

            delay(TimeUnit.SECONDS.toMillis(10))
        }
    }
}
