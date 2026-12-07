package com.example.dietlog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.dietlog.ui.list.MealListScreen
import com.example.dietlog.ui.list.MealListViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import kotlinx.coroutines.flow.flowOf
import java.time.LocalDate
import org.junit.Rule
import org.junit.Test

class MealListScreenTest {

    @get:Rule
    val rule = createComposeRule()

    private fun setScreen() {
        val viewModel = MealListViewModel(flowOf(UiTestData.meals))
        rule.setContent {
            DietlogTheme { MealListScreen(onAddMeal = {}, onOpenAnalysis = {}, viewModel = viewModel) }
        }
    }

    /** 날짜 제목에 그날의 끼니 수와 총 열량이, 카드에 입력 시간이 보인다. */
    @Test
    fun showsDailySummaryAndMealTimes() {
        setScreen()

        rule.onNodeWithText("2026년 11월 10일", substring = true).assertIsDisplayed()
        rule.onNodeWithText("2끼 · 498 kcal").assertIsDisplayed()       // 166 + 332
        rule.onNodeWithText("08:00").assertIsDisplayed()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("12:30"))
        rule.onNodeWithText("12:30").assertIsDisplayed()
    }

    @Test
    fun todaySummary_excludesPreviousDaysMeals() {
        val meals = listOf(
            UiTestData.meals[0].copy(date = LocalDate.now()),
            UiTestData.meals[1].copy(date = LocalDate.now().minusDays(1))
        )
        val viewModel = MealListViewModel(flowOf(meals))
        rule.setContent { DietlogTheme { MealListScreen(onAddMeal = {}, onOpenAnalysis = {}, viewModel = viewModel) } }
        rule.onNode(hasTestTag("today-summary") and hasAnyDescendant(hasText("166 kcal"))).assertExists()
        rule.onNode(hasTestTag("today-summary") and hasAnyDescendant(hasText("1끼"))).assertExists()
    }

    /** 카드를 누르면 입력 내용과 영양소가 펼쳐진다. */
    @Test
    fun clickMealCard_expandsNutritionDetail() {
        setScreen()

        val detail = "탄수화물 74.7 g · 단백질 6.7 g · 지방 0.6 g"   // 쌀밥 200g
        rule.onNodeWithText(detail).assertDoesNotExist()

        rule.onNode(hasScrollAction()).performScrollToNode(hasText("12:30"))
        rule.onNodeWithText("12:30").performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(detail))

        rule.onNodeWithText(detail).assertIsDisplayed()
        rule.onNodeWithText("200g · 332 kcal").assertIsDisplayed()
    }
}
