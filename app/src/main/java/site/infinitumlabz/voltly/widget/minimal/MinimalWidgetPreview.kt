package site.infinitumlabz.voltly.widget.minimal

import androidx.compose.runtime.Composable
import androidx.glance.GlanceTheme
import site.infinitumlabz.voltly.widget.shared.WidgetColors

@Composable
fun MinimalWidgetPreview() {
    GlanceTheme(colors = WidgetColors) {
        MinimalWidget().Content(
            level = 85,
            isCharging = true,
            timeRemainingMillis = 9_000_000L,
            updatedTime = "09:30"
        )
    }
}
