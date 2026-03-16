package com.ebookreader.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebookreader.app.data.model.Book
import com.ebookreader.app.data.repository.BookRepository
import com.ebookreader.app.data.repository.ReadingProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val progressRepository: ReadingProgressRepository
) : ViewModel() {

    val continueReading: StateFlow<List<Book>> = flow {
        progressRepository.getCurrentlyReading().collect { progressList ->
            val books = progressList.mapNotNull { progress ->
                bookRepository.getBookById(progress.bookId).first()
            }
            emit(books)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredBooks: StateFlow<List<Book>> = bookRepository.getAllBooks()
        .map { it.take(10) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
