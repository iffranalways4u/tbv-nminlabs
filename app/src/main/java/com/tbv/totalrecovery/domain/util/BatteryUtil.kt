package com.tbv.totalrecovery.domain.util

import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.tbv.totalrecovery.application.TBVApplication

class BatteryUtil {

    companion object {

        fun getBatteryLevel(): Float {
            val ifilter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
            val batteryStatus = TBVApplication.appContext.registerReceiver(null, ifilter)
            val level = batteryStatus?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = batteryStatus?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            val batteryPct = level / scale.toFloat()

            return batteryPct
        }
    }
}
