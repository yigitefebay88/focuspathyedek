package com.focuspath.app.core.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY lastOpenedAt DESC, addedAt DESC")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY lastOpenedAt DESC, addedAt DESC")
    suspend fun getAllBooksOnce(): List<BookEntity>

    @Query("SELECT * FROM books WHERE id = :id")
    suspend fun getBookById(id: Long): BookEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: BookEntity): Long

    @Update
    suspend fun updateBook(book: BookEntity)

    @Delete
    suspend fun deleteBook(book: BookEntity)

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' " +
           "OR author LIKE '%' || :query || '%' " +
           "OR category LIKE '%' || :query || '%' " +
           "OR tags LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchBooks(query: String): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE textContent LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchBookContent(query: String): Flow<List<BookEntity>>

    @Query("UPDATE books SET currentPage = :page, lastOpenedAt = :time WHERE id = :id")
    suspend fun updateReadingProgress(id: Long, page: Int, time: Long)

    @Query("UPDATE books SET bookmarks = :bookmarks WHERE id = :id")
    suspend fun updateBookmarks(id: Long, bookmarks: String)

    @Query("UPDATE books SET summary = :summary WHERE id = :id")
    suspend fun updateSummary(id: Long, summary: String)

    @Query("UPDATE books SET rating = :rating WHERE id = :id")
    suspend fun updateRating(id: Long, rating: Int)

    @Query("SELECT DISTINCT category FROM books")
    fun getCategories(): Flow<List<String>>

    @Query("SELECT * FROM books WHERE category = :category ORDER BY lastOpenedAt DESC, addedAt DESC")
    fun getBooksByCategory(category: String): Flow<List<BookEntity>>

    @Query("SELECT COUNT(*) FROM books")
    fun getBookCount(): Flow<Int>

    @Query("SELECT * FROM books WHERE lastOpenedAt > 0 ORDER BY lastOpenedAt DESC LIMIT :limit")
    fun getRecentlyRead(limit: Int): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY lastOpenedAt DESC, addedAt DESC LIMIT :limit")
    fun getRecentBooks(limit: Int): Flow<List<BookEntity>>

    @Query("UPDATE books SET category = :category WHERE id = :id")
    suspend fun updateCategory(id: Long, category: String)

    @Query("UPDATE books SET tags = :tags WHERE id = :id")
    suspend fun updateTags(id: Long, tags: String)

    @Query("SELECT * FROM books ORDER BY title ASC")
    fun getBooksByTitle(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY author ASC")
    fun getBooksByAuthor(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books ORDER BY rating DESC, addedAt DESC")
    fun getBooksByRating(): Flow<List<BookEntity>>

    @Query("UPDATE books SET lastOpenedAt = :time WHERE id = :id")
    suspend fun updateLastOpened(id: Long, time: Long)
}
