package com.skillet.habitflowadaptive.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class HabitType{
    BOOLEAN,
    NUMERIC
}

@Entity(tableName = "habits")
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val type: HabitType = HabitType.BOOLEAN,
    val targetValue: Int = 1,
    val scheduleMask: Int = 127, // 127 (0b1111111) = lunes a domingo
    val reminderMinutes: Int? = null, // ej. 480 = 8:00 AM, null = sin recordatorio
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)