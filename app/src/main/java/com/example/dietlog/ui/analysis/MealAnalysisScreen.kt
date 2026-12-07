package com.example.dietlog.ui.analysis

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.dietlog.ui.components.NutritionColumns
import com.example.dietlog.util.MealTypeStat
import com.example.dietlog.util.PeriodAnalysis
import com.example.dietlog.util.AnalysisPeriod
import androidx.compose.material3.FilterChip
import com.example.dietlog.util.NutritionFormat

@Composable
fun MealAnalysisScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MealAnalysisViewModel = viewModel(factory = MealAnalysisViewModel.Factory)
) {
    val analysis by viewModel.analysis.collectAsStateWithLifecycle()
    val period by viewModel.period.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로 가기")
                }
                Text("식사 분석", style = MaterialTheme.typography.headlineSmall)
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AnalysisPeriod.entries.forEach { p ->
                    FilterChip(
                        selected = p == period,
                        onClick = { viewModel.onPeriodChange(p) },
                        label = { Text(p.label) }
                    )
                }
            }
        }
        val a = analysis ?: return@LazyColumn
        item {
            Text(
                "분석 기간: ${a.startDate} ~ ${a.endDate} (${a.days}일, 시작일·종료일 포함)",
                style = MaterialTheme.typography.bodyMedium
            )
        }
        item { TotalCard(a) }
        if (a.mealCount == 0) {
            item {
                Text(
                    "${a.period.label} 동안 기록한 식사가 없습니다. 식사를 추가하면 여기에 분석 결과가 나타납니다.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            item { Text("끼니 종류별 섭취 영양소", style = MaterialTheme.typography.titleMedium) }
            items(a.byType, key = { it.type.name }) { stat -> MealTypeCard(stat, a.totalKcal) }
        }
    }
}

@Composable
private fun TotalCard(a: PeriodAnalysis) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("총 섭취 열량", style = MaterialTheme.typography.titleMedium)
            Text(NutritionFormat.kcal(a.totalKcal), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("기록한 식사 ${a.mealCount}회", style = MaterialTheme.typography.bodyMedium)
            NutritionColumns(a.total)
        }
    }
}

/** 끼니 종류 하나의 열량·탄수화물·단백질·지방과 전체 열량 중 비율 */
@Composable
private fun MealTypeCard(stat: MealTypeStat, totalKcal: Double) {
    val n = stat.nutrition
    val share = if (totalKcal > 0) (n.kcal / totalKcal).toFloat() else 0f
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(stat.type.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Text("${stat.mealCount}회")
            }
            Text("열량 ${NutritionFormat.kcal(n.kcal)} (전체의 %.0f%%)".format(share * 100), fontWeight = FontWeight.Bold)
            LinearProgressIndicator(progress = { share }, modifier = Modifier.fillMaxWidth())
            NutritionColumns(n)
        }
    }
}
