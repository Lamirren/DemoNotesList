package com.example.noteslist.presentation.ext

import android.content.Context
import android.util.TypedValue
import android.view.View
import android.view.ViewGroup

fun Context.dp(value: Float): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_DIP,
        value,
        resources.displayMetrics
    )
}

fun Context.sp(value: Float): Float {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP,
        value,
        resources.displayMetrics
    )
}

// Чтобы не писать context. в View
fun View.dp(value: Float): Float = context.dp(value)

fun View.sp(value: Float): Float = context.sp(value)

fun View.dpToInt(value: Float): Int = dp(value).toInt()

// Где-то здесь тяжелый вздох по Jetpack Compose...
