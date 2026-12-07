package com.example.dietlog.data

import com.example.dietlog.data.local.MealDao
import com.example.dietlog.data.local.MealEntity
import com.example.dietlog.data.local.MealItemEntity
import com.example.dietlog.data.local.MealWithItems
import com.example.dietlog.model.Food
import com.example.dietlog.model.Meal
import com.example.dietlog.model.MealItem
import com.example.dietlog.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.LocalTime

class MealRepository(private val dao: MealDao) {

    val meals: Flow<List<Meal>> = dao.observeMeals().map { list -> list.map { it.toMeal() } }

    /** 상세 화면용: 목록과 같은 저장 데이터에서 식사 1개를 가져온다. */
    fun meal(id: Long): Flow<Meal?> = dao.observeMeal(id).map { it?.toMeal() }

    suspend fun delete(id: Long) = dao.deleteMeal(id)

    suspend fun save(meal: Meal) {
        val (entity, items) = meal.toEntities()
        dao.insertMealWithItems(entity, items)
    }

    /** 저장된 식사(같은 id)를 새 내용으로 바꾼다. 음식 목록도 통째로 바뀐다. */
    suspend fun update(meal: Meal) {
        require(meal.id > 0) { "수정할 식사의 id가 필요합니다." }
        val (entity, items) = meal.toEntities()
        dao.updateMealWithItems(entity, items)
    }

    /** 수정 화면에서 기존 식사를 불러온다. 없으면 null. */
    suspend fun find(id: Long): Meal? = dao.getMeal(id)?.toMeal()
}

private fun Meal.toEntities(): Pair<MealEntity, List<MealItemEntity>> {
    val entity = MealEntity(
        id = id,
        date = date.toString(),
        time = "%02d:%02d".format(time.hour, time.minute),
        mealType = type.name,
        photoUri = photoUri
    )
    val itemEntities = items.map {
        MealItemEntity(
            mealId = id,
            foodCode = it.food.code,
            foodName = it.food.name,
            baseGrams = it.food.baseGrams,
            kcal = it.food.kcal,
            carbs = it.food.carbs,
            protein = it.food.protein,
            fat = it.food.fat,
            source = it.food.source,
            grams = it.grams
        )
    }
    return entity to itemEntities
}

private fun MealWithItems.toMeal() = Meal(
    id = meal.id,
    date = LocalDate.parse(meal.date),
    time = LocalTime.parse(meal.time),
    type = MealType.valueOf(meal.mealType),
    photoUri = meal.photoUri,
    items = items.map {
        MealItem(
            food = Food(it.foodCode, it.foodName, it.baseGrams, it.kcal, it.carbs, it.protein, it.fat, it.source),
            grams = it.grams
        )
    }
)
