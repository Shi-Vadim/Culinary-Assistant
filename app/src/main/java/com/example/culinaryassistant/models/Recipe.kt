package com.example.culinaryassistant.models

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Recipe(
    val id: Int,
    val nameKey: String,
    val category: String,
    val ingredientsKey: String,
    val stepsKey: String,
    val videoUrl: String? = null,
    val imageResId: Int? = null
) : Parcelable