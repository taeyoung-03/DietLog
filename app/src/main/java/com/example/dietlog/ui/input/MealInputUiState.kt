package com.example.dietlog.ui.input

import com.example.dietlog.model.Food
import com.example.dietlog.model.MealType
import com.example.dietlog.model.Nutrition
import java.time.LocalDate
import java.time.LocalTime

/** 식사에 추가한 음식 1개와 입력한 섭취량(문자열 그대로 보관) */
data class FoodEntry(
    val food: Food,
    val gramsText: String
) {
    /** 올바른 섭취량이면 숫자, 아니면 null */
    val grams: Double? get() = gramsText.toDoubleOrNull()?.takeIf { it > 0 }
}

data class MealInputUiState(
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().withSecond(0).withNano(0),
    val mealType: MealType = MealType.LUNCH,
    val photoUri: String? = null,
    val photoWarning: String? = null,
    val query: String = "",
    val suggestions: List<Food> = emptyList(),
    val entries: List<FoodEntry> = emptyList(),
    val preview: Nutrition = Nutrition(),
    val isSaving: Boolean = false,
    val isEditing: Boolean = false,   // 저장된 식사를 고치는 중이면 true
    val errorMessage: String? = null
)
