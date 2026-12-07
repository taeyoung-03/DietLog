package com.example.dietlog.model

/**
 * 공공 DB(식품의약품안전처 전국통합식품영양성분정보(음식)표준데이터)에서 가져온 음식 1개의 영양 정보.
 * 영양 수치는 모두 [baseGrams] g 기준이다.
 */
data class Food(
    val code: String,          // 식품코드
    val name: String,          // 식품명
    val baseGrams: Double,     // 영양성분함량 기준량(g)
    val kcal: Double,          // 에너지(kcal)
    val carbs: Double,         // 탄수화물(g)
    val protein: Double,       // 단백질(g)
    val fat: Double,           // 지방(g)
    val source: String         // 출처명
)
