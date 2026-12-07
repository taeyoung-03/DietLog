package com.example.dietlog.data

import android.content.Context
import com.example.dietlog.model.Food

/** 앱에 포함된 음식 영양 데이터(assets/foods.csv)를 읽어 제공한다. */
class FoodRepository(private val context: Context) {

    val foods: List<Food> by lazy {
        context.assets.open(FILE_NAME).bufferedReader(Charsets.UTF_8).use {
            FoodCsvParser.parse(it.readLines())
        }
    }

    fun search(query: String): List<Food> {
        val q = query.trim()
        if (q.isEmpty()) return emptyList()
        return foods.filter { it.name.contains(q) }
    }

    companion object {
        const val FILE_NAME = "foods.csv"

        /** 앱 화면에 표시할 데이터 출처 */
        const val DATA_SOURCE =
            "식품의약품안전처, 전국통합식품영양성분정보(음식)표준데이터 (공공데이터포털, 데이터기준일자 2026-09-29)"
    }
}
