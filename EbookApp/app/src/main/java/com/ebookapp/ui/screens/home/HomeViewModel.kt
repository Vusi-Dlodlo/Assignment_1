package com.ebookapp.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebookapp.data.model.Book
import com.ebookapp.data.model.ReadingStatus
import com.ebookapp.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {
    
    val currentlyReading: StateFlow<Book?> = bookRepository.getCurrentlyReading()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
    
    val recentBooks: StateFlow<List<Book>> = bookRepository.getAllBooks()
        .map { books -> books.take(10) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    val recommendedBooks: StateFlow<List<Book>> = bookRepository.getBooksByStatus(ReadingStatus.WANT_TO_READ)
        .map { books -> books.shuffled().take(5) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    
    fun continueReading(book: Book) {
        viewModelScope.launch {
            if (book.readingStatus != ReadingStatus.READING) {
                bookRepository.updateReadingStatus(book.id, ReadingStatus.READING)
            }
        }
    }
}
