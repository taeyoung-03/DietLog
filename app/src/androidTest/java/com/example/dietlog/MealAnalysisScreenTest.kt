package com.example.dietlog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import com.example.dietlog.ui.analysis.MealAnalysisScreen
import com.example.dietlog.ui.analysis.MealAnalysisViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class MealAnalysisScreenTest {

    @get:Rule
    val rule = createComposeRule()

    /** 최근 1달 기간, 총 열량, 끼니 종류별 열량 비율이 보인다. */
    @Test
    fun showsMonthlyTotalAndMealTypeBreakdown() {
        val viewModel = MealAnalysisViewModel(
            meals = flowOf(UiTestData.meals),
            today = { LocalDate.parse("2026-11-11") }
        )
        rule.setContent { DietlogTheme { MealAnalysisScreen(onBack = {}, viewModel = viewModel) } }

        rule.onNodeWithText("분석 기간: 2026-10-12 ~ 2026-11-11", substring = true).assertIsDisplayed()
        rule.onNodeWithText("498 kcal").assertIsDisplayed()                 // 166 + 332

        rule.onNode(hasScrollAction()).performScrollToNode(hasText("열량 332 kcal (전체의 67%)"))
        rule.onNodeWithText("열량 332 kcal (전체의 67%)").assertIsDisplayed()   // 중식
    }

    /** '최근 7일'·'오늘'을 고르면 기간과 결과가 바뀐다. 기록이 없는 기간은 안내 문구가 보인다. */
    @Test
    fun changePeriod_updatesRangeAndShowsEmptyMessage() {
        val viewModel = MealAnalysisViewModel(
            meals = flowOf(UiTestData.meals),               // 2026-11-10 식사 2개(498 kcal)
            today = { LocalDate.parse("2026-11-11") }
        )
        rule.setContent { DietlogTheme { MealAnalysisScreen(onBack = {}, viewModel = viewModel) } }

        rule.onNodeWithText("최근 7일").performClick()
        rule.onNodeWithText("분석 기간: 2026-11-05 ~ 2026-11-11 (7일", substring = true).assertIsDisplayed()
        rule.onNodeWithText("498 kcal").assertIsDisplayed()

        rule.onNodeWithText("오늘").performClick()
        rule.onNodeWithText("분석 기간: 2026-11-11 ~ 2026-11-11 (1일", substring = true).assertIsDisplayed()
        rule.onNodeWithText("0 kcal").assertIsDisplayed()
        rule.onNodeWithText("기록한 식사가 없습니다", substring = true).assertIsDisplayed()
    }
}
