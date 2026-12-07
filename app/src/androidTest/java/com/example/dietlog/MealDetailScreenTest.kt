package com.example.dietlog

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToNode
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import com.example.dietlog.ui.detail.MealDetailScreen
import com.example.dietlog.ui.detail.MealDetailViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import kotlinx.coroutines.flow.flowOf
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

class MealDetailScreenTest {

    @get:Rule
    val rule = createComposeRule()

    /** 쌀밥 200g(332 kcal) + 김치찌개 300g(183 kcal) 석식 */
    private val meal = Meal(
        id = 7,
        date = LocalDate.parse("2026-11-10"),
        time = LocalTime.parse("19:00"),
        type = MealType.DINNER,
        photoUri = null,
        items = listOf(MealItem(UiTestData.rice, 200.0), MealItem(UiTestData.kimchiStew, 300.0))
    )

    /** 상세 화면에 날짜·시간·끼니, 음식별 섭취량, 총 열량과 탄수화물·단백질·지방이 보인다. */
    @Test
    fun showsMealInfoFoodsAndTotalNutrition() {
        rule.setContent { DietlogTheme { MealDetailScreen(onBack = {}, viewModel = MealDetailViewModel(flowOf(meal))) } }

        rule.onNodeWithText("2026년 11월 10일", substring = true).assertIsDisplayed()
        rule.onNodeWithText("시간 19:00 · 석식").assertIsDisplayed()
        rule.onNodeWithText("등록된 사진이 없습니다.").assertIsDisplayed()

        scrollTo("김치찌개")
        rule.onNodeWithText("200g").assertIsDisplayed()
        rule.onNodeWithText("332 kcal").assertIsDisplayed()
        rule.onNodeWithText("300g").assertIsDisplayed()

        scrollTo("총 열량 515 kcal")                      // 332 + 183
        rule.onNodeWithText("총 열량 515 kcal").assertIsDisplayed()
        scrollTo("지방 11.9 g")
        rule.onNodeWithText("탄수화물 83.6 g").assertIsDisplayed()   // 74.66 + 8.94
        rule.onNodeWithText("단백질 18.0 g").assertIsDisplayed()     // 6.72 + 11.31
        rule.onNodeWithText("지방 11.9 g").assertIsDisplayed()       // 0.64 + 11.25
    }

    /** 없는 식사 id면 안내 문구를 보여 준다. */
    @Test
    fun missingMeal_showsNotFoundMessage() {
        rule.setContent { DietlogTheme { MealDetailScreen(onBack = {}, viewModel = MealDetailViewModel(flowOf(null))) } }
        rule.onNodeWithText("식사 기록을 찾을 수 없습니다", substring = true).assertIsDisplayed()
    }

    private fun scrollTo(text: String) {
        rule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
    }
}
