package com.example.dietlog.model

import com.example.dietlog.util.NutritionCalculator
import java.time.LocalDate
import java.time.LocalTime

/** 식사에 포함된 음식 1개와 섭취량(g) */
data class MealItem(
    val food: Food,
    val grams: Double
) {
    val nutrition: Nutrition get() = NutritionCalculator.calculate(food, grams)
}

/** 저장된 식사 1회 */
data class Meal(
    val id: Long = 0,
    val date: LocalDate,
    val time: LocalTime,
    val type: MealType,
    val photoUri: String?,
    val items: List<MealItem>
) {
    val nutrition: Nutrition get() = NutritionCalculator.total(items.map { it.food to it.grams })
}
