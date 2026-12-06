package com.nex.clash.design.util

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.nex.clash.common.compat.foreground
import com.nex.clash.design.model.AppInfo

fun PackageInfo.toAppInfo(pm: PackageManager): AppInfo {
    val info = applicationInfo ?: pm.getApplicationInfo(packageName, 0)

    return AppInfo(
        packageName = packageName,
        icon = info.loadIcon(pm).foreground(),
        label = info.loadLabel(pm).toString(),
        installTime = firstInstallTime,
        updateDate = lastUpdateTime,
    )
}
