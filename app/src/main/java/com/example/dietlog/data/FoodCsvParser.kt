package com.example.dietlog.data

import com.example.dietlog.model.Food

/**
 * assets/foods.csv 를 [Food] 목록으로 바꾼다.
 * 열 순서: FOOD_CD, FOOD_NM, FOOD_ORIGIN_NM, NUT_CON_SRTR_QUA, ENERC, CHOCDF, PROT, FATCE, SRC_NM, CRTR_YMD
 */
object FoodCsvParser {

    fun parse(lines: List<String>): List<Food> =
        lines.drop(1)                       // 헤더 제외
            .filter { it.isNotBlank() }
            .mapNotNull { parseLine(it) }

    private fun parseLine(line: String): Food? {
        val c = splitCsv(line)
        if (c.size < 9) return null
        val baseGrams = c[3].removeSuffix("g").toDoubleOrNull() ?: return null
        return Food(
            code = c[0],
            name = c[1],
            baseGrams = baseGrams,
            kcal = c[4].toDoubleOrNull() ?: return null,
            carbs = c[5].toDoubleOrNull() ?: return null,
            protein = c[6].toDoubleOrNull() ?: return null,
            fat = c[7].toDoubleOrNull() ?: return null,
            source = c[8]
        )
    }

    /** 큰따옴표로 감싼 칸 안의 쉼표를 구분자로 보지 않는 간단한 CSV 분리 */
    private fun splitCsv(line: String): List<String> {
        val result = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        for (ch in line) {
            when {
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> { result += sb.toString(); sb.clear() }
                else -> sb.append(ch)
            }
        }
        result += sb.toString()
        return result.map { it.trim() }
    }
}
