package com.example.dietlog

import com.example.dietlog.model.Food
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import java.time.LocalDate
import java.time.LocalTime

/** UI 테스트용 데이터 (수치는 assets/foods.csv 의 식약처 데이터와 같음) */
object UiTestData {
    val rice = Food("D301-022000000-0001", "쌀밥", 100.0, 166.0, 37.33, 3.36, 0.32, "식품의약품안전처")
    val kimchiStew = Food("D306-266000000-0001", "김치찌개", 100.0, 61.0, 2.98, 3.77, 3.75, "식품의약품안전처")

    /** 2026-11-10 조식(쌀밥 100g, 166kcal) + 중식(쌀밥 200g, 332kcal) */
    val meals = listOf(
        Meal(1, LocalDate.parse("2026-11-10"), LocalTime.parse("08:00"), MealType.BREAKFAST, null, listOf(MealItem(rice, 100.0))),
        Meal(2, LocalDate.parse("2026-11-10"), LocalTime.parse("12:30"), MealType.LUNCH, null, listOf(MealItem(rice, 200.0)))
    )
}
