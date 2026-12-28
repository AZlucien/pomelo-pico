package studio.pomelo.timer.domain.model

enum class Mode(val label: String, val minutes: Int) {
    FOCUS("专注", 25), SHORT("短休息", 5), LONG("长休息", 15);
    val duration get() = minutes * 60_000L
}

// The caller supplies monotonic elapsed time. Frame delays never accumulate.
data class Timer(
    val mode: Mode = Mode.FOCUS,
    val left: Long = mode.duration,
    val deadline: Long? = null,
    val completed: Int = 0
) {
    val seconds get() = (left + 999) / 1000
    val running get() = deadline != null

    fun tick(now: Long): Timer {
        val end = deadline ?: return this
        if (now < end) return copy(left = end - now)
        return copy(left = 0, deadline = null,
            completed = completed + if (mode == Mode.FOCUS) 1 else 0)
    }
    fun reset(to: Mode = mode) = Timer(to, completed = completed)
    fun toggle(now: Long): Timer {
        if (running) return tick(now).copy(deadline = null)
        val next = if (left > 0) this else reset(when {
            mode != Mode.FOCUS -> Mode.FOCUS
            completed % 4 == 0 -> Mode.LONG
            else -> Mode.SHORT
        })
        return next.copy(deadline = now + next.left)
    }
}
