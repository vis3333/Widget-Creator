package com.example.media

import android.graphics.Bitmap
import android.graphics.Color
import androidx.core.graphics.ColorUtils
import androidx.palette.graphics.Palette

data class DerivedArtPalette(
    val bgStart: Int,
    val bgEnd: Int,
    val accent: Int,
    val textPrimary: Int,
    val textMuted: Int,
    val border: Int
)

object ArtColorExtractor {

    private const val MIN_CONTRAST_RATIO = 4.5

    fun derive(artwork: Bitmap): DerivedArtPalette {
        val palette = Palette.from(artwork).maximumColorCount(12).generate()

        val baseBg = palette.getDarkMutedColor(
            palette.getDominantColor(Color.parseColor("#111622"))
        )
        // Slightly deepen the background so text stands out cleanly
        val bgStart = darken(baseBg, 0.35f)
        val rawAccent = palette.getVibrantColor(
            palette.getLightVibrantColor(
                palette.getMutedColor(Color.parseColor("#22D3EE"))
            )
        )
        val bgEnd = ColorUtils.blendARGB(bgStart, rawAccent, 0.28f)

        val textPrimary = ensureContrast(
            preferredLight = Color.parseColor("#F8FAFC"),
            preferredDark = Color.parseColor("#0F172A"),
            bg1 = bgStart,
            bg2 = bgEnd
        )
        val mutedCandidate = if (textPrimary == Color.parseColor("#F8FAFC")) {
            ColorUtils.blendARGB(textPrimary, bgStart, 0.28f)
        } else {
            ColorUtils.blendARGB(textPrimary, bgStart, 0.22f)
        }
        val textMuted = if (minContrast(mutedCandidate, bgStart, bgEnd) >= MIN_CONTRAST_RATIO) {
            mutedCandidate
        } else {
            textPrimary
        }

        val accent = adjustAccentForContrast(rawAccent, bgStart, bgEnd)
        val border = ColorUtils.blendARGB(accent, bgStart, 0.45f)

        return DerivedArtPalette(
            bgStart = bgStart,
            bgEnd = bgEnd,
            accent = accent,
            textPrimary = textPrimary,
            textMuted = textMuted,
            border = border
        )
    }

    fun contrastRatio(fg: Int, bg: Int): Double = ColorUtils.calculateContrast(fg, bg)

    private fun minContrast(fg: Int, bg1: Int, bg2: Int): Double =
        minOf(ColorUtils.calculateContrast(fg, bg1), ColorUtils.calculateContrast(fg, bg2))

    private fun ensureContrast(
        preferredLight: Int,
        preferredDark: Int,
        bg1: Int,
        bg2: Int
    ): Int {
        val lightContrast = minContrast(preferredLight, bg1, bg2)
        val darkContrast = minContrast(preferredDark, bg1, bg2)
        if (lightContrast >= MIN_CONTRAST_RATIO && lightContrast >= darkContrast) return preferredLight
        if (darkContrast >= MIN_CONTRAST_RATIO) return preferredDark
        return if (lightContrast >= darkContrast) Color.WHITE else Color.BLACK
    }

    private fun adjustAccentForContrast(accent: Int, bg1: Int, bg2: Int): Int {
        var candidate = accent
        var step = 0
        while (minContrast(candidate, bg1, bg2) < MIN_CONTRAST_RATIO && step < 10) {
            val target = if (ColorUtils.calculateLuminance(bg1) < 0.5) Color.WHITE else Color.BLACK
            candidate = ColorUtils.blendARGB(candidate, target, 0.14f)
            step++
        }
        return candidate
    }

    private fun darken(color: Int, factor: Float): Int =
        ColorUtils.blendARGB(color, Color.BLACK, factor.coerceIn(0f, 1f))
}
