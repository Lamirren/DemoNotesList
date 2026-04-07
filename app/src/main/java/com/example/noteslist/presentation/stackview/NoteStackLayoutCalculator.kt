package com.example.noteslist.presentation.stackview

import android.view.View

/**
 * Чистые расчеты геометрии и порядка wave-анимации для [NoteStackView].
 *
 * Этот класс не трогает реальные [View] и не управляет анимацией.
 * Он только считает размеры, позиции и порядок старта элементов.
 */
internal class NoteStackLayoutCalculator(
    private val stackSpacingPx: Int,
    private val stackMaxVisible: Int,
    private val expandedItemSpacingPx: Int,
    private val paddingTop: Int,
    private val paddingBottom: Int,
) {

    fun visibleCollapsedCount(noteCount: Int): Int {
        return minOf(noteCount, stackMaxVisible)
    }

    fun calculateCollapsedHeight(noteChildren: List<View>): Int {
        val visibleCollapsedCount = visibleCollapsedCount(noteChildren.size)
        val topCardHeight = noteChildren.lastOrNull()?.measuredHeight ?: 0
        return paddingTop +
            paddingBottom +
            topCardHeight +
            (visibleCollapsedCount - 1).coerceAtLeast(0) * stackSpacingPx
    }

    fun calculateExpandedHeight(
        expandedChildren: List<View>,
        collapseButtonHeight: Int?,
    ): Int {
        var desiredHeight = paddingTop + paddingBottom

        expandedChildren.forEachIndexed { index, child ->
            desiredHeight += child.measuredHeight
            if (index != expandedChildren.lastIndex) {
                desiredHeight += expandedItemSpacingPx
            }
        }

        if (collapseButtonHeight != null) {
            if (expandedChildren.isNotEmpty()) {
                desiredHeight += expandedItemSpacingPx
            }
            desiredHeight += collapseButtonHeight
        }

        return desiredHeight
    }

    fun collapsedVisibleTopForIndex(index: Int): Int {
        return paddingTop + index * stackSpacingPx
    }

    /**
     * Виртуальная collapsed-позиция карточки.
     *
     * Для видимых карточек это реальный top в collapsed-состоянии.
     * Для скрытых — позиция ниже последней видимой карточки,
     * чтобы элемент оставался частью общей волны.
     */
    fun collapsedVirtualTopForChild(childIndex: Int, childCount: Int): Int {
        val visibleCollapsedCount = visibleCollapsedCount(childCount)
        val firstVisibleIndex = (childCount - visibleCollapsedCount).coerceAtLeast(0)

        return if (childIndex >= firstVisibleIndex) {
            val visibleIndex = childIndex - firstVisibleIndex
            collapsedVisibleTopForIndex(visibleIndex)
        } else {
            val hiddenIndexFromNearestVisible = firstVisibleIndex - 1 - childIndex
            paddingTop + (visibleCollapsedCount + hiddenIndexFromNearestVisible) * stackSpacingPx
        }
    }

    /**
     * Порядок старта карточек при раскрытии сверху вниз.
     */
    fun expandOrderForChild(childIndex: Int, childCount: Int): Int {
        val visibleCollapsedCount = visibleCollapsedCount(childCount)
        val firstVisibleIndex = (childCount - visibleCollapsedCount).coerceAtLeast(0)

        return if (childIndex >= firstVisibleIndex) {
            childIndex - firstVisibleIndex
        } else {
            visibleCollapsedCount + (firstVisibleIndex - 1 - childIndex)
        }
    }

    /**
     * Обратный порядок старта карточек для сворачивания.
     */
    fun collapseOrderForChild(childIndex: Int, childCount: Int): Int {
        return (childCount - 1) - expandOrderForChild(
            childIndex = childIndex,
            childCount = childCount,
        )
    }
}
