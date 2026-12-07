package com.example.dietlog

import com.example.dietlog.util.NutritionFormat
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionFormatTest {

    @Test
    fun kcal_roundsToWholeNumber() {
        assertEquals("349 kcal", NutritionFormat.kcal(348.6))   // 쌀밥 210g
        assertEquals("83 kcal", NutritionFormat.kcal(83.0))
    }

    @Test
    fun grams_showsOneDecimalPlace() {
        assertEquals("78.4 g", NutritionFormat.grams(78.393))
        assertEquals("0.0 g", NutritionFormat.grams(0.0))
    }

    @Test
    fun amount_hidesDecimalForWholeGrams() {
        assertEquals("210g", NutritionFormat.amount(210.0))
        assertEquals("150.5g", NutritionFormat.amount(150.5))
    }
}
