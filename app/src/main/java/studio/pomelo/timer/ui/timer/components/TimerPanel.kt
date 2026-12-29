package studio.pomelo.timer.ui.timer.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pico.spatial.ui.design.Text
import com.pico.spatial.ui.foundation.hover.spatialHoverEffect
import studio.pomelo.timer.R
import studio.pomelo.timer.domain.model.*
import studio.pomelo.timer.ui.timer.Session
import studio.pomelo.timer.ui.timer.TimerEvent

private enum class Page { TIMER, OPTIONS, HISTORY, CONFIRM }

internal fun Modifier.control(name: String, action: () -> Unit) =
    spatialHoverEffect().clickable(role = Role.Button, onClick = action)
        .semantics { contentDescription = name }

internal fun Modifier.surface(radius: Int): Modifier {
    val shape = RoundedCornerShape(radius.dp)
    return clip(shape).background(glass).border(1.dp, rim, shape)
}

@Composable
internal fun Label(text: String, size: Int = 21, color: Color = Color.White, bold: Boolean = false) {
    Text(text, color = color, fontSize = size.sp,
        fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal, maxLines = 1)
}

@Composable
internal fun Pill(label: String, width: Int, fill: Color? = null, click: () -> Unit) {
    Box(Modifier.size(width.dp, 60.dp).clip(CircleShape).background(fill ?: Color.White.copy(.11f))
        .control(label, click), contentAlignment = Alignment.Center) {
        Label(label, 21, if (fill == null) Color.White else ink, true)
    }
}

@Composable
fun TimerPanel(modifier: Modifier, state: Session, entries: List<Entry>, send: (TimerEvent) -> Unit,
               choose: (Face) -> Unit, sound: () -> Unit, preview: () -> Unit) {
    val clock = state.ui.clock
    val face = state.face
    var page by remember { mutableStateOf(Page.TIMER) }
    var afterConfirm by remember { mutableStateOf<TimerEvent>(TimerEvent.Reset) }
    fun request(event: TimerEvent) {
        if (clock.running || clock.left in 1 until clock.mode.duration) {
            afterConfirm = event
            page = Page.CONFIRM
        } else {
            send(event)
            page = Page.TIMER
        }
    }
    Box(modifier, contentAlignment = Alignment.Center) {
        if (state.ui.compact) {
            Box(Modifier.clip(RoundedCornerShape(18.dp))
                .control("展开番茄钟") { send(TimerEvent.SetCompact(false)) }
                .clearAndSetSemantics { contentDescription = "展开番茄钟"; stateDescription = clock.status + " " + clock.readout }) {
                FaceView(face,clock,true)
            }
        } else when (page) {
            Page.TIMER -> Column(Modifier.fillMaxSize(),horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(19.dp,Alignment.CenterVertically)) {
                Row(Modifier.surface(34).padding(5.dp)) {
                    Mode.entries.forEach { mode ->
                        val current = mode == clock.mode
                        Box(Modifier.size(116.dp,52.dp).clip(CircleShape)
                            .background(Color.White.copy(if (current) .2f else 0f))
                            .semantics { selected = current }
                            .control(mode.label) { if (!current) request(TimerEvent.Select(mode)) },
                            contentAlignment = Alignment.Center) {
                            Label(mode.label,21, if (current) face.tint else Color.White,current)
                        }
                    }
                }
                Box(Modifier.height(392.dp).semantics {
                    stateDescription = clock.status + " " + clock.readout
                }, contentAlignment = Alignment.Center) { FaceView(face, clock, false) }
                Dock(clock, face, { page = Page.OPTIONS }, { send(TimerEvent.Toggle) },
                    { send(TimerEvent.SetCompact(true)) })
            }
            Page.OPTIONS -> Options(state, { choose(it); page = Page.TIMER },
                sound, preview, { page = Page.HISTORY }, { request(TimerEvent.Reset) }, { page = Page.TIMER })
            Page.HISTORY -> History(entries,face.tint) { page = Page.OPTIONS }
            Page.CONFIRM -> Column(Modifier.width(474.dp).surface(44).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(24.dp)) {
                Label(if (clock.left == 0L) "本轮已完成" else "结束本轮" + clock.mode.label + "？", 29, bold = true)
                if (clock.left != 0L) Label(if (clock.mode == Mode.FOCUS) "保留已专注的时长，不计完成次数" else "当前休息进度会重置",20)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Pill("取消",156) { page = Page.TIMER }
                    Pill("确认",156,face.tint) { send(afterConfirm); page = Page.TIMER }
                }
            }
        }
    }
}

@Composable
private fun Dock(clock: Timer, face: Face, settings: () -> Unit, play: () -> Unit, compact: () -> Unit) {
    val label = when {
        clock.running -> "暂停"
        clock.left in 1 until clock.mode.duration -> "继续"
        clock.left == 0L && clock.mode == Mode.FOCUS -> if (clock.completed % 4 == 0) "开始长休息" else "开始短休息"
        clock.left == 0L || clock.mode == Mode.FOCUS -> "开始专注"
        else -> "开始休息"
    }
    Row(Modifier.surface(42).padding(9.dp), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(62.dp).clip(CircleShape).control("设置", settings), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(32.dp)) {
                for (i in -1..1) drawCircle(Color.White,3.dp.toPx(),center+Offset(size.width*.36f*i,0f))
            }
        }
        Pill(label,176,face.tint,play)
        Box(Modifier.size(62.dp).clip(CircleShape).control("收起为小表盘",compact), contentAlignment = Alignment.Center) {
            Canvas(Modifier.size(30.dp)) {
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

@Composable
internal fun Header(title: String, back: () -> Unit) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically) {
        Label(title,30,bold = true)
        Pill("返回",96,click = back)
    }
}

@Composable
private fun Options(state: Session, choose: (Face) -> Unit, toggle: () -> Unit,
                    preview: () -> Unit, stats: () -> Unit, reset: () -> Unit, back: () -> Unit) {
    Column(Modifier.fillMaxSize().surface(52).padding(30.dp),
        verticalArrangement = Arrangement.SpaceBetween) {
        Header("设置",back)
        Label("表盘",21,Color.White.copy(.76f))
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            Face.entries.forEach { face ->
                val active = face == state.face
                val shape = RoundedCornerShape(24.dp)
                Column(Modifier.size(148.dp,155.dp).clip(shape)
                    .background(if (active) face.tint.copy(.14f) else Color.White.copy(.06f))
                    .border(2.dp, if (active) face.tint else Color.Transparent,shape)
                    .semantics { selected = active }
                    .control(face.title) { choose(face) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    Box(Modifier.height(98.dp),contentAlignment = Alignment.Center) {
                        when (face) {
                            Face.SUN -> SolarMark(65,.78f)
                            Face.HONEY -> Image(painterResource(R.drawable.honey),null,Modifier.height(93.dp))
                            Face.PULSE -> Matrix("19:38",112,.78f)
                        }
                    }
                    Label(face.title,21,if (active) face.tint else Color.White,active)
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Label("结束提示音",23,bold = true)
                Label("专注和休息结束时播放",17,Color.White.copy(.74f))
            }
            Pill("试听",93,click = preview)
            Box(Modifier.size(92.dp,60.dp).clip(CircleShape)
                .control(if (state.sound) "关闭提示音" else "开启提示音",toggle)
                .semantics { stateDescription = if (state.sound) "已开启" else "已关闭" },
                contentAlignment = Alignment.Center) {
                Box(Modifier.size(78.dp,44.dp).clip(CircleShape)
                    .background(if (state.sound) state.face.tint else Color.White.copy(.25f)).padding(4.dp),
                    contentAlignment = if (state.sound) Alignment.CenterEnd else Alignment.CenterStart) {
                    Box(Modifier.size(36.dp).background(if (state.sound) ink else Color.White,CircleShape))
                }
            }
        }
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            Pill("专注记录",228,state.face.tint,stats)
            Pill("重置",222,click = reset)
        }
    }
}
