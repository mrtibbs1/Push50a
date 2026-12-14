# Push 50

A 10–15 minute daily bodyweight + dumbbell program built to get you to 50 push-ups,
with a frosted-glass UI, workout log and progress tracking.

## Build
**Android Studio:** File → Open → this folder → let Gradle sync → Run ▶ on your phone.

**GitHub Actions:** push this folder to a repo. The included workflow
(`.github/workflows/build.yml`) builds a debug APK — download it from the run's
"Artifacts" section and install it on your phone.

## The program
- **Rotation:** Push (chest/shoulders/triceps) → Legs (quads/glutes/calves) → Pull (back/biceps/shoulders).
  Each exercise swaps for a new variation every time that day comes back around.
- **Core every day** (planks, dead bugs, leg raises, side planks, etc.).
- **Format:** 1-min warm-up → 5 exercises × 3 rounds (30s work / 15s rest) → push-up finisher.
  Turn off "Full session" for 2 rounds (~10 min).
- **Push-up progression:** max test on day one and every 6 workouts. Daily sets run at ~50% of
  your last max and add a rep every 2 sessions (capped at 80%).
- **Dumbbells:** toggle on/off — bodyweight alternatives are swapped in automatically.

Data is stored privately on the phone (`push50.json` in app storage).

## Steps (Health Connect)
The Today tab shows today's steps against your daily goal plus a 7-day chart; Progress shows
weekly totals. Steps come from Health Connect, which collects data from Google Fit, Fitbit,
Samsung Health and the phone's own step counter. Tap "Connect Health Connect" and allow
"Steps". Read-only — nothing is written or uploaded. On Android 13 and older, Health Connect
is a Play Store app; on Android 14+ it's built into Settings.
