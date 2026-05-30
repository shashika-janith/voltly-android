package site.infinitumlabz.voltly

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.PowerManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BackgroundColor = Color(0xFF0D0D0F)
private val SurfaceColor = Color(0xFF1A1A1C)
private val ShellColor = Color(0xFF373738)
private val ManhattanGray = Color(0xFF525152)
private val VibrantGreen = Color(0xFF04C653)
private val WidgetBgColor = Color(0xFF232325)
private val GreenColor = Color(0xFF4CAF50)
private val AmberColor = Color(0xFFFFAB00)
private val RedColor = Color(0xFFCF3635)
private val LabelColor = Color(0xFFFFFFFF).copy(alpha = 0.38f)
private val SubtextColor = Color(0xFFFFFFFF).copy(alpha = 0.55f)

private fun levelColor(level: Int) = when {
    level > 50 -> GreenColor
    level > 20 -> AmberColor
    else -> RedColor
}

private data class DetailedBatteryInfo(
    val level: Int,
    val isCharging: Boolean,
    val timeRemainingMillis: Long?,
    val temperatureCelsius: Float,
    val voltageMillivolts: Int,
    val healthLabel: String,
    val sourceLabel: String,
)

private fun readDetailedBatteryInfo(intent: Intent, context: Context): DetailedBatteryInfo {
    val raw = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
    val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    val level = if (raw >= 0 && scale > 0) raw * 100 / scale else 0
    val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
    val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
    val health = when (intent.getIntExtra(
        BatteryManager.EXTRA_HEALTH,
        BatteryManager.BATTERY_HEALTH_UNKNOWN
    )) {
        BatteryManager.BATTERY_HEALTH_GOOD -> "Good"
        BatteryManager.BATTERY_HEALTH_OVERHEAT -> "Overheating"
        BatteryManager.BATTERY_HEALTH_DEAD -> "Dead"
        BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "Over Voltage"
        BatteryManager.BATTERY_HEALTH_COLD -> "Cold"
        else -> "Unknown"
    }
    val source = when (intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0)) {
        BatteryManager.BATTERY_PLUGGED_AC -> "AC"
        BatteryManager.BATTERY_PLUGGED_USB -> "USB"
        BatteryManager.BATTERY_PLUGGED_WIRELESS -> "Wireless"
        else -> "Battery"
    }
    val timeRemaining = if (isCharging) {
        val bm = context.getSystemService(Context.BATTERY_SERVICE) as BatteryManager
        bm.computeChargeTimeRemaining().takeIf { it >= 0 }
    } else {
        val pm = context.getSystemService(Context.POWER_SERVICE) as PowerManager
        pm.getBatteryDischargePrediction()?.toMillis()
    }
    return DetailedBatteryInfo(
        level = level,
        isCharging = isCharging,
        timeRemainingMillis = timeRemaining,
        temperatureCelsius = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
        voltageMillivolts = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
        healthLabel = health,
        sourceLabel = source,
    )
}

@Composable
fun HomeScreen() {
    val context = LocalContext.current

    var info by remember {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        mutableStateOf(
            if (intent != null) readDetailedBatteryInfo(intent, context)
            else DetailedBatteryInfo(0, false, null, 0f, 0, "Unknown", "Unknown")
        )
    }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                info = readDetailedBatteryInfo(intent, ctx)
            }
        }
        context.registerReceiver(receiver, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        onDispose { context.unregisterReceiver(receiver) }
    }

    val animatedLevel by animateFloatAsState(
        targetValue = info.level / 100f,
        animationSpec = tween(durationMillis = 900),
        label = "level"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundColor)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(36.dp))

        Text(
            text = "VOLTLY",
            color = LabelColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 7.sp
        )

        Spacer(Modifier.height(32.dp))

        // ── Hero: large bar + live info ───────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BatteryBar(
                modifier = Modifier
                    .width(72.dp)
                    .fillMaxHeight(),
                animatedLevel = animatedLevel,
                level = info.level,
                isCharging = info.isCharging
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "${info.level}%",
                    color = Color.White,
                    fontSize = 68.sp,
                    fontWeight = FontWeight.Thin,
                    lineHeight = 68.sp
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (info.isCharging) GreenColor
                                else Color.White.copy(alpha = 0.22f)
                            )
                    )
                    Text(
                        text = if (info.isCharging) "Charging" else "Discharging",
                        color = SubtextColor,
                        fontSize = 14.sp
                    )
                }

                info.timeRemainingMillis?.let { millis ->
                    val days    = millis / 86_400_000
                    val hours   = (millis % 86_400_000) / 3_600_000
                    val minutes = (millis % 3_600_000) / 60_000
                    val display = when {
                        days > 0  -> "${days}d ${hours}h ${minutes}m"
                        hours > 0 -> "${hours}h ${minutes}m"
                        else      -> "${minutes}m"
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = display,
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Light,
                        lineHeight = 30.sp
                    )
                    Text(
                        text = if (info.isCharging) "Until full" else "Remaining",
                        color = LabelColor,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(Modifier.height(28.dp))

        // ── Stats grid ────────────────────────────────────────────────────────
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(
                    Modifier.weight(1f),
                    "%.1f°C".format(info.temperatureCelsius),
                    "Temperature"
                )
                StatCard(Modifier.weight(1f), "${info.voltageMillivolts} mV", "Voltage")
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatCard(Modifier.weight(1f), info.healthLabel, "Health")
                StatCard(Modifier.weight(1f), info.sourceLabel, "Source")
            }
        }

        Spacer(Modifier.height(20.dp))

        // ── Widget CTA ────────────────────────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceColor)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MiniWidgetPreview(animatedLevel = animatedLevel, level = info.level)

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = "Add to home screen",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "Long-press wallpaper → Widgets → Voltly",
                    color = LabelColor,
                    fontSize = 11.sp
                )
            }
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun BatteryBar(
    modifier: Modifier,
    animatedLevel: Float,
    level: Int,
    isCharging: Boolean,
) {
    BoxWithConstraints(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(ShellColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(maxHeight * animatedLevel)
                .align(Alignment.BottomStart)
                .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VibrantGreen.copy(alpha = 0.5f))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .align(Alignment.TopStart)
                    .background(VibrantGreen)
            )
        }
        if (isCharging) {
            Box(
                modifier = Modifier
                    .wrapContentSize(align = Alignment.Center)
                    .align(Alignment.Center),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(ManhattanGray),
                )
                Icon(
                    painter = painterResource(R.drawable.ic_bolt),
                    contentDescription = null,
                    tint = VibrantGreen,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(42.dp)
                )
            }
        }
    }
}

@Composable
private fun StatCard(modifier: Modifier, value: String, label: String) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceColor)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(text = value, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(text = label, color = LabelColor, fontSize = 11.sp)
    }
}

@Composable
private fun MiniWidgetPreview(animatedLevel: Float, level: Int) {
    Box(
        modifier = Modifier
            .size(width = 60.dp, height = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(WidgetBgColor)
            .padding(8.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier = Modifier
                    .width(14.dp)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(4.dp))
                    .background(ShellColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(maxHeight * animatedLevel)
                        .align(Alignment.BottomStart)
                        .clip(RoundedCornerShape(4.dp))
                        .background(levelColor(level))
                )
            }
            Spacer(Modifier.width(6.dp))
            Text(
                text = "$level%",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 9.sp,
                modifier = Modifier.align(Alignment.CenterVertically)
            )
        }
    }
}
