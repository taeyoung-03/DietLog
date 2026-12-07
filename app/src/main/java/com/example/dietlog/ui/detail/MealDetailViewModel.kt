package com.example.dietlog.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietlog.DietApplication
import com.example.dietlog.model.Meal
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** 상세 화면 상태. 불러오는 중 / 식사 있음 / 해당 id의 식사가 없음 */
data class MealDetailUiState(
    val isLoading: Boolean = true,
    val meal: Meal? = null
) {
    val isNotFound: Boolean get() = !isLoading && meal == null
}

/**
 * 목록에서 넘겨받은 식사 id로 저장된 식사 1개를 보여 준다.
 * 목록과 같은 저장소(Room)의 데이터를 쓰므로 두 화면의 값이 항상 같다.
 */
class MealDetailViewModel(
    meal: Flow<Meal?>,
    private val deleteMeal: suspend (Long) -> Unit = {}
) : ViewModel() {

    val uiState: StateFlow<MealDetailUiState> = meal
        .map { MealDetailUiState(isLoading = false, meal = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MealDetailUiState())

    /** 지금 보고 있는 식사를 지우고, 끝나면 [onDeleted]를 부른다(목록으로 돌아가기). */
    fun onDelete(onDeleted: () -> Unit) {
        val id = uiState.value.meal?.id ?: return
        viewModelScope.launch {
            deleteMeal(id)
            onDeleted()
        }
    }

    companion object {
        /** Navigation 인자 이름 */
        const val MEAL_ID_ARG = "mealId"

        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DietApplication
                val handle: SavedStateHandle = createSavedStateHandle()
                val id = handle.get<Long>(MEAL_ID_ARG) ?: -1L
                MealDetailViewModel(app.mealRepository.meal(id), app.mealRepository::delete)
            }
        }
    }
}
