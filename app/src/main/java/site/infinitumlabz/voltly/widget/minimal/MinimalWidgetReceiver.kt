package site.infinitumlabz.voltly.widget.minimal

import android.content.Context
import android.content.Intent
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.action.ActionCallback
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

class MinimalWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget = MinimalWidget()

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_POWER_CONNECTED, Intent.ACTION_POWER_DISCONNECTED,
            Intent.ACTION_BATTERY_LOW, Intent.ACTION_BATTERY_OKAY -> {
                MainScope().launch {
                    GlanceAppWidgetManager(context)
                        .getGlanceIds(MinimalWidget::class.java)
                        .forEach { MinimalWidget().update(context, it) }
                }
            }
            else -> super.onReceive(context, intent)
        }
    }
}

class RefreshAction : ActionCallback {
    override suspend fun onAction(context: Context, glanceId: GlanceId, parameters: ActionParameters) {
        MinimalWidget().update(context, glanceId)
    }
}
