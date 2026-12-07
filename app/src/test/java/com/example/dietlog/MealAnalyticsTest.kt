package com.example.dietlog

import com.example.dietlog.TestData.kimchiStew
import com.example.dietlog.TestData.meal
import com.example.dietlog.TestData.rice
import com.example.dietlog.model.MealType
import com.example.dietlog.util.AnalysisPeriod
import com.example.dietlog.util.MealAnalytics
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MealAnalyticsTest {

    private val today = LocalDate.parse("2026-11-11")

    @Test
    fun oneMonthRange_startsDayAfterOneMonthAgo_endsToday() {
        val (start, end) = MealAnalytics.oneMonthRange(today)
        assertEquals(LocalDate.parse("2026-10-12"), start)
        assertEquals(today, end)
    }

    @Test
    fun isInRange_includesStartAndEndDates() {
        val (start, end) = MealAnalytics.oneMonthRange(today)
        assertTrue(MealAnalytics.isInRange(start, start, end))
        assertTrue(MealAnalytics.isInRange(end, start, end))
    }

    @Test
    fun isInRange_excludesDayBeforeStartAndDayAfterEnd() {
        val (start, end) = MealAnalytics.oneMonthRange(today)
        assertFalse(MealAnalytics.isInRange(start.minusDays(1), start, end))
        assertFalse(MealAnalytics.isInRange(end.plusDays(1), start, end))
    }

    @Test
    fun analyze_totalKcal_countsOnlyMealsInRange() {
        val meals = listOf(
            meal(1, "2026-11-11", "12:00", MealType.LUNCH, rice to 200.0),     // 332, 포함(종료일)
            meal(2, "2026-10-12", "08:00", MealType.BREAKFAST, rice to 100.0), // 166, 포함(시작일)
            meal(3, "2026-10-11", "19:00", MealType.DINNER, rice to 500.0)     // 제외(기간 이전)
        )
        val a = MealAnalytics.analyze(meals, today)
        assertEquals(2, a.mealCount)
        assertEquals(332.0 + 166.0, a.totalKcal, 0.001)
    }

    @Test
    fun analyze_byType_sumsNutrientsPerMealType() {
        val meals = listOf(
            meal(1, "2026-11-01", "12:00", MealType.LUNCH, rice to 100.0),
            meal(2, "2026-11-02", "12:30", MealType.LUNCH, kimchiStew to 200.0),
            meal(3, "2026-11-02", "08:00", MealType.BREAKFAST, rice to 50.0)
        )
        val a = MealAnalytics.analyze(meals, today)
        val lunch = a.byType.first { it.type == MealType.LUNCH }
        assertEquals(2, lunch.mealCount)
        assertEquals(166.0 + 122.0, lunch.nutrition.kcal, 0.001)
        assertEquals(37.33 + 5.96, lunch.nutrition.carbs, 0.001)
        assertEquals(3.36 + 7.54, lunch.nutrition.protein, 0.001)
        assertEquals(0.32 + 7.5, lunch.nutrition.fat, 0.001)

        val breakfast = a.byType.first { it.type == MealType.BREAKFAST }
        assertEquals(1, breakfast.mealCount)
        assertEquals(83.0, breakfast.nutrition.kcal, 0.001)
    }

    /** 기간 선택: 오늘은 하루, 최근 7일은 6일 전~오늘, 최근 1개월은 한 달 전 다음 날~오늘 */
    @Test
    fun range_eachPeriod_hasExpectedStartAndEnd() {
        assertEquals(today to today, MealAnalytics.range(AnalysisPeriod.TODAY, today))
        assertEquals(LocalDate.parse("2026-11-05") to today, MealAnalytics.range(AnalysisPeriod.SEVEN_DAYS, today))
        assertEquals(LocalDate.parse("2026-10-12") to today, MealAnalytics.range(AnalysisPeriod.ONE_MONTH, today))
        assertEquals(7L, MealAnalytics.analyze(emptyList(), today, AnalysisPeriod.SEVEN_DAYS).days)
        assertEquals(31L, MealAnalytics.analyze(emptyList(), today, AnalysisPeriod.ONE_MONTH).days)
    }

    /** 최근 7일: 시작일(6일 전)은 포함, 7일 전은 제외. 오늘: 어제 식사는 제외. */
    @Test
    fun analyze_sevenDaysAndToday_includeBoundaryAndExcludeOutside() {
        val meals = listOf(
            meal(1, "2026-11-11", "08:00", MealType.BREAKFAST, rice to 100.0),  // 166, 오늘
            meal(2, "2026-11-05", "12:00", MealType.LUNCH, rice to 200.0),      // 332, 7일 기간 시작일
            meal(3, "2026-11-04", "19:00", MealType.DINNER, rice to 300.0)      // 498, 7일 기간 밖
        )
        val week = MealAnalytics.analyze(meals, today, AnalysisPeriod.SEVEN_DAYS)
        assertEquals(2, week.mealCount)
        assertEquals(166.0 + 332.0, week.totalKcal, 0.001)

        val day = MealAnalytics.analyze(meals, today, AnalysisPeriod.TODAY)
        assertEquals(1, day.mealCount)
        assertEquals(166.0, day.totalKcal, 0.001)
        assertEquals(37.33, day.total.carbs, 0.001)
    }

    /** 끼니 종류별 열량 합은 전체 열량과 같다. */
    @Test
    fun analyze_byTypeKcal_sumsToTotal() {
        val meals = listOf(
            meal(1, "2026-11-10", "08:00", MealType.BREAKFAST, rice to 100.0),
            meal(2, "2026-11-10", "12:00", MealType.LUNCH, rice to 210.0, kimchiStew to 300.0),
            meal(3, "2026-11-10", "15:00", MealType.SNACK, kimchiStew to 50.0)
        )
        val a = MealAnalytics.analyze(meals, today)
        assertEquals(a.totalKcal, a.byType.sumOf { it.nutrition.kcal }, 0.001)
        assertEquals(a.total.fat, a.byType.sumOf { it.nutrition.fat }, 0.001)
    }

    @Test
    fun analyze_noMeals_returnsAllFourTypesWithZero() {
        val a = MealAnalytics.analyze(emptyList(), today)
        assertEquals(0.0, a.totalKcal, 0.0)
        assertEquals(MealType.entries.toList(), a.byType.map { it.type })
        assertTrue(a.byType.all { it.mealCount == 0 && it.nutrition.kcal == 0.0 })
    }
}
