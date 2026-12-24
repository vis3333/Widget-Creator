package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString

enum class CodeEditorTheme(
    val label: String,
    val background: Color,
    val baseText: Color,
    val keyColor: Color,
    val stringColor: Color,
    val numberColor: Color,
    val booleanColor: Color,
    val braceColor: Color
) {
    OBSIDIAN(
        label = "Obsidian",
        background = Color(0xFF0A0E16),
        baseText = Color(0xFFCBD5E1),
        keyColor = Color(0xFF22D3EE),
        stringColor = Color(0xFFA5F3FC),
        numberColor = Color(0xFFFBBF24),
        booleanColor = Color(0xFF818CF8),
        braceColor = Color(0xFF64748B)
    ),
    MONOKAI(
        label = "Monokai",
        background = Color(0xFF1A1B16),
        baseText = Color(0xFFF8F8F2),
        keyColor = Color(0xFFF92672),
        stringColor = Color(0xFFE6DB74),
        numberColor = Color(0xFFAE81FF),
        booleanColor = Color(0xFF66D9EF),
        braceColor = Color(0xFFA6E22E)
    ),
    SOLARIZED(
        label = "Paper",
        background = Color(0xFFFDF6E3),
        baseText = Color(0xFF586E75),
        keyColor = Color(0xFF268BD2),
        stringColor = Color(0xFF2AA198),
        numberColor = Color(0xFFD33682),
        booleanColor = Color(0xFFB58900),
        braceColor = Color(0xFF93A1A1)
    )
}

object JsonSyntaxHighlighter {
    private val tokenRegex = Regex(
        """("(?:\\.|[^"\\])*")\s*:|("(?:\\.|[^"\\])*")|\b(true|false|null)\b|(-?\d+(?:\.\d+)?)|([\[\]{},:])"""
    )

    fun highlight(code: String, theme: CodeEditorTheme): AnnotatedString {
        return buildAnnotatedString {
            append(code)
            addStyle(SpanStyle(color = theme.baseText), 0, code.length)
            tokenRegex.findAll(code).forEach { match ->
                when {
                    match.groups[1] != null -> {
                        val g = match.groups[1]!!
                        addStyle(SpanStyle(color = theme.keyColor), g.range.first, g.range.last + 1)
                    }
                    match.groups[2] != null -> {
                        val g = match.groups[2]!!
                        addStyle(SpanStyle(color = theme.stringColor), g.range.first, g.range.last + 1)
                    }
                    match.groups[3] != null -> {
                        val g = match.groups[3]!!
                        addStyle(SpanStyle(color = theme.booleanColor), g.range.first, g.range.last + 1)
                    }
                    match.groups[4] != null -> {
                        val g = match.groups[4]!!
                        addStyle(SpanStyle(color = theme.numberColor), g.range.first, g.range.last + 1)
                    }
                    match.groups[5] != null -> {
                        val g = match.groups[5]!!
                        addStyle(SpanStyle(color = theme.braceColor), g.range.first, g.range.last + 1)
                    }
                }
            }
        }
    }
}
