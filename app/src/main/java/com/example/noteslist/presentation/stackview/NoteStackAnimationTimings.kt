package com.example.noteslist.presentation.stackview

import kotlin.math.max

/**
 * Единая точка расчета таймингов для wave-анимации [NoteStackView].
 */
internal object NoteStackAnimationTimings {

    /**
     * Общая длительность фазы движения карточек без анимации кнопки.
     *
     * Формула:
     * - base + n * step, но не более max;
     * - если волне нужно больше времени из-за стартовых задержек, берём это значение,
     *   чтобы последний элемент не получил нулевую длительность.
     */
    fun sharedPhaseDuration(noteCount: Int): Long {
        val calculatedDuration = (NoteStackDefaults.EXPAND_BASE_DURATION_MS +
            noteCount * NoteStackDefaults.EXPAND_STEP_DURATION_MS)
            .coerceAtMost(NoteStackDefaults.EXPAND_MAX_DURATION_MS)
        val lastStartDelay = ((noteCount - 1).coerceAtLeast(0) *
            NoteStackDefaults.EXPAND_START_DELAY_STEP_MS)
        return max(calculatedDuration, lastStartDelay)
    }

    fun childStartDelay(order: Int): Long {
        return order.toLong() * NoteStackDefaults.EXPAND_START_DELAY_STEP_MS
    }

    fun childDuration(sharedPhaseDuration: Long, childStartDelay: Long): Long {
        return (sharedPhaseDuration - childStartDelay).coerceAtLeast(0L)
    }
}
