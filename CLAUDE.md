# Voltly — Claude Rules

## Project
Android app (minSdk 33, targetSdk 36) built with Jetpack Compose + Material 3.
Primary feature: a home screen AppWidget showing live battery status, built with Glance.

Package: `site.infinitumlabz.voltly`

---

## Build Rules
- Run `./gradlew assembleDebug` after every logical change (file edit, dependency add, manifest change).
- A clean build is the definition of "done" for any step. Never report a step complete until it builds.

---

## Coding Conventions
- **Kotlin idioms**: use data classes, extension functions, `let`/`run`/`apply`/`also` where they improve clarity. Avoid Java-style verbosity.
- **Compose**: stateless composables, state hoisted to the caller. Stable, immutable parameters only.
- **No unused code**: no dead functions, unreachable branches, commented-out code, or placeholder TODOs.
- **No comments** unless the WHY is non-obvious (a hidden constraint, a workaround, a subtle invariant).

---

## Dependencies
- **Only AndroidX / Google first-party libraries.** No third-party dependencies without explicit user approval.
- **No version bumps** in `libs.versions.toml` or `build.gradle.kts` unless asked.
- **No new Gradle modules.** Keep the project single-module.

---

## Glance Widget Architecture

Voltly has **multiple distinct widget styles** (e.g. minimal, circular, detailed). Each style is a separate `GlanceAppWidget` the user can pick from the widget picker, and each adapts to different home screen cell sizes via `SizeMode.Responsive`.

### Layer responsibilities
```
widget/shared/
  BatteryDataReader.kt    — reads BatteryManager/PowerManager; shared by all receivers
  BatteryStateKeys.kt     — DataStore Preferences keys shared across all widgets

widget/<style>/
  <Style>Widget.kt        — GlanceAppWidget: UI only, reads state, no system calls
  <Style>WidgetReceiver.kt — GlanceAppWidgetReceiver: calls BatteryDataReader, writes state, calls updateAll()
```

The widget composable must never read from `BatteryManager`, `Context`, or any system service directly. All data flows through `PreferencesGlanceStateDefinition`.

### State update flow (always follow this order)
1. In the receiver, call `BatteryDataReader.read(context)` to get battery data.
2. Call `updateAppWidgetState(context, glanceId) { prefs -> ... }` to persist.
3. Call `<Style>Widget().updateAll(context)` — use `updateAll()`, not `update()`, to refresh every placed instance of that widget style.
   `updateAppWidgetState` does **not** auto-trigger a render — the `.updateAll()` call is mandatory.

### Per-widget file convention
Each widget style requires exactly these files:
- `widget/<style>/<Style>Widget.kt` — `GlanceAppWidget` subclass
- `widget/<style>/<Style>WidgetReceiver.kt` — `GlanceAppWidgetReceiver` subclass
- `res/xml/<style>_widget_info.xml` — AppWidget metadata
- Entry in `AndroidManifest.xml` registering the receiver

### Glance composable rules
- Use `GlanceModifier`, not `Modifier`.
- Use Glance imports: `androidx.glance.text.Text`, `androidx.glance.layout.*`, `androidx.glance.Image`, etc. Never use regular Compose equivalents inside a Glance `Content()`.
- No `MaterialTheme` — Glance has no theme system. Use explicit colors/sizes.
- No animations, custom fonts, or `remember {}` for mutable state.
- Resource strings: use `LocalContext.current.getString(R.string.foo)`, not `stringResource()`.

### SizeMode
- All widgets use `SizeMode.Responsive` with explicit breakpoint sizes defined as companion object constants.
- Use `LocalSize.current` inside `Content()` to branch layouts by available space.

### Actions
- User taps → `actionRunCallback<MyAction>()`.
- `ActionCallback.onAction()` is a `suspend` function; do async work there directly for short tasks, or enqueue WorkManager for anything long-running.
- `actionStartActivity<MainActivity>()` for deep links into the app.

### Package structure
```
widget/
  shared/
    BatteryDataReader.kt        # reads BatteryManager + PowerManager
    BatteryStateKeys.kt         # shared DataStore Preferences keys
  <style>/
    <Style>Widget.kt            # GlanceAppWidget — UI only
    <Style>WidgetReceiver.kt    # GlanceAppWidgetReceiver — lifecycle + state writes
res/xml/
  <style>_widget_info.xml       # one per widget style
```

---

## What NOT to Do
- Don't read system services (BatteryManager, PowerManager) inside Glance composables.
- Don't skip the `.updateAll()` call after `updateAppWidgetState`.
- Don't use regular Compose components (`androidx.compose.*`) inside Glance `Content()`.
- Don't reformat files unrelated to the current task.
- Don't create new files without a clear reason tied to the current task.
