package com.ebook.reader.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebook.reader.models.*
import com.ebook.reader.repository.BookRepository
import com.ebook.reader.repository.ReadingProgressRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReaderViewModel @Inject constructor(
    private val bookRepository: BookRepository,
    private val progressRepository: ReadingProgressRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val bookId: String = savedStateHandle.get<String>("bookId") ?: ""

    val book: StateFlow<Book?> = bookRepository.getBookById(bookId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val readingProgress: StateFlow<ReadingProgress?> = 
        progressRepository.getProgressByBookId(bookId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = null
            )

    private val _currentPage = MutableStateFlow(0)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _isImmersiveMode = MutableStateFlow(false)
    val isImmersiveMode: StateFlow<Boolean> = _isImmersiveMode.asStateFlow()

    private val _bookmarks = MutableStateFlow<List<Bookmark>>(emptyList())
    val bookmarks: StateFlow<List<Bookmark>> = _bookmarks.asStateFlow()

    private val _highlights = MutableStateFlow<List<Highlight>>(emptyList())
    val highlights: StateFlow<List<Highlight>> = _highlights.asStateFlow()

    private val _notes = MutableStateFlow<List<Note>>(emptyList())
    val notes: StateFlow<List<Note>> = _notes.asStateFlow()

    private var readingStartTime: Long = 0

    init {
        loadReadingProgress()
        startReadingSession()
    }

    private fun loadReadingProgress() {
        viewModelScope.launch {
            progressRepository.getProgressByBookIdSync(bookId)?.let { progress ->
                _currentPage.value = progress.currentPage
                _bookmarks.value = progress.bookmarks
                _highlights.value = progress.highlights
                _notes.value = progress.notes
            }
        }
    }

    private fun startReadingSession() {
        readingStartTime = System.currentTimeMillis()
    }

    fun updatePage(page: Int) {
        _currentPage.value = page
        saveProgress()
    }

    fun nextPage() {
        _currentPage.value++
        saveProgress()
    }

    fun previousPage() {
        if (_currentPage.value > 0) {
            _currentPage.value--
            saveProgress()
        }
    }

    fun toggleImmersiveMode() {
        _isImmersiveMode.value = !_isImmersiveMode.value
    }

    fun addBookmark(bookmark: Bookmark) {
        _bookmarks.value = _bookmarks.value + bookmark
        saveProgress()
    }

    fun removeBookmark(bookmarkId: String) {
        _bookmarks.value = _bookmarks.value.filter { it.id != bookmarkId }
        saveProgress()
    }

    fun addHighlight(highlight: Highlight) {
        _highlights.value = _highlights.value + highlight
        saveProgress()
    }

    fun removeHighlight(highlightId: String) {
        _highlights.value = _highlights.value.filter { it.id != highlightId }
        saveProgress()
    }

    fun addNote(note: Note) {
        _notes.value = _notes.value + note
        saveProgress()
    }

    fun updateNote(noteId: String, content: String) {
        _notes.value = _notes.value.map { note ->
            if (note.id == noteId) {
                note.copy(content = content, modifiedDate = System.currentTimeMillis())
            } else {
                note
            }
        }
        saveProgress()
    }

    fun removeNote(noteId: String) {
        _notes.value = _notes.value.filter { it.id != noteId }
        saveProgress()
    }

    private fun saveProgress() {
        viewModelScope.launch {
            val currentTime = System.currentTimeMillis()
            val readingTime = currentTime - readingStartTime
            
            val totalPages = book.value?.totalPages ?: 0
            val progress = if (totalPages > 0) {
                (_currentPage.value.toFloat() / totalPages) * 100
            } else {
                0f
            }

            val existingProgress = progressRepository.getProgressByBookIdSync(bookId)
            val updatedProgress = existingProgress?.copy(
                currentPage = _currentPage.value,
                progress = progress,
                totalReadingTime = (existingProgress.totalReadingTime + readingTime),
                lastReadDate = currentTime,
                bookmarks = _bookmarks.value,
                highlights = _highlights.value,
                notes = _notes.value
            ) ?: ReadingProgress(
                bookId = bookId,
                currentPage = _currentPage.value,
                progress = progress,
                totalReadingTime = readingTime,
                lastReadDate = currentTime,
                bookmarks = _bookmarks.value,
                highlights = _highlights.value,
                notes = _notes.value
            )

            progressRepository.updateProgress(updatedProgress)
            bookRepository.updateLastOpenedDate(bookId, currentTime)
            
            // Reset reading start time
            readingStartTime = currentTime
        }
    }

    override fun onCleared() {
        super.onCleared()
        saveProgress()
    }
}
