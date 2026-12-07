package com.example.dietlog.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {

    @Insert
    suspend fun insertMeal(meal: MealEntity): Long

    @Insert
    suspend fun insertItems(items: List<MealItemEntity>)

    /** 식사와 음식 목록을 하나의 트랜잭션으로 저장한다. */
    @Transaction
    suspend fun insertMealWithItems(meal: MealEntity, items: List<MealItemEntity>) {
        val mealId = insertMeal(meal)
        insertItems(items.map { it.copy(mealId = mealId) })
    }

    @Update
    suspend fun updateMeal(meal: MealEntity)

    @Query("DELETE FROM meal_items WHERE mealId = :mealId")
    suspend fun deleteItems(mealId: Long)

    /** 식사 수정: 식사 정보를 고치고 음식 목록은 새 목록으로 바꾼다. 하나의 트랜잭션으로 처리한다. */
    @Transaction
    suspend fun updateMealWithItems(meal: MealEntity, items: List<MealItemEntity>) {
        updateMeal(meal)
        deleteItems(meal.id)
        insertItems(items.map { it.copy(mealId = meal.id) })
    }

    /** 수정 화면에서 기존 내용을 한 번 불러올 때 쓴다. */
    @Transaction
    @Query("SELECT * FROM meals WHERE id = :id")
    suspend fun getMeal(id: Long): MealWithItems?

    /** 최신 날짜·시간 순으로 모든 식사를 가져온다. */
    @Transaction
    @Query("SELECT * FROM meals ORDER BY date DESC, time DESC")
    fun observeMeals(): Flow<List<MealWithItems>>

    /** 식사 1개를 지운다. 식사에 포함된 음식(meal_items)은 외래 키 CASCADE로 함께 지워진다. */
    @Query("DELETE FROM meals WHERE id = :id")
    suspend fun deleteMeal(id: Long)

    /** 식사 1개를 id로 가져온다. 없으면 null. (상세 화면용) */
    @Transaction
    @Query("SELECT * FROM meals WHERE id = :id")
    fun observeMeal(id: Long): Flow<MealWithItems?>
}
