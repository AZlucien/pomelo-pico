package studio.pomelo.timer.content

import android.os.SystemClock
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import kotlinx.coroutines.delay
import kotlin.math.*
import kotlin.random.Random
import java.util.Locale

private val Ink = Color(0xFF10162F)
private val Paper = Color(0xFFFFF8EE)
private val Peach = Color(0xFFFFAC89)
private val Mist = Color(0xFFBEE9EA)

@Composable
fun HomePage() {
    var clock by remember { mutableStateOf(Timer()) }
    LaunchedEffect(clock.deadline) {
        while (clock.running) {
            clock = clock.tick(SystemClock.elapsedRealtime())
            delay(200)
        }
    }
    val focus = clock.mode == Mode.FOCUS
    val accent = if (focus) Peach else Mist
    Box(Modifier.fillMaxSize().clip(RoundedCornerShape(34.dp)), contentAlignment = Alignment.Center) {
        Dusk(focus)
        Row(Modifier.align(Alignment.TopStart).padding(36.dp, 36.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Canvas(Modifier.size(32.dp)) {
                val r = size.width / 2
                drawCircle(Peach, r * .82f, Offset(r, 1.16f*r))
                drawLine(Mist, Offset(.66f*r,.12f*r), Offset(r,.52f*r), r*.24f, StrokeCap.Round)
                drawLine(Mist, Offset(1.37f*r,.15f*r), Offset(r,.52f*r), r*.24f, StrokeCap.Round)
            }
            Spacer(Modifier.width(9.dp))
            Text("Pomelo", color = Paper, fontSize = 27.sp, fontWeight = FontWeight.Bold)
        }
        Text("已完成  ${clock.completed}  轮", color = Paper, fontSize = 21.sp,
            modifier = Modifier.align(Alignment.TopEnd).padding(38.dp, 40.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.clip(CircleShape).background(Ink.copy(alpha=.65f)).padding(6.dp)) {
                Mode.entries.forEach { mode ->
                    val active = mode == clock.mode
                    Box(Modifier.size(116.dp, 52.dp).clip(CircleShape)
                        .background(if (active) Paper else Color.Transparent)
                        .clickable { if (!active) clock = clock.reset(mode) },
                        contentAlignment = Alignment.Center) {
                        Text(mode.label, color = if (active) Ink else Paper, fontSize = 22.sp,
                            fontWeight = FontWeight.Medium)
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Box(Modifier.size(374.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize().padding(12.dp)) {
                    val r = size.width/2
                    drawCircle(Ink.copy(alpha=.80f))
                    drawCircle(Paper.copy(alpha=.16f), style=Stroke(7.dp.toPx()))
                    val sweep = 360f * clock.left / clock.mode.duration
                    drawArc(accent, -90f, sweep, false, style = Stroke(7.dp.toPx(), cap=StrokeCap.Round))
                    repeat(60) { i ->
                        val a = i * PI / 30
                        val dir = Offset(cos(a).toFloat(), sin(a).toFloat())
                        val major = i % 5 == 0
                        drawLine(Paper.copy(alpha=if (major) .8f else .32f),
                            center + dir * (r*.90f), center + dir * (r * if (major) .84f else .87f),
                            if (major) 3.dp.toPx() else 1.5.dp.toPx(), StrokeCap.Round)
                    }
                    val a = (sweep - 90) * PI / 180
                    drawCircle(Paper, 8.dp.toPx(), center + Offset(cos(a).toFloat(), sin(a).toFloat())*r)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    val state = when {
                        clock.left == 0L -> "本轮完成"
                        clock.running -> clock.mode.label + "中"
                        clock.left < clock.mode.duration -> "已暂停"
                        else -> if (focus) "准备专注" else "放松一下"
                    }
                    Text(state, color = accent, fontSize = 23.sp)
                    Text(String.format(Locale.ROOT, "%02d:%02d", clock.seconds/60, clock.seconds%60),
                        color=Paper, fontSize=85.sp, fontWeight=FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        repeat(4) { i ->
                            Box(Modifier.size(12.dp).clip(CircleShape)
                                .background(if (i < clock.completed % 4) accent else Paper.copy(alpha=.25f)))
                        }
                    }
                }
            }
            Spacer(Modifier.height(21.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                val action = when {
                    clock.running -> "暂停"
                    clock.left == 0L -> if (focus) "开始休息" else "开始专注"
                    clock.left < clock.mode.duration -> "继续"
                    else -> if (focus) "开始专注" else "开始休息"
                }
                Box(Modifier.size(214.dp, 72.dp).clip(CircleShape).background(accent)
                    .clickable { clock = clock.toggle(SystemClock.elapsedRealtime()) },
                    contentAlignment = Alignment.Center) {
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Canvas(Modifier.size(22.dp)) {
                            val w = size.width
                            if (clock.running) {
                                for (x in listOf(.29f*w, .71f*w))
                                    drawLine(Ink, Offset(x,.12f*w), Offset(x,.88f*w), .21f*w, StrokeCap.Round)
                            } else drawPath(Path().apply {
                                moveTo(.18f*w,0f); lineTo(.96f*w,.5f*w); lineTo(.18f*w,w); close()
                            }, Ink)
                        }
                        Spacer(Modifier.width(13.dp))
                        Text(action, color=Ink, fontSize=25.sp, fontWeight=FontWeight.Bold)
                    }
                }
                Box(Modifier.size(116.dp,72.dp).clip(CircleShape).background(Color(0xFF343A59))
                    .clickable { clock = clock.reset() }, contentAlignment = Alignment.Center) {
                    Text("重置", color=Paper, fontSize=23.sp)
                }
            }
        }
    }
}

@Composable
private fun Dusk(focus: Boolean) {
    Canvas(Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val sky = if (focus) listOf(Ink, Color(0xFF494078), Color(0xFFF29280), Peach)
            else listOf(Ink, Color(0xFF22556D), Color(0xFF77BFC1), Mist)
        drawRect(Brush.verticalGradient(sky, endY = h*.86f))
        val random = Random(123)
        repeat(94) {
            val p = Offset(random.nextFloat()*w, random.nextFloat()*h*.55f)
            val r = (.45f+random.nextFloat()*1.15f).dp.toPx()
            drawCircle(Paper.copy(alpha=.58f), r, p)
            if (it % 9 == 0) {
                drawLine(Paper, p-Offset(3*r,0f), p+Offset(3*r,0f), r*.65f)
                drawLine(Paper, p-Offset(0f,4*r), p+Offset(0f,4*r), r*.65f)
            }
        }
        val sun = Offset(.80f*w, .575f*h)
        drawCircle(Brush.radialGradient(listOf(Paper.copy(alpha=.48f), Color.Transparent),
            sun,h*.28f),h*.28f,sun)
        drawCircle(if (focus) Color(0xFFFFE3B9) else Mist, h*.083f,sun)
        val hills = listOf(0xFF805782,0xFF504974,0xFF333761,0xFF202749,0xFF121A37)
        hills.forEachIndexed { i, color ->
            val path = Path()
            path.moveTo(0f,h)
            for (j in 0..220) {
                val x = j/220f
                val y = .595f + i*.085f + .10f*sin(x*5+i*1.32f) +
                    .033f*cos(x*17+i*2.3f) + .007f*sin(x*52+i)
                path.lineTo(x*w, y*h)
            }
            path.lineTo(w,h)
            path.close()
            drawPath(path, Color(color))
        }
    }
}
