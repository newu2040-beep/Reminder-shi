package com.example.data.db

import androidx.room.TypeConverter
import com.example.model.TaskCategory
import com.example.model.TaskPriority
import com.example.model.TaskRecurrence

class Converters {

    @TypeConverter
    fun fromPriority(priority: TaskPriority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): TaskPriority = runCatching {
        TaskPriority.valueOf(value)
    }.getOrDefault(TaskPriority.MEDIUM)

    @TypeConverter
    fun fromRecurrence(recurrence: TaskRecurrence): String = recurrence.name

    @TypeConverter
    fun toRecurrence(value: String): TaskRecurrence = runCatching {
        TaskRecurrence.valueOf(value)
    }.getOrDefault(TaskRecurrence.NONE)

    @TypeConverter
    fun fromCategory(category: TaskCategory): String = category.name

    @TypeConverter
    fun toCategory(value: String): TaskCategory = runCatching {
        TaskCategory.valueOf(value)
    }.getOrDefault(TaskCategory.WORK)

    @TypeConverter
    fun fromStringList(list: List<String>): String = list.joinToString(",")

    @TypeConverter
    fun toStringList(value: String): List<String> = if (value.isBlank()) emptyList() else value.split(",")
}
