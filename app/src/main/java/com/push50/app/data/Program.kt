package com.push50.app.data

import kotlin.math.max
import kotlin.math.roundToInt

data class Exercise(
    val name: String,
    val cue: String,
    val muscles: String,
    val dumbbells: Boolean = false,
)

enum class DayType(val title: String, val focus: String) {
    PUSH("Push Day", "Chest · Shoulders · Triceps · Core"),
    LEGS("Leg Day", "Quads · Glutes · Calves · Core"),
    PULL("Pull Day", "Back · Biceps · Shoulders · Core"),
}

enum class Kind { WARMUP, WORK, REST }

sealed interface Step {
    data class Timed(
        val title: String,
        val cue: String,
        val muscles: String,
        val seconds: Int,
        val kind: Kind,
        val round: Int = 0,
        val totalRounds: Int = 0,
    ) : Step

    data class PushUpSet(val set: Int, val totalSets: Int, val target: Int) : Step
    data class PushUpTest(val previousMax: Int) : Step
}

data class SessionPlan(
    val day: DayType,
    val exercises: List<Exercise>,
    val steps: List<Step>,
    val estimatedSeconds: Int,
    val includesTest: Boolean,
    val pushUpTarget: Int,
    val pushUpSets: Int,
)

object Program {
    const val GOAL = 50
    private const val WORK = 30
    private const val REST = 15
    private const val WARM = 15
    private const val SET_REST = 40

    // Each day has 5 slots; each slot rotates through its variations every time that day comes around.
    private val slots: Map<DayType, List<List<Exercise>>> = mapOf(
        DayType.PUSH to listOf(
            listOf(
                Exercise("Push-ups", "Straight line head to heels. Chest to a fist above the floor. Drop to knees if form breaks.", "Chest · Triceps"),
                Exercise("Dumbbell floor press", "Lie on your back, elbows at 45°. Press up, lower until elbows touch the floor.", "Chest · Triceps", true),
                Exercise("Wide push-ups", "Hands wider than shoulders. Slow on the way down.", "Chest · Shoulders"),
            ),
            listOf(
                Exercise("Pike push-ups", "Hips high in an upside-down V. Lower the top of your head toward the floor.", "Shoulders · Triceps"),
                Exercise("Dumbbell shoulder press", "Stand tall, ribs down. Press straight overhead without arching your back.", "Shoulders", true),
                Exercise("Plank to down-dog", "From a high plank, push hips up and back, then return. Keep arms locked.", "Shoulders · Core"),
                Exercise("Dumbbell Arnold press", "Start palms facing you, rotate out as you press overhead.", "Shoulders", true),
            ),
            listOf(
                Exercise("Chair dips", "Hands on a sturdy chair, elbows point straight back. Lower to 90°.", "Triceps · Chest"),
                Exercise("Overhead triceps extension", "One dumbbell in both hands overhead. Lower behind your head, elbows in.", "Triceps", true),
                Exercise("Diamond push-ups", "Hands together under your chest. Knees down is fine.", "Triceps · Chest"),
                Exercise("Dumbbell skull crushers", "Lie on the floor, lower dumbbells beside your head, extend.", "Triceps", true),
            ),
            listOf(
                Exercise("Plank", "Forearms down, squeeze glutes, pull belly button in. Breathe.", "Core"),
                Exercise("Dead bug", "Low back pressed into the floor. Extend opposite arm and leg slowly.", "Core"),
                Exercise("Hollow body hold", "Lower back glued down, arms and legs reaching long. Bend knees to scale.", "Core"),
            ),
            listOf(
                Exercise("Mountain climbers", "High plank, drive knees to chest quickly. Hips level.", "Core · Cardio"),
                Exercise("Plank shoulder taps", "Feet wide, tap opposite shoulder without rocking hips.", "Core · Shoulders"),
                Exercise("Flutter kicks", "Low back down, small fast kicks a few inches off the floor.", "Lower abs"),
            ),
        ),
        DayType.LEGS to listOf(
            listOf(
                Exercise("Bodyweight squats", "Feet shoulder width, sit back and down, knees track over toes.", "Quads · Glutes"),
                Exercise("Goblet squats", "Hold a dumbbell at your chest. Elbows inside knees at the bottom.", "Quads · Glutes", true),
                Exercise("Pause squats", "Hold the bottom for 2 seconds each rep.", "Quads · Glutes"),
                Exercise("Dumbbell sumo squats", "Wide stance, toes out, dumbbell hanging between legs.", "Glutes · Inner thighs", true),
            ),
            listOf(
                Exercise("Reverse lunges", "Step back, both knees to 90°. Alternate legs.", "Quads · Glutes"),
                Exercise("Dumbbell split squats", "Staggered stance, drop straight down. Switch legs halfway.", "Quads · Glutes", true),
                Exercise("Lateral lunges", "Step wide, sit into one hip, other leg straight. Alternate.", "Quads · Glutes · Adductors"),
                Exercise("Dumbbell walking lunges", "Long steps, torso tall, dumbbells at your sides.", "Quads · Glutes", true),
            ),
            listOf(
                Exercise("Glute bridges", "Drive through heels, squeeze glutes hard at the top for 1 second.", "Glutes · Hamstrings"),
                Exercise("Dumbbell Romanian deadlift", "Soft knees, push hips back, dumbbells slide down your thighs. Flat back.", "Hamstrings · Glutes · Low back", true),
                Exercise("Single-leg glute bridges", "One foot planted, other leg up. Switch halfway.", "Glutes"),
                Exercise("Dumbbell hip thrusts", "Shoulders on a couch, dumbbell on hips. Drive up and squeeze.", "Glutes", true),
            ),
            listOf(
                Exercise("Calf raises", "On a step edge if you have one. Full stretch down, pause at the top.", "Calves"),
                Exercise("Dumbbell calf raises", "Dumbbells at your sides, slow down, quick up.", "Calves", true),
                Exercise("Single-leg calf raises", "Hold a wall for balance. Switch halfway.", "Calves"),
                Exercise("Pogo hops", "Small quick bounces on the balls of your feet.", "Calves · Cardio"),
            ),
            listOf(
                Exercise("Reverse crunches", "Curl hips off the floor toward your chest. Lower slowly.", "Lower abs"),
                Exercise("Russian twists", "Lean back, chest up, rotate side to side. Hold a dumbbell to progress.", "Obliques"),
                Exercise("Side plank", "Hips high, straight line. Switch sides halfway.", "Obliques"),
                Exercise("Lying leg raises", "Hands under hips, low back down, lower legs slowly.", "Lower abs"),
            ),
        ),
        DayType.PULL to listOf(
            listOf(
                Exercise("Dumbbell bent-over rows", "Hinge forward, flat back. Pull elbows to your hips.", "Back · Biceps", true),
                Exercise("Superman pulls", "Lie face down, lift chest and arms, pull elbows back to ribs.", "Upper back · Low back"),
                Exercise("Single-arm dumbbell row", "Hand on a chair, row to your hip. Switch halfway.", "Back · Biceps", true),
                Exercise("Reverse snow angels", "Face down, arms hovering, sweep from overhead to hips.", "Upper back · Rear shoulders"),
            ),
            listOf(
                Exercise("Dumbbell curls", "Elbows pinned to your sides. No swinging.", "Biceps", true),
                Exercise("Towel curls", "Stand on a towel, grip both ends and curl hard against your foot.", "Biceps"),
                Exercise("Hammer curls", "Palms facing each other, slow lower.", "Biceps · Forearms", true),
            ),
            listOf(
                Exercise("Dumbbell reverse flys", "Hinge forward, slight elbow bend, open arms wide. Squeeze shoulder blades.", "Rear shoulders · Upper back", true),
                Exercise("Prone Y-T raises", "Face down, thumbs up. Lift arms into a Y, then a T.", "Upper back · Shoulders"),
            ),
            listOf(
                Exercise("Dumbbell lateral raises", "Light weight, raise to shoulder height, lead with elbows.", "Shoulders", true),
                Exercise("Bear crawl", "Knees an inch off the floor, crawl forward and back.", "Shoulders · Core"),
                Exercise("Dumbbell front raises", "Raise to eye level, control the way down.", "Front shoulders", true),
                Exercise("Inchworms", "Walk hands out to a plank, walk back, stand.", "Shoulders · Hamstrings · Core"),
            ),
            listOf(
                Exercise("Bird dogs", "Opposite arm and leg reach long, hips stay square. Alternate.", "Core · Low back"),
                Exercise("Bicycle crunches", "Elbow to opposite knee, slow and controlled.", "Obliques · Abs"),
                Exercise("Plank", "Forearms down, squeeze glutes, pull belly button in. Breathe.", "Core"),
                Exercise("Heel taps", "Lie on your back, knees bent, reach side to side to tap heels.", "Obliques"),
            ),
        ),
    )

    private val warmup = listOf(
        Exercise("Jumping jacks", "Easy pace, get the blood moving.", "Full body"),
        Exercise("Arm circles", "Big circles forward, then backward.", "Shoulders"),
        Exercise("Leg swings", "Hold a wall, swing each leg front to back.", "Hips"),
        Exercise("Incline push-ups", "Hands on a counter. Easy reps to warm up the chest.", "Chest"),
    )

    fun dayFor(sessionIndex: Int) = DayType.entries[sessionIndex % DayType.entries.size]

    fun exercisesFor(sessionIndex: Int, useDumbbells: Boolean): List<Exercise> {
        val day = dayFor(sessionIndex)
        val variant = sessionIndex / DayType.entries.size
        return slots.getValue(day).map { pool ->
            val choices = if (useDumbbells) pool else pool.filter { !it.dumbbells }.ifEmpty { pool }
            choices[variant % choices.size]
        }
    }

    /** Daily push-up sets ride at ~50% of your last max and creep up 1 rep every 2 sessions until the next test. */
    fun pushUpTarget(latestMax: Int, sessionsSinceTest: Int): Int {
        if (latestMax <= 0) return 3
        val base = (latestMax * 0.5f).roundToInt() + sessionsSinceTest / 2
        val cap = max(1, (latestMax * 0.8f).roundToInt())
        return base.coerceIn(1, cap)
    }

    fun build(store: AppStore): SessionPlan {
        val idx = store.sessionIndex
        val day = dayFor(idx)
        val exercises = exercisesFor(idx, store.useDumbbells)
        val rounds = if (store.longSession) 3 else 2
        val pushSets = if (store.longSession) 3 else 2
        val test = store.testDue
        val target = pushUpTarget(store.latestMax, store.sessionsSinceTest)

        val steps = mutableListOf<Step>()
        warmup.forEach { steps += Step.Timed(it.name, it.cue, it.muscles, WARM, Kind.WARMUP) }
        for (r in 1..rounds) {
            exercises.forEachIndexed { i, ex ->
                steps += Step.Timed(ex.name, ex.cue, ex.muscles, WORK, Kind.WORK, r, rounds)
                val last = r == rounds && i == exercises.lastIndex
                steps += if (last) {
                    Step.Timed("Get ready", "Push-up finisher is next. Shake out your arms.", "", 30, Kind.REST)
                } else {
                    Step.Timed("Rest", "Breathe. Sip water.", "", REST, Kind.REST, r, rounds)
                }
            }
        }
        if (test) {
            steps += Step.PushUpTest(store.latestMax)
        } else {
            for (s in 1..pushSets) {
                steps += Step.PushUpSet(s, pushSets, target)
                if (s < pushSets) steps += Step.Timed("Rest", "Shake out your arms.", "", SET_REST, Kind.REST)
            }
        }

        val est = steps.sumOf {
            when (it) {
                is Step.Timed -> it.seconds
                is Step.PushUpSet -> 40
                is Step.PushUpTest -> 90
            }
        }
        return SessionPlan(day, exercises, steps, est, test, target, pushSets)
    }
}
