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

### When to use DataStore state vs. direct reads
- **Read directly in `provideGlance`** when the data is a live system value always available synchronously (battery level, battery status, system settings). Pass values as parameters to the composable. No `stateDefinition` override needed.
- **Use `PreferencesGlanceStateDefinition`** only for state that cannot be read live — user preferences, widget display settings, data from a network call. Never mix: setting `stateDefinition` and then calling `currentState<Preferences>()` before any state has been written causes "Can't load widget" on first launch.

### State update flow (when DataStore IS needed)
1. Iterate over `GlanceAppWidgetManager(context).getGlanceIds(MyWidget::class.java)` and for each `id`:
   a. `updateAppWidgetState(context, PreferencesGlanceStateDefinition, id) { prefs -> prefs.toMutablePreferences().apply { this[KEY] = value } }` — the lambda receives immutable `Preferences`; call `toMutablePreferences()` before mutating and return the result.
   b. `MyWidget().update(context, id)` — triggers recomposition for that instance. `updateAppWidgetState` does **not** auto-trigger a render.
2. Note: `GlanceAppWidget` does not have an `updateAll` method in Glance 1.1.x — always iterate IDs manually.

### Permissions
Reading battery level and charging state via `ACTION_BATTERY_CHANGED` sticky broadcast requires **no permission**. Android intentionally makes this available to all apps. `BATTERY_STATS` is a privileged system permission needed only for per-app battery usage — do not add it.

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
- Don't skip the `.update(context, id)` call after `updateAppWidgetState` — rendering is not automatic.
- Don't use regular Compose components (`androidx.compose.*`) inside Glance `Content()`.
- Don't reformat files unrelated to the current task.
- Don't create new files without a clear reason tied to the current task.
