package com.example.dietlog.util

/**
 * 화면마다 숫자 표시가 달라지지 않도록 한 곳에서 형식을 정한다.
 * - 열량: 정수 kcal (반올림)   예) 348.6 → "349 kcal"
 * - 영양소: 소수 첫째 자리 g   예) 78.393 → "78.4 g"
 * - 섭취량: 정수면 정수, 아니면 소수 첫째 자리   예) 210.0 → "210g", 150.5 → "150.5g"
 */
object NutritionFormat {
    fun kcal(value: Double): String = "%,.0f kcal".format(value)

    fun grams(value: Double): String = "%.1f g".format(value)

    fun amount(value: Double): String =
        if (value % 1.0 == 0.0) "%.0fg".format(value) else "%.1fg".format(value)
}
