package com.example.noteslist.presentation.stackview

/**
 * Внутреннее состояние анимации [NoteStackView].
 *
 * Нужен, чтобы:
 * - не держать несколько булевых флагов одновременно;
 * - явно понимать, какой переход сейчас выполняется;
 * - не сбивать текущую анимацию обычным rebind из RecyclerView.
 */
internal enum class NoteStackAnimationState {
    IDLE,
    PENDING_EXPAND,
    EXPANDING,
    PENDING_COLLAPSE,
    COLLAPSING,
}
