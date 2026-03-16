package com.ebookreader.data.repository

import com.ebookreader.data.local.BookDao
import com.ebookreader.data.model.Book
import com.ebookreader.data.model.BookFormat
import com.ebookreader.data.model.ReadingStatus
import com.ebookreader.data.remote.FirebaseService
import com.ebookreader.data.remote.GoogleDriveService
import kotlinx.coroutines.flow.Flow
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val firebaseService: FirebaseService,
    private val driveService: GoogleDriveService
) {
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun getBookById(bookId: String): Flow<Book?> = bookDao.getBookById(bookId)

    suspend fun getBook(bookId: String): Book? = bookDao.getBook(bookId)

    fun getBooksByStatus(status: ReadingStatus): Flow<List<Book>> =
        bookDao.getBooksByStatus(status)

    fun getFavoriteBooks(): Flow<List<Book>> = bookDao.getFavoriteBooks()

    fun getBooksByGenre(genre: String): Flow<List<Book>> = bookDao.getBooksByGenre(genre)

    fun getBooksByAuthor(author: String): Flow<List<Book>> = bookDao.getBooksByAuthor(author)

    fun getBooksByFormat(format: BookFormat): Flow<List<Book>> = bookDao.getBooksByFormat(format)

    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    fun getRecentlyRead(limit: Int = 10): Flow<List<Book>> = bookDao.getRecentlyRead(limit)

    suspend fun getAllGenres(): List<String> = bookDao.getAllGenres()

    suspend fun getAllAuthors(): List<String> = bookDao.getAllAuthors()

    suspend fun getBookCountByStatus(status: ReadingStatus): Int =
        bookDao.getBookCountByStatus(status)

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
    }

    suspend fun insertBooks(books: List<Book>) {
        bookDao.insertBooks(books)
    }

    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
    }

    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
        // Also delete from Firebase
        firebaseService.deleteBook(book.id)
    }

    suspend fun deleteBookById(bookId: String) {
        bookDao.deleteBookById(bookId)
        firebaseService.deleteBook(bookId)
    }

    suspend fun updateReadingProgress(
        bookId: String,
        currentPage: Int,
        progress: Float,
        lastReadDate: Long
    ) {
        bookDao.updateReadingProgress(bookId, currentPage, progress, lastReadDate)
    }

    suspend fun updateFavoriteStatus(bookId: String, isFavorite: Boolean) {
        bookDao.updateFavoriteStatus(bookId, isFavorite)
    }

    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus) {
        bookDao.updateReadingStatus(bookId, status)
    }

    suspend fun updateUserRating(bookId: String, rating: Float) {
        bookDao.updateUserRating(bookId, rating)
    }

    suspend fun syncWithFirebase(book: Book): Result<Unit> {
        return firebaseService.syncBook(book)
    }

    suspend fun syncAllWithFirebase() {
        val userId = firebaseService.getCurrentUser()?.uid ?: return
        val remoteBooks = firebaseService.getUserBooks(userId).getOrNull() ?: emptyList()
        insertBooks(remoteBooks)
    }

    suspend fun uploadToGoogleDrive(book: Book, localFile: File): Result<String> {
        return driveService.syncBook(book.id, localFile)
    }

    suspend fun downloadFromGoogleDrive(fileId: String, destinationFile: File): Result<Unit> {
        return driveService.downloadFile(fileId, destinationFile)
    }
}
