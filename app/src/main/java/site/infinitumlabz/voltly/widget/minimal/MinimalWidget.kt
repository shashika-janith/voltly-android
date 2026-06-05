package site.infinitumlabz.voltly.widget.minimal

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxHeight
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import site.infinitumlabz.voltly.R
import site.infinitumlabz.voltly.widget.shared.WidgetColors
import site.infinitumlabz.voltly.widget.shared.readBatteryInfo
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class MinimalWidget : GlanceAppWidget() {
    override val sizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val info = readBatteryInfo(context)
        val updatedTime = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"))
        provideContent {
            GlanceTheme(colors = WidgetColors) {
                Content(info.level, info.isCharging, info.timeRemainingMillis, updatedTime)
            }
        }
    }

    @Composable
    internal fun Content(
        level: Int,
        isCharging: Boolean,
        timeRemainingMillis: Long?,
        updatedTime: String
    ) {

        val barWidth = 39.dp
        // SizeMode.Exact returns 0×0 for Samsung One UI's temporary picker AppWidget ID.
        // Fall back to a representative size so the layout renders rather than crashing.
        val effectiveSize = LocalSize.current.takeIf { it.height > 32.dp }
            ?: DpSize(220.dp, 100.dp)
        val barTotalHeight = effectiveSize.height - 32.dp
        val rightColumnWidth = effectiveSize.width - 32.dp - barWidth - 8.dp
        // Scale all right-column font sizes proportionally to available height so text
        // never overflows regardless of the cell size the launcher allocates.
        val textScale = (barTotalHeight.value / 110f).coerceIn(0.45f, 1.1f)

        Row(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(GlanceTheme.colors.surface)
                .padding(16.dp)
                .clickable(actionRunCallback<RefreshAction>()),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = GlanceModifier.width(barWidth).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(R.color.manhattan_gray)
                        .cornerRadius(12.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Box(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .height(barTotalHeight * level / 100),
                        contentAlignment = Alignment.TopStart
                    ) {
                        Box(
                            modifier = GlanceModifier.fillMaxSize()
                                .background(GlanceTheme.colors.primaryContainer)
                        ) {}
                        Box(
                            modifier = GlanceModifier.fillMaxWidth().height(3.dp)
                                .background(GlanceTheme.colors.primary)
                        ) {}
                    }
                }
                if (isCharging) {
                    Box(
                        modifier = GlanceModifier.width(22.dp).height(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .width(20.dp)
                                .height(20.dp)
                                .background(GlanceTheme.colors.surface)
                                .cornerRadius(10.dp)
                        ) {}
                        Image(
                            provider = ImageProvider(R.drawable.ic_bolt),
                            contentDescription = null,
                            modifier = GlanceModifier.width(22.dp).height(22.dp),
                            colorFilter = ColorFilter.tint(GlanceTheme.colors.primary)
                        )
                    }
                }
                Box(
                    modifier = GlanceModifier.fillMaxSize().padding(bottom = 6.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Text(
                        "$level%",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurface,
                            fontSize = (12f * textScale).sp,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }

            Column(
                modifier = GlanceModifier
                    .width(rightColumnWidth)
                    .fillMaxHeight()
                    .padding(start = 8.dp)
            ) {
                Text(
                    "UPDATED $updatedTime",
                    style = TextStyle(
                        color = GlanceTheme.colors.onSurfaceVariant,
                        fontSize = (12f * textScale).sp
                    )
                )

                Spacer(modifier = GlanceModifier.defaultWeight())

                timeRemainingMillis?.let { millis ->
                    val days = millis / 86_400_000
                    val hours = (millis % 86_400_000) / 3_600_000
                    val minutes = (millis % 3_600_000) / 60_000
                    when {
                        days > 0 -> {
                            Text(
                                "$days ${if (days == 1L) "day" else "days"}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = (24f * textScale).sp
                                )
                            )
                            Text(
                                "$hours ${if (hours == 1L) "hour" else "hours"}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = (15f * textScale).sp
                                )
                            )
                        }

                        hours > 0 -> {
                            Text(
                                "$hours ${if (hours == 1L) "hour" else "hours"}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = (24f * textScale).sp
                                )
                            )
                            Text(
                                "$minutes ${if (minutes == 1L) "minute" else "minutes"}",
                                style = TextStyle(
                                    color = GlanceTheme.colors.onSurface,
                                    fontSize = (15f * textScale).sp
                                )
                            )
                        }

                        else -> Text(
                            "$minutes ${if (minutes == 1L) "minute" else "minutes"}",
                            style = TextStyle(
                                color = GlanceTheme.colors.onSurface,
                                fontSize = (24f * textScale).sp
                            )
                        )
                    }
                    Text(
                        if (isCharging) "Until full" else "Remaining",
                        style = TextStyle(
                            color = GlanceTheme.colors.onSurfaceVariant,
                            fontSize = (15f * textScale).sp
                        )
                    )
                }
            }
        }
    }
}
