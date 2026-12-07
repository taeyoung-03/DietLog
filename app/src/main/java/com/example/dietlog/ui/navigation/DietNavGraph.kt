package com.example.dietlog.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.example.dietlog.ui.detail.MealDetailScreen
import com.example.dietlog.ui.detail.MealDetailViewModel
import com.example.dietlog.ui.input.MealInputViewModel
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.dietlog.ui.analysis.MealAnalysisScreen
import com.example.dietlog.ui.input.MealInputScreen
import com.example.dietlog.ui.list.MealListScreen

object Routes {
    const val LIST = "meal_list"
    const val INPUT = "meal_input"
    const val ANALYSIS = "meal_analysis"
    const val DETAIL = "meal_detail/{${MealDetailViewModel.MEAL_ID_ARG}}"

    fun detail(mealId: Long) = "meal_detail/$mealId"

    const val EDIT = "meal_edit/{${MealInputViewModel.MEAL_ID_ARG}}"

    fun edit(mealId: Long) = "meal_edit/$mealId"
}

/**
 * 시작 화면은 식사 목록. '식사 추가'로 입력 화면에 가고, 저장하면 목록으로 돌아온다.
 * 카드를 펼쳐 '상세 보기'를 누르면 식사 id만 넘겨 상세 화면에 가고, 상세 화면은 같은 저장소에서 식사를 다시 읽는다.
 * '식사 분석'으로 분석 화면에 간다.
 */
@Composable
fun DietNavGraph(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = Routes.LIST, modifier = modifier) {
        composable(Routes.LIST) {
            MealListScreen(
                onAddMeal = { navController.navigate(Routes.INPUT) },
                onOpenAnalysis = { navController.navigate(Routes.ANALYSIS) },
                onOpenMeal = { id -> navController.navigate(Routes.detail(id)) }
            )
        }
        composable(Routes.INPUT) {
            MealInputScreen(
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(MealDetailViewModel.MEAL_ID_ARG) { type = NavType.LongType })
        ) {
            MealDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate(Routes.edit(id)) }
            )
        }
        // 수정: 입력 화면을 수정 모드로 다시 쓴다. 저장하면 상세 화면으로 돌아가고, 상세는 바뀐 값을 바로 보여 준다.
        composable(
            route = Routes.EDIT,
            arguments = listOf(navArgument(MealInputViewModel.MEAL_ID_ARG) { type = NavType.LongType })
        ) {
            MealInputScreen(
                onSaved = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ANALYSIS) {
            MealAnalysisScreen(onBack = { navController.popBackStack() })
        }
    }
}
