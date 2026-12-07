package com.example.dietlog

import com.example.dietlog.TestData.kimchiStew
import com.example.dietlog.TestData.meal
import com.example.dietlog.TestData.rice
import com.example.dietlog.model.MealType
import com.example.dietlog.util.MealSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MealSummaryTest {

    @Test
    fun groupByDate_countsMealsAndSumsKcalPerDay() {
        val meals = listOf(
            meal(1, "2026-11-10", "08:00", MealType.BREAKFAST, rice to 100.0),            // 166
            meal(2, "2026-11-10", "12:30", MealType.LUNCH, rice to 200.0, kimchiStew to 100.0), // 332 + 61
            meal(3, "2026-11-11", "19:00", MealType.DINNER, kimchiStew to 200.0)           // 122
        )
        val days = MealSummary.groupByDate(meals)

        val nov10 = days.first { it.date == LocalDate.parse("2026-11-10") }
        assertEquals(2, nov10.mealCount)
        assertEquals(166.0 + 332.0 + 61.0, nov10.totalKcal, 0.001)

        val nov11 = days.first { it.date == LocalDate.parse("2026-11-11") }
        assertEquals(1, nov11.mealCount)
        assertEquals(122.0, nov11.totalKcal, 0.001)
    }

    @Test
    fun groupByDate_newestDateFirst_andTimeAscendingWithinDay() {
        val meals = listOf(
            meal(1, "2026-11-09", "12:00", MealType.LUNCH, rice to 100.0),
            meal(2, "2026-11-11", "19:00", MealType.DINNER, rice to 100.0),
            meal(3, "2026-11-11", "07:30", MealType.BREAKFAST, rice to 100.0)
        )
        val days = MealSummary.groupByDate(meals)

        assertEquals(listOf("2026-11-11", "2026-11-09"), days.map { it.date.toString() })
        assertEquals(listOf(3L, 2L), days[0].meals.map { it.id })
    }

    @Test
    fun groupByDate_noMeals_returnsEmptyList() {
        assertTrue(MealSummary.groupByDate(emptyList()).isEmpty())
    }
}
