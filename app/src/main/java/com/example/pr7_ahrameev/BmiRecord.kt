package com.example.pr7_ahrameev

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class BmiRecord(
    val heightCm: Float,
    val weightKg: Float,
    val bmi: Float,
    val categoryResId: Int,
    val colorResId: Int,
    val dateText: String
) : Parcelable
