package com.focuspath.app.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String = "",
    val author: String = "",
    val filePath: String = "",
    val fileType: String = "",
    val fileSize: Long = 0,
    val coverPath: String? = null,
    val category: String = "Genel",
    val tags: String = "",
    val totalPages: Int = 0,
    val currentPage: Int = 0,
    val bookmarks: String = "",
    val lastOpenedAt: Long = 0,
    val addedAt: Long = System.currentTimeMillis(),
    val summary: String? = null,
    val rating: Int = 0,
    val textContent: String? = null
)
