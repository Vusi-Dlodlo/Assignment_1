package com.ebookreader.app.data.repository

import com.ebookreader.app.data.local.dao.BookDao
import com.ebookreader.app.data.model.Book
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BookRepository @Inject constructor(
    private val bookDao: BookDao,
    private val firestore: FirebaseFirestore
) {
    fun getAllBooks(): Flow<List<Book>> = bookDao.getAllBooks()

    fun getBookById(bookId: String): Flow<Book?> = bookDao.getBookById(bookId)

    fun getFavoriteBooks(): Flow<List<Book>> = bookDao.getFavoriteBooks()

    fun getBooksByGenre(genre: String): Flow<List<Book>> = bookDao.getBooksByGenre(genre)

    fun getBooksByAuthor(author: String): Flow<List<Book>> = bookDao.getBooksByAuthor(author)

    fun getDownloadedBooks(): Flow<List<Book>> = bookDao.getDownloadedBooks()

    fun searchBooks(query: String): Flow<List<Book>> = bookDao.searchBooks(query)

    fun getAllGenres(): Flow<List<String>> = bookDao.getAllGenres()

    fun getAllAuthors(): Flow<List<String>> = bookDao.getAllAuthors()

    suspend fun insertBook(book: Book) {
        bookDao.insertBook(book)
        syncBookToFirestore(book)
    }

    suspend fun updateBook(book: Book) {
        bookDao.updateBook(book)
        syncBookToFirestore(book)
    }

    suspend fun deleteBook(book: Book) {
        bookDao.deleteBook(book)
        deleteBookFromFirestore(book.id)
    }

    suspend fun updateFavoriteStatus(bookId: String, isFavorite: Boolean) {
        bookDao.updateFavoriteStatus(bookId, isFavorite)
    }

    suspend fun updateLastOpened(bookId: String) {
        bookDao.updateLastOpened(bookId, System.currentTimeMillis())
    }

    private suspend fun syncBookToFirestore(book: Book) {
        try {
            firestore.collection("books")
                .document(book.id)
                .set(book)
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun deleteBookFromFirestore(bookId: String) {
        try {
            firestore.collection("books")
                .document(bookId)
                .delete()
                .await()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun syncBooksFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("books")
                .whereEqualTo("userId", userId)
                .get()
                .await()

            val books = snapshot.documents.mapNotNull { it.toObject(Book::class.java) }
            bookDao.insertBooks(books)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
