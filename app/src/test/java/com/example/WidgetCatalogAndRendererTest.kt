package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import androidx.test.core.app.ApplicationProvider
import com.example.media.ArtColorExtractor
import com.example.model.WidgetLayout
import com.example.model.WidgetSize
import com.example.model.WidgetSpec
import com.example.model.WidgetSpecCodec
import com.example.model.WidgetTapAction
import com.example.model.WidgetTemplates
import com.example.telemetry.BatteryHistoryStore
import com.example.telemetry.DeviceTelemetry
import com.example.weather.OpenMeteoClient
import com.example.weather.WeatherCacheStore
import com.example.weather.WeatherCodeMapper
import com.example.widget.WidgetBitmapRenderer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetCatalogAndRendererTest {

    @Test
    fun `all template preset ids are unique and non-blank`() {
        val ids = WidgetTemplates.templates.map { it.id }
        assertTrue("Expected at least one template preset", ids.isNotEmpty())
        assertTrue("Expected all preset ids to be non-blank", ids.all { it.isNotBlank() })
        assertEquals("Duplicate preset ids found: ${ids.groupingBy { it }.eachCount().filter { it.value > 1 }}", ids.size, ids.toSet().size)
    }

    @Test
    fun `every preset survives WidgetSpecCodec encode and decode`() {
        WidgetTemplates.templates.forEach { preset ->
            val encoded = WidgetSpecCodec.encode(preset.spec, pretty = true)
            val decoded = WidgetSpecCodec.decode(encoded)
            assertTrue("Decode failed for ${preset.id}: ${decoded.error}", decoded.isSuccess)
            val out = decoded.value!!
            assertEquals("Title mismatch for ${preset.id}", preset.spec.title, out.title)
            assertEquals("Subtitle mismatch for ${preset.id}", preset.spec.subtitle, out.subtitle)
            assertEquals("Badge mismatch for ${preset.id}", preset.spec.badgeText, out.badgeText)
            assertEquals("Layout mismatch for ${preset.id}", preset.spec.layout, out.layout)
            assertEquals("Size mismatch for ${preset.id}", preset.spec.size, out.size)
            assertEquals("Surface mismatch for ${preset.id}", preset.spec.surface, out.surface)
            assertEquals("Font mismatch for ${preset.id}", preset.spec.font, out.font)
            assertEquals("Alignment mismatch for ${preset.id}", preset.spec.alignment, out.alignment)
            assertEquals("Primary binding mismatch for ${preset.id}", preset.spec.primaryBinding, out.primaryBinding)
            assertEquals("Secondary binding mismatch for ${preset.id}", preset.spec.secondaryBinding, out.secondaryBinding)
            assertEquals("Tertiary binding mismatch for ${preset.id}", preset.spec.tertiaryBinding, out.tertiaryBinding)
            assertEquals("List items mismatch for ${preset.id}", preset.spec.listItems, out.listItems)
            assertEquals("Corner radius mismatch for ${preset.id}", preset.spec.cornerRadiusDp, out.cornerRadiusDp)
            assertEquals("Padding mismatch for ${preset.id}", preset.spec.paddingDp, out.paddingDp)
            assertEquals("Category mismatch for ${preset.id}", preset.spec.category, out.category)
            assertEquals("artColors mismatch for ${preset.id}", preset.spec.artColors, out.artColors)
            assertEquals("tapAction mismatch for ${preset.id}", preset.spec.tapAction, out.tapAction)
            assertEquals("tapTargetPackage mismatch for ${preset.id}", preset.spec.tapTargetPackage, out.tapTargetPackage)
        }
    }

    @Test
    fun `music presets enable artColors and tapAction round trips`() {
        val artColorMusicPresets = WidgetTemplates.templates.filter {
            it.category == "Music" && it.spec.artColors
        }
        assertEquals("Expected 6 music presets with artColors enabled", 6, artColorMusicPresets.size)

        val custom = WidgetSpec(
            title = "Alarm Launch",
            artColors = true,
            tapAction = WidgetTapAction.LAUNCH_APP,
            tapTargetPackage = "com.example.clock"
        )
        val decoded = WidgetSpecCodec.decode(WidgetSpecCodec.encode(custom))
        assertTrue(decoded.isSuccess)
        assertEquals(true, decoded.value?.artColors)
        assertEquals(WidgetTapAction.LAUNCH_APP, decoded.value?.tapAction)
        assertEquals("com.example.clock", decoded.value?.tapTargetPackage)
    }

    @Test
    fun `ArtColorExtractor maintains WCAG 4_5 contrast on artwork bitmaps`() {
        val swatches = listOf(Color.RED, Color.YELLOW, Color.BLUE, Color.WHITE, Color.BLACK, Color.parseColor("#00D9A3"))
        swatches.forEach { color ->
            val bmp = Bitmap.createBitmap(16, 16, Bitmap.Config.ARGB_8888)
            bmp.eraseColor(color)
            val derived = ArtColorExtractor.derive(bmp)
            bmp.recycle()
            val c1 = ArtColorExtractor.contrastRatio(derived.textPrimary, derived.bgStart)
            val c2 = ArtColorExtractor.contrastRatio(derived.textPrimary, derived.bgEnd)
            val m1 = ArtColorExtractor.contrastRatio(derived.textMuted, derived.bgStart)
            val m2 = ArtColorExtractor.contrastRatio(derived.textMuted, derived.bgEnd)
            assertTrue("Primary contrast too low on $color: $c1 / $c2", c1 >= 4.5 && c2 >= 4.5)
            assertTrue("Muted contrast too low on $color: $m1 / $m2", m1 >= 4.5 && m2 >= 4.5)
        }
    }

    @Test
    fun `BatteryHistoryStore persists real battery samples`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("widgetforge_battery_history", Context.MODE_PRIVATE).edit().clear().commit()
        BatteryHistoryStore.record(context, 84, nowMs = 1_000L)
        BatteryHistoryStore.record(context, 83, nowMs = 62_000L)
        BatteryHistoryStore.record(context, 80, nowMs = 123_000L)
        val loaded = BatteryHistoryStore.load(context)
        assertEquals(3, loaded.size)
        assertEquals(listOf(84, 83, 80), loaded.map { it.percent })
    }

    @Test
    fun `weather presets count, uniqueness, and codec round trip`() {
        val weatherPresets = WidgetTemplates.templates.filter { it.category == "Weather" }
        assertEquals("Expected 20 weather presets", 20, weatherPresets.size)
        assertEquals("Weather preset names must be unique", 20, weatherPresets.map { it.name }.toSet().size)
        assertTrue("Weather presets should not pre-fill sample cities", weatherPresets.none { it.spec.weatherHasCity })

        val spec = WidgetSpec(
            title = "Tokyo Sky",
            layout = WidgetLayout.WEATHER_DAILY,
            weatherCity = "Tokyo",
            weatherLat = 35.6762,
            weatherLon = 139.6503,
            weatherHasCity = true,
            weatherUseFahrenheit = true
        )
        val decoded = WidgetSpecCodec.decode(WidgetSpecCodec.encode(spec))
        assertTrue(decoded.isSuccess)
        val out = decoded.value!!
        assertEquals("Tokyo", out.weatherCity)
        assertEquals(35.6762, out.weatherLat, 0.0001)
        assertEquals(139.6503, out.weatherLon, 0.0001)
        assertEquals(true, out.weatherHasCity)
        assertEquals(true, out.weatherUseFahrenheit)
    }

    @Test
    fun `OpenMeteo parser and WeatherCacheStore enforce 30-min throttle`() {
        val sampleResponse = """
            {
              "current": {
                "time": "2026-12-24T10:15",
                "temperature_2m": 18.5,
                "relative_humidity_2m": 62,
                "wind_speed_10m": 14.0,
                "weather_code": 2,
                "is_day": 1
              },
              "hourly": {
                "time": ["2026-12-24T09:00","2026-12-24T10:00","2026-12-24T11:00","2026-12-24T12:00"],
                "temperature_2m": [16.0, 18.5, 20.0, 21.0],
                "weather_code": [3, 2, 1, 0]
              },
              "daily": {
                "time": ["2026-12-24","2026-12-25","2026-12-26","2026-12-27","2026-12-28"],
                "temperature_2m_max": [21.0, 19.0, 17.5, 20.0, 22.0],
                "temperature_2m_min": [12.0, 11.0, 10.0, 12.5, 14.0],
                "weather_code": [2, 61, 3, 1, 0]
              }
            }
        """.trimIndent()
        val nowMs = 1_766_570_400_000L
        val parsed = OpenMeteoClient.parseForecastJson(sampleResponse, "Lisbon", 38.7223, -9.1393, nowMs)
        assertEquals("Lisbon", parsed.cityName)
        assertEquals(18.5, parsed.temperatureC, 0.01)
        assertEquals("Partly cloudy", parsed.conditionLabel)
        assertEquals(3, parsed.hourly.size)
        assertEquals("Now", parsed.hourly.first().hourLabel)
        assertEquals(5, parsed.daily.size)
        assertEquals("Today", parsed.daily.first().dayLabel)
        assertTrue(parsed.updatedText.startsWith("Updated "))
        assertEquals("65°F", WeatherCodeMapper.formatTemp(18.5, true))

        val context = ApplicationProvider.getApplicationContext<Context>()
        WeatherCacheStore.save(context, parsed)
        val loaded = WeatherCacheStore.get(context, 38.7223, -9.1393)
        assertNotNull(loaded)
        assertEquals("Lisbon", loaded?.cityName)
        assertEquals(false, WeatherCacheStore.isStale(loaded, nowMs + 10L * 60_000L))
        assertEquals(true, WeatherCacheStore.isStale(loaded, nowMs + 31L * 60_000L))
    }

    @Test
    fun `every layout renders at every size without throwing`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val telemetry = DeviceTelemetry(
            batteryPercent = 76,
            isCharging = false,
            batteryTempC = 29.5f,
            storageUsedPercent = 48,
            storageFreeGb = 66.0,
            storageTotalGb = 128.0,
            ramUsedPercent = 54,
            ramAvailableGb = 3.7,
            ramTotalGb = 8.0,
            networkLabel = "Wi-Fi",
            networkSpeedMbps = 120,
            isOnline = true,
            deviceModel = "Test Device",
            androidVersion = "Android 16"
        )

        var renderCount = 0
        WidgetLayout.entries.forEach { layout ->
            WidgetSize.entries.forEach { size ->
                val spec = WidgetSpec(
                    title = layout.label,
                    subtitle = size.label,
                    layout = layout,
                    size = size
                )
                val bitmap = WidgetBitmapRenderer.render(
                    context = context,
                    spec = spec,
                    telemetry = telemetry,
                    sizeOverride = size
                )
                assertNotNull("Null bitmap for $layout at $size", bitmap)
                assertTrue("Invalid bitmap width for $layout at $size", bitmap.width > 0)
                assertTrue("Invalid bitmap height for $layout at $size", bitmap.height > 0)
                bitmap.recycle()
                renderCount++
            }
        }
        assertEquals(WidgetLayout.entries.size * WidgetSize.entries.size, renderCount)
    }
}
