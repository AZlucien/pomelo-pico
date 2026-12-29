package studio.pomelo.timer.ui.timer.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import studio.pomelo.timer.domain.model.Entry
import studio.pomelo.timer.domain.model.historyWeek
import java.time.*
import java.time.format.DateTimeFormatter

private fun duration(ms: Long) = when {
    ms >= 3600000 -> (ms / 3600000).toString() + " 小时 " + ms / 60000 % 60 + " 分"
    ms >= 60000 -> (ms / 60000).toString() + " 分 " + ms / 1000 % 60 + " 秒"
    else -> (ms / 1000).toString() + " 秒"
}

@Composable
internal fun History(entries: List<Entry>, tint: Color, back: () -> Unit) {
    val today = LocalDate.now()
    val zone = ZoneId.systemDefault()
    val week = remember(entries,today,zone) { historyWeek(entries,today,zone) }
    var day by remember { mutableIntStateOf(6) }
    var page by remember(day,entries) { mutableIntStateOf(0) }
    val selected = week[day]
    val max = week.maxOf { it.duration }.coerceAtLeast(1)
    val fmt = DateTimeFormatter.ofPattern("HH:mm").withZone(zone)
    val pale = Color.White.copy(.75f)
    Column(Modifier.fillMaxSize().surface(52).padding(30.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Header("专注记录",back)
        Label(if (day == 6) "今天" else selected.date.toString(),19,pale)
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            Label(duration(selected.duration),29,tint,true)
            Label("完成 " + selected.count + " 轮",26)
        }
        Label("近七天  ·  " + duration(week.sumOf { it.duration }),19,pale)
        Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEachIndexed { i,d ->
                val label = if (i == 6) "今天" else d.date.monthValue.toString()+"/"+d.date.dayOfMonth
                Column(Modifier.size(64.dp,125.dp).clip(RoundedCornerShape(12.dp))
                    .control(label) { day = i }, horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom) {
                    Box(Modifier.size(28.dp,(5f + 76f*d.duration/max).dp)
                        .background(if (i==day) tint else Color.White.copy(.38f),RoundedCornerShape(7.dp)))
                    Spacer(Modifier.height(9.dp))
                    Label(label,17,if (i==day) tint else Color.White)
                }
            }
        }
        Row(Modifier.fillMaxWidth().height(60.dp),verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Label("当日明细",22,bold = true)
            if (page > 0) Pill("上一页",112) { page-- }
            if ((page+1)*3 < selected.entries.size) Pill("下一页",112) { page++ }
        }
        if (selected.entries.isEmpty()) Label("这一天还没有已结束的专注",20,pale)
        selected.entries.drop(page*3).take(3).forEach { item ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.SpaceBetween) {
                val a = Instant.ofEpochMilli(item.start)
                val start = if (a.atZone(zone).toLocalDate() < selected.date) "前日" else fmt.format(a)
                val end = if (item.continues) "次日" else fmt.format(Instant.ofEpochMilli(item.end))
                Label(start+" – "+end,19)
                Label(duration(item.millis),19)
                Label(if (item.done) "已完成" else if (item.continues) "跨日" else "中途结束",19,tint)
            }
        }
    }
}
