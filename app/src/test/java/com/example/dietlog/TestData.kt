package com.example.dietlog

import com.example.dietlog.model.Food
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import java.time.LocalDate
import java.time.LocalTime

/** 테스트에서 같이 쓰는 음식·식사 데이터 (수치는 assets/foods.csv 의 식약처 데이터와 같음) */
object TestData {
    // 쌀밥: 100g당 166 kcal, 탄 37.33, 단 3.36, 지 0.32
    val rice = Food("D301-022000000-0001", "쌀밥", 100.0, 166.0, 37.33, 3.36, 0.32, "식품의약품안전처")
    // 김치찌개: 100g당 61 kcal, 탄 2.98, 단 3.77, 지 3.75
    val kimchiStew = Food("D306-266000000-0001", "김치찌개", 100.0, 61.0, 2.98, 3.77, 3.75, "식품의약품안전처")

    // 기준량이 100g이 아닌 경우를 검증하기 위한 테스트용 값(실제 CSV 항목 아님): 250g당 150 kcal
    val servingFood = Food("TEST-250", "테스트 1인분 음식", 250.0, 150.0, 20.0, 10.0, 5.0, "테스트 데이터")

    fun meal(
        id: Long,
        date: String,
        time: String,
        type: MealType,
        vararg items: Pair<Food, Double>
    ) = Meal(
        id = id,
        date = LocalDate.parse(date),
        time = LocalTime.parse(time),
        type = type,
        photoUri = null,
        items = items.map { (food, grams) -> MealItem(food, grams) }
    )
}
