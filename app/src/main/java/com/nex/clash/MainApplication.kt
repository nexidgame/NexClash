package com.nex.clash

import android.app.Application
import android.content.Context
import com.nex.clash.common.Global
import com.nex.clash.common.compat.currentProcessName
import com.nex.clash.common.log.Log
import com.nex.clash.remote.Remote
import com.nex.clash.service.util.sendServiceRecreated

@Suppress("unused")
class MainApplication : Application() {
    override fun attachBaseContext(base: Context?) {
        super.attachBaseContext(base)

        Global.init(this)
    }

    override fun onCreate() {
        super.onCreate()

        val processName = currentProcessName

        Log.d("Process $processName started")

        if (processName == packageName) {
            Remote.launch()
        } else {
            sendServiceRecreated()
        }
    }

    fun finalize() {
        Global.destroy()
    }
}