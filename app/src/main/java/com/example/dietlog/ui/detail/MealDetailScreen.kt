package com.example.dietlog.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dietlog.model.Meal
import com.example.dietlog.ui.components.NutritionColumns
import com.example.dietlog.model.MealItem
import com.example.dietlog.util.NutritionFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy년 M월 d일 (E)", Locale.KOREAN)

/** 식사 상세 화면: 사진, 날짜·시간·끼니, 음식별 섭취량·열량, 총 열량과 탄수화물·단백질·지방 */
@Composable
fun MealDetailScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onDeleted: () -> Unit = onBack,
    onEdit: (Long) -> Unit = {},
    viewModel: MealDetailViewModel = viewModel(factory = MealDetailViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("식사 기록 삭제") },
            text = { Text("이 식사 기록을 삭제할까요? 삭제하면 목록과 분석에서도 빠지며 되돌릴 수 없습니다.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.onDelete(onDeleted)
                }) { Text("삭제", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("취소") } }
        )
    }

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
                Text("식사 상세", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.weight(1f))
                state.meal?.let { m ->
                    IconButton(onClick = { onEdit(m.id) }) {
                        Icon(Icons.Filled.Edit, contentDescription = "식사 기록 수정")
                    }
                    IconButton(onClick = { confirmDelete = true }) {
                        Icon(Icons.Filled.Delete, contentDescription = "식사 기록 삭제", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
        val meal = state.meal
        when {
            state.isLoading -> Unit
            meal == null -> item {
                Text(
                    "식사 기록을 찾을 수 없습니다. 삭제되었거나 잘못된 기록입니다.",
                    color = MaterialTheme.colorScheme.error
                )
            }
            else -> {
                item { DetailPhoto(meal.photoUri) }
                item { InfoCard(meal) }
                item { Text("먹은 음식", style = MaterialTheme.typography.titleMedium) }
                items(meal.items) { FoodItemRow(it) }
                item { TotalCard(meal) }
            }
        }
    }
}

@Composable
private fun DetailPhoto(photoUri: String?) {
    val shape = RoundedCornerShape(12.dp)
    if (photoUri == null) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) { Text("등록된 사진이 없습니다.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
    } else {
        AsyncImage(
            model = photoUri,
            contentDescription = "식사 사진",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().height(220.dp).clip(shape)
        )
    }
}

@Composable
private fun InfoCard(meal: Meal) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(meal.date.format(DATE_FORMAT), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("시간 %02d:%02d · %s".format(meal.time.hour, meal.time.minute, meal.type.label))
        }
    }
}

/** 음식 1개: 이름, 기준량당 열량, 섭취량과 섭취 열량 */
@Composable
private fun FoodItemRow(item: MealItem) {
    Card(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Column(Modifier.weight(1f)) {
                Text(item.food.name, fontWeight = FontWeight.Bold)
                Text(
                    "${NutritionFormat.amount(item.food.baseGrams)}당 ${NutritionFormat.kcal(item.food.kcal)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(NutritionFormat.amount(item.grams), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(NutritionFormat.kcal(item.nutrition.kcal), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun TotalCard(meal: Meal) {
    val n = meal.nutrition
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("총 영양소", style = MaterialTheme.typography.titleMedium)
            Text("총 열량 ${NutritionFormat.kcal(n.kcal)}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            HorizontalDivider(Modifier.padding(vertical = 4.dp))
            NutritionColumns(n)
        }
    }
}
