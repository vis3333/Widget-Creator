package com.example.model

object WidgetTemplates {

    val allCategories = listOf("All", "Clocks", "Device", "Focus", "Lists", "Music", "Calendar", "Weather", "Aesthetic")

    val templates: List<WidgetTemplate> = listOf(
        WidgetTemplate(
            id = "tpl_obsidian_clock",
            name = "Obsidian Pulse Clock",
            subtitle = "Crisp digital clock with live battery bar",
            category = "Clocks",
            spec = WidgetSpec(
                title = "Obsidian Pulse",
                subtitle = "Local time",
                badgeText = "LIVE",
                layout = WidgetLayout.HERO_CLOCK,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.SPACE_GROTESK,
                primaryBinding = WidgetDataBinding.LIVE_CLOCK,
                secondaryBinding = WidgetDataBinding.BATTERY,
                tertiaryBinding = WidgetDataBinding.DATE_FULL,
                bgStartHex = "#0E1626",
                bgEndHex = "#1B2942",
                accentHex = "#22D3EE",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#94A3B8",
                borderHex = "#38BDF8",
                cornerRadiusDp = 28,
                paddingDp = 20,
                borderWidthDp = 1.1f,
                surfaceOpacity = 0.94f,
                category = "Clocks"
            )
        ),
        WidgetTemplate(
            id = "tpl_bento_telemetry",
            name = "Bento System Deck",
            subtitle = "Live battery, RAM, storage & link matrix",
            category = "Device",
            spec = WidgetSpec(
                title = "System Deck",
                subtitle = "Real-time telemetry",
                badgeText = "SYNC",
                layout = WidgetLayout.BENTO_STATS,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GRADIENT,
                font = WidgetFont.JETBRAINS_MONO,
                primaryBinding = WidgetDataBinding.BATTERY,
                secondaryBinding = WidgetDataBinding.RAM,
                tertiaryBinding = WidgetDataBinding.STORAGE,
                bgStartHex = "#11131A",
                bgEndHex = "#1B2230",
                accentHex = "#34D399",
                textPrimaryHex = "#F1F5F9",
                textMutedHex = "#94A3B8",
                borderHex = "#2A3446",
                cornerRadiusDp = 24,
                paddingDp = 18,
                borderWidthDp = 1.0f,
                surfaceOpacity = 0.98f,
                category = "Device"
            )
        ),
        WidgetTemplate(
            id = "tpl_analog_aurora",
            name = "Aurora Chronometer",
            subtitle = "Drawn analog dial with digital readout",
            category = "Clocks",
            spec = WidgetSpec(
                title = "Chrono",
                subtitle = "Analog precision",
                badgeText = "TYO",
                layout = WidgetLayout.ANALOG_DUAL,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.AURORA,
                font = WidgetFont.OUTFIT,
                primaryBinding = WidgetDataBinding.LIVE_CLOCK,
                secondaryBinding = WidgetDataBinding.WORLD_CLOCK_TOKYO,
                tertiaryBinding = WidgetDataBinding.DATE_FULL,
                bgStartHex = "#15132B",
                bgEndHex = "#133544",
                accentHex = "#818CF8",
                textPrimaryHex = "#F5F3FF",
                textMutedHex = "#A5B4FC",
                borderHex = "#6366F1",
                cornerRadiusDp = 30,
                paddingDp = 18,
                borderWidthDp = 1.2f,
                surfaceOpacity = 0.95f,
                category = "Clocks"
            )
        ),
        WidgetTemplate(
            id = "tpl_ring_power",
            name = "Arc Power Gauge",
            subtitle = "Circular battery ring with neon emerald arc",
            category = "Device",
            spec = WidgetSpec(
                title = "Energy",
                subtitle = "Device health",
                badgeText = "BAT",
                layout = WidgetLayout.PROGRESS_RING,
                size = WidgetSize.SMALL,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.OUTFIT,
                alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.BATTERY,
                secondaryBinding = WidgetDataBinding.RAM,
                bgStartHex = "#0B1917",
                bgEndHex = "#142B28",
                accentHex = "#34D399",
                textPrimaryHex = "#ECFDF5",
                textMutedHex = "#6EE7B7",
                borderHex = "#10B981",
                cornerRadiusDp = 28,
                paddingDp = 16,
                borderWidthDp = 1.2f,
                surfaceOpacity = 0.92f,
                category = "Device"
            )
        ),
        WidgetTemplate(
            id = "tpl_editorial_serif",
            name = "Morning Manifesto",
            subtitle = "Warm serif typography on matte cream",
            category = "Aesthetic",
            spec = WidgetSpec(
                title = "Daily Note",
                subtitle = "Intentional living",
                badgeText = "NOTE",
                layout = WidgetLayout.EDITORIAL_QUOTE,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.SOLID,
                font = WidgetFont.PLAYFAIR,
                primaryBinding = WidgetDataBinding.DATE_FULL,
                noteBody = "Small deliberate rituals quietly reshape the arc of an entire year.",
                bgStartHex = "#F7F3EB",
                bgEndHex = "#EDE6D9",
                accentHex = "#B45309",
                textPrimaryHex = "#1C1917",
                textMutedHex = "#78716C",
                borderHex = "#D6CFC2",
                cornerRadiusDp = 26,
                paddingDp = 22,
                borderWidthDp = 1.0f,
                surfaceOpacity = 1.0f,
                showGlow = false,
                category = "Aesthetic"
            )
        ),
        WidgetTemplate(
            id = "tpl_agenda_focus",
            name = "Flow Agenda",
            subtitle = "Clean daily checklist with time markers",
            category = "Lists",
            spec = WidgetSpec(
                title = "Today's Flow",
                subtitle = "3 key priorities",
                badgeText = "PLAN",
                layout = WidgetLayout.LIST_AGENDA,
                size = WidgetSize.LARGE,
                surface = WidgetSurface.GRADIENT,
                font = WidgetFont.PLUS_JAKARTA,
                primaryBinding = WidgetDataBinding.DATE_FULL,
                listItems = listOf(
                    "Deep work sprint · 09:00",
                    "Review product roadmap · 12:30",
                    "Evening run 5km · 18:00",
                    "Read 20 pages · 21:30"
                ),
                bgStartHex = "#131826",
                bgEndHex = "#1E2235",
                accentHex = "#818CF8",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#94A3B8",
                borderHex = "#334155",
                cornerRadiusDp = 26,
                paddingDp = 20,
                borderWidthDp = 1.0f,
                category = "Lists"
            )
        ),
        WidgetTemplate(
            id = "tpl_countdown_solar",
            name = "Solar Countdown",
            subtitle = "Bold milestone days with amber glow bar",
            category = "Focus",
            spec = WidgetSpec(
                title = "Countdown",
                subtitle = "Milestone horizon",
                badgeText = "GOAL",
                layout = WidgetLayout.COUNTDOWN_BEACON,
                size = WidgetSize.SMALL,
                surface = WidgetSurface.GRADIENT,
                font = WidgetFont.SPACE_GROTESK,
                primaryBinding = WidgetDataBinding.COUNTDOWN,
                countdownTargetLabel = "Release Day",
                countdownDaysOffset = 18,
                bgStartHex = "#1F140A",
                bgEndHex = "#38210E",
                accentHex = "#F59E0B",
                textPrimaryHex = "#FFFBEB",
                textMutedHex = "#FCD34D",
                borderHex = "#D97706",
                cornerRadiusDp = 26,
                paddingDp = 18,
                borderWidthDp = 1.0f,
                category = "Focus"
            )
        ),
        WidgetTemplate(
            id = "tpl_habit_counter",
            name = "Hydration Counter",
            subtitle = "Tap right on the home screen to increment",
            category = "Focus",
            spec = WidgetSpec(
                title = "Water Cups",
                subtitle = "Tap widget +1",
                badgeText = "TAP +1",
                layout = WidgetLayout.DUAL_COUNTER,
                size = WidgetSize.SMALL,
                surface = WidgetSurface.AURORA,
                font = WidgetFont.OUTFIT,
                primaryBinding = WidgetDataBinding.COUNTER,
                counterValue = 5,
                counterGoal = 8,
                bgStartHex = "#082032",
                bgEndHex = "#0E3C56",
                accentHex = "#38BDF8",
                textPrimaryHex = "#F0F9FF",
                textMutedHex = "#7DD3FC",
                borderHex = "#0EA5E9",
                cornerRadiusDp = 28,
                paddingDp = 18,
                borderWidthDp = 1.1f,
                category = "Focus"
            )
        ),
        WidgetTemplate(
            id = "tpl_spark_network",
            name = "Signal Sparkline",
            subtitle = "Live network telemetry with luminous curve",
            category = "Device",
            spec = WidgetSpec(
                title = "Link Telemetry",
                subtitle = "Live bandwidth",
                badgeText = "NET",
                layout = WidgetLayout.SPARKLINE_METRIC,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.JETBRAINS_MONO,
                primaryBinding = WidgetDataBinding.NETWORK,
                secondaryBinding = WidgetDataBinding.STORAGE,
                bgStartHex = "#171124",
                bgEndHex = "#241736",
                accentHex = "#F472B6",
                textPrimaryHex = "#FDF2F8",
                textMutedHex = "#F9A8D4",
                borderHex = "#EC4899",
                cornerRadiusDp = 24,
                paddingDp = 18,
                borderWidthDp = 1.0f,
                category = "Device"
            )
        ),
        WidgetTemplate(
            id = "tpl_pill_minimal",
            name = "Mono Status Strip",
            subtitle = "Ultra-clean 4x1 bar for minimal home screens",
            category = "Aesthetic",
            spec = WidgetSpec(
                title = "Forge",
                subtitle = "Status bar",
                badgeText = "PRO",
                layout = WidgetLayout.MINIMAL_PILL,
                size = WidgetSize.PILL,
                surface = WidgetSurface.SOLID,
                font = WidgetFont.JETBRAINS_MONO,
                primaryBinding = WidgetDataBinding.LIVE_CLOCK,
                secondaryBinding = WidgetDataBinding.BATTERY,
                bgStartHex = "#0D1017",
                bgEndHex = "#161B26",
                accentHex = "#22D3EE",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#64748B",
                borderHex = "#273042",
                cornerRadiusDp = 36,
                paddingDp = 14,
                borderWidthDp = 1.0f,
                showGlow = false,
                category = "Aesthetic"
            )
        ),
        // 6 Music presets with artColors enabled by default
        WidgetTemplate(
            id = "tpl_music_vinyl_glass",
            name = "Vinyl Glass Player",
            subtitle = "Frosted album-art card with adaptive colors",
            category = "Music",
            spec = WidgetSpec(
                title = "Now Playing",
                subtitle = "Adaptive palette",
                badgeText = "ART",
                layout = WidgetLayout.NOW_PLAYING_CARD,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.SPACE_GROTESK,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                secondaryBinding = WidgetDataBinding.BATTERY,
                bgStartHex = "#101622",
                bgEndHex = "#1D2436",
                accentHex = "#22D3EE",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#94A3B8",
                borderHex = "#334155",
                cornerRadiusDp = 28,
                paddingDp = 18,
                artColors = true,
                category = "Music"
            )
        ),
        WidgetTemplate(
            id = "tpl_music_aurora_deck",
            name = "Aurora Media Deck",
            subtitle = "Wide aurora playback strip with art tint",
            category = "Music",
            spec = WidgetSpec(
                title = "Soundstage",
                subtitle = "Live session",
                badgeText = "PLAY",
                layout = WidgetLayout.NOW_PLAYING_CARD,
                size = WidgetSize.LARGE,
                surface = WidgetSurface.AURORA,
                font = WidgetFont.OUTFIT,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                secondaryBinding = WidgetDataBinding.LIVE_CLOCK,
                bgStartHex = "#161128",
                bgEndHex = "#0D2B38",
                accentHex = "#818CF8",
                textPrimaryHex = "#F5F3FF",
                textMutedHex = "#C4B5FD",
                borderHex = "#6366F1",
                cornerRadiusDp = 30,
                paddingDp = 20,
                artColors = true,
                category = "Music"
            )
        ),
        WidgetTemplate(
            id = "tpl_music_mono_bar",
            name = "Mono Track Bar",
            subtitle = "Minimal 4x1 strip adapting to album cover",
            category = "Music",
            spec = WidgetSpec(
                title = "Track",
                subtitle = "Now spinning",
                badgeText = "HI-FI",
                layout = WidgetLayout.NOW_PLAYING_MINI,
                size = WidgetSize.PILL,
                surface = WidgetSurface.SOLID,
                font = WidgetFont.JETBRAINS_MONO,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                bgStartHex = "#0F1219",
                bgEndHex = "#171C28",
                accentHex = "#38BDF8",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#94A3B8",
                borderHex = "#293548",
                cornerRadiusDp = 34,
                paddingDp = 14,
                showGlow = false,
                artColors = true,
                category = "Music"
            )
        ),
        WidgetTemplate(
            id = "tpl_music_compact_tile",
            name = "Square Cover Tile",
            subtitle = "Compact 2x2 album color focus tile",
            category = "Music",
            spec = WidgetSpec(
                title = "Spinning",
                subtitle = "Art tint",
                badgeText = "LIVE",
                layout = WidgetLayout.NOW_PLAYING_CARD,
                size = WidgetSize.SMALL,
                surface = WidgetSurface.GRADIENT,
                font = WidgetFont.PLUS_JAKARTA,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                bgStartHex = "#18131F",
                bgEndHex = "#2B1E38",
                accentHex = "#F472B6",
                textPrimaryHex = "#FDF2F8",
                textMutedHex = "#F9A8D4",
                borderHex = "#EC4899",
                cornerRadiusDp = 26,
                paddingDp = 14,
                artColors = true,
                category = "Music"
            )
        ),
        WidgetTemplate(
            id = "tpl_music_editorial_sleeve",
            name = "Editorial Sleeve",
            subtitle = "Serif track readout with adaptive accent",
            category = "Music",
            spec = WidgetSpec(
                title = "Listening",
                subtitle = "Media session",
                badgeText = "LP",
                layout = WidgetLayout.NOW_PLAYING_MINI,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.PLAYFAIR,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                bgStartHex = "#1D1916",
                bgEndHex = "#2E261F",
                accentHex = "#F59E0B",
                textPrimaryHex = "#FFFBEB",
                textMutedHex = "#FDE68A",
                borderHex = "#D97706",
                cornerRadiusDp = 24,
                paddingDp = 18,
                artColors = true,
                category = "Music"
            )
        ),
        WidgetTemplate(
            id = "tpl_music_neon_pulse",
            name = "Pulse Audio Strip",
            subtitle = "High-contrast track bar with artColors glow",
            category = "Music",
            spec = WidgetSpec(
                title = "Pulse",
                subtitle = "Auto palette",
                badgeText = "NOW",
                layout = WidgetLayout.NOW_PLAYING_MINI,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.AURORA,
                font = WidgetFont.OUTFIT,
                primaryBinding = WidgetDataBinding.MEDIA_NOW_PLAYING,
                bgStartHex = "#0A1920",
                bgEndHex = "#122B36",
                accentHex = "#34D399",
                textPrimaryHex = "#ECFDF5",
                textMutedHex = "#6EE7B7",
                borderHex = "#10B981",
                cornerRadiusDp = 28,
                paddingDp = 16,
                artColors = true,
                category = "Music"
            )
        ),
        // 3 Calendar agenda presets using READ_CALENDAR
        WidgetTemplate(
            id = "tpl_calendar_agenda_dark",
            name = "Next Events Deck",
            subtitle = "Live upcoming schedule from your calendar",
            category = "Calendar",
            spec = WidgetSpec(
                title = "Upcoming",
                subtitle = "Calendar feed",
                badgeText = "CAL",
                layout = WidgetLayout.CALENDAR_AGENDA,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS,
                font = WidgetFont.PLUS_JAKARTA,
                primaryBinding = WidgetDataBinding.NEXT_EVENTS,
                secondaryBinding = WidgetDataBinding.DATE_FULL,
                bgStartHex = "#0F1624",
                bgEndHex = "#1A253A",
                accentHex = "#60A5FA",
                textPrimaryHex = "#F8FAFC",
                textMutedHex = "#94A3B8",
                borderHex = "#3B82F6",
                cornerRadiusDp = 26,
                paddingDp = 18,
                tapAction = WidgetTapAction.OPEN_CALENDAR,
                category = "Calendar"
            )
        ),
        WidgetTemplate(
            id = "tpl_calendar_agenda_tall",
            name = "Day Planner Stack",
            subtitle = "Tall 4x4 upcoming agenda list",
            category = "Calendar",
            spec = WidgetSpec(
                title = "Schedule",
                subtitle = "Next events",
                badgeText = "TODAY",
                layout = WidgetLayout.CALENDAR_AGENDA,
                size = WidgetSize.LARGE,
                surface = WidgetSurface.GRADIENT,
                font = WidgetFont.OUTFIT,
                primaryBinding = WidgetDataBinding.NEXT_EVENTS,
                secondaryBinding = WidgetDataBinding.DATE_FULL,
                bgStartHex = "#141824",
                bgEndHex = "#20223A",
                accentHex = "#A78BFA",
                textPrimaryHex = "#F5F3FF",
                textMutedHex = "#C4B5FD",
                borderHex = "#7C3AED",
                cornerRadiusDp = 28,
                paddingDp = 20,
                tapAction = WidgetTapAction.OPEN_CALENDAR,
                category = "Calendar"
            )
        ),
        WidgetTemplate(
            id = "tpl_calendar_paper",
            name = "Warm Paper Agenda",
            subtitle = "Light editorial next-events view",
            category = "Calendar",
            spec = WidgetSpec(
                title = "Agenda",
                subtitle = "On your calendar",
                badgeText = "NEXT",
                layout = WidgetLayout.CALENDAR_AGENDA,
                size = WidgetSize.WIDE,
                surface = WidgetSurface.SOLID,
                font = WidgetFont.PLAYFAIR,
                primaryBinding = WidgetDataBinding.NEXT_EVENTS,
                secondaryBinding = WidgetDataBinding.DATE_FULL,
                bgStartHex = "#FAF6EE",
                bgEndHex = "#EFE8DA",
                accentHex = "#B45309",
                textPrimaryHex = "#1C1917",
                textMutedHex = "#78716C",
                borderHex = "#D6CFC2",
                cornerRadiusDp = 24,
                paddingDp = 18,
                showGlow = false,
                tapAction = WidgetTapAction.OPEN_CALENDAR,
                category = "Calendar"
            )
        ),
        // 20 original Weather presets across Current, Hourly Strip, and 5-Day Forecast (no sample data)
        WidgetTemplate(
            id = "tpl_wth_skyline_now",
            name = "Skyline Current",
            subtitle = "Crisp frosted 4x2 live city temperature",
            category = "Weather",
            spec = WidgetSpec(
                title = "Weather", badgeText = "NOW", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS, font = WidgetFont.SPACE_GROTESK, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, category = "Weather",
                bgStartHex = "#0D1B2A", bgEndHex = "#1B2E45", accentHex = "#38BDF8",
                textPrimaryHex = "#F0F9FF", textMutedHex = "#93C5FD", borderHex = "#0EA5E9",
                cornerRadiusDp = 28, paddingDp = 18
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_tile_compact",
            name = "Compact Sky Tile",
            subtitle = "Square 2x2 centered temperature badge",
            category = "Weather",
            spec = WidgetSpec(
                title = "Outside", badgeText = "LIVE", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.SMALL,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.OUTFIT, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, category = "Weather",
                bgStartHex = "#102338", bgEndHex = "#1E3A5F", accentHex = "#60A5FA",
                textPrimaryHex = "#F8FAFC", textMutedHex = "#BFDBFE", borderHex = "#3B82F6",
                cornerRadiusDp = 30, paddingDp = 16
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_pill_status",
            name = "Weather Status Pill",
            subtitle = "Ultra-slim 4x1 bar for minimal setups",
            category = "Weather",
            spec = WidgetSpec(
                title = "Sky", badgeText = "C", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.PILL,
                surface = WidgetSurface.SOLID, font = WidgetFont.JETBRAINS_MONO, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, category = "Weather", showGlow = false,
                bgStartHex = "#0F141C", bgEndHex = "#1A222E", accentHex = "#22D3EE",
                textPrimaryHex = "#F8FAFC", textMutedHex = "#94A3B8", borderHex = "#334155",
                cornerRadiusDp = 36, paddingDp = 12
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_editorial_paper",
            name = "Paper Weather Note",
            subtitle = "Warm editorial serif card in Fahrenheit",
            category = "Weather",
            spec = WidgetSpec(
                title = "Forecast", badgeText = "F", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.WIDE,
                surface = WidgetSurface.SOLID, font = WidgetFont.PLAYFAIR, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, weatherUseFahrenheit = true, category = "Weather", showGlow = false,
                bgStartHex = "#F8F4EC", bgEndHex = "#ECE5D8", accentHex = "#B45309",
                textPrimaryHex = "#1C1917", textMutedHex = "#78716C", borderHex = "#D6CFC2",
                cornerRadiusDp = 22, paddingDp = 20
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_aurora_temp",
            name = "Aurora Climate Deck",
            subtitle = "Tall 4x4 current weather with aurora glow",
            category = "Weather",
            spec = WidgetSpec(
                title = "Atmosphere", badgeText = "MET", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.LARGE,
                surface = WidgetSurface.AURORA, font = WidgetFont.PLUS_JAKARTA, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, category = "Weather",
                bgStartHex = "#11162B", bgEndHex = "#0F2F3B", accentHex = "#34D399",
                textPrimaryHex = "#ECFDF5", textMutedHex = "#A7F3D0", borderHex = "#10B981",
                cornerRadiusDp = 32, paddingDp = 22
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_ember_square",
            name = "Solar Heat Tile",
            subtitle = "Bold 2x2 warm amber Fahrenheit readout",
            category = "Weather",
            spec = WidgetSpec(
                title = "Heat Index", badgeText = "NOW", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.SMALL,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.SPACE_GROTESK, alignment = WidgetAlignment.END,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#24130B", bgEndHex = "#3D2112", accentHex = "#F59E0B",
                textPrimaryHex = "#FFFBEB", textMutedHex = "#FCD34D", borderHex = "#D97706",
                cornerRadiusDp = 20, paddingDp = 16
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_nordic_mono",
            name = "Nordic Mono Bar",
            subtitle = "Sharp-cornered 4x1 Fahrenheit strip",
            category = "Weather",
            spec = WidgetSpec(
                title = "Local", badgeText = "°F", layout = WidgetLayout.WEATHER_CURRENT, size = WidgetSize.PILL,
                surface = WidgetSurface.GLASS, font = WidgetFont.JETBRAINS_MONO, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_CURRENT, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#18202C", bgEndHex = "#222E3F", accentHex = "#7DD3FC",
                textPrimaryHex = "#F1F5F9", textMutedHex = "#94A3B8", borderHex = "#475569",
                cornerRadiusDp = 12, paddingDp = 12
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_glass",
            name = "Hourly Glass Strip",
            subtitle = "Next 6 hours in a frosted 4x2 deck",
            category = "Weather",
            spec = WidgetSpec(
                title = "Next Hours", badgeText = "6H", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.WIDE,
                surface = WidgetSurface.GLASS, font = WidgetFont.PLUS_JAKARTA, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, category = "Weather",
                bgStartHex = "#0D1726", bgEndHex = "#1B2B44", accentHex = "#22D3EE",
                textPrimaryHex = "#F8FAFC", textMutedHex = "#94A3B8", borderHex = "#06B6D4",
                cornerRadiusDp = 26, paddingDp = 18
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_aurora",
            name = "Aurora Hourly Tape",
            subtitle = "Luminous 4x2 hourly curve in Fahrenheit",
            category = "Weather",
            spec = WidgetSpec(
                title = "Hourly", badgeText = "°F", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.WIDE,
                surface = WidgetSurface.AURORA, font = WidgetFont.OUTFIT, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#171129", bgEndHex = "#162A42", accentHex = "#A78BFA",
                textPrimaryHex = "#F5F3FF", textMutedHex = "#C4B5FD", borderHex = "#7C3AED",
                cornerRadiusDp = 30, paddingDp = 18
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_mono",
            name = "Mono Hourly Rail",
            subtitle = "Compact 4x1 technical hourly ticker",
            category = "Weather",
            spec = WidgetSpec(
                title = "Strip", badgeText = "HR", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.PILL,
                surface = WidgetSurface.SOLID, font = WidgetFont.JETBRAINS_MONO, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, category = "Weather", showGlow = false,
                bgStartHex = "#111318", bgEndHex = "#191E28", accentHex = "#34D399",
                textPrimaryHex = "#ECFDF5", textMutedHex = "#6EE7B7", borderHex = "#2D3748",
                cornerRadiusDp = 18, paddingDp = 12
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_paper",
            name = "Morning Hours Card",
            subtitle = "Matte warm cream hourly forecast strip",
            category = "Weather",
            spec = WidgetSpec(
                title = "Today Hourly", badgeText = "SKY", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.WIDE,
                surface = WidgetSurface.SOLID, font = WidgetFont.PLAYFAIR, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, category = "Weather", showGlow = false,
                bgStartHex = "#FAF6EE", bgEndHex = "#EFE8DA", accentHex = "#0369A1",
                textPrimaryHex = "#1C1917", textMutedHex = "#57534E", borderHex = "#D6CFC2",
                cornerRadiusDp = 24, paddingDp = 18
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_tall",
            name = "Hour-by-Hour Loft",
            subtitle = "Spacious 4x4 hourly outlook card",
            category = "Weather",
            spec = WidgetSpec(
                title = "Hourly Loft", badgeText = "6HR", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.LARGE,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.SPACE_GROTESK, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, category = "Weather",
                bgStartHex = "#0E1A22", bgEndHex = "#183340", accentHex = "#2DD4BF",
                textPrimaryHex = "#F0FDFA", textMutedHex = "#99F6E4", borderHex = "#14B8A6",
                cornerRadiusDp = 28, paddingDp = 22
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_dusk",
            name = "Dusk Horizon Hours",
            subtitle = "Plum gradient hourly bar with sharp edges",
            category = "Weather",
            spec = WidgetSpec(
                title = "Horizon", badgeText = "F", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.WIDE,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.OUTFIT, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#1F1426", bgEndHex = "#341B38", accentHex = "#F472B6",
                textPrimaryHex = "#FDF2F8", textMutedHex = "#FBCFE8", borderHex = "#EC4899",
                cornerRadiusDp = 14, paddingDp = 16
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_hourly_pill_f",
            name = "Commuter Strip F",
            subtitle = "Quick 4x1 Fahrenheit hourly strip",
            category = "Weather",
            spec = WidgetSpec(
                title = "Commute", badgeText = "°F", layout = WidgetLayout.WEATHER_HOURLY, size = WidgetSize.PILL,
                surface = WidgetSurface.GLASS, font = WidgetFont.PLUS_JAKARTA, alignment = WidgetAlignment.CENTER,
                primaryBinding = WidgetDataBinding.WEATHER_HOURLY, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#131824", bgEndHex = "#202A3F", accentHex = "#FBBF24",
                textPrimaryHex = "#FFFBEB", textMutedHex = "#FDE68A", borderHex = "#F59E0B",
                cornerRadiusDp = 34, paddingDp = 12
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_tall",
            name = "Five-Day Glass",
            subtitle = "Spacious 4x4 forecast with temp range bars",
            category = "Weather",
            spec = WidgetSpec(
                title = "5-Day Forecast", badgeText = "5D", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.LARGE,
                surface = WidgetSurface.GLASS, font = WidgetFont.PLUS_JAKARTA, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, category = "Weather",
                bgStartHex = "#0E1624", bgEndHex = "#19263C", accentHex = "#38BDF8",
                textPrimaryHex = "#F8FAFC", textMutedHex = "#94A3B8", borderHex = "#0EA5E9",
                cornerRadiusDp = 28, paddingDp = 20
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_wide",
            name = "Week Ahead Deck",
            subtitle = "Compact 4x2 five-day high/low breakdown",
            category = "Weather",
            spec = WidgetSpec(
                title = "5 Days", badgeText = "WEEK", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.WIDE,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.OUTFIT, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, category = "Weather",
                bgStartHex = "#101E28", bgEndHex = "#1B313F", accentHex = "#2DD4BF",
                textPrimaryHex = "#F0FDFA", textMutedHex = "#99F6E4", borderHex = "#0D9488",
                cornerRadiusDp = 24, paddingDp = 16
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_paper",
            name = "Editorial 5-Day",
            subtitle = "Light matte serif week outlook in °F",
            category = "Weather",
            spec = WidgetSpec(
                title = "Week Outlook", badgeText = "5D", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.LARGE,
                surface = WidgetSurface.SOLID, font = WidgetFont.PLAYFAIR, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, weatherUseFahrenheit = true, category = "Weather", showGlow = false,
                bgStartHex = "#F7F3EA", bgEndHex = "#EAE2D2", accentHex = "#9A3412",
                textPrimaryHex = "#1C1917", textMutedHex = "#57534E", borderHex = "#D6CFC2",
                cornerRadiusDp = 20, paddingDp = 22
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_mono",
            name = "Terminal Forecast",
            subtitle = "Monospace 4x4 5-day meteorological table",
            category = "Weather",
            spec = WidgetSpec(
                title = "MET-5D", badgeText = "LOG", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.LARGE,
                surface = WidgetSurface.SOLID, font = WidgetFont.JETBRAINS_MONO, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, category = "Weather", showGlow = false,
                bgStartHex = "#0C0F14", bgEndHex = "#151B24", accentHex = "#4ADE80",
                textPrimaryHex = "#F0FDF4", textMutedHex = "#86EFAC", borderHex = "#22C55E",
                cornerRadiusDp = 14, paddingDp = 18
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_aurora",
            name = "Aurora Five-Day",
            subtitle = "Vibrant 4x4 range bars over indigo mesh",
            category = "Weather",
            spec = WidgetSpec(
                title = "Extended Sky", badgeText = "°F", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.LARGE,
                surface = WidgetSurface.AURORA, font = WidgetFont.SPACE_GROTESK, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#16122A", bgEndHex = "#132E40", accentHex = "#818CF8",
                textPrimaryHex = "#F5F3FF", textMutedHex = "#C4B5FD", borderHex = "#6366F1",
                cornerRadiusDp = 32, paddingDp = 20
            )
        ),
        WidgetTemplate(
            id = "tpl_wth_5day_amber",
            name = "Desert Week Strip",
            subtitle = "Warm sunset 4x2 five-day forecast",
            category = "Weather",
            spec = WidgetSpec(
                title = "5-Day Trend", badgeText = "OUT", layout = WidgetLayout.WEATHER_DAILY, size = WidgetSize.WIDE,
                surface = WidgetSurface.GRADIENT, font = WidgetFont.SPACE_GROTESK, alignment = WidgetAlignment.START,
                primaryBinding = WidgetDataBinding.WEATHER_DAILY, weatherUseFahrenheit = true, category = "Weather",
                bgStartHex = "#21150C", bgEndHex = "#3A2210", accentHex = "#FB923C",
                textPrimaryHex = "#FFF7ED", textMutedHex = "#FDBA74", borderHex = "#EA580C",
                cornerRadiusDp = 22, paddingDp = 16
            )
        )
    )

    val starterVault: List<WidgetTemplate> = listOf(
        templates[0],
        templates[1],
        templates[4]
    )

    val quickPrompts: List<String> = listOf(
        "Frosted obsidian clock with cyan glow and battery bar",
        "Minimal warm paper quote card using editorial serif font",
        "Cyberpunk magenta network & RAM telemetry dashboard",
        "Compact emerald battery ring gauge for a 2x2 grid",
        "Amber sunset countdown widget to Launch Day in 21 days",
        "Clean daily focus checklist with 4 indigo accent tasks",
        "Analog dual clock tracking local time and Tokyo",
        "Interactive water cup counter goal 8 cups per day"
    )
}
