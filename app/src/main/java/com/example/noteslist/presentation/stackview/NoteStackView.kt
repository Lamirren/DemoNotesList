package com.example.noteslist.presentation.stackview

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import androidx.core.content.withStyledAttributes
import com.example.noteslist.R
import com.example.noteslist.presentation.ext.dp
import java.time.LocalDateTime

class NoteStackView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : ViewGroup(context, attrs) {

    /**
     * В collapsed-состоянии это высота "выглядывающего" куска нижней карточки
     */
    private var stackSpacingPx: Int = dp(NoteStackDefaults.STACK_SPACING_DP).toInt()

    /**
     * Максимум карточек, которые вообще показываем в collapsed-состоянии.
     * Остальные остаются в памяти, но не участвуют в layout.
     */
    private var stackMaxVisible: Int = NoteStackDefaults.STACK_MAX_VISIBLE

    private var expanded: Boolean = false

    var onExpandedChanged: ((Boolean) -> Unit)? = null

    private val collapseButton: CollapseButtonView by lazy {
        CollapseButtonView(context).apply {
            isClickable = true
            isFocusable = true
            setOnClickListener {
                setExpanded(false)
            }
        }
    }

    init {
        readAttrs(attrs)

        isClickable = true
        isFocusable = true

        setOnClickListener {
            if (!expanded) {
                setExpanded(true)
            }
        }
    }

    /**
     * На вход приходит список View + дата создания
     *
     * Важно:
     * - сортируем ОТ СТАРОЙ к НОВОЙ
     * - старые добавляются раньше и оказываются ниже по z-order
     * - свежие добавляются позже и рисуются поверх
     *
     * Благодаря этому в collapsed-состоянии:
     * - самая свежая заметка оказывается сверху
     * - от нижних виден только верхний кусок (заголовок)
     */
    fun setNotes(noteViewsWithDate: List<Pair<View, LocalDateTime>>) {
        removeAllViews()

        val sorted = noteViewsWithDate.sortedBy { it.second }

        sorted.forEach { (view, _) ->
            addView(view)
        }

        if (expanded) {
            addCollapseButtonIfNeeded()
        }

        requestLayout()
    }

    fun setExpanded(expanded: Boolean) {
        if (this.expanded == expanded) return

        this.expanded = expanded

        if (this.expanded) {
            addCollapseButtonIfNeeded()
        } else {
            removeCollapseButtonIfNeeded()
        }

        requestLayout()
        invalidate()
    }

    private fun addCollapseButtonIfNeeded() {
        if (collapseButton.parent != this) {
            addView(collapseButton)
        }
    }

    private fun removeCollapseButtonIfNeeded() {
        if (collapseButton.parent == this) {
            removeView(collapseButton)
        }
    }

    private fun readAttrs(attrs: AttributeSet?) {
        context.withStyledAttributes(attrs, R.styleable.NoteStackView) {
            stackSpacingPx = getDimension(
                R.styleable.NoteStackView_stackSpacing,
                stackSpacingPx.toFloat()
            ).toInt()

            stackMaxVisible = getInt(
                R.styleable.NoteStackView_stackMaxVisible,
                stackMaxVisible
            )
        }
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val measuredWidth = resolveSize(suggestedMinimumWidth, widthMeasureSpec)
        val childWidthSpec = MeasureSpec.makeMeasureSpec(
            measuredWidth - paddingLeft - paddingRight,
            MeasureSpec.EXACTLY
        )

        val noteChildren = getNoteChildren()
        val visibleCollapsedCount = minOf(noteChildren.size, stackMaxVisible)

        var desiredHeight = paddingTop + paddingBottom

        if (expanded) {
            val expandedItemSpacing = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt()

            noteChildren.forEachIndexed { index, child ->
                measureChild(
                    child,
                    childWidthSpec,
                    heightMeasureSpec
                )
                desiredHeight += child.measuredHeight

                if (index != noteChildren.lastIndex) {
                    desiredHeight += expandedItemSpacing
                }
            }

            if (collapseButton.parent == this) {
                measureChild(
                    collapseButton,
                    childWidthSpec,
                    heightMeasureSpec
                )

                if (noteChildren.isNotEmpty()) {
                    desiredHeight += expandedItemSpacing
                }

                desiredHeight += collapseButton.measuredHeight
            }
        } else {
            noteChildren.takeLast(visibleCollapsedCount).forEach { child ->
                measureChild(
                    child,
                    childWidthSpec,
                    heightMeasureSpec
                )
            }

            val topCardHeight = noteChildren
                .lastOrNull()
                ?.measuredHeight
                ?: 0

            desiredHeight += topCardHeight
            desiredHeight += (visibleCollapsedCount - 1).coerceAtLeast(0) * stackSpacingPx

            // Остальные тоже можно промерить заранее, чтобы не было скачков при expand
            noteChildren.drop(visibleCollapsedCount).forEach { child ->
                measureChild(
                    child,
                    childWidthSpec,
                    heightMeasureSpec
                )
            }
        }

        setMeasuredDimension(
            measuredWidth,
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val noteChildren = getNoteChildren()
        val parentLeft = paddingLeft
        val parentRight = width - paddingRight
        var currentTop = paddingTop

        if (expanded) {
            val expandedItemSpacing = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt()

            // Элементы, скрытые в collapsed-состоянии через GONE,
            // при раскрытии нужно явно вернуть в VISIBLE
            val expandedChildren = noteChildren.asReversed()

            expandedChildren.forEachIndexed { index, child ->
                child.visibility = VISIBLE
                child.layout(
                    parentLeft,
                    currentTop,
                    parentRight,
                    currentTop + child.measuredHeight
                )

                currentTop += child.measuredHeight

                if (index != expandedChildren.lastIndex) {
                    currentTop += expandedItemSpacing
                }
            }

            if (collapseButton.parent == this) {
                if (expandedChildren.isNotEmpty()) {
                    currentTop += expandedItemSpacing
                }

                collapseButton.layout(
                    parentLeft,
                    currentTop,
                    parentRight,
                    currentTop + collapseButton.measuredHeight
                )
            }
        } else {
            val visibleCollapsedCount = minOf(noteChildren.size, stackMaxVisible)
            val visibleChildren = noteChildren.takeLast(visibleCollapsedCount)

            visibleChildren.forEachIndexed { index, child ->
                child.visibility = VISIBLE

                val top = currentTop + index * stackSpacingPx

                child.layout(
                    parentLeft,
                    top,
                    parentRight,
                    top + child.measuredHeight
                )
            }

            // Скрываем остальные, но не удаляем
            val hiddenChildren = noteChildren.dropLast(visibleCollapsedCount)
            hiddenChildren.forEach { child ->
                child.visibility = GONE
            }

            if (collapseButton.parent == this) {
                collapseButton.layout(0, 0, 0, 0)
            }
        }
    }

    /**
     * Берем только реальные заметки, без кнопки "Свернуть".
     */
    private fun getNoteChildren(): List<View> {
        val result = ArrayList<View>(childCount)
        for (index in 0 until childCount) {
            val child = getChildAt(index)
            if (child != collapseButton) {
                result += child
            }
        }
        return result
    }

    fun isExpanded(): Boolean = expanded
}