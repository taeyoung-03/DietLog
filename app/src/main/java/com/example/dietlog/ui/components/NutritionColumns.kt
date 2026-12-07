package com.example.dietlog.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.dietlog.model.Nutrition
import com.example.dietlog.util.NutritionFormat

/** 숫자와 단위를 함께 보여 주고 작은 화면이나 큰 글씨에서는 세로로 표시한다. */
@Composable
fun NutritionColumns(nutrition: Nutrition, modifier: Modifier = Modifier, colon: Boolean = false) {
    val separator = if (colon) ": " else " "
    val values = listOf(
        "탄수화물" + separator + NutritionFormat.grams(nutrition.carbs),
        "단백질" + separator + NutritionFormat.grams(nutrition.protein),
        "지방" + separator + NutritionFormat.grams(nutrition.fat)
    )
    BoxWithConstraints(modifier.fillMaxWidth()) {
        if (maxWidth < 320.dp || LocalConfiguration.current.fontScale > 1.25f) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                values.forEach { Text(it, style = MaterialTheme.typography.bodyMedium) }
            }
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                values.forEach { value ->
                    Text(value, modifier = Modifier.weight(1f).padding(vertical = 4.dp),
                        style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
