package com.example.dietlog.util

import com.example.dietlog.model.Food
import com.example.dietlog.model.Nutrition

/** 섭취량(g)에 비례해 영양소를 계산한다. 영양 = 기준 영양 × (섭취량 / 기준량) */
object NutritionCalculator {

    fun calculate(food: Food, grams: Double): Nutrition {
        require(grams >= 0) { "섭취량은 0 이상이어야 합니다." }
        require(food.baseGrams > 0) { "기준량은 0보다 커야 합니다." }
        val ratio = grams / food.baseGrams
        return Nutrition(
            kcal = food.kcal * ratio,
            carbs = food.carbs * ratio,
            protein = food.protein * ratio,
            fat = food.fat * ratio
        )
    }

    fun total(items: List<Pair<Food, Double>>): Nutrition =
        items.fold(Nutrition()) { acc, (food, grams) -> acc + calculate(food, grams) }
}
