# AI Studio prompt pack for WidgetForge

## Get this code into AI Studio
AI Studio Build imports existing projects from GitHub. Push this folder to a repository (private is sensible, it contains `google-services.json`), then in Build mode choose **+ (Add files) → Import from GitHub**. Do this before prompting, or AI Studio will keep working on the old code.

Send one prompt at a time, build after each, and commit when it works.

---

## Prompt 0: project context (send first)
```
You are continuing an existing native Android app, WidgetForge (Kotlin, Jetpack Compose, Room,
Firebase AI Logic). Read the code before changing anything.

Architecture:
- model/WidgetSpec.kt: enums (layout, size, surface, font, data binding) and the WidgetSpec data class.
- model/WidgetSpecCodec.kt: JSON encode/decode. Every new WidgetSpec field goes in both.
- model/WidgetTemplates.kt (10 originals) and model/PremiumCatalog.kt (153 presets).
- widget/WidgetBitmapRenderer.kt and widget/PremiumLayouts.kt: the ONLY renderer. Home screen
  widgets and in-app previews both use it. Never add a second Compose copy of a layout.
- telemetry/DeviceTelemetryProvider.kt: resolves each data binding.
- media/: Now Playing through NotificationListenerService + MediaSession.
- widget/WidgetProviders.kt and WidgetTicker.kt: RemoteViews, clicks, sizing, refresh.

Rules:
- Do not modify signingConfigs or remove dependencies.
- Keep existing enum ids and JSON keys so saved widgets still load.
- Never show invented data on a home screen widget. If data is unavailable, say so on the widget.
- Never read notification content; notification access is only for media sessions.
- RemoteViews supports only its whitelisted view classes (no plain <View>).
- The touch zones in widget_forge_host.xml must stay aligned with PremiumLayouts.controls().
- All artwork and designs must be original.
- After each task, build, fix every error, and list the files you changed.
Reply with a short summary of the architecture. Do not change code yet.
```

## Prompt 1: first build and test
```
Build the app. The Compose and ViewModel changes in the last update have not been compiled yet,
so fix any errors with the smallest possible edits. Then add unit tests that check: preset ids are
unique, every preset survives WidgetSpecCodec encode/decode, and every layout renders at every
size without throwing (Robolectric). Run them and report the results.
```

## Prompt 2: fix what the phone shows
```
I tested on <phone model, Android version, launcher>. Fix these issues, one at a time, without
redesigning anything else:
1. <what I did> -> <what happened> -> <what I expected>
(attach screenshots)
```
Check on a real phone: add each of the four widget sizes; pin from the app and confirm the pinned design is the one you chose; resize; grant notification access and try previous/play/next with two music apps; leave the screen off for ten minutes and confirm clocks catch up; reboot.

## Prompt 3: album-art colours
```
Add an opt-in WidgetSpec flag "artColors". When on and artwork exists, derive the accent and
background from the album art with androidx.palette, keeping text contrast at least 4.5:1.
Add a toggle in the Visual editor for now_playing_* layouts and enable it on 6 music presets.
```

## Prompt 4: weather
```
Add weather bindings and 3 weather layouts (current, hourly strip, 5-day). The user picks a city
(no location permission). Use a weather API whose licence allows my use; tell me its terms and
cost before writing code. Cache results, refresh with WorkManager at most every 30 minutes, and
show "Updated HH:mm" or "No data", never sample values, on the home screen. Then add 20 presets.
```

## Prompt 5: calendar events
```
Add a "next events" binding and an agenda preset family using READ_CALENDAR. Ask for the
permission only when the user picks such a widget, explain why, and handle denial gracefully.
```

## Prompt 6: tap actions
```
Let each widget choose a tap action: open editor (default), launch a chosen app, open the alarm
app, or open the calendar. Keep media controls and the tap counter as they are.
```

## Prompt 7: library polish
```
Add favourites and "recently used" to Explore, a two-column grid on wider screens, and JSON
import so a shared widget can be loaded back. The sparkline layout currently draws a fixed
decorative curve: replace it with real recorded battery history.
```

## Prompt 8: before Play Store release
```
Review the app for Play policy readiness: a prominent disclosure before opening notification
access, a privacy policy screen, a data safety summary, and current target API rules. List
risks first; change code only after I approve. If I want a paid tier, propose a Play Billing
design (which presets stay free, restore purchases) before implementing.
```

## Reusable: add more widgets
```
Add <N> presets to PremiumCatalog.kt for <theme>. Reuse existing layouts and bindings. Each needs
a unique name and must differ from existing presets in more than colour. Run the catalog tests.
```
