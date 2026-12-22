package com.skillet.habitflowadaptive.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.skillet.habitflowadaptive.data.local.dao.HabitDao
import com.skillet.habitflowadaptive.data.local.entity.HabitEntity
import com.skillet.habitflowadaptive.data.local.entity.HabitLogEntity

@Database(
    entities = [HabitEntity::class, HabitLogEntity::class],
    version = 1,
    exportSchema = false
)abstract class HabitDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao
}