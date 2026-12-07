package com.example.dietlog

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.dietlog.data.MealRepository
import com.example.dietlog.data.local.DietDatabase
import com.example.dietlog.ui.detail.MealDetailScreen
import com.example.dietlog.ui.detail.MealDetailViewModel
import com.example.dietlog.ui.input.MealInputScreen
import com.example.dietlog.ui.input.MealInputViewModel
import com.example.dietlog.ui.list.MealListScreen
import com.example.dietlog.ui.list.MealListViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import org.junit.After
import org.junit.Rule
import org.junit.Test

/**
 * 입력 → 저장 → 목록 → 상세 흐름을 실제 Room(메모리 DB)으로 확인한다.
 * 쌀밥을 150g으로 바꿔 저장하면 목록과 상세 화면 모두 249 kcal(166 × 1.5)로 보여야 한다.
 */
@OptIn(ExperimentalTestApi::class)
class SaveFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private val db = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext, DietDatabase::class.java
    ).build()
    private val repository = MealRepository(db.mealDao())

    @After
    fun tearDown() = db.close()

    @Test
    fun saveMeal_thenListAndDetailShowSameNutrition() {
        val foods = listOf(UiTestData.rice, UiTestData.kimchiStew)
        val inputVm = MealInputViewModel(
            searchFoods = { q -> foods.filter { it.name.contains(q) } },
            saveMeal = repository::save
        )
        val listVm = MealListViewModel(repository.meals)

        rule.setContent {
            var screen by remember { mutableStateOf("input") }
            DietlogTheme {
                when {
                    screen == "input" -> MealInputScreen(onSaved = { screen = "list" }, onBack = {}, viewModel = inputVm)
                    screen == "list" -> MealListScreen(
                        onAddMeal = {}, onOpenAnalysis = {}, viewModel = listVm,
                        onOpenMeal = { id -> screen = "detail:$id" }
                    )
                    else -> {
                        val id = screen.removePrefix("detail:").toLong()
                        val detailVm = remember(id) { MealDetailViewModel(repository.meal(id)) }
                        MealDetailScreen(onBack = {}, viewModel = detailVm)
                    }
                }
            }
        }

        // 입력: 쌀밥 검색·선택 → 섭취량 150g → 미리보기 249 kcal → 저장
        rule.onNodeWithText("음식·반찬 이름 검색").performTextInput("쌀")
        rule.onNodeWithText("100g당 166 kcal").performClick()
        rule.onNodeWithText("섭취량(g)").performTextReplacement("150")
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("열량: 249 kcal"))
        rule.onNodeWithText("열량: 249 kcal").assertIsDisplayed()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("저장"))
        rule.onNodeWithText("저장").performClick()

        // 목록: 저장한 식사가 날짜 요약과 카드에 보인다
        rule.waitUntilExactlyOneExists(hasText("1끼 · 249 kcal"), timeoutMillis = 5_000)
        rule.onNodeWithText("쌀밥").performClick()                 // 카드 펼치기
        rule.onNodeWithText("150g · 249 kcal").assertIsDisplayed()
        rule.onNodeWithText("상세 보기").performClick()

        // 상세: 같은 저장 데이터의 섭취량과 총 영양소
        rule.waitUntilExactlyOneExists(hasText("총 열량 249 kcal"), timeoutMillis = 5_000)
        rule.onNodeWithText("150g").assertIsDisplayed()
        rule.onNodeWithText("탄수화물 56.0 g").assertExists()       // 37.33 × 1.5 = 55.995
    }
}
