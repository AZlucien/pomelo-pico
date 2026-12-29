package studio.pomelo.timer.ui.timer.components

import androidx.compose.foundation.*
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import studio.pomelo.timer.R
import studio.pomelo.timer.domain.model.*
import java.util.Locale

internal val Timer.readout get() = String.format(Locale.ROOT, "%02d:%02d", seconds / 60, seconds % 60)
internal val Timer.status get() = when {
    left == 0L -> "本轮完成"
    running -> if (mode == Mode.FOCUS) "专注中" else "休息中"
    left < mode.duration -> "已暂停"
    else -> if (mode == Mode.FOCUS) "准备专注" else mode.label
}
internal val Face.tint get() = when(this) {
    Face.HONEY -> Color(0xFFFFCF73)
    Face.SUN -> Color(0xFFFFA671)
    Face.PULSE -> Color(0xFF81F5FF)
}
internal val glass = Brush.linearGradient(listOf(Color(0xF13C3A3E), Color(0xF01B1A20)))
internal val rim = Brush.linearGradient(listOf(Color.White.copy(.42f), Color.White.copy(.07f), Color.White.copy(.24f)))
internal val ink = Color(0xFF19171B)
private val umber = Color(0xFF40210C)
private val Timer.fraction get() = left.toFloat() / mode.duration

@Composable
internal fun FaceView(face: Face, clock: Timer, mini: Boolean) {
    when (face) {
        Face.HONEY -> Honey(clock, mini)
        Face.PULSE -> Pulse(clock, mini)
        Face.SUN -> Sunset(clock, mini)
    }
}

@Composable
private fun Honey(clock: Timer, mini: Boolean) {
    val scale = if (mini) .44f else 1f
    Box(Modifier.size((244*scale).dp, (392*scale).dp), contentAlignment = Alignment.Center) {
        Image(painterResource(R.drawable.honey), null, Modifier.fillMaxSize())
        Box(Modifier.offset(6.dp * scale, (-33).dp * scale).size(81.dp * scale),
            contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize().padding(3.dp * scale)) {
                val stroke = Stroke(width = (if (mini) 2.7.dp else 5.dp).toPx(), cap = StrokeCap.Round)
                drawCircle(umber.copy(.16f), style = stroke)
                drawArc(umber, -90f, 360f * clock.fraction, false, style = stroke)
                if (clock.status == "已暂停") {
                    for (i in listOf(-1, 1)) {
                        val x = center.x + size.width * .08f * i
                        drawLine(umber, Offset(x,size.height*.38f), Offset(x,size.height*.62f),
                            size.width*.064f, StrokeCap.Round)
                    }
                } else {
                    // A tiny sprout in the upper bulb, sharing the progress ink.
                    val u = size.width / 100f
                    drawPath(Path().apply {
                        moveTo(50*u,58*u)
                        cubicTo(47*u,38*u,60*u,29*u,75*u,28*u)
                        cubicTo(75*u,45*u,68*u,55*u,50*u,58*u)
                        moveTo(48*u,62*u)
                        cubicTo(34*u,61*u,26*u,54*u,25*u,40*u)
                        cubicTo(39*u,40*u,47*u,47*u,48*u,62*u)
                    }, umber)
                    drawLine(umber, Offset(50*u,55*u),Offset(50*u,71*u),4*u,StrokeCap.Round)
                }
            }
        }
        Column(Modifier.offset(y = (if (mini) 42 else 97).dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(clock.readout, color = umber, fontSize = if (mini) 34.sp else 77.sp,
                fontWeight = FontWeight.Medium, letterSpacing = if (mini) (-1).sp else (-2).sp, maxLines = 1)
            if (!mini) Text(clock.status, color = umber, fontSize = 21.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
internal fun SolarMark(size: Int, p: Float, paused: Boolean = false) {
    Canvas(Modifier.size(size.dp).padding(3.dp)) {
        val w = this.size.width
        val stroke = Stroke(w*.062f, cap = StrokeCap.Round)
        drawCircle(Color.White.copy(.15f), style = stroke)
        drawArc(Face.SUN.tint, -90f, 360f*p, false, style = stroke)
        if (paused) {
            for (v in listOf(.42f,.58f)) drawLine(Face.SUN.tint, Offset(w*v,w*.38f),
                Offset(w*v,w*.62f), w*.07f, StrokeCap.Round)
        } else {
            drawArc(Brush.verticalGradient(listOf(Color(0xFFFFDD91), Color(0xFFFF703C)), w*.2f, w*.55f),
                180f,180f,true, Offset(.21f*w,.24f*w), Size(.58f*w,.58f*w))
            drawLine(Face.SUN.tint, Offset(.25f*w,.63f*w),Offset(.75f*w,.63f*w),w*.048f, StrokeCap.Round)
            drawLine(Face.SUN.tint, Offset(.39f*w,.74f*w),Offset(.61f*w,.74f*w),w*.043f, StrokeCap.Round)
        }
    }
}

@Composable
private fun Sunset(clock: Timer, mini: Boolean) {
    val shape = RoundedCornerShape(if (mini) 42.dp else 86.dp)
    Row(Modifier.size(if (mini) 196.dp else 466.dp, if (mini) 80.dp else 224.dp)
        .clip(shape).background(glass).border(1.dp,rim,shape),
        horizontalArrangement = Arrangement.spacedBy(if (mini) 12.dp else 26.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically) {
        SolarMark(if (mini) 48 else 116, clock.fraction, clock.status == "已暂停")
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(clock.readout, color = Color.White, fontWeight = FontWeight.Medium,
                fontSize = if (mini) 41.sp else 99.sp, letterSpacing = if (mini) (-1).sp else (-3).sp, maxLines = 1)
            if (!mini) Text(clock.status, color = Face.SUN.tint, fontSize = 23.sp)
        }
    }
}

private val glyphs = listOf(
    "0e11111111110e", "040c040404040e", "0e11010204081f", "1e01010e01011e",
    "02060a121f0202", "1f10101e01011e", "0e10101e11110e", "1f010204080808",
    "0e11110e11110e", "0e11110f01010e"
).map { code -> code.chunked(2).map { it.toInt(16) } }

@Composable
internal fun Matrix(time: String, width: Int, fraction: Float) {
    Canvas(Modifier.size(width.dp, (width*.38f).dp)) {
        val u = size.width / 26f
        val xs = listOf(0,6,12,15,21)
        val paint = Color(0xFFBAFAFF)
        time.forEachIndexed { i,c ->
            if (c == ':') {
                for (y in listOf(2,4)) drawCircle(paint,.4f*u,Offset(13f*u,(y+.5f)*u))
            } else glyphs[c.digitToInt()].forEachIndexed { y,bits ->
                for (x in 0..4) if ((bits and (16 shr x)) != 0)
                    drawCircle(paint,.416f*u,Offset((xs[i]+x+.5f)*u,(y+.5f)*u))
            }
        }
        for (i in 0..24) drawRect(if (i < 25*fraction) Color(0xFF43E9FF) else Color(0xFF35434A),
            Offset((i+.65f)*u,9*u),Size(.7f*u,.75f*u))
    }
}

@Composable
private fun Pulse(clock: Timer, mini: Boolean) {
    val shape = RoundedCornerShape(if (mini) 18.dp else 44.dp)
    Column(Modifier.size(if (mini) 192.dp else 456.dp, if (mini) 88.dp else 244.dp)
        .clip(shape).background(Brush.linearGradient(listOf(Color(0xFF272D35),Color(0xFF0B1016))))
        .border(1.dp,rim,shape), horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(if (mini) 1.dp else 18.dp,Alignment.CenterVertically)) {
        Matrix(clock.readout, if (mini) 150 else 354,clock.fraction)
        if (!mini) Text(clock.status, color = Face.PULSE.tint, fontSize = 22.sp)
        else if (clock.status == "已暂停") Text("已暂停", color = Face.PULSE.tint, fontSize = 15.sp)
    }
}
