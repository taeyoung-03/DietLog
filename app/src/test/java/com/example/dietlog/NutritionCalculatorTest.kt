package com.example.dietlog

import com.example.dietlog.TestData.kimchiStew
import com.example.dietlog.TestData.rice
import com.example.dietlog.util.NutritionCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class NutritionCalculatorTest {

    private val delta = 0.001

    @Test
    fun calculate_sameAsBaseAmount_returnsBaseNutrition() {
        val n = NutritionCalculator.calculate(rice, 100.0)
        assertEquals(166.0, n.kcal, delta)
        assertEquals(37.33, n.carbs, delta)
        assertEquals(3.36, n.protein, delta)
        assertEquals(0.32, n.fat, delta)
    }

    @Test
    fun calculate_moreThanBaseAmount_scalesProportionally() {
        val n = NutritionCalculator.calculate(rice, 200.0)
        assertEquals(332.0, n.kcal, delta)
        assertEquals(74.66, n.carbs, delta)
    }

    @Test
    fun calculate_lessThanBaseAmount_scalesProportionally() {
        val n = NutritionCalculator.calculate(rice, 50.0)
        assertEquals(83.0, n.kcal, delta)
        assertEquals(1.68, n.protein, delta)
    }

    /** 기준량(100g)의 절반·같은 양·1.5배를 먹으면 영양소도 0.5·1·1.5배가 된다. */
    @Test
    fun calculate_halfSameAndOneAndHalfOfBase_scalesExactly() {
        assertEquals(83.0, NutritionCalculator.calculate(rice, 50.0).kcal, delta)
        assertEquals(166.0, NutritionCalculator.calculate(rice, 100.0).kcal, delta)
        val oneAndHalf = NutritionCalculator.calculate(rice, 150.0)
        assertEquals(249.0, oneAndHalf.kcal, delta)
        assertEquals(55.995, oneAndHalf.carbs, delta)   // 37.33 × 1.5
        assertEquals(5.04, oneAndHalf.protein, delta)
        assertEquals(0.48, oneAndHalf.fat, delta)
    }

    /** 기준량이 100g이 아닌 음식(예: 250g 기준)도 섭취량 ÷ 기준량 비율로 계산한다. */
    @Test
    fun calculate_baseAmountNot100g_usesItsOwnBaseAmount() {
        val serving = TestData.servingFood   // 250g당 150 kcal, 탄 20, 단 10, 지 5
        val n = NutritionCalculator.calculate(serving, 100.0)
        assertEquals(60.0, n.kcal, delta)      // 150 × 100 / 250
        assertEquals(8.0, n.carbs, delta)
        assertEquals(4.0, n.protein, delta)
        assertEquals(2.0, n.fat, delta)
        assertEquals(150.0, NutritionCalculator.calculate(serving, 250.0).kcal, delta)
    }

    @Test
    fun calculate_zeroGrams_returnsZero() {
        val n = NutritionCalculator.calculate(rice, 0.0)
        assertEquals(0.0, n.kcal, delta)
        assertEquals(0.0, n.fat, delta)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_negativeGrams_throws() {
        NutritionCalculator.calculate(rice, -10.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun calculate_zeroBaseAmount_throws() {
        NutritionCalculator.calculate(rice.copy(baseGrams = 0.0), 100.0)
    }

    @Test
    fun total_multipleFoods_sumsEachNutrient() {
        // 쌀밥 210g + 김치찌개 300g
        val n = NutritionCalculator.total(listOf(rice to 210.0, kimchiStew to 300.0))
        assertEquals(166.0 * 2.1 + 61.0 * 3, n.kcal, delta)        // 531.6
        assertEquals(37.33 * 2.1 + 2.98 * 3, n.carbs, delta)
        assertEquals(3.36 * 2.1 + 3.77 * 3, n.protein, delta)
        assertEquals(0.32 * 2.1 + 3.75 * 3, n.fat, delta)
    }

    @Test
    fun total_emptyList_returnsZero() {
        val n = NutritionCalculator.total(emptyList())
        assertEquals(0.0, n.kcal, delta)
        assertEquals(0.0, n.carbs, delta)
    }
}
