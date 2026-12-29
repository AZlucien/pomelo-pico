package studio.pomelo.timer.data

import android.content.Context
import android.provider.Settings
import org.json.JSONArray
import org.json.JSONObject
import studio.pomelo.timer.domain.model.*
import studio.pomelo.timer.ui.timer.Session
import studio.pomelo.timer.ui.timer.TimerUiState
import java.util.UUID

class LocalJournal(context: Context) {
    private val prefs = context.getSharedPreferences("pomelo_private", Context.MODE_PRIVATE)
    private val boot = Settings.Global.getInt(context.contentResolver, Settings.Global.BOOT_COUNT, -1)

    private fun encode(spans: List<Span>) = JSONArray().apply {
        for (span in spans) put(JSONArray().put(span.from).put(span.until))
    }
    private fun JSONObject.spans(): List<Span> {
        val data = getJSONArray("intervals")
        return List(data.length()) { index ->
            val pair = data.getJSONArray(index)
            Span(pair.getLong(0), pair.getLong(1))
        }
    }

    fun entries(): List<Entry> = prefs.all.mapNotNull { (k, v) ->
        if (!k.startsWith("record.")) null else runCatching {
            val obj = JSONObject(v as String)
            Entry(obj.spans(), obj.getLong("end"), obj.getBoolean("done"))
        }.getOrNull()?.takeIf { it.spans.isNotEmpty() }
    }

    fun read(): Session = runCatching {
        val value = JSONObject(prefs.getString("session", null) ?: return Session())
        val valid = boot >= 0 && boot == value.getInt("boot")
        val remaining = value.getLong("left")
        val deadline = value.optLong("deadline", -1).takeIf { valid && it >= 0 }
        val clock = Timer(Mode.valueOf(value.getString("mode")), remaining, deadline, value.getInt("count"))
        var spans = value.spans()
        val start = value.optLong("start", -1).takeIf { it >= 0 }
        val initial = value.getLong("initial")
        // A different boot invalidates elapsedRealtime. Resume paused at the last saved point.
        if (!valid && start != null && clock.mode == Mode.FOCUS && initial > remaining)
            spans = spans + Span(start, start + initial - remaining)
        Session(TimerUiState(clock, value.getBoolean("compact")),
            Face.valueOf(value.getString("face")), value.getBoolean("sound"),
            spans, if (valid) start else null, if (valid) initial else 0)
    }.getOrDefault(Session())

    // Store the new clock and its completed row in the same private preference edit.
    fun save(state: Session, entry: Entry? = null) {
        val t = state.ui.clock
        val data = JSONObject().put("mode", t.mode.name).put("left", t.left)
            .put("deadline", t.deadline ?: -1L).put("count", t.completed).put("boot", boot)
            .put("compact", state.ui.compact).put("face", state.face.name).put("sound", state.sound)
            .put("start", state.started ?: -1L).put("initial", state.initialLeft)
            .put("intervals", encode(state.spans))
        val edit = prefs.edit().putString("session", data.toString())
        if (entry != null) {
            val row = JSONObject().put("intervals", encode(entry.spans))
                .put("end", entry.ended).put("done", entry.done)
            edit.putString("record." + UUID.randomUUID(), row.toString())
        }
        edit.apply()
    }
}
