package com.nex.clash.common.constants

import android.content.ComponentName
import com.nex.clash.common.util.packageName

object Components {
    private const val componentsPackageName = "com.nex.clash"

    val MAIN_ACTIVITY = ComponentName(packageName, "$componentsPackageName.MainActivity")
    val PROPERTIES_ACTIVITY = ComponentName(packageName, "$componentsPackageName.PropertiesActivity")
}