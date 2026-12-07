package com.example.dietlog.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [MealEntity::class, MealItemEntity::class], version = 1, exportSchema = false)
abstract class DietDatabase : RoomDatabase() {

    abstract fun mealDao(): MealDao

    companion object {
        @Volatile private var instance: DietDatabase? = null

        fun get(context: Context): DietDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext, DietDatabase::class.java, "diet.db"
                ).build().also { instance = it }
            }
    }
}
