package com.ebookapp.data.repository

import com.ebookapp.data.local.dao.BookDao
import com.ebookapp.data.local.dao.BookmarkDao
import com.ebookapp.data.model.Book
import com.ebookapp.data.model.Bookmark
import com.ebookapp.data.model.ReadingStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val bookmarkDao: BookmarkDao
) {
    
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()
    
    fun getBooksByStatus(status: ReadingStatus): Flow<List<Book>> = 
        bookDao.getBooksByStatus(status)
    
    fun getBooksByGenre(genre: String): Flow<List<Book>> = 
        bookDao.getBooksByGenre(genre)
    
    fun getFavoriteBooks(): Flow<List<Book>> = bookDao.getFavoriteBooks()
    
    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)
    
    fun getCurrentlyReading(): Flow<Book?> = bookDao.getCurrentlyReading()
    
    fun getAllGenres(): Flow<List<String>> = bookDao.getAllGenres()
    
    fun getBookById(bookId: String): Flow<Book?> = bookDao.getBookByIdFlow(bookId)
    
    suspend fun addBook(book: Book) = bookDao.insertBook(book)
    
    suspend fun updateBook(book: Book) = bookDao.updateBook(book)
    
    suspend fun updateReadingProgress(bookId: String, page: Int, chapter: Int) {
        bookDao.updateReadingProgress(bookId, page, chapter, System.currentTimeMillis())
    }
    
    suspend fun updateReadingStatus(bookId: String, status: ReadingStatus) {
        bookDao.updateReadingStatus(bookId, status)
    }
    
    suspend fun toggleFavorite(bookId: String, isFavorite: Boolean) {
        bookDao.updateFavorite(bookId, isFavorite)
    }
    
    suspend fun deleteBook(bookId: String) = bookDao.deleteBookById(bookId)
    
    fun getTotalBooksCount(): Flow<Int> = bookDao.getTotalBooksCount()
    
    fun getCompletedBooksCount(): Flow<Int> = bookDao.getCompletedBooksCount()
    
    fun getBookmarksForBook(bookId: String): Flow<List<Bookmark>> = 
        bookmarkDao.getBookmarksForBook(bookId)
    
    suspend fun addBookmark(bookmark: Bookmark) = bookmarkDao.insertBookmark(bookmark)
    
    suspend fun deleteBookmark(bookmark: Bookmark) = bookmarkDao.deleteBookmark(bookmark)
}
