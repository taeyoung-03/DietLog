package com.example.dietlog.ui.input

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.dietlog.data.FoodRepository
import com.example.dietlog.model.Food
import com.example.dietlog.ui.components.NutritionColumns
import com.example.dietlog.model.MealType
import com.example.dietlog.model.Nutrition
import com.example.dietlog.util.NutritionFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

@Composable
fun MealInputScreen(
    onSaved: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MealInputViewModel = viewModel(factory = MealInputViewModel.Factory)
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // 앱을 다시 실행해도 목록에서 사진을 볼 수 있도록 읽기 권한을 유지한다. 실패하면 화면에 알린다.
            val kept = runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }.isSuccess
            viewModel.onPhotoSelected(uri.toString(), kept)
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 8.dp)) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "뒤로 가기")
                }
                Text(if (state.isEditing) "식사 수정" else "식사 입력", style = MaterialTheme.typography.headlineSmall)
            }
        }

        item { SectionTitle("01", "언제 드셨나요?") }
        item {
            DateTimeRow(
                date = state.date,
                time = state.time,
                onDateChange = viewModel::onDateChange,
                onTimeChange = viewModel::onTimeChange
            )
        }

        item { MealTypeRow(selected = state.mealType, onSelect = viewModel::onMealTypeChange) }

        item { SectionTitle("02", "어떤 음식을 드셨나요?") }
        item {
            PhotoBox(
                photoUri = state.photoUri,
                warning = state.photoWarning,
                onClick = {
                    photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onRemove = viewModel::onPhotoRemoved
            )
        }

        item {
            FoodSearchBox(
                query = state.query,
                suggestions = state.suggestions,
                onQueryChange = viewModel::onQueryChange,
                onSelect = viewModel::onFoodSelected
            )
        }

        itemsIndexed(state.entries) { index, entry ->
            FoodEntryRow(
                entry = entry,
                onGramsChange = { viewModel.onGramsChange(index, it) },
                onRemove = { viewModel.onRemoveEntry(index) }
            )
        }

        item { SectionTitle("03", "이번 식사의 영양") }
        item { NutritionPreviewCard(state.preview) }

        item {
            state.errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
            }
            Button(
                onClick = { viewModel.onSave(onSaved) },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.isSaving) "저장 중..." else "저장") }
        }

        item {
            Text(
                "영양 데이터 출처: ${FoodRepository.DATA_SOURCE}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 24.dp)
            )
        }
    }
}

@Composable
private fun SectionTitle(number: String, title: String) {
    Row(modifier = Modifier.padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(number, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DateTimeRow(
    date: LocalDate,
    time: LocalTime,
    onDateChange: (LocalDate) -> Unit,
    onTimeChange: (LocalTime) -> Unit
) {
    var showDate by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }

    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = { showDate = true }, modifier = Modifier.weight(1f)) { Text("날짜 $date") }
        OutlinedButton(onClick = { showTime = true }, modifier = Modifier.weight(1f)) {
            Text("시간 %02d:%02d".format(time.hour, time.minute))
        }
    }

    if (showDate) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let {
                        onDateChange(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDate = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("취소") } }
        ) { DatePicker(state = pickerState) }
    }

    if (showTime) {
        val pickerState = rememberTimePickerState(time.hour, time.minute, is24Hour = true)
        AlertDialog(
            onDismissRequest = { showTime = false },
            confirmButton = {
                TextButton(onClick = {
                    onTimeChange(LocalTime.of(pickerState.hour, pickerState.minute))
                    showTime = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showTime = false }) { Text("취소") } },
            text = { TimePicker(state = pickerState) }
        )
    }
}

@Composable
private fun MealTypeRow(selected: MealType, onSelect: (MealType) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        MealType.entries.forEach { type ->
            FilterChip(
                selected = type == selected,
                onClick = { onSelect(type) },
                label = { Text(type.label) }
            )
        }
    }
}

@Composable
private fun PhotoBox(photoUri: String?, warning: String?, onClick: () -> Unit, onRemove: () -> Unit) {
    Column {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        if (photoUri == null) {
            Text("눌러서 음식 사진 선택")
        } else {
            AsyncImage(
                model = photoUri,
                contentDescription = "선택한 음식 사진",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
    if (photoUri != null) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
            TextButton(onClick = onClick) { Text("사진 변경") }
            TextButton(onClick = onRemove) { Text("사진 삭제") }
        }
    }
    warning?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
    }
}

/**
 * 검색창 + 자동완성 목록 (구글 검색창 형태).
 * 검색창과 목록이 하나의 둥근 상자 안에 있어서, 글자를 입력하면 같은 배경·테두리를 유지한 채
 * 상자가 아래로 늘어나며 목록이 이어서 펼쳐진다. 음식을 누르면 추가되고 상자는 다시 검색창 크기로 접힌다.
 */
@Composable
private fun FoodSearchBox(
    query: String,
    suggestions: List<Food>,
    onQueryChange: (String) -> Unit,
    onSelect: (Food) -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val expanded = query.isNotBlank()

    val shape = RoundedCornerShape(24.dp)
    val borderColor = if (focused || expanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    val borderWidth = if (focused || expanded) 2.dp else 1.dp

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .border(borderWidth, borderColor, shape)
            .animateContentSize()
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            label = { Text("음식·반찬 이름 검색") },
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (query.isNotEmpty()) {
                    IconButton(onClick = { onQueryChange("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "검색어 지우기")
                    }
                }
            },
            singleLine = true,
            interactionSource = interactionSource,
            // 상자의 배경·테두리를 그대로 쓰도록 입력창 자체의 배경과 밑줄은 투명하게 한다.
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            ),
            modifier = Modifier.fillMaxWidth()
        )

        if (expanded) {
            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Column(
                Modifier
                    .heightIn(max = 320.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                if (suggestions.isEmpty()) {
                    Text(
                        "검색 결과가 없습니다.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
                suggestions.forEach { food ->
                    SuggestionRow(food = food, onClick = { onSelect(food) })
                }
            }
        }
    }
}

/** 목록의 한 줄. 검색창과 같은 위치에 검색 아이콘을 두어 줄이 맞춰 보이게 한다. */
@Composable
private fun SuggestionRow(food: Food, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp)
    ) {
        Icon(
            Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Column {
            Text(food.name, style = MaterialTheme.typography.bodyLarge)
            Text(
                "${NutritionFormat.amount(food.baseGrams)}당 ${NutritionFormat.kcal(food.kcal)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun FoodEntryRow(entry: FoodEntry, onGramsChange: (String) -> Unit, onRemove: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(entry.food.name, modifier = Modifier.weight(1f))
        OutlinedTextField(
            value = entry.gramsText,
            onValueChange = onGramsChange,
            label = { Text("섭취량(g)") },
            singleLine = true,
            isError = entry.grams == null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.width(120.dp)
        )
        IconButton(onClick = onRemove) {
            Icon(Icons.Filled.Delete, contentDescription = "${entry.food.name} 삭제")
        }
    }
}

@Composable
private fun NutritionPreviewCard(n: Nutrition) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("영양소 미리보기", style = MaterialTheme.typography.titleMedium)
            Text("열량: ${NutritionFormat.kcal(n.kcal)}")
            NutritionColumns(n, colon = true)
        }
    }
}
