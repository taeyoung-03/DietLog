package com.example.dietlog.data.local

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

/** 식사 1회 (meals 테이블) */
@Entity(tableName = "meals")
data class MealEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,        // yyyy-MM-dd
    val time: String,        // HH:mm
    val mealType: String,    // MealType.name
    val photoUri: String?
)

/**
 * 식사에 포함된 음식 (meal_items 테이블, 식사 1 : 음식 N).
 * 저장 당시의 영양 정보를 함께 보관해 나중에 음식 데이터가 바뀌어도 기록이 유지되게 한다.
 */
@Entity(
    tableName = "meal_items",
    foreignKeys = [ForeignKey(
        entity = MealEntity::class,
        parentColumns = ["id"],
        childColumns = ["mealId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("mealId")]
)
data class MealItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealId: Long,
    val foodCode: String,
    val foodName: String,
    val baseGrams: Double,
    val kcal: Double,
    val carbs: Double,
    val protein: Double,
    val fat: Double,
    val source: String,
    val grams: Double
)

/** 식사와 그 음식 목록을 함께 조회하기 위한 관계 클래스 */
data class MealWithItems(
    @Embedded val meal: MealEntity,
    @Relation(parentColumn = "id", entityColumn = "mealId")
    val items: List<MealItemEntity>
)
