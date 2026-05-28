package site.infinitumlabz.voltly.widget.minimal

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.provideContent
import androidx.glance.layout.Column
import androidx.glance.text.Text
import site.infinitumlabz.voltly.widget.shared.readBatteryInfo

class MinimalWidget : GlanceAppWidget() {
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val info = readBatteryInfo(context)
        provideContent { Content(info.level, info.isCharging) }
    }

    @Composable
    private fun Content(level: Int, isCharging: Boolean) {
        Column {
            Text("$level%")
            Text(if (isCharging) "Charging" else "Discharging")
        }
    }
}
