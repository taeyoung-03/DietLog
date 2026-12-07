package com.example.dietlog.model

/** 열량과 3대 영양소 합계 */
data class Nutrition(
    val kcal: Double = 0.0,
    val carbs: Double = 0.0,
    val protein: Double = 0.0,
    val fat: Double = 0.0
) {
    operator fun plus(other: Nutrition) = Nutrition(
        kcal + other.kcal,
        carbs + other.carbs,
        protein + other.protein,
        fat + other.fat
    )
}
