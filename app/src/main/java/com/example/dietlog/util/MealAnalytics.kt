package com.example.dietlog.util

import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealType
import com.example.dietlog.model.Nutrition
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * 분석 기간. 모두 오늘(종료일)을 포함하고 시작일도 포함한다.
 * - 오늘: 오늘 하루
 * - 최근 7일: 6일 전 ~ 오늘 (7일)
 * - 최근 1개월: 한 달 전 다음 날 ~ 오늘 (예: 2026-11-11 → 2026-10-12 ~ 2026-11-11)
 */
enum class AnalysisPeriod(val label: String) {
    TODAY("오늘"),
    SEVEN_DAYS("최근 7일"),
    ONE_MONTH("최근 1개월")
}

/** 끼니 종류 하나의 분석 결과 */
data class MealTypeStat(
    val type: MealType,
    val mealCount: Int,
    val nutrition: Nutrition
)

/** 선택한 기간의 분석 결과 */
data class PeriodAnalysis(
    val period: AnalysisPeriod,
    val startDate: LocalDate,
    val endDate: LocalDate,
    val mealCount: Int,
    val totalKcal: Double,
    val total: Nutrition,
    val byType: List<MealTypeStat>   // 조식·중식·석식·간식/음료 순서, 기록이 없어도 0으로 포함
) {
    /** 기간에 포함된 날 수 (시작일·종료일 포함) */
    val days: Long get() = ChronoUnit.DAYS.between(startDate, endDate) + 1
}

object MealAnalytics {

    /** 최근 1달 기간: 한 달 전 다음 날 ~ 오늘 (시작일·종료일 포함) */
    fun oneMonthRange(today: LocalDate): Pair<LocalDate, LocalDate> =
        today.minusMonths(1).plusDays(1) to today

    /** 선택한 기간의 시작일과 종료일 (둘 다 포함) */
    fun range(period: AnalysisPeriod, today: LocalDate): Pair<LocalDate, LocalDate> = when (period) {
        AnalysisPeriod.TODAY -> today to today
        AnalysisPeriod.SEVEN_DAYS -> today.minusDays(6) to today
        AnalysisPeriod.ONE_MONTH -> oneMonthRange(today)
    }

    fun isInRange(date: LocalDate, start: LocalDate, end: LocalDate): Boolean =
        !date.isBefore(start) && !date.isAfter(end)

    fun analyze(
        meals: List<Meal>,
        today: LocalDate,
        period: AnalysisPeriod = AnalysisPeriod.ONE_MONTH
    ): PeriodAnalysis {
        val (start, end) = range(period, today)
        val inRange = meals.filter { isInRange(it.date, start, end) }
        val byType = MealType.entries.map { type ->
            val list = inRange.filter { it.type == type }
            MealTypeStat(
                type = type,
                mealCount = list.size,
                nutrition = list.fold(Nutrition()) { acc, meal -> acc + meal.nutrition }
            )
        }
        val total = inRange.fold(Nutrition()) { acc, meal -> acc + meal.nutrition }
        return PeriodAnalysis(
            period = period,
            startDate = start,
            endDate = end,
            mealCount = inRange.size,
            totalKcal = total.kcal,
            total = total,
            byType = byType
        )
    }
}
