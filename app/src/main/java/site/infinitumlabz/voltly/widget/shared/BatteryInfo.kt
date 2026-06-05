package site.infinitumlabz.voltly.widget.shared

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager

data class BatteryInfo(
    val level: Int,
    val isCharging: Boolean,
    val timeRemainingMillis: Long?
)

fun readBatteryInfo(intent: Intent): BatteryInfo {
    val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    val percentage = if (level >= 0 && scale > 0) (level * 100 / scale) else 0
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    return BatteryInfo(level = percentage, isCharging = isCharging, timeRemainingMillis = null)
}

fun readBatteryInfo(context: Context): BatteryInfo {
    val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        ?: return BatteryInfo(level = 0, isCharging = false, timeRemainingMillis = null)
    val base = readBatteryInfo(intent)

    val timeRemaining = if (base.isCharging) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.computeChargeTimeRemaining().takeIf { it >= 0 }
    } else {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        pm.getBatteryDischargePrediction()?.toMillis()
    }

    return base.copy(timeRemainingMillis = timeRemaining)
}
