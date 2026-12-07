package com.example.dietlog.ui.input

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietlog.DietApplication
import com.example.dietlog.model.Food
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import com.example.dietlog.util.NutritionCalculator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

/**
 * 식사 입력과 수정을 같이 맡는다.
 * [editMealId]가 있으면 수정 모드: 저장된 식사를 불러와 채우고, 저장하면 같은 기록을 고친다.
 */
class MealInputViewModel(
    private val searchFoods: (String) -> List<Food>,
    private val saveMeal: suspend (Meal) -> Unit,
    private val editMealId: Long? = null,
    loadMeal: suspend (Long) -> Meal? = { null },
    private val updateMeal: suspend (Meal) -> Unit = {}
) : ViewModel() {

    private val _uiState = MutableStateFlow(MealInputUiState(isEditing = editMealId != null))
    val uiState: StateFlow<MealInputUiState> = _uiState.asStateFlow()

    init {
        if (editMealId != null) {
            viewModelScope.launch {
                val meal = loadMeal(editMealId)
                if (meal == null) {
                    _uiState.update { it.copy(errorMessage = "수정할 식사 기록을 찾을 수 없습니다.") }
                } else {
                    _uiState.update {
                        it.copy(date = meal.date, time = meal.time, mealType = meal.type, photoUri = meal.photoUri)
                    }
                    updateEntries { meal.items.map { item -> FoodEntry(item.food, gramsText(item.grams)) } }
                }
            }
        }
    }

    fun onDateChange(date: LocalDate) = _uiState.update { it.copy(date = date) }

    fun onTimeChange(time: LocalTime) = _uiState.update { it.copy(time = time) }

    fun onMealTypeChange(type: MealType) = _uiState.update { it.copy(mealType = type) }

    /**
     * 사진을 고르면 저장한다. [permissionKept]가 false면(읽기 권한 유지 실패)
     * 앱을 다시 열었을 때 사진이 안 보일 수 있으므로 숨기지 않고 안내 문구를 보여 준다.
     */
    fun onPhotoSelected(uri: String?, permissionKept: Boolean = true) {
        if (uri != null) _uiState.update {
            it.copy(
                photoUri = uri,
                photoWarning = if (permissionKept) null else "사진 접근 권한을 유지하지 못했습니다. 앱을 다시 실행하면 사진이 보이지 않을 수 있습니다."
            )
        }
    }

    /** 선택한 사진을 뺀다. */
    fun onPhotoRemoved() = _uiState.update { it.copy(photoUri = null, photoWarning = null) }

    fun onQueryChange(query: String) = _uiState.update {
        it.copy(query = query, suggestions = searchFoods(query).take(MAX_SUGGESTIONS))
    }

    /** 검색 결과에서 음식을 고르면 그 음식의 기준량(예: 100g)을 기본 섭취량으로 추가한다. */
    fun onFoodSelected(food: Food) {
        updateEntries { it + FoodEntry(food = food, gramsText = gramsText(food.baseGrams)) }
        _uiState.update { it.copy(query = "", suggestions = emptyList()) }
    }

    fun onGramsChange(index: Int, text: String) = updateEntries { list ->
        list.mapIndexed { i, e -> if (i == index) e.copy(gramsText = text) else e }
    }

    fun onRemoveEntry(index: Int) = updateEntries { list ->
        list.filterIndexed { i, _ -> i != index }
    }

    /** 입력을 검사한 뒤 저장한다. 저장 중에는 다시 누를 수 없다. */
    fun onSave(onSaved: () -> Unit) {
        val state = _uiState.value
        if (state.isSaving) return
        val error = validate(state)
        if (error != null) {
            _uiState.update { it.copy(errorMessage = error) }
            return
        }
        _uiState.update { it.copy(isSaving = true, errorMessage = null) }
        viewModelScope.launch {
            try {
                val meal = Meal(
                    id = editMealId ?: 0,
                    date = state.date,
                    time = state.time,
                    type = state.mealType,
                    photoUri = state.photoUri,
                    items = state.entries.map { MealItem(it.food, it.grams!!) }
                )
                if (editMealId != null) updateMeal(meal) else saveMeal(meal)
                _uiState.update { it.copy(isSaving = false) }
                onSaved()
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, errorMessage = "저장에 실패했습니다: ${e.message}") }
            }
        }
    }

    private fun validate(state: MealInputUiState): String? = when {
        state.entries.isEmpty() -> "음식을 1개 이상 추가해 주세요."
        state.entries.any { it.grams == null } -> "섭취량은 0보다 큰 숫자로 입력해 주세요."
        else -> null
    }

    /** 음식 목록이 바뀔 때마다 영양소 미리보기를 다시 계산한다. */
    private fun updateEntries(transform: (List<FoodEntry>) -> List<FoodEntry>) {
        _uiState.update { state ->
            val entries = transform(state.entries)
            val valid = entries.mapNotNull { e -> e.grams?.let { e.food to it } }
            state.copy(entries = entries, preview = NutritionCalculator.total(valid), errorMessage = null)
        }
    }

    /** 섭취량을 입력칸 문자열로: 정수면 "150", 아니면 "150.5" */
    private fun gramsText(grams: Double): String =
        if (grams % 1.0 == 0.0) grams.toLong().toString() else grams.toString()

    companion object {
        private const val MAX_SUGGESTIONS = 8

        /** Navigation 인자 이름(수정 화면에서만 있음) */
        const val MEAL_ID_ARG = "mealId"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DietApplication
                val editId = createSavedStateHandle().get<Long>(MEAL_ID_ARG)
                MealInputViewModel(
                    searchFoods = app.foodRepository::search,
                    saveMeal = app.mealRepository::save,
                    editMealId = editId,
                    loadMeal = app.mealRepository::find,
                    updateMeal = app.mealRepository::update
                )
            }
        }
    }
}
