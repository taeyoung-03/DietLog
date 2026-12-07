package com.example.dietlog

import android.app.Application
import com.example.dietlog.data.FoodRepository
import com.example.dietlog.data.MealRepository
import com.example.dietlog.data.local.DietDatabase

/** 앱 전체에서 같이 쓰는 저장소를 한 곳에서 만든다. */
class DietApplication : Application() {
    val foodRepository by lazy { FoodRepository(this) }
    val mealRepository by lazy { MealRepository(DietDatabase.get(this).mealDao()) }
}
