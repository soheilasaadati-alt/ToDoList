package com.mytodo.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object Status {
    const val PENDING = 0
    const val DONE = 1
    const val NOT_DONE = 2
}

object Priority {
    const val LOW = 0
    const val MEDIUM = 1
    const val HIGH = 2
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val details: String = "",
    /** تاریخ سررسید به صورت LocalDate.toEpochDay (میلادی)؛ نمایش به شمسی تبدیل می‌شود */
    val dueEpochDay: Long? = null,
    val priority: Int = Priority.MEDIUM,
    val status: Int = Status.PENDING,
    /** توضیحی که هنگام «انجام شد» یا «انجام نشد» نوشته می‌شود */
    val resultNote: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val finishedAt: Long? = null
)
