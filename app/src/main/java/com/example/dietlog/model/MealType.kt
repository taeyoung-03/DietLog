package com.example.dietlog.model

/** 식사 종류(끼니) */
enum class MealType(val label: String) {
    BREAKFAST("조식"),
    LUNCH("중식"),
    DINNER("석식"),
    SNACK("간식/음료")
}
