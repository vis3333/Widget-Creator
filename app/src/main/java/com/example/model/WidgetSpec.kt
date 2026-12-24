package com.example.model

enum class WidgetSize(val id: String, val label: String, val cols: Int, val rows: Int, val aspectRatio: Float) {
    SMALL("2x2", "2×2", 2, 2, 1f),
    WIDE("4x2", "4×2", 4, 2, 2.05f),
    LARGE("4x4", "4×4", 4, 4, 1.02f),
    PILL("4x1", "4×1", 4, 1, 3.8f);

    companion object {
        fun fromId(value: String?): WidgetSize =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: WIDE
    }
}

enum class WidgetLayout(val id: String, val label: String, val description: String) {
    HERO_CLOCK("hero_clock", "Hero Clock", "Bold display time with date and live pill"),
    ANALOG_DUAL("analog_dual", "Analog + Digital", "Crisp drawn analog dial paired with readout"),
    BENTO_STATS("bento_stats", "Bento Telemetry", "Multi-tile device stats with progress bars"),
    PROGRESS_RING("progress_ring", "Ring Gauge", "Circular progress arc around primary metric"),
    EDITORIAL_QUOTE("editorial_quote", "Editorial Quote", "Refined serif quote or daily focus note"),
    LIST_AGENDA("list_agenda", "Checklist & Agenda", "Clean multi-row schedule or habit list"),
    COUNTDOWN_BEACON("countdown_beacon", "Countdown Beacon", "Bold days remaining hero with progress bar"),
    DUAL_COUNTER("dual_counter", "Tap Counter", "Interactive counter badge that increments on tap"),
    SPARKLINE_METRIC("sparkline_metric", "Sparkline Stat", "Metric hero with real battery history curve"),
    MINIMAL_PILL("minimal_pill", "Minimal Pill", "Compact horizontal strip with crisp icon & readout"),
    NOW_PLAYING_CARD("now_playing_card", "Now Playing Card", "Active media artwork, track metadata & art colors"),
    NOW_PLAYING_MINI("now_playing_mini", "Now Playing Mini", "Compact horizontal media track & live status bar"),
    CALENDAR_AGENDA("calendar_agenda", "Calendar Agenda", "Upcoming real calendar events (READ_CALENDAR)"),
    WEATHER_CURRENT("weather_current", "Weather Current", "Live city temperature, condition & stats"),
    WEATHER_HOURLY("weather_hourly", "Weather Hourly", "Next hours temperature & condition strip"),
    WEATHER_DAILY("weather_daily", "Weather 5-Day", "Five-day high/low forecast list");

    companion object {
        fun fromId(value: String?): WidgetLayout =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: HERO_CLOCK
    }
}

enum class WidgetTapAction(val id: String, val label: String) {
    OPEN_EDITOR("open_editor", "Open Editor"),
    LAUNCH_APP("launch_app", "Launch App"),
    OPEN_ALARM("open_alarm", "Open Alarm"),
    OPEN_CALENDAR("open_calendar", "Open Calendar");

    companion object {
        fun fromId(value: String?): WidgetTapAction =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: OPEN_EDITOR
    }
}

enum class WidgetSurface(val id: String, val label: String) {
    GLASS("glass", "Frosted Glass"),
    GRADIENT("gradient", "Linear Gradient"),
    SOLID("solid", "Solid Matte"),
    AURORA("aurora", "Aurora Mesh");

    companion object {
        fun fromId(value: String?): WidgetSurface =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: GLASS
    }
}

enum class WidgetFont(val id: String, val label: String) {
    SPACE_GROTESK("space_grotesk", "Grotesk"),
    OUTFIT("outfit", "Outfit"),
    PLUS_JAKARTA("plus_jakarta", "Jakarta"),
    PLAYFAIR("playfair", "Playfair"),
    JETBRAINS_MONO("jetbrains_mono", "Mono");

    companion object {
        fun fromId(value: String?): WidgetFont =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: SPACE_GROTESK
    }
}

enum class WidgetDataBinding(val id: String, val label: String, val shortTag: String) {
    LIVE_CLOCK("live_clock", "Live Clock", "TIME"),
    WORLD_CLOCK_TOKYO("world_tokyo", "Tokyo Clock", "TYO"),
    WORLD_CLOCK_LONDON("world_london", "London Clock", "LDN"),
    WORLD_CLOCK_NYC("world_nyc", "New York Clock", "NYC"),
    DATE_FULL("date_full", "Date & Day", "DATE"),
    BATTERY("battery", "Battery Level", "BAT"),
    STORAGE("storage", "Storage Used", "DSK"),
    RAM("ram", "Memory Usage", "RAM"),
    NETWORK("network", "Network Link", "NET"),
    COUNTDOWN("countdown", "Countdown Days", "DAYS"),
    COUNTER("counter", "Tap Counter", "CNT"),
    CUSTOM("custom", "Custom Text", "TXT"),
    MEDIA_NOW_PLAYING("media_now_playing", "Now Playing", "MUS"),
    NEXT_EVENTS("next_events", "Next Events", "CAL"),
    WEATHER_CURRENT("weather_current", "Weather Now", "WTH"),
    WEATHER_HOURLY("weather_hourly", "Hourly Weather", "HR"),
    WEATHER_DAILY("weather_daily", "5-Day Forecast", "5D");

    companion object {
        fun fromId(value: String?): WidgetDataBinding =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: LIVE_CLOCK
    }
}

enum class WidgetAlignment(val id: String, val label: String) {
    START("start", "Left"),
    CENTER("center", "Center"),
    END("end", "Right");

    companion object {
        fun fromId(value: String?): WidgetAlignment =
            entries.firstOrNull { it.id.equals(value, ignoreCase = true) } ?: START
    }
}

data class WidgetSpec(
    val title: String = "Midnight Focus",
    val subtitle: String = "Live studio clock",
    val badgeText: String = "LIVE",
    val layout: WidgetLayout = WidgetLayout.HERO_CLOCK,
    val size: WidgetSize = WidgetSize.WIDE,
    val surface: WidgetSurface = WidgetSurface.GLASS,
    val font: WidgetFont = WidgetFont.SPACE_GROTESK,
    val alignment: WidgetAlignment = WidgetAlignment.START,
    val primaryBinding: WidgetDataBinding = WidgetDataBinding.LIVE_CLOCK,
    val secondaryBinding: WidgetDataBinding = WidgetDataBinding.BATTERY,
    val tertiaryBinding: WidgetDataBinding = WidgetDataBinding.STORAGE,
    val customValue: String = "74%",
    val noteBody: String = "Craft small moments of clarity right on your home screen.",
    val listItems: List<String> = listOf(
        "Morning focus sprint · 09:00",
        "Design system review · 13:30",
        "Hydration & walk · 16:45"
    ),
    val countdownTargetLabel: String = "Launch Day",
    val countdownDaysOffset: Int = 14,
    val counterValue: Int = 12,
    val counterGoal: Int = 30,
    val bgStartHex: String = "#101827",
    val bgEndHex: String = "#1D2A44",
    val accentHex: String = "#22D3EE",
    val textPrimaryHex: String = "#F8FAFC",
    val textMutedHex: String = "#94A3B8",
    val borderHex: String = "#334155",
    val cornerRadiusDp: Int = 26,
    val paddingDp: Int = 18,
    val borderWidthDp: Float = 1.2f,
    val surfaceOpacity: Float = 0.92f,
    val showBadge: Boolean = true,
    val showSecondaryBar: Boolean = true,
    val showGlow: Boolean = true,
    val enableMotionTilt: Boolean = true,
    val category: String = "Clocks",
    val use24Hour: Boolean = false,
    val showSeconds: Boolean = false,
    val artColors: Boolean = false,
    val tapAction: WidgetTapAction = WidgetTapAction.OPEN_EDITOR,
    val tapTargetPackage: String = "",
    val weatherCity: String = "",
    val weatherLat: Double = 0.0,
    val weatherLon: Double = 0.0,
    val weatherHasCity: Boolean = false,
    val weatherUseFahrenheit: Boolean = false
)

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)

data class SavedWidget(
    val id: Long = 0L,
    val name: String,
    val category: String,
    val spec: WidgetSpec,
    val chatHistory: List<ChatMessage> = emptyList(),
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class WidgetTemplate(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: String,
    val spec: WidgetSpec
)
