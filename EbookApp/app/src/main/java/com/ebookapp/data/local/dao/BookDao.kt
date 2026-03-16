package com.ebookapp.data.local.dao

import androidx.room.*
import com.ebookapp.data.model.Book
import com.ebookapp.data.model.ReadingStatus
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    
    @Query("SELECT * FROM books ORDER BY lastReadDate DESC")
    fun getAllBooks(): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookById(bookId: String): Book?
    
    @Query("SELECT * FROM books WHERE id = :bookId")
    fun getBookByIdFlow(bookId: String): Flow<Book?>
    
    @Query("SELECT * FROM books WHERE readingStatus = :status ORDER BY lastReadDate DESC")
    fun getBooksByStatus(status: ReadingStatus): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE genre = :genre ORDER BY title ASC")
    fun getBooksByGenre(genre: String): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE isFavorite = 1 ORDER BY lastReadDate DESC")
    fun getFavoriteBooks(): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE title LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchBooks(query: String): Flow<List<Book>>
    
    @Query("SELECT * FROM books WHERE readingStatus = 'READING' ORDER BY lastReadDate DESC LIMIT 1")
    fun getCurrentlyReading(): Flow<Book?>
    
    @Query("SELECT DISTINCT genre FROM books WHERE genre != '' ORDER BY genre ASC")
    fun getAllGenres(): Flow<List<String>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<Book>)
    
    @Update
    suspend fun updateBook(book: Book)
    
    @Query("UPDATE books SET currentPage = :page, currentChapter = :chapter, lastReadDate = :lastReadDate WHERE id = :bookId")
    suspend fun updateReadingProgress(bookId: String, page: Int, chapter: Int, lastReadDate: Long)
    
    @Query("UPDATE books SET readingStatus = :status WHERE id = :bookId")
    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus)
    
    @Query("UPDATE books SET isFavorite = :isFavorite WHERE id = :bookId")
    suspend fun updateFavorite(bookId: String, isFavorite: Boolean)
    
    @Query("UPDATE books SET driveFileId = :driveFileId, syncedWithDrive = 1 WHERE id = :bookId")
    suspend fun updateDriveSync(bookId: String, driveFileId: String)
    
    @Delete
    suspend fun deleteBook(book: Book)
    
    @Query("DELETE FROM books WHERE id = :bookId")
    suspend fun deleteBookById(bookId: String)
    
    @Query("SELECT COUNT(*) FROM books")
    fun getTotalBooksCount(): Flow<Int>
    
    @Query("SELECT COUNT(*) FROM books WHERE readingStatus = 'COMPLETED'")
    fun getCompletedBooksCount(): Flow<Int>
}
