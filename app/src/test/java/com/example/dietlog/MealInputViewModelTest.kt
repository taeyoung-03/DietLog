package com.example.dietlog

import com.example.dietlog.TestData.kimchiStew
import com.example.dietlog.TestData.rice
import com.example.dietlog.ui.input.MealInputViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MealInputViewModelTest {

    private val foods = listOf(rice, kimchiStew)
    private var saveCalled = false

    private val viewModel = MealInputViewModel(
        searchFoods = { q -> foods.filter { it.name.contains(q) } },
        saveMeal = { saveCalled = true }
    )

    @Test
    fun onQueryChange_showsMatchingFoods() {
        viewModel.onQueryChange("김치")
        assertEquals(listOf("김치찌개"), viewModel.uiState.value.suggestions.map { it.name })
    }

    @Test
    fun onFoodSelected_addsFoodWithBaseGrams_andUpdatesPreview() {
        viewModel.onFoodSelected(rice)
        val state = viewModel.uiState.value
        assertEquals("100", state.entries.single().gramsText)
        assertEquals(166.0, state.preview.kcal, 0.001)
        assertEquals("", state.query)
    }

    @Test
    fun onGramsChange_recalculatesPreview() {
        viewModel.onFoodSelected(rice)
        viewModel.onFoodSelected(kimchiStew)
        viewModel.onGramsChange(0, "200")
        assertEquals(332.0 + 61.0, viewModel.uiState.value.preview.kcal, 0.001)
    }

    @Test
    fun onGramsChange_invalidValue_isExcludedFromPreview() {
        viewModel.onFoodSelected(rice)
        viewModel.onFoodSelected(kimchiStew)
        viewModel.onGramsChange(1, "abc")
        assertEquals(166.0, viewModel.uiState.value.preview.kcal, 0.001)
    }

    @Test
    fun onRemoveEntry_removesFoodAndPreview() {
        viewModel.onFoodSelected(rice)
        viewModel.onRemoveEntry(0)
        assertEquals(0, viewModel.uiState.value.entries.size)
        assertEquals(0.0, viewModel.uiState.value.preview.kcal, 0.0)
    }

    /** 빈 값, 0, 음수, 숫자가 아닌 섭취량은 미리보기에서 빠지고 저장도 막힌다. */
    @Test
    fun invalidGrams_emptyZeroNegativeNonNumeric_areRejected() {
        viewModel.onFoodSelected(rice)
        for (bad in listOf("", "0", "-50", "abc")) {
            viewModel.onGramsChange(0, bad)
            assertEquals("섭취량 '$bad'", 0.0, viewModel.uiState.value.preview.kcal, 0.0)
            assertNull(viewModel.uiState.value.entries.single().grams)
            viewModel.onSave(onSaved = {})
            assertNotNull(viewModel.uiState.value.errorMessage)
        }
        assertFalse(saveCalled)
    }

    /** 기준량이 100g이 아닌 음식은 그 기준량을 기본 섭취량으로 넣는다. */
    @Test
    fun onFoodSelected_nonHundredBase_usesFoodsBaseAmount() {
        viewModel.onFoodSelected(TestData.servingFood)
        assertEquals("250", viewModel.uiState.value.entries.single().gramsText)
        assertEquals(150.0, viewModel.uiState.value.preview.kcal, 0.001)
    }

    @Test
    fun onSave_withoutFoods_showsErrorAndDoesNotSave() {
        viewModel.onSave(onSaved = {})
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(saveCalled)
    }

    @Test
    fun onSave_withInvalidGrams_showsErrorAndDoesNotSave() {
        viewModel.onFoodSelected(rice)
        viewModel.onGramsChange(0, "0")
        viewModel.onSave(onSaved = {})
        assertNotNull(viewModel.uiState.value.errorMessage)
        assertFalse(saveCalled)
    }
}
