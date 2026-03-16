package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.Book
import com.ebookreader.data.model.BookFormat
import com.ebookreader.data.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY lastReadDate DESC")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun getBookById(bookId: String): Flow<Book?>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBook(bookId: String): Book?

    @Query("SELECT * FROM books WHERE readingStatus = :status ORDER BY lastReadDate DESC")
    fun getBooksByStatus(status: ReadingStatus): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY lastReadDate DESC")
    fun getFavoriteBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE genre = :genre ORDER BY lastReadDate DESC")
    fun getBooksByGenre(genre: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE author = :author ORDER BY title ASC")
    fun getBooksByAuthor(author: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE format = :format ORDER BY title ASC")
    fun getBooksByFormat(format: BookFormat): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchBooks(query: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE readingStatus = :status ORDER BY addedDate DESC LIMIT :limit")
    fun getRecentBooksByStatus(status: ReadingStatus, limit: Int): Flow<List<Book>>

    @Query("SELECT * FROM books ORDER BY lastReadDate DESC LIMIT :limit")
    fun getRecentlyRead(limit: Int): Flow<List<Book>>

    @Query("SELECT DISTINCT genre FROM books WHERE genre IS NOT NULL ORDER BY genre ASC")
    suspend fun getAllGenres(): List<String>

    @Query("SELECT DISTINCT author FROM books ORDER BY author ASC")
    suspend fun getAllAuthors(): List<String>

    @Query("SELECT COUNT(*) FROM books WHERE readingStatus = :status")
    suspend fun getBookCountByStatus(status: ReadingStatus): Int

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

    @Query("UPDATE books SET currentPage = :currentPage, progress = :progress, lastReadDate = :lastReadDate WHERE id = :bookId")
    suspend fun updateReadingProgress(bookId: String, currentPage: Int, progress: Float, lastReadDate: Long)

    @Query("UPDATE books SET isFavorite = :isFavorite WHERE id = :bookId")
    suspend fun updateFavoriteStatus(bookId: String, isFavorite: Boolean)

    @Query("UPDATE books SET readingStatus = :status WHERE id = :bookId")
    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus)

    @Query("UPDATE books SET userRating = :rating WHERE id = :bookId")
    suspend fun updateUserRating(bookId: String, rating: Float)
}
