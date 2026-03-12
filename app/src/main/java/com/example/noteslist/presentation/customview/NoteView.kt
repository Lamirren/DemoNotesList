package com.example.noteslist.presentation.customview

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import android.graphics.Shader
import android.text.TextPaint
import android.util.AttributeSet
import android.view.SoundEffectConstants
import android.view.View
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import com.example.noteslist.R
import com.example.noteslist.presentation.model.NoteUi
import com.example.noteslist.presentation.ext.dp
import com.example.noteslist.presentation.ext.sp
import kotlin.math.ceil

/**
 * Карточка заметки
 */
class NoteView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private data class State(
        val title: String = "",
        val text: String = "",
        val createdAt: String = "",
        val isImportant: Boolean = false,
        val isRead: Boolean = false,
    )

    private var state = State()

    /**
     * Если фон был явно задан из XML, используем его как фиксированный.
     * Иначе фон зависит от состояния read/unread.
     */
    private var hasCustomBackgroundColor = false
    private var customBackgroundColor: Int = Color.WHITE

    // Текущий фон карточки, который реально используется при draw
    private var noteBackgroundColor: Int = Color.WHITE
    private var noteTextColor: Int = Color.BLACK
    private var noteCornerRadius: Float = dp(16f)
    private var noteElevation: Float = dp(8f)

    // Цвета для различных состояний
    private val readBackgroundColor = ContextCompat.getColor(context, R.color.note_bg_read)
    private val unreadBackgroundColor = ContextCompat.getColor(context, R.color.note_bg_not_read)
    private val importantColor = ContextCompat.getColor(context, R.color.note_important)
    private val readColor = ContextCompat.getColor(context, R.color.note_read)
    private val unreadColor = ContextCompat.getColor(context, R.color.note_unread)
    private val shadowColor = ContextCompat.getColor(context, R.color.note_shadow)
    private val dividerColor = ContextCompat.getColor(context, R.color.note_divider)

    private val horizontalPadding = dp(NoteViewDefaults.HORIZONTAL_PADDING_DP)
    private val topPadding = dp(NoteViewDefaults.TOP_PADDING_DP)
    private val bottomPadding = dp(NoteViewDefaults.BOTTOM_PADDING_DP)
    private val indicatorRadius = dp(NoteViewDefaults.INDICATOR_RADIUS_DP)

    // Paint для различных элементов
    private val backgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val shadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(NoteViewDefaults.TITLE_TEXT_SIZE_SP)
        isFakeBoldText = true
    }

    private val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(NoteViewDefaults.BODY_TEXT_SIZE_SP)
    }

    private val timePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = sp(NoteViewDefaults.TIME_TEXT_SIZE_SP)
    }

    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(NoteViewDefaults.DIVIDER_STROKE_DP)
        color = dividerColor
    }

    /**
     * Paint для эффекта плавного исчезновения текста в конце строки.
     * DST_IN используется вместе с saveLayer, чтобы наложить градиентную маску.
     */
    private val fadeMaskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        xfermode = PorterDuffXfermode(PorterDuff.Mode.DST_IN)
    }

    /**
     * Прямоугольник, в котором рисуется сама карточка.
     * Его координаты пересчитываются перед отрисовкой.
     */
    private val rect = RectF()

    // Кэш разметки основного текста
    private var cachedBodyLayout = TextLayoutHelper.TextLayoutResult(emptyList(), false)
    private var cachedBodyWidthPx = -1

    var onReadToggle: ((Boolean) -> Unit)? = null
    var onNoteClick: (() -> Unit)? = null

    init {
        readAttrs(attrs)
        isClickable = true
        isFocusable = true
        updateBackgroundColorByState()

        setOnClickListener {
            onNoteClick?.invoke()
        }
    }

    fun bind(note: NoteUi) {
        val newState = State(
            title = note.title,
            text = note.text,
            createdAt = note.createdAt,
            isImportant = note.isImportant,
            isRead = note.isRead
        )

        if (state == newState) return

        val needsLayout =
            state.title != newState.title ||
                    state.text != newState.text ||
                    state.createdAt != newState.createdAt ||
                    state.isImportant != newState.isImportant

        state = newState

        if (needsLayout) {
            // Текст или геометрия изменились -> старую разметку использовать нельзя
            invalidateBodyLayout()
            requestLayout()
        }

        updateBackgroundColorByState()
        invalidate()
    }

    override fun performClick(): Boolean {
        val handledBySuper = super.performClick()

        if (onReadToggle != null) {
            if (!handledBySuper) {
                playSoundEffect(SoundEffectConstants.CLICK)
            }
            onReadToggle?.invoke(!state.isRead)
            return true
        }

        return handledBySuper
    }

    /**
     * Чтение кастомных атрибутов из XML.
     */
    private fun readAttrs(attrs: AttributeSet?) {
        context.withStyledAttributes(attrs, R.styleable.NoteView) {
            if (hasValue(R.styleable.NoteView_noteBackgroundColor)) {
                hasCustomBackgroundColor = true
                customBackgroundColor = getColor(
                    R.styleable.NoteView_noteBackgroundColor,
                    customBackgroundColor
                )
                noteBackgroundColor = customBackgroundColor
            }

            noteTextColor = getColor(
                R.styleable.NoteView_noteTextColor,
                noteTextColor
            )
            noteCornerRadius = getDimension(
                R.styleable.NoteView_noteCornerRadius,
                noteCornerRadius
            )
            noteElevation = getDimension(
                R.styleable.NoteView_noteElevation,
                noteElevation
            )
        }

        titlePaint.color = noteTextColor
        bodyPaint.color = noteTextColor
        timePaint.color = noteTextColor
    }

    private fun updateBackgroundColorByState() {
        noteBackgroundColor = when {
            hasCustomBackgroundColor -> customBackgroundColor
            state.isRead -> readBackgroundColor
            else -> unreadBackgroundColor
        }
    }

    /**
     * Сбрасывает кэш текста, чтобы при следующем draw/onMeasure
     * разметка была рассчитана заново.
     */
    private fun invalidateBodyLayout() {
        cachedBodyWidthPx = -1
        cachedBodyLayout = TextLayoutHelper.TextLayoutResult(emptyList(), false)
    }

    /**
     * Вычисление и кэширование разметки основного текста.
     */
    private fun ensureBodyLayout(widthPx: Int) {
        if (widthPx <= 0 || cachedBodyWidthPx == widthPx) return

        cachedBodyWidthPx = widthPx
        cachedBodyLayout = TextLayoutHelper.buildTextLayout(
            text = state.text,
            paint = bodyPaint,
            maxWidth = widthPx.toFloat(),
            maxLines = 2
        )
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val measuredWidth = resolveSize(calculateDesiredWidth(), widthMeasureSpec)
        val bodyWidth = calculateBodyWidthForMeasuredWidth(measuredWidth)
        ensureBodyLayout(bodyWidth)

        val linesCount = cachedBodyLayout.lines.size
        val bodyHeight = if (linesCount == 0) {
            0f
        } else {
            val lineHeight = getTextHeight(bodyPaint)
            lineHeight * linesCount + dp(NoteViewDefaults.BODY_LINE_SPACING_DP) * (linesCount - 1)
        }

        /**
         * Желаемая высота складывается из:
         * внешних padding, тени, заголовка, разделителя, основного текста и даты.
         */
        val desiredHeight =
            paddingTop +
                    noteElevation / 2f +
                    topPadding +
                    getTextHeight(titlePaint) +
                    dp(NoteViewDefaults.DIVIDER_TOP_OFFSET_DP) +
                    dividerPaint.strokeWidth +
                    dp(NoteViewDefaults.DIVIDER_BOTTOM_OFFSET_DP) +
                    bodyHeight +
                    getTextHeight(timePaint) +
                    bottomPadding +
                    noteElevation / 2f +
                    paddingBottom

        setMeasuredDimension(
            measuredWidth,
            resolveSize(desiredHeight.toInt(), heightMeasureSpec)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        /**
         * Координаты карточки с учётом padding и пространства под тень.
         */
        rect.set(
            paddingLeft.toFloat() + noteElevation / 2f,
            paddingTop.toFloat() + noteElevation / 2f,
            width - paddingRight.toFloat() - noteElevation / 2f,
            height - paddingBottom.toFloat() - noteElevation / 2f
        )

        val contentLeft = rect.left + horizontalPadding
        val bodyWidth = calculateBodyWidthForMeasuredWidth(width)
        ensureBodyLayout(bodyWidth)

        val titleTop = rect.top + topPadding
        val titleBaseline = titleTop - titlePaint.fontMetrics.top

        val dividerTop = titleTop +
                getTextHeight(titlePaint) +
                dp(NoteViewDefaults.DIVIDER_TOP_OFFSET_DP)
        val dividerY = dividerTop + dividerPaint.strokeWidth / 2f

        val bodyTop = dividerTop +
                dividerPaint.strokeWidth +
                dp(NoteViewDefaults.DIVIDER_BOTTOM_OFFSET_DP)
        val bodyBaseline = bodyTop - bodyPaint.fontMetrics.top

        val linesCount = cachedBodyLayout.lines.size
        val bodyHeight = if (linesCount == 0) {
            0f
        } else {
            val lineHeight = getTextHeight(bodyPaint)
            lineHeight * linesCount + dp(NoteViewDefaults.BODY_LINE_SPACING_DP) * (linesCount - 1)
        }

        val timeTop = bodyTop + bodyHeight + dp(12f)
        val timeBaseline = timeTop - timePaint.fontMetrics.top

        /**
         * Порядок слоёв:
         * тень, фон, текст, разделитель и индикаторы
         */
        drawShadow(canvas)
        drawBackground(canvas)

        val titleReservedSpace = if (state.isImportant) {
            indicatorRadius * 2 + dp(NoteViewDefaults.TITLE_RIGHT_ICON_SPACING_DP)
        } else {
            0f
        }

        canvas.drawText(
            TextLayoutHelper.ellipsize(
                source = state.title,
                paint = titlePaint,
                maxWidth = (rect.width() - horizontalPadding * 2 - titleReservedSpace).coerceAtLeast(0f)
            ),
            contentLeft,
            titleBaseline,
            titlePaint
        )

        drawBodyText(
            canvas = canvas,
            x = contentLeft,
            firstLineBaseline = bodyBaseline,
            maxWidth = bodyWidth.toFloat()
        )

        canvas.drawText(state.createdAt, contentLeft, timeBaseline, timePaint)

        val dividerStartX = rect.left + horizontalPadding + dp(NoteViewDefaults.DIVIDER_HORIZONTAL_INSET_DP)
        val dividerEndX = rect.right - horizontalPadding - dp(NoteViewDefaults.DIVIDER_HORIZONTAL_INSET_DP)
        canvas.drawLine(dividerStartX, dividerY, dividerEndX, dividerY, dividerPaint)

        if (state.isImportant) {
            indicatorPaint.color = importantColor
            canvas.drawCircle(
                rect.right - horizontalPadding,
                rect.top + topPadding + dp(NoteViewDefaults.INDICATOR_OFFSET_TOP_DP),
                indicatorRadius,
                indicatorPaint
            )
        }

        indicatorPaint.color = if (state.isRead) readColor else unreadColor
        canvas.drawCircle(
            rect.right - horizontalPadding,
            rect.bottom - bottomPadding - dp(NoteViewDefaults.INDICATOR_OFFSET_BOTTOM_DP),
            indicatorRadius,
            indicatorPaint
        )
    }

    /**
     * Примерная желаемая ширина для wrap_content.
     * Тут не нужен идеальный расчёт по пикселю — нужен адекватный content-based размер.
     */
    private fun calculateDesiredWidth(): Int {
        val maxWrapContentTextWidth = dp(280f)
        val titleReservedSpace = if (state.isImportant) {
            indicatorRadius * 2 + dp(NoteViewDefaults.TITLE_RIGHT_ICON_SPACING_DP)
        } else {
            0f
        }

        val contentWidth = maxOf(
            minOf(measureMaxLineWidth(state.title, titlePaint), maxWrapContentTextWidth) + titleReservedSpace,
            minOf(measureMaxLineWidth(state.text, bodyPaint), maxWrapContentTextWidth) +
                    dp(NoteViewDefaults.BODY_RIGHT_RESERVED_SPACE_DP),
            minOf(measureMaxLineWidth(state.createdAt, timePaint), maxWrapContentTextWidth)
        )

        return ceil(
            (
                    paddingLeft +
                            paddingRight +
                            noteElevation +
                            horizontalPadding * 2 +
                            contentWidth
                    )
        ).toInt().coerceAtLeast(suggestedMinimumWidth)
    }

    /**
     * Вычисляет, сколько места останется под основной текст после отступов и reserved space справа
     */
    private fun calculateBodyWidthForMeasuredWidth(totalWidth: Int): Int {
        return (
                totalWidth -
                        paddingLeft -
                        paddingRight -
                        noteElevation -
                        horizontalPadding * 2 -
                        dp(NoteViewDefaults.BODY_RIGHT_RESERVED_SPACE_DP)
                ).toInt().coerceAtLeast(0)
    }

    private fun drawShadow(canvas: Canvas) {
        shadowPaint.color = noteBackgroundColor
        shadowPaint.setShadowLayer(
            noteElevation,
            0f,
            noteElevation * 0.5f,
            shadowColor
        )
        canvas.drawRoundRect(rect, noteCornerRadius, noteCornerRadius, shadowPaint)
    }

    /**
     * Фон рисуется поверх тени.
     */
    private fun drawBackground(canvas: Canvas) {
        backgroundPaint.color = noteBackgroundColor
        canvas.drawRoundRect(rect, noteCornerRadius, noteCornerRadius, backgroundPaint)
    }

    private fun drawBodyText(
        canvas: Canvas,
        x: Float,
        firstLineBaseline: Float,
        maxWidth: Float
    ) {
        val lines = cachedBodyLayout.lines
        if (lines.isEmpty()) return

        var baseline = firstLineBaseline
        val lineStep = getTextHeight(bodyPaint) + dp(NoteViewDefaults.BODY_LINE_SPACING_DP)

        for ((index, line) in lines.withIndex()) {
            val shouldFade = cachedBodyLayout.isTruncated && index == lines.lastIndex

            if (shouldFade) {
                drawTextWithFade(
                    canvas = canvas,
                    text = line,
                    x = x,
                    baselineY = baseline,
                    maxWidth = maxWidth
                )
            } else {
                canvas.drawText(line, x, baseline, bodyPaint)
            }

            baseline += lineStep
        }
    }

    /**
     * Рисует текст с затуханием на длинной последней строке.
     */
    private fun drawTextWithFade(
        canvas: Canvas,
        text: String,
        x: Float,
        baselineY: Float,
        maxWidth: Float
    ) {
        val top = baselineY + bodyPaint.fontMetrics.top
        val bottom = baselineY + bodyPaint.fontMetrics.bottom
        val saveLayer = canvas.saveLayer(x, top, x + maxWidth, bottom, null)

        canvas.drawText(text, x, baselineY, bodyPaint)

        val fadeWidth = minOf(dp(28f), maxWidth * 0.35f)
        fadeMaskPaint.shader = LinearGradient(
            x + maxWidth - fadeWidth,
            0f,
            x + maxWidth,
            0f,
            0xFFFFFFFF.toInt(),
            0x00FFFFFF,
            Shader.TileMode.CLAMP
        )
        canvas.drawRect(x, top, x + maxWidth, bottom, fadeMaskPaint)
        fadeMaskPaint.shader = null

        canvas.restoreToCount(saveLayer)
    }

    private fun getTextHeight(paint: TextPaint): Float {
        return paint.fontMetrics.bottom - paint.fontMetrics.top
    }

    private fun measureMaxLineWidth(text: String, paint: TextPaint): Float {
        var maxWidth = 0f
        for (line in text.lineSequence()) {
            maxWidth = maxOf(maxWidth, paint.measureText(line))
        }
        return maxWidth
    }
}
