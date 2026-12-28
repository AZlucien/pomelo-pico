package studio.pomelo.timer.ui.timer.components

import studio.pomelo.timer.domain.model.Mode
import studio.pomelo.timer.domain.model.Timer
import studio.pomelo.timer.ui.timer.TimerEvent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import com.pico.spatial.ui.foundation.hover.tween
import java.util.Locale

private data class Tint(val light: Color, val deep: Color) {
    val ring = Brush.linearGradient(listOf(light, deep))
    val button = Brush.linearGradient(listOf(light, lerp(light, deep, .44f)))
}

private val Citrus = Tint(Color(0xFFFFA26A), Color(0xFFFF6460)) // design-style: fixed-figma-color Preview focus ring
private val Mint = Tint(Color(0xFF70ECD2), Color(0xFF46BADD)) // design-style: fixed-figma-color Preview short break ring
private val Iris = Tint(Color(0xFFADD4FF), Color(0xFF9683FF)) // design-style: fixed-figma-color Preview long break ring
private val Ink = Color(0xFF1D181A) // design-style: fixed-figma-color Preview primary action ink
private val Glass = Brush.linearGradient(listOf(Color(0xEB3B3941), Color(0xDD16161A))) // design-style: fixed-figma-color Preview graphite surface
private val Edge = Brush.linearGradient(listOf(
    Color.White.copy(alpha = .4f), Color.White.copy(alpha = .05f), Color.White.copy(alpha = .2f)
))
private val Panel = RoundedCornerShape(54.dp)

@Composable
fun TimerPanel(modifier: Modifier, clock: Timer, compact: Boolean, send: (TimerEvent) -> Unit) {
    val tint = when (clock.mode) {
        Mode.FOCUS -> Citrus
        Mode.SHORT -> Mint
        Mode.LONG -> Iris
    }
    // Keep the transparent margins outside the dial's hover and click target.
    Box(modifier, contentAlignment = Alignment.Center) {
        if (compact) {
            Box(Modifier.size(152.dp).clip(CircleShape).background(Glass).border(1.dp, Edge, CircleShape)
                .spatialHoverEffect { context ->
                    animation(tween(durationMillis = 160)) {
                        scale(if (context.isActive) 1.04f else 1f)
                    }
                }
                .clickable(role = Role.Button) { send(TimerEvent.SetCompact(false)) }
                .clearAndSetSemantics {
                    contentDescription = "展开番茄钟"
                    stateDescription = "${clock.status} ${clock.displayTime}"
                }, contentAlignment = Alignment.Center) {
                Dial(clock, tint, compact = true)
            }
        } else {
            Column(modifier = Modifier.fillMaxSize().clip(Panel).background(Glass).border(1.dp, Edge, Panel),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(30.dp, Alignment.CenterVertically)) {
                ModePicker(clock.mode) { send(TimerEvent.Select(it)) }
                Dial(clock, tint, compact = false)
                Controls(clock, tint,
                    reset = { send(TimerEvent.Reset) },
                    toggle = { send(TimerEvent.Toggle) },
                    collapse = { send(TimerEvent.SetCompact(true)) })
            }
        }
    }
}

// Hover and activation share the full clipped surface, even for the icon-only targets.
private fun Modifier.control(label: String? = null, action: () -> Unit): Modifier =
    spatialHoverEffect().clickable(role = Role.Button, onClick = action)
        .semantics { if (label != null) contentDescription = label }

@Composable
private fun ModePicker(current: Mode, choose: (Mode) -> Unit) {
    Row(Modifier.clip(CircleShape).background(Color.Black.copy(alpha = .20f))
        .border(1.dp, Color.White.copy(alpha = .05f), CircleShape).padding(5.dp)) {
        Mode.entries.forEach { mode ->
            val active = mode == current
            val selection = if (active) Modifier.background(Color.White.copy(alpha = .20f))
                .border(1.dp, Color.White.copy(alpha = .15f), CircleShape) else Modifier
            Box(Modifier.size(130.dp, 54.dp).clip(CircleShape).then(selection)
                .semantics { selected = active }
                .control { if (!active) choose(mode) }, contentAlignment = Alignment.Center) {
                Text(mode.label, color = Color.White, fontSize = 22.sp,
                    fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal)
            }
        }
    }
}

private val Timer.status: String
    get() = when {
        left == 0L -> "本轮完成"
        running -> mode.label + "中"
        left < mode.duration -> "已暂停"
        mode == Mode.FOCUS -> "准备专注"
        else -> "准备休息"
    }

private val Timer.displayTime: String
    get() = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)

@Composable
private fun Dial(clock: Timer, tint: Tint, compact: Boolean) {
    Box(Modifier.size(if (compact) 140.dp else 354.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(if (compact) 3.dp else 8.dp)) {
            val stroke = Stroke((if (compact) 5.dp else 11.dp).toPx(), cap = StrokeCap.Round)
            drawCircle(Color.White.copy(alpha = .14f), style = stroke)
            if (clock.left > 0) {
                drawArc(tint.ring, -90f, 360f * clock.left / clock.mode.duration, false, style = stroke)
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (compact) 1.dp else 7.dp)) {
            Text(clock.status, color = tint.light, fontWeight = FontWeight.Medium,
                fontSize = if (compact) 18.sp else 23.sp, maxLines = 1)
            Text(clock.displayTime, color = Color.White, fontWeight = if (compact) FontWeight.Normal else FontWeight.Light,
                fontSize = if (compact) 37.sp else 96.sp, letterSpacing = if (compact) (-1).sp else (-3).sp,
                maxLines = 1)
            if (!compact) {
                Text("已完成 ${clock.completed} 轮", color = Color.White.copy(alpha = .78f), fontSize = 19.sp)
            }
        }
    }
}

@Composable
private fun Controls(clock: Timer, tint: Tint, reset: () -> Unit, toggle: () -> Unit, collapse: () -> Unit) {
    val action = when {
        clock.running -> "暂停"
        clock.left in 1 until clock.mode.duration -> "继续"
        clock.left == 0L -> if (clock.mode == Mode.FOCUS) "开始休息" else "开始专注"
        clock.mode == Mode.FOCUS -> "开始专注"
        else -> "开始休息"
    }
    val circle = Modifier.size(76.dp).clip(CircleShape).background(Color.White.copy(alpha = .095f))
        .border(1.dp, Edge, CircleShape)
    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
        Box(circle.control("重置", reset), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(32.dp)) {
                val u = size.width / 32
                val stroke = Stroke(3*u, cap = StrokeCap.Round)
                drawArc(Color.White, -90f, 300f, false, Offset(4*u, 5*u), Size(24*u, 24*u), style = stroke)
                drawLine(Color.White, Offset(16*u, 5*u), Offset(21*u, 0f), 3*u, StrokeCap.Round)
                drawLine(Color.White, Offset(16*u, 5*u), Offset(21*u, 10*u), 3*u, StrokeCap.Round)
            }
        }
        Box(Modifier.size(212.dp, 76.dp).clip(CircleShape).background(tint.button)
            .border(1.dp, Edge, CircleShape).control(action = toggle), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Canvas(Modifier.size(24.dp)) {
                    val w = size.width
                    if (clock.running) {
                        for (x in listOf(.29f*w, .71f*w))
                            drawLine(Ink, Offset(x, .15f*w), Offset(x, .85f*w), .22f*w, StrokeCap.Round)
                    } else drawPath(Path().apply {
                        moveTo(w*.14f, w*.14f)
                        quadraticTo(w*.14f, 0f, w*.28f, w*.08f)
                        lineTo(w*.92f, w*.43f)
                        quadraticTo(w*1.04f, w*.5f, w*.92f, w*.57f)
                        lineTo(w*.28f, w*.92f)
                        quadraticTo(w*.14f, w, w*.14f, w*.86f)
                        close()
                    }, Ink)
                }
                Text(action, color = Ink, fontSize = 25.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(circle.control("收起为小表盘", collapse), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(32.dp)) {
                val u = size.width / 32
                for (side in listOf(-1f, 1f)) {
                    val tip = center + Offset(4*u, 4*u) * side
                    for (v in listOf(Offset(10*u, 0f), Offset(0f, 10*u), Offset(10*u, 10*u)))
                        drawLine(Color.White, tip, tip + v * side, 3*u, StrokeCap.Round)
                }
            }
        }
    }
}
