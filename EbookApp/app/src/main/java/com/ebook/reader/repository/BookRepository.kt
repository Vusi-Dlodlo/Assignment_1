package com.ebook.reader.repository

import com.ebook.reader.data.local.BookDao
import com.ebook.reader.models.Book
import com.ebook.reader.models.BookFormat
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage
) {
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun getBookById(bookId: String): Flow<Book?> = bookDao.getBookById(bookId)

    suspend fun getBookByIdSync(bookId: String): Book? = bookDao.getBookByIdSync(bookId)

    fun getFavoriteBooks(): Flow<List<Book>> = bookDao.getFavoriteBooks()

    fun getDownloadedBooks(): Flow<List<Book>> = bookDao.getDownloadedBooks()

    fun getBooksByFormat(format: BookFormat): Flow<List<Book>> = bookDao.getBooksByFormat(format)

    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    fun getRecentBooks(limit: Int = 10): Flow<List<Book>> = bookDao.getRecentBooks(limit)

    fun getBooksByCategory(category: String): Flow<List<Book>> = bookDao.getBooksByCategory(category)

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
        syncBookToFirebase(book)
    }

    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
        syncBookToFirebase(book)
    }

    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
        deleteBookFromFirebase(book.id)
    }

    suspend fun updateFavoriteStatus(bookId: String, isFavorite: Boolean) {
        bookDao.updateFavoriteStatus(bookId, isFavorite)
    }

    suspend fun updateLastOpenedDate(bookId: String, timestamp: Long) {
        bookDao.updateLastOpenedDate(bookId, timestamp)
    }

    private suspend fun syncBookToFirebase(book: Book) {
        try {
            firestore.collection("books")
                .document(book.id)
                .set(book)
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    private suspend fun deleteBookFromFirebase(bookId: String) {
        try {
            firestore.collection("books")
                .document(bookId)
                .delete()
                .await()
        } catch (e: Exception) {
            // Handle error
        }
    }

    suspend fun syncBooksFromFirebase(userId: String) {
        try {
            val snapshot = firestore.collection("books")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val books = snapshot.documents.mapNotNull { it.toObject(Book::class.java) }
            bookDao.insertBooks(books)
        } catch (e: Exception) {
            // Handle error
        }
    }
}
