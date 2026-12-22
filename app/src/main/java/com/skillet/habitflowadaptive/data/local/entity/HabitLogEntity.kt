package com.skillet.habitflowadaptive.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class LogSource {
    APP,
    WIDGET,
    NOTIFICATION
}
@Entity(
    tableName = "habit_logs",
    foreignKeys = [
        ForeignKey(
            entity = HabitEntity::class,
            parentColumns = ["id"],
            childColumns = ["habitId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["habitId", "epochDay"], unique = true),
        Index(value = ["epochDay"])
    ]
)data class HabitLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val habitId: Long,
    val epochDay: Long, // LocalDate.toEpochDay()
    val progressValue: Int = 1,
    val completedAt: Long = System.currentTimeMillis(),
    val source: LogSource = LogSource.APP
)