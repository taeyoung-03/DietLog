package com.example.dietlog.util

import com.example.dietlog.model.Meal
import java.time.LocalDate

/** 하루치 식사 묶음과 요약(끼니 수, 총 열량) */
data class DaySummary(
    val date: LocalDate,
    val meals: List<Meal>
) {
    val mealCount: Int get() = meals.size
    val totalKcal: Double get() = meals.sumOf { it.nutrition.kcal }
}

object MealSummary {
    /** 식사를 날짜별로 묶는다. 날짜는 최신순, 같은 날 안에서는 입력 시간순. */
    fun groupByDate(meals: List<Meal>): List<DaySummary> =
        meals.groupBy { it.date }
            .toSortedMap(compareByDescending { it })
            .map { (date, list) -> DaySummary(date, list.sortedBy { it.time }) }
}
