package com.nex.clash.design.util

import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import com.nex.clash.common.compat.foreground
import com.nex.clash.design.model.AppInfo

fun PackageInfo.toAppInfo(pm: PackageManager): AppInfo {
    return AppInfo(
        packageName = packageName,
        icon = applicationInfo.loadIcon(pm).foreground(),
        label = applicationInfo.loadLabel(pm).toString(),
        installTime = firstInstallTime,
        updateDate = lastUpdateTime,
    )
}
