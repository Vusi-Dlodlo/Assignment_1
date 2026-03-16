package com.ebookreader.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebookreader.app.data.model.Book
import com.ebookreader.app.data.model.ReadingProgress
import com.ebookreader.app.data.repository.BookRepository
import com.ebookreader.app.data.repository.ReadingProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val progressRepository: ReadingProgressRepository
) : ViewModel() {

    private val _bookId = MutableStateFlow("")
    private val _currentPage = MutableStateFlow(1)
    private val _fontSize = MutableStateFlow(16)
    private val _brightness = MutableStateFlow(1f)
    private val _isImmersiveMode = MutableStateFlow(false)

    val book: StateFlow<Book?> = _bookId
        .flatMapLatest { id ->
            if (id.isNotEmpty()) {
                bookRepository.getBookById(id)
            } else {
                flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val progress: StateFlow<ReadingProgress?> = _bookId
        .flatMapLatest { id ->
            if (id.isNotEmpty()) {
                progressRepository.getProgressByBookId(id)
            } else {
                flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()
    val totalPages: StateFlow<Int> = book.map { it?.totalPages ?: 100 }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 100)
    val fontSize: StateFlow<Int> = _fontSize.asStateFlow()
    val brightness: StateFlow<Float> = _brightness.asStateFlow()
    val isImmersiveMode: StateFlow<Boolean> = _isImmersiveMode.asStateFlow()

    fun loadBook(bookId: String) {
        _bookId.value = bookId
        viewModelScope.launch {
            bookRepository.updateLastOpened(bookId)
            progressRepository.getProgressByBookId(bookId).firstOrNull()?.let { prog ->
                _currentPage.value = prog.currentPage
            }
        }
    }

    fun setCurrentPage(page: Int) {
        _currentPage.value = page
        viewModelScope.launch {
            val totalPgs = totalPages.value
            val percentage = (page.toFloat() / totalPgs) * 100
            progressRepository.updateReadingPosition(_bookId.value, page, percentage)
        }
    }

    fun setFontSize(size: Int) {
        _fontSize.value = size
    }

    fun setBrightness(value: Float) {
        _brightness.value = value
    }

    fun toggleImmersiveMode() {
        _isImmersiveMode.value = !_isImmersiveMode.value
    }
}
