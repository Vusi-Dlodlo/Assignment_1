package com.ebook.reader.data.local

import androidx.room.*
import com.ebook.reader.models.Book
import com.ebook.reader.models.BookFormat
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY lastOpenedDate DESC")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun getBookById(bookId: String): Flow<Book?>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookByIdSync(bookId: String): Book?

    @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY addedDate DESC")
    fun getFavoriteBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE isDownloaded = 1 ORDER BY addedDate DESC")
    fun getDownloadedBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE format = :format ORDER BY addedDate DESC")
    fun getBooksByFormat(format: BookFormat): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchBooks(query: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE lastOpenedDate IS NOT NULL ORDER BY lastOpenedDate DESC LIMIT :limit")
    fun getRecentBooks(limit: Int = 10): Flow<List<Book>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<Book>)

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)

    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBookById(bookId: String)

    @Query("UPDATE books SET isFavorite = :isFavorite WHERE id = :bookId")
    suspend fun updateFavoriteStatus(bookId: String, isFavorite: Boolean)

    @Query("UPDATE books SET lastOpenedDate = :timestamp WHERE id = :bookId")
    suspend fun updateLastOpenedDate(bookId: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM books")
    fun getTotalBooksCount(): Flow<Int>

    @Query("SELECT * FROM books WHERE categories LIKE '%' || :category || '%' ORDER BY addedDate DESC")
    fun getBooksByCategory(category: String): Flow<List<Book>>
}
