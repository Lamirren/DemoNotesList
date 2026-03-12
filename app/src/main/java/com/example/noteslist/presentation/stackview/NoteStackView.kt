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

    private var stackSpacingPx: Int = dp(NoteStackDefaults.STACK_SPACING_DP).toInt()
    private var stackMaxVisible: Int = NoteStackDefaults.STACK_MAX_VISIBLE

    private var expanded: Boolean = false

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
     * Заполняем стек уже готовыми NoteView.
     * Сортировка по времени - свежие сверху.
     */
    fun setNotes(noteViewsWithDate: List<Pair<View, LocalDateTime>>) {
        removeAllViews()

        val sorted = noteViewsWithDate.sortedByDescending { it.second }
        sorted.forEach { (view, _) ->
            addView(view)
        }

        if (expanded) {
            addCollapseButtonIfNeeded()
        }

        requestLayout()
    }

    fun setExpanded(expanded: Boolean) {
        if (this@NoteStackView.expanded == expanded) return

        this@NoteStackView.expanded = expanded

        if (this@NoteStackView.expanded) {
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
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val exactChildWidthSpec = MeasureSpec.makeMeasureSpec(width, MeasureSpec.EXACTLY)

        val noteChildren = getNoteChildren()
        val visibleCollapsedCount = minOf(noteChildren.size, stackMaxVisible)

        var desiredHeight = paddingTop + paddingBottom

        if (expanded) {
            val expandedItemSpacing = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt()

            noteChildren.forEachIndexed { index, child ->
                measureChild(child, exactChildWidthSpec, heightMeasureSpec)
                desiredHeight += child.measuredHeight

                if (index != noteChildren.lastIndex) {
                    desiredHeight += expandedItemSpacing
                }
            }

            if (collapseButton.parent == this) {
                if (noteChildren.isNotEmpty()) {
                    desiredHeight += expandedItemSpacing
                }
                measureChild(collapseButton, exactChildWidthSpec, heightMeasureSpec)
                desiredHeight += collapseButton.measuredHeight
            }
        } else {
            var topChildHeight = 0

            noteChildren.take(visibleCollapsedCount).forEachIndexed { index, child ->
                measureChild(child, exactChildWidthSpec, heightMeasureSpec)
                if (index == 0) {
                    topChildHeight = child.measuredHeight
                }
            }

            desiredHeight += topChildHeight
            desiredHeight += (visibleCollapsedCount - 1).coerceAtLeast(0) * stackSpacingPx

            // Остальные тоже можно промерить, чтобы не было сюрпризов при переключении состояния
            noteChildren.drop(visibleCollapsedCount).forEach { child ->
                measureChild(child, exactChildWidthSpec, heightMeasureSpec)
            }
        }

        setMeasuredDimension(
            resolveSize(width, widthMeasureSpec),
            resolveSize(desiredHeight, heightMeasureSpec)
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val noteChildren = getNoteChildren()
        val width = r - l
        var currentTop = paddingTop

        if (expanded) {
            val expandedItemSpacing = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt()

            // Элементы, скрытые в collapsed-состоянии через GONE,
            // при раскрытии нужно явно вернуть в VISIBLE
            noteChildren.forEachIndexed { index, child ->
                child.visibility = VISIBLE
                child.layout(
                    paddingLeft,
                    currentTop,
                    width - paddingRight,
                    currentTop + child.measuredHeight
                )
                currentTop += child.measuredHeight

                if (index != noteChildren.lastIndex) {
                    currentTop += expandedItemSpacing
                }
            }

            if (collapseButton.parent == this) {
                if (noteChildren.isNotEmpty()) {
                    currentTop += expandedItemSpacing
                }

                collapseButton.layout(
                    paddingLeft,
                    currentTop,
                    width - paddingRight,
                    currentTop + collapseButton.measuredHeight
                )
            }
        } else {
            val visibleCollapsedCount = minOf(noteChildren.size, stackMaxVisible)

            noteChildren.take(visibleCollapsedCount).forEachIndexed { index, child ->
                val top = currentTop + index * stackSpacingPx

                child.layout(
                    paddingLeft,
                    top,
                    width - paddingRight,
                    top + child.measuredHeight
                )
            }

            // Скрываем остальные, но не удаляем
            noteChildren.drop(visibleCollapsedCount).forEach { child ->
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