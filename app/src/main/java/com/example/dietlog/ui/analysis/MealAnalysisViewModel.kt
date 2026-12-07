package com.example.dietlog.ui.analysis

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.dietlog.DietApplication
import com.example.dietlog.model.Meal
import com.example.dietlog.util.AnalysisPeriod
import com.example.dietlog.util.MealAnalytics
import com.example.dietlog.util.PeriodAnalysis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

class MealAnalysisViewModel(
    meals: Flow<List<Meal>>,
    today: () -> LocalDate = { LocalDate.now() }
) : ViewModel() {

    /** 선택한 분석 기간. 기본은 과제 요구인 최근 1개월. */
    private val _period = MutableStateFlow(AnalysisPeriod.ONE_MONTH)
    val period: StateFlow<AnalysisPeriod> = _period.asStateFlow()

    /** 저장된 식사나 선택 기간이 바뀔 때마다 분석을 다시 계산한다. 계산 전에는 null. */
    val analysis: StateFlow<PeriodAnalysis?> = combine(meals, _period) { list, p ->
        MealAnalytics.analyze(list, today(), p)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun onPeriodChange(period: AnalysisPeriod) {
        _period.value = period
    }

    companion object {
        val Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as DietApplication
                MealAnalysisViewModel(app.mealRepository.meals)
            }
        }
    }
}
