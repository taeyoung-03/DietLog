package com.example.dietlog.ui.list

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dietlog.data.FoodRepository
import com.example.dietlog.model.Meal
import com.example.dietlog.model.Nutrition
import com.example.dietlog.util.DaySummary
import com.example.dietlog.util.NutritionFormat
import java.time.LocalDate
import com.example.dietlog.ui.components.NutritionColumns
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", Locale.KOREAN)

@Composable
fun MealListScreen(
    onAddMeal: () -> Unit,
    onOpenAnalysis: () -> Unit,
    modifier: Modifier = Modifier,
    onOpenMeal: (Long) -> Unit = {},
    viewModel: MealListViewModel = viewModel(factory = MealListViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = modifier,
        // 바깥 Scaffold(MainActivity)가 이미 상태바 여백을 처리하므로 중복 여백을 없앤다.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primary).padding(start = 20.dp, end = 16.dp, top = 16.dp, bottom = 20.dp)
            ) {
                Column(Modifier.weight(1f)) {
                    Text("나의 식사", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f))
                    Text("식사 기록", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                }
                OutlinedButton(onClick = onOpenAnalysis, colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onPrimary), border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.65f))) { Text("식사 분석") }
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddMeal,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("식사 추가") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        if (!state.isLoading) {
            val today = state.days.firstOrNull { it.date == LocalDate.now() }
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "today-summary") { TodaySummary(today) }
                if (state.days.isEmpty()) {
                    item { Text("아직 기록한 식사가 없습니다.\n'식사 추가'를 눌러 기록해 보세요.", modifier = Modifier.padding(vertical = 24.dp), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                } else {
                    item { Text("최근 식사", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp)) }
                    state.days.forEach { day ->
                        item(key = "header-${day.date}") { DayHeader(day) }
                        items(day.meals, key = { it.id }) { meal -> MealCard(meal, onOpenDetail = { onOpenMeal(meal.id) }) }
                    }
                }
                item {
                    Text("영양 데이터 출처: ${FoodRepository.DATA_SOURCE}",
                        style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 16.dp))
                }
            }
        }
    }
}

@Composable
private fun TodaySummary(day: DaySummary?) {
    val nutrition = day?.meals?.fold(Nutrition()) { total, meal -> total + meal.nutrition } ?: Nutrition()
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface), modifier = Modifier.fillMaxWidth().testTag("today-summary")) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("오늘의 식사", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(NutritionFormat.kcal(nutrition.kcal), style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                Text("${day?.mealCount ?: 0}끼", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleMedium)
            }
            if (day == null) Text("오늘의 첫 식사를 기록해 보세요.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            else NutritionColumns(nutrition)
        }
    }
}

/** 날짜 제목 + 그날의 끼니 수와 총 열량 */
@Composable
private fun DayHeader(day: DaySummary) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(day.date.format(DATE_FORMAT), fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        Text("${day.mealCount}끼 · ${NutritionFormat.kcal(day.totalKcal)}")
    }
}

/** 식사 1회. 누르면 입력 내용과 영양소가 펼쳐지고, 펼친 곳의 '상세 보기'로 상세 화면에 간다. */
@Composable
private fun MealCard(meal: Meal, onOpenDetail: () -> Unit) {
    var expanded by rememberSaveable(meal.id) { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .animateContentSize()
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            MealPhoto(meal.photoUri)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(meal.type.label, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    Text(NutritionFormat.kcal(meal.nutrition.kcal), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
                Text("%02d:%02d".format(meal.time.hour, meal.time.minute), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(meal.items.joinToString(", ") { it.food.name }, maxLines = 1, style = MaterialTheme.typography.bodyMedium)
            }
            Icon(
                if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                contentDescription = if (expanded) "접기" else "펼치기"
            )
        }
        if (expanded) MealDetail(meal, onOpenDetail)
    }
}

@Composable
private fun MealPhoto(photoUri: String?) {
    val shape = RoundedCornerShape(14.dp)
    if (photoUri == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(64.dp).clip(shape).background(MaterialTheme.colorScheme.surfaceVariant)
        ) { Text("사진\n없음", style = MaterialTheme.typography.bodySmall) }
    } else {
        AsyncImage(
            model = photoUri,
            contentDescription = "식사 사진",
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(64.dp).clip(shape)
        )
    }
}

/** 펼쳤을 때 보이는 입력 내용(음식별 섭취량·열량)과 영양소 합계 */
@Composable
private fun MealDetail(meal: Meal, onOpenDetail: () -> Unit) {
    Column(
        Modifier.padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        HorizontalDivider()
        Text(
            "날짜 ${meal.date} · 시간 %02d:%02d · %s".format(meal.time.hour, meal.time.minute, meal.type.label),
            style = MaterialTheme.typography.bodySmall
        )
        meal.items.forEach { item ->
            Row {
                Text(item.food.name, modifier = Modifier.weight(1f))
                Text("${NutritionFormat.amount(item.grams)} · ${NutritionFormat.kcal(item.nutrition.kcal)}")
            }
        }
        HorizontalDivider()
        NutritionSummary(meal.nutrition)
        TextButton(onClick = onOpenDetail, modifier = Modifier.align(Alignment.End)) {
            Text("상세 보기")
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun NutritionSummary(n: Nutrition) {
    Column {
        Text("열량 ${NutritionFormat.kcal(n.kcal)}", fontWeight = FontWeight.Bold)
        Text("탄수화물 ${NutritionFormat.grams(n.carbs)} · 단백질 ${NutritionFormat.grams(n.protein)} · 지방 ${NutritionFormat.grams(n.fat)}")
    }
}
