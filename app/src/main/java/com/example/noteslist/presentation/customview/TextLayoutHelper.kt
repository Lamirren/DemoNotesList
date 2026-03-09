package com.example.noteslist.presentation.customview

import android.text.TextPaint

object TextLayoutHelper {

    data class TextLayoutResult(
        val lines: List<String>,
        val isTruncated: Boolean
    )

    /**
     * Строит текст максимум в maxLines строк.
     * Последняя видимая строка заполняется максимально плотно.
     * Если текст не влез - добавляется многоточие.
     */
    fun buildTextLayout(
        text: String,
        paint: TextPaint,
        maxWidth: Float,
        maxLines: Int
    ): TextLayoutResult {
        if (text.isBlank() || maxWidth <= 0f || maxLines <= 0) {
            return TextLayoutResult(
                lines = emptyList(),
                isTruncated = false
            )
        }

        val words = text.trim().split(Regex("\\s+"))
        val lines = mutableListOf<String>()
        var currentLine = ""

        for (word in words) {
            val candidate = if (currentLine.isEmpty()) {
                word
            } else {
                "$currentLine $word"
            }

            // Слово/фраза влезает в текущую строку
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
                continue
            }

            // Если текущая строка пустая, значит не влезает даже одно длинное слово
            if (currentLine.isEmpty()) {
                val truncatedWord = ellipsize(word, paint, maxWidth)
                lines += truncatedWord

                val isTruncated = true
                return TextLayoutResult(
                    lines = lines.take(maxLines),
                    isTruncated = isTruncated
                )
            }

            // Если это уже последняя доступная строка — обрезаем её аккуратно
            if (lines.size == maxLines - 1) {
                val truncatedLine = ellipsize(currentLine, paint, maxWidth)
                lines += truncatedLine

                return TextLayoutResult(
                    lines = lines,
                    isTruncated = true
                )
            }

            // Иначе фиксируем строку и начинаем новую
            lines += currentLine
            currentLine = word
        }

        if (currentLine.isNotEmpty() && lines.size < maxLines) {
            lines += currentLine
        }

        return TextLayoutResult(
            lines = lines,
            isTruncated = false
        )
    }

    /**
     * Обрезает одну строку с многоточием
     */
    fun ellipsize(
        source: String,
        paint: TextPaint,
        maxWidth: Float
    ): String {
        if (source.isEmpty() || maxWidth <= 0f) return ""

        val ellipsis = " …"

        if (paint.measureText(source) <= maxWidth) {
            return source
        }

        var result = source
        while (result.isNotEmpty() && paint.measureText(result + ellipsis) > maxWidth) {
            result = result.dropLast(1)
        }

        return result.trimEnd() + ellipsis
    }
}