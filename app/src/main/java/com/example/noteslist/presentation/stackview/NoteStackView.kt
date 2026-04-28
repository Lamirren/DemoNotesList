package com.example.noteslist.presentation.stackview

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewGroup
import androidx.core.content.withStyledAttributes
import androidx.core.view.doOnNextLayout
import androidx.core.view.isNotEmpty
import com.example.noteslist.R
import com.example.noteslist.domain.settings.StackSettings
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

    private var pendingExpandedChangeNotification: Boolean? = null
    private var pendingNotifyOnNextLayout: Boolean? = null
    private var shouldSettleOnNextLayout: Boolean = false

    private var animationState: NoteStackAnimationState = NoteStackAnimationState.IDLE
    private var animatedHeightOverride: Int? = null
    private var stackAnimator: AnimatorSet? = null
    private var currentNotesSignature: Int? = null

    var onExpandedChanged: ((Boolean) -> Unit)? = null

    fun setStackSettings(settings: StackSettings) {
        val newSpacingPx = dp(settings.stackSpacingDp.toFloat()).toInt()
        val newMaxVisible = settings.stackMaxVisible.coerceAtLeast(1)
        if (stackSpacingPx != newSpacingPx || stackMaxVisible != newMaxVisible) {
            stackSpacingPx = newSpacingPx
            stackMaxVisible = newMaxVisible
            currentNotesSignature = null
            requestLayout()
            invalidate()
        }
    }

    private val stackInterpolator = NoteStackBezierInterpolator()

    private val collapseButton: CollapseButtonView by lazy {
        CollapseButtonView(context).apply {
            isClickable = true
            isFocusable = true
            setOnClickListener {
                if (!isAnimationRunning()) {
                    collapseWithAnimation()
                }
            }
        }
    }

    init {
        readAttrs(attrs)

        isClickable = true
        isFocusable = true
        clipChildren = false
        clipToPadding = false

        setOnClickListener {
            if (!expanded && !isAnimationRunning()) {
                expandWithAnimation()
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
     *
     * @param contentSignature нужен, чтобы обычный rebind того же самого элемента списка
     * не пересоздавал дочерние View и не сбивал текущую анимацию.
     */
    fun setNotes(
        noteViewsWithDate: List<Pair<View, LocalDateTime>>,
        contentSignature: Int,
    ) {
        if (currentNotesSignature == contentSignature && isNotEmpty()) {
            return
        }

        currentNotesSignature = contentSignature
        cancelRunningAnimations()
        resetAnimationState()
        removeAllViews()

        val sorted = noteViewsWithDate.sortedBy { it.second }

        sorted.forEach { (view, _) ->
            addView(view)
        }

        if (expanded) {
            addCollapseButtonIfNeeded()
            prepareCollapseButtonForExpandedState()
        }

        requestLayout()
    }


    /**
     * Применяет состояние, пришедшее снаружи.
     *
     * При переходе `false -> true` запускается анимация раскрытия.
     * При переходе `true -> false` стопка схлопывается сразу.
     */
    fun setExpanded(expanded: Boolean) {
        if (isTransitioningTo(expanded)) return
        if (this.expanded == expanded && !isAnimationRunning()) return

        pendingExpandedChangeNotification = null
        cancelRunningAnimations()
        resetAnimationState()
        this.expanded = expanded

        if (expanded) {
            addCollapseButtonIfNeeded()
            prepareCollapseButtonForExpandedState()
        } else {
            removeCollapseButtonIfNeeded()
            resetChildTranslations()
        }

        requestLayout()
        invalidate()
    }

    /**
     * Запускает анимацию раскрытия по пользовательскому действию.
     */
    fun expandWithAnimation() {
        if (expanded || isAnimationRunning()) return

        cancelRunningAnimations()
        resetAnimationState()
        pendingExpandedChangeNotification = true
        expanded = true
        addCollapseButtonIfNeeded()
        prepareCollapseButtonForAnimation()
        animationState = NoteStackAnimationState.PENDING_EXPAND
        requestLayout()
    }

    /**
     * Запускает обратную анимацию сворачивания по пользовательскому действию.
     */
    fun collapseWithAnimation() {
        if (!expanded || isAnimationRunning()) return

        cancelRunningAnimations()
        resetAnimationState()
        pendingExpandedChangeNotification = false
        expanded = false
        addCollapseButtonIfNeeded()
        prepareCollapseButtonForExpandedState()
        animationState = NoteStackAnimationState.PENDING_COLLAPSE
        requestLayout()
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
            MeasureSpec.EXACTLY,
        )

        val noteChildren = getNoteChildren()
        val expandedChildren = noteChildren.asReversed()

        noteChildren.forEach { child ->
            measureChild(child, childWidthSpec, heightMeasureSpec)
        }

        val collapseButtonHeight = if (collapseButton.parent == this) {
            measureChild(collapseButton, childWidthSpec, heightMeasureSpec)
            collapseButton.measuredHeight
        } else {
            null
        }

        val calculator = createLayoutCalculator()
        val desiredHeight = animatedHeightOverride ?: when {
            shouldUseExpandedLayout() && animationState == NoteStackAnimationState.PENDING_EXPAND -> {
                calculator.calculateCollapsedHeight(noteChildren)
            }
            shouldUseExpandedLayout() -> {
                calculator.calculateExpandedHeight(expandedChildren, collapseButtonHeight)
            }
            else -> {
                calculator.calculateCollapsedHeight(noteChildren)
            }
        }

        setMeasuredDimension(
            measuredWidth,
            resolveSize(desiredHeight, heightMeasureSpec),
        )
    }

    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        val noteChildren = getNoteChildren()
        val expandedChildren = noteChildren.asReversed()
        val parentLeft = paddingLeft
        val parentRight = width - paddingRight

        if (shouldUseExpandedLayout()) {
            layoutExpandedChildren(
                expandedChildren = expandedChildren,
                parentLeft = parentLeft,
                parentRight = parentRight,
            )

            when (animationState) {
                NoteStackAnimationState.PENDING_EXPAND -> if (noteChildren.isNotEmpty()) {
                    startExpandAnimation(noteChildren)
                }
                NoteStackAnimationState.PENDING_COLLAPSE -> if (noteChildren.isNotEmpty()) {
                    startCollapseAnimation(noteChildren)
                }
                else -> Unit
            }
        } else {
            layoutCollapsedChildren(
                noteChildren = noteChildren,
                parentLeft = parentLeft,
                parentRight = parentRight,
            )
        }
    }

    /**
     * Раскладывает карточки по конечным позициям expanded-состояния.
     */
    private fun layoutExpandedChildren(
        expandedChildren: List<View>,
        parentLeft: Int,
        parentRight: Int,
    ) {
        val expandedItemSpacing = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt()
        var currentTop = paddingTop

        expandedChildren.forEachIndexed { index, child ->
            child.visibility = VISIBLE
            child.layout(
                parentLeft,
                currentTop,
                parentRight,
                currentTop + child.measuredHeight,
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
                currentTop + collapseButton.measuredHeight,
            )
        }
    }

    /**
     * Раскладывает свернутую стопку так, чтобы нижние карточки выглядывали сверху.
     */
    private fun layoutCollapsedChildren(
        noteChildren: List<View>,
        parentLeft: Int,
        parentRight: Int,
    ) {
        val calculator = createLayoutCalculator()
        val visibleCollapsedCount = calculator.visibleCollapsedCount(noteChildren.size)
        val visibleChildren = noteChildren.takeLast(visibleCollapsedCount)

        visibleChildren.forEachIndexed { index, child ->
            child.visibility = VISIBLE
            val top = calculator.collapsedVisibleTopForIndex(index)
            child.layout(
                parentLeft,
                top,
                parentRight,
                top + child.measuredHeight,
            )
        }

        noteChildren.dropLast(visibleCollapsedCount).forEach { child ->
            child.visibility = GONE
        }

        if (collapseButton.parent == this) {
            collapseButton.layout(0, 0, 0, 0)
        }
    }

    /**
     * Запускает wave-анимацию раскрытия.
     *
     * Анимация стартует сверху вниз по collapsed-стопке:
     * сначала верхняя видимая карточка, затем каждая следующая ниже.
     * Для скрытых карточек стартовая позиция рассчитывается так,
     * будто они уже стоят под последней видимой карточкой.
     */
    private fun startExpandAnimation(noteChildren: List<View>) {
        animationState = NoteStackAnimationState.EXPANDING

        val calculator = createLayoutCalculator()
        val collapsedHeight = calculator.calculateCollapsedHeight(noteChildren)
        val elementPhaseDuration = NoteStackAnimationTimings.sharedPhaseDuration(noteChildren.size)
        val expandedHeight = calculator.calculateExpandedHeight(
            expandedChildren = noteChildren.asReversed(),
            collapseButtonHeight = collapseButton.measuredHeight,
        )

        animatedHeightOverride = collapsedHeight

        val animators = ArrayList<Animator>(noteChildren.size + 4)

        noteChildren.forEachIndexed { childIndex, child ->
            child.visibility = VISIBLE

            val startTop = calculator.collapsedVirtualTopForChild(
                childIndex = childIndex,
                childCount = noteChildren.size,
            )
            val startTranslation = (startTop - child.top).toFloat()
            child.translationY = startTranslation

            val childStartDelay = NoteStackAnimationTimings.childStartDelay(
                calculator.expandOrderForChild(
                    childIndex = childIndex,
                    childCount = noteChildren.size,
                ),
            )
            val childDuration = NoteStackAnimationTimings.childDuration(
                sharedPhaseDuration = elementPhaseDuration,
                childStartDelay = childStartDelay,
            )

            if (startTranslation != 0f) {
                animators += ObjectAnimator.ofFloat(
                    child,
                    TRANSLATION_Y,
                    startTranslation,
                    0f,
                ).apply {
                    startDelay = childStartDelay
                    duration = childDuration
                    interpolator = stackInterpolator
                }
            }
        }

        animators += ValueAnimator.ofInt(collapsedHeight, expandedHeight).apply {
            duration = elementPhaseDuration
            interpolator = stackInterpolator
            addUpdateListener { animator ->
                animatedHeightOverride = animator.animatedValue as Int
                requestLayout()
            }
        }

        if (collapseButton.parent == this) {
            animators += AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(collapseButton, ALPHA, 0f, 1f),
                    ObjectAnimator.ofFloat(
                        collapseButton,
                        SCALE_X,
                        NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE,
                        1f,
                    ),
                    ObjectAnimator.ofFloat(
                        collapseButton,
                        SCALE_Y,
                        NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE,
                        1f,
                    ),
                )
                startDelay = elementPhaseDuration + NoteStackDefaults.COLLAPSE_BUTTON_DELAY_MS
                duration = NoteStackDefaults.COLLAPSE_BUTTON_ANIMATION_DURATION_MS
                interpolator = stackInterpolator
            }
        }

        startAnimator(
            animators = animators,
            onEnd = ::finishExpandAnimation,
        )
    }

    /**
     * Запускает обратную wave-анимацию сворачивания.
     *
     * Порядок обратный раскрытию: сначала уходят нижние элементы,
     * затем волна доходит до верхней карточки, которая остается видимой сверху.
     */
    private fun startCollapseAnimation(noteChildren: List<View>) {
        animationState = NoteStackAnimationState.COLLAPSING

        val calculator = createLayoutCalculator()
        val collapsedHeight = calculator.calculateCollapsedHeight(noteChildren)
        val elementPhaseDuration = NoteStackAnimationTimings.sharedPhaseDuration(noteChildren.size)
        val expandedHeight = calculator.calculateExpandedHeight(
            expandedChildren = noteChildren.asReversed(),
            collapseButtonHeight = collapseButton.measuredHeight,
        )

        animatedHeightOverride = expandedHeight
        collapseButton.alpha = 1f
        collapseButton.scaleX = 1f
        collapseButton.scaleY = 1f

        val animators = ArrayList<Animator>(noteChildren.size + 4)

        noteChildren.forEachIndexed { childIndex, child ->
            child.visibility = VISIBLE
            child.translationY = 0f

            val endTop = calculator.collapsedVirtualTopForChild(
                childIndex = childIndex,
                childCount = noteChildren.size,
            )
            val endTranslation = (endTop - child.top).toFloat()
            val childStartDelay = NoteStackAnimationTimings.childStartDelay(
                calculator.collapseOrderForChild(
                    childIndex = childIndex,
                    childCount = noteChildren.size,
                ),
            )
            val childDuration = NoteStackAnimationTimings.childDuration(
                sharedPhaseDuration = elementPhaseDuration,
                childStartDelay = childStartDelay,
            )

            if (endTranslation != 0f) {
                animators += ObjectAnimator.ofFloat(
                    child,
                    TRANSLATION_Y,
                    0f,
                    endTranslation,
                ).apply {
                    startDelay = childStartDelay
                    duration = childDuration
                    interpolator = stackInterpolator
                }
            }
        }

        animators += ValueAnimator.ofInt(expandedHeight, collapsedHeight).apply {
            duration = elementPhaseDuration
            interpolator = stackInterpolator
            addUpdateListener { animator ->
                animatedHeightOverride = animator.animatedValue as Int
                requestLayout()
            }
        }

        if (collapseButton.parent == this) {
            animators += AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(collapseButton, ALPHA, 1f, 0f),
                    ObjectAnimator.ofFloat(
                        collapseButton,
                        SCALE_X,
                        1f,
                        NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE,
                    ),
                    ObjectAnimator.ofFloat(
                        collapseButton,
                        SCALE_Y,
                        1f,
                        NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE,
                    ),
                )
                duration = NoteStackDefaults.COLLAPSE_BUTTON_ANIMATION_DURATION_MS
                interpolator = stackInterpolator
            }
        }

        startAnimator(
            animators = animators,
            onEnd = ::finishCollapseAnimation,
        )
    }

    private fun startAnimator(
        animators: List<Animator>,
        onEnd: (cancelled: Boolean) -> Unit
    ) {
        stackAnimator = AnimatorSet().apply {
            playTogether(animators)
            addListener(object : AnimatorListenerAdapter() {
                private var cancelled = false

                override fun onAnimationCancel(animation: Animator) {
                    cancelled = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    onEnd(cancelled)
                }
            })
            start()
        }
    }

    /**
     * Завершает анимацию раскрытия и приводит view к стабильному состоянию.
     */
    private fun finishExpandAnimation(cancelled: Boolean) {
        stackAnimator = null
        if (animationState == NoteStackAnimationState.EXPANDING) {
            animationState = NoteStackAnimationState.IDLE
        }

        animatedHeightOverride = null

        val shouldNotify = !cancelled && expanded && pendingExpandedChangeNotification == true
        pendingExpandedChangeNotification = null

        if (!cancelled) {
            shouldSettleOnNextLayout = true
        }
        if (shouldNotify) {
            pendingNotifyOnNextLayout = true
        }

        requestLayout()
        schedulePostAnimationSettleIfNeeded()
    }

    /**
     * Завершает анимацию сворачивания и приводит view к стабильному collapsed-состоянию.
     */
    private fun finishCollapseAnimation(cancelled: Boolean) {
        stackAnimator = null
        if (animationState == NoteStackAnimationState.COLLAPSING) {
            animationState = NoteStackAnimationState.IDLE
        }

        animatedHeightOverride = null

        val shouldNotify = !cancelled && !expanded && pendingExpandedChangeNotification == false
        pendingExpandedChangeNotification = null

        if (!cancelled) {
            shouldSettleOnNextLayout = true
        }
        if (shouldNotify) {
            pendingNotifyOnNextLayout = false
        }

        requestLayout()
        schedulePostAnimationSettleIfNeeded()
    }

    private fun createLayoutCalculator(): NoteStackLayoutCalculator {
        return NoteStackLayoutCalculator(
            stackSpacingPx = stackSpacingPx,
            stackMaxVisible = stackMaxVisible,
            expandedItemSpacingPx = dp(NoteStackDefaults.EXPANDED_ITEM_SPACING_DP).toInt(),
            paddingTop = paddingTop,
            paddingBottom = paddingBottom,
        )
    }

    private fun prepareCollapseButtonForAnimation() {
        collapseButton.alpha = 0f
        collapseButton.scaleX = NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE
        collapseButton.scaleY = NoteStackDefaults.COLLAPSE_BUTTON_START_SCALE
    }

    private fun prepareCollapseButtonForExpandedState() {
        collapseButton.alpha = 1f
        collapseButton.scaleX = 1f
        collapseButton.scaleY = 1f
    }

    private fun resetChildTranslations() {
        getNoteChildren().forEach { child ->
            child.translationY = 0f
        }
    }

    private fun shouldUseExpandedLayout(): Boolean {
        return expanded ||
                animationState == NoteStackAnimationState.PENDING_COLLAPSE ||
                animationState == NoteStackAnimationState.COLLAPSING
    }

    private fun isAnimationRunning(): Boolean {
        return animationState != NoteStackAnimationState.IDLE
    }

    private fun isTransitioningTo(expanded: Boolean): Boolean {
        return if (expanded) {
            animationState == NoteStackAnimationState.PENDING_EXPAND ||
                    animationState == NoteStackAnimationState.EXPANDING
        } else {
            animationState == NoteStackAnimationState.PENDING_COLLAPSE ||
                    animationState == NoteStackAnimationState.COLLAPSING
        }
    }

    private fun resetAnimationState() {
        animationState = NoteStackAnimationState.IDLE
        animatedHeightOverride = null
        pendingExpandedChangeNotification = null
        pendingNotifyOnNextLayout = null
        shouldSettleOnNextLayout = false
    }

    private fun cancelRunningAnimations() {
        stackAnimator?.cancel()
        stackAnimator = null
    }

    override fun onDetachedFromWindow() {
        cancelRunningAnimations()
        super.onDetachedFromWindow()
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

    private fun schedulePostAnimationSettleIfNeeded() {
        if (!shouldSettleOnNextLayout && pendingNotifyOnNextLayout == null) return

        doOnNextLayout {
            if (shouldSettleOnNextLayout) {
                shouldSettleOnNextLayout = false
                resetChildTranslations()

                if (!expanded) {
                    removeCollapseButtonIfNeeded()
                } else if (collapseButton.parent == this) {
                    prepareCollapseButtonForExpandedState()
                }
            }

            pendingNotifyOnNextLayout?.let { value ->
                pendingNotifyOnNextLayout = null
                onExpandedChanged?.invoke(value)
            }
        }
    }

    fun isExpanded(): Boolean = expanded
}