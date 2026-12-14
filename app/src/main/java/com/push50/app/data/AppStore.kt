package com.push50.app.data

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class WorkoutLog(
    val timestamp: Long,
    val day: DayType,
    val seconds: Int,
    val pushUps: Int,
    val exercises: List<String>,
    val testResult: Int?,
)

class PushUpTestLog(val timestamp: Long, val reps: Int)

fun Long.toLocalDate(): LocalDate = Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

/** All app data, stored as one JSON file in private app storage. */
class AppStore(context: Context) {
    private val file = File(context.filesDir, "push50.json")

    val workouts = mutableStateListOf<WorkoutLog>()
    val tests = mutableStateListOf<PushUpTestLog>()

    private val _dumbbells = mutableStateOf(true)
    private val _long = mutableStateOf(true)
    private val _sound = mutableStateOf(true)
    private val _stepGoal = mutableStateOf(8000)

    var useDumbbells: Boolean
        get() = _dumbbells.value
        set(v) { _dumbbells.value = v; save() }
    var longSession: Boolean
        get() = _long.value
        set(v) { _long.value = v; save() }
    var sound: Boolean
        get() = _sound.value
        set(v) { _sound.value = v; save() }
    var stepGoal: Int
        get() = _stepGoal.value
        set(v) { _stepGoal.value = v.coerceIn(1000, 30000); save() }

    init { load() }

    val sessionIndex: Int get() = workouts.size
    val latestMax: Int get() = tests.maxByOrNull { it.timestamp }?.reps ?: 0
    val bestMax: Int get() = tests.maxOfOrNull { it.reps } ?: 0
    val sessionsSinceTest: Int
        get() {
            val last = tests.maxOfOrNull { it.timestamp } ?: return workouts.size
            return workouts.count { it.timestamp > last }
        }
    /** Test on day one, then once every 6 workouts. */
    val testDue: Boolean get() = tests.isEmpty() || sessionsSinceTest >= 6
    val totalPushUps: Int get() = workouts.sumOf { it.pushUps }
    val totalMinutes: Int get() = workouts.sumOf { it.seconds } / 60

    fun workoutDays(): Set<LocalDate> = workouts.map { it.timestamp.toLocalDate() }.toSet()

    fun currentStreak(): Int {
        val days = workoutDays()
        var d = LocalDate.now()
        if (d !in days) d = d.minusDays(1)
        var n = 0
        while (d in days) { n++; d = d.minusDays(1) }
        return n
    }

    fun bestStreak(): Int {
        val days = workoutDays().sorted()
        var best = 0; var run = 0; var prev: LocalDate? = null
        for (d in days) {
            run = if (prev != null && prev.plusDays(1) == d) run + 1 else 1
            best = maxOf(best, run); prev = d
        }
        return best
    }

    fun lastSevenDays(): Int {
        val cutoff = LocalDate.now().minusDays(6)
        return workoutDays().count { !it.isBefore(cutoff) }
    }

    fun addWorkout(log: WorkoutLog) {
        workouts.add(log)
        log.testResult?.let { tests.add(PushUpTestLog(log.timestamp, it)) }
        save()
    }

    fun deleteWorkout(log: WorkoutLog) {
        workouts.remove(log)
        tests.removeAll { it.timestamp == log.timestamp }
        save()
    }

    private fun load() {
        if (!file.exists()) return
        runCatching {
            val o = JSONObject(file.readText())
            _dumbbells.value = o.optBoolean("useDumbbells", true)
            _long.value = o.optBoolean("longSession", true)
            _sound.value = o.optBoolean("sound", true)
            _stepGoal.value = o.optInt("stepGoal", 8000)
            val ws = o.optJSONArray("workouts") ?: JSONArray()
            for (i in 0 until ws.length()) {
                val w = ws.getJSONObject(i)
                val ex = w.optJSONArray("exercises") ?: JSONArray()
                workouts += WorkoutLog(
                    timestamp = w.getLong("t"),
                    day = runCatching { DayType.valueOf(w.getString("day")) }.getOrDefault(DayType.PUSH),
                    seconds = w.optInt("sec"),
                    pushUps = w.optInt("pu"),
                    exercises = List(ex.length()) { ex.getString(it) },
                    testResult = if (w.has("test")) w.getInt("test") else null,
                )
            }
            val ts = o.optJSONArray("tests") ?: JSONArray()
            for (i in 0 until ts.length()) {
                val t = ts.getJSONObject(i)
                tests += PushUpTestLog(t.getLong("t"), t.getInt("reps"))
            }
        }
    }

    private fun save() {
        val o = JSONObject()
        o.put("useDumbbells", _dumbbells.value)
        o.put("longSession", _long.value)
        o.put("sound", _sound.value)
        o.put("stepGoal", _stepGoal.value)
        o.put("workouts", JSONArray().apply {
            workouts.forEach { w ->
                put(JSONObject().apply {
                    put("t", w.timestamp); put("day", w.day.name); put("sec", w.seconds); put("pu", w.pushUps)
                    put("exercises", JSONArray(w.exercises))
                    w.testResult?.let { put("test", it) }
                })
            }
        })
        o.put("tests", JSONArray().apply {
            tests.forEach { t -> put(JSONObject().apply { put("t", t.timestamp); put("reps", t.reps) }) }
        })
        val tmp = File(file.parentFile, "push50.json.tmp")
        tmp.writeText(o.toString())
        if (!tmp.renameTo(file)) { file.writeText(o.toString()); tmp.delete() }
    }
}
