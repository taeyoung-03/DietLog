package com.example.dietlog.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietlog.DietApplication
import com.example.dietlog.model.Meal
import com.example.dietlog.util.DaySummary
import com.example.dietlog.util.MealSummary
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class MealListUiState(
    val isLoading: Boolean = true,
    val days: List<DaySummary> = emptyList()
)

class MealListViewModel(meals: Flow<List<Meal>>) : ViewModel() {

    /** 저장된 식사가 바뀔 때마다 날짜별 묶음과 요약을 다시 만든다. */
    val uiState: StateFlow<MealListUiState> = meals
        .map { MealListUiState(isLoading = false, days = MealSummary.groupByDate(it)) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MealListUiState())

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DietApplication
                MealListViewModel(app.mealRepository.meals)
            }
        }
    }
}
