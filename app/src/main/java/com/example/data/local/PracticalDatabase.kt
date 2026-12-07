package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ExamEntity::class,
        StudentEntity::class,
        EvaluationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PracticalDatabase : RoomDatabase() {
    abstract fun practicalDao(): PracticalDao

    companion object {
        @Volatile
        private var INSTANCE: PracticalDatabase? = null

        fun getInstance(context: Context): PracticalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PracticalDatabase::class.java,
                    "dhse_physics_practical.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
