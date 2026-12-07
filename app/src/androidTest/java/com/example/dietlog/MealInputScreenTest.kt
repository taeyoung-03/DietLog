package com.example.dietlog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.onNodeWithContentDescription
import com.example.dietlog.ui.input.MealInputScreen
import com.example.dietlog.ui.input.MealInputViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import org.junit.Rule
import org.junit.Test

class MealInputScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setScreen() {
        val foods = listOf(UiTestData.rice, UiTestData.kimchiStew)
        val viewModel = MealInputViewModel(
            searchFoods = { q -> foods.filter { it.name.contains(q) } },
            saveMeal = {}
        )
        rule.setContent {
            DietlogTheme { MealInputScreen(onSaved = {}, onBack = {}, viewModel = viewModel) }
        }
    }

    private fun scrollTo(text: String) {
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
    }

    /** 음식을 검색해 추가하고 섭취량을 바꾸면 영양소 미리보기가 바뀐다. */
    @Test
    fun addFoodAndChangeGrams_updatesNutritionPreview() {
        setScreen()

        rule.onNodeWithText("음식·반찬 이름 검색").performTextInput("쌀")
        rule.onNodeWithText("100g당 166 kcal").performClick()   // 검색 결과에서 쌀밥 선택

        scrollTo("열량: 166 kcal")
        rule.onNodeWithText("열량: 166 kcal").assertIsDisplayed()
        rule.onNodeWithText("탄수화물: 37.3 g").assertIsDisplayed()

        rule.onNodeWithText("섭취량(g)").performTextReplacement("200")

        scrollTo("열량: 332 kcal")
        rule.onNodeWithText("열량: 332 kcal").assertIsDisplayed()
        rule.onNodeWithText("탄수화물: 74.7 g").assertIsDisplayed()
    }

    /** 음식을 추가하지 않고 저장하면 오류 문구가 보인다. */
    @Test
    fun saveWithoutFood_showsErrorMessage() {
        setScreen()

        scrollTo("저장")
        rule.onNodeWithText("저장").performClick()

        scrollTo("음식을 1개 이상 추가해 주세요.")
        rule.onNodeWithText("음식을 1개 이상 추가해 주세요.").assertIsDisplayed()
        rule.onNodeWithContentDescription("뒤로 가기").assertExists()
    }
}
