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
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.dietlog.data.MealRepository
import com.example.dietlog.data.local.DietDatabase
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import com.example.dietlog.ui.detail.MealDetailScreen
import com.example.dietlog.ui.detail.MealDetailViewModel
import com.example.dietlog.ui.input.MealInputScreen
import com.example.dietlog.ui.input.MealInputViewModel
import com.example.dietlog.ui.list.MealListScreen
import com.example.dietlog.ui.list.MealListViewModel
import com.example.dietlog.ui.theme.DietlogTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate
import java.time.LocalTime

/**
 * 저장된 식사 수정과 삭제를 실제 Room(메모리 DB)으로 확인한다.
 * 쌀밥 100g(166 kcal) → 상세에서 수정: 쌀밥 200g + 김치찌개 100g(332 + 61 = 393 kcal) → 삭제
 */
@OptIn(ExperimentalTestApi::class)
class EditDeleteFlowTest {

    @get:Rule
    val rule = createComposeRule()

    private val db = Room.inMemoryDatabaseBuilder(
        InstrumentationRegistry.getInstrumentation().targetContext, DietDatabase::class.java
    ).build()
    private val repository = MealRepository(db.mealDao())

    @After
    fun tearDown() = db.close()

    @Test
    fun editMeal_thenDelete_updatesAndRemovesStoredMeal() {
        val id = runBlocking {
            repository.save(
                Meal(
                    date = LocalDate.parse("2026-11-10"), time = LocalTime.parse("12:30"),
                    type = MealType.LUNCH, photoUri = null, items = listOf(MealItem(UiTestData.rice, 100.0))
                )
            )
            repository.meals.first().single().id
        }
        val foods = listOf(UiTestData.rice, UiTestData.kimchiStew)

        rule.setContent {
            var screen by remember { mutableStateOf("detail") }
            DietlogTheme {
                when (screen) {
                    "detail" -> {
                        val vm = remember { MealDetailViewModel(repository.meal(id), repository::delete) }
                        MealDetailScreen(
                            onBack = {}, viewModel = vm,
                            onEdit = { screen = "edit" },
                            onDeleted = { screen = "list" }
                        )
                    }
                    "edit" -> {
                        val vm = remember {
                            MealInputViewModel(
                                searchFoods = { q -> foods.filter { it.name.contains(q) } },
                                saveMeal = {},
                                editMealId = id,
                                loadMeal = repository::find,
                                updateMeal = repository::update
                            )
                        }
                        MealInputScreen(onSaved = { screen = "detail" }, onBack = {}, viewModel = vm)
                    }
                    else -> MealListScreen(
                        onAddMeal = {}, onOpenAnalysis = {},
                        viewModel = remember { MealListViewModel(repository.meals) }
                    )
                }
            }
        }

        // 상세 → 수정 화면: 저장된 내용(쌀밥 100g, 166 kcal)이 채워져 있다
        rule.waitUntilExactlyOneExists(hasText("총 열량 166 kcal"), 5_000)
        rule.onNodeWithContentDescription("식사 기록 수정").performClick()
        rule.waitUntilExactlyOneExists(hasText("식사 수정"), 5_000)
        rule.waitUntilExactlyOneExists(hasText("100"), 5_000)

        // 섭취량을 200g으로 바꾸고 김치찌개를 추가해 저장
        rule.onNodeWithText("100").performTextReplacement("200")
        rule.onNodeWithText("음식·반찬 이름 검색").performTextInput("김치")
        rule.onNodeWithText("100g당 61 kcal").performClick()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("열량: 393 kcal"))
        rule.onNodeWithText("열량: 393 kcal").assertIsDisplayed()
        rule.onNode(hasScrollAction()).performScrollToNode(hasText("저장"))
        rule.onNodeWithText("저장").performClick()

        // 상세 화면에 수정된 값이 보이고, DB에도 같은 식사(id)가 바뀌어 있다
        rule.waitUntilExactlyOneExists(hasText("총 열량 393 kcal"), 5_000)
        rule.onNodeWithText("김치찌개").assertIsDisplayed()
        val edited = runBlocking { repository.find(id) }!!
        assertEquals(listOf(200.0, 100.0), edited.items.map { it.grams })
        assertEquals(1, runBlocking { repository.meals.first().size })

        // 삭제: 확인 창에서 '삭제'를 누르면 기록이 지워지고 목록은 비어 있다
        rule.onNodeWithContentDescription("식사 기록 삭제").performClick()
        rule.onNodeWithText("삭제").performClick()
        rule.waitUntilExactlyOneExists(hasText("아직 기록한 식사가 없습니다", substring = true), 5_000)
        assertNull(runBlocking { repository.find(id) })
    }
}
