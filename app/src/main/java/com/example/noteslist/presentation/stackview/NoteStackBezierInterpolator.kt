package com.example.noteslist.presentation.stackview

import android.animation.TimeInterpolator
import android.view.animation.PathInterpolator

/**
 * Интерполятор для анимации раскрытия стопки.
 *
 * Повторяет кривую `cubic-bezier(0.4, 0.1, 0.2, 1)` через внутренний [PathInterpolator].
 */
class NoteStackBezierInterpolator : TimeInterpolator {
    private val delegate = PathInterpolator(0.4f, 0.1f, 0.2f, 1f)

    override fun getInterpolation(input: Float): Float {
        return delegate.getInterpolation(input)
    }
}
