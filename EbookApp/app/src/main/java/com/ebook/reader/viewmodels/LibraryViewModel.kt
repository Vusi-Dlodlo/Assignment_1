package com.ebook.reader.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebook.reader.models.Book
import com.ebook.reader.models.BookFormat
import com.ebook.reader.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedFilter = MutableStateFlow<LibraryFilter>(LibraryFilter.ALL)
    val selectedFilter: StateFlow<LibraryFilter> = _selectedFilter.asStateFlow()

    val books: StateFlow<List<Book>> = combine(
        searchQuery,
        selectedFilter
    ) { query, filter ->
        Pair(query, filter)
    }.flatMapLatest { (query, filter) ->
        when {
            query.isNotEmpty() -> bookRepository.searchBooks(query)
            filter == LibraryFilter.FAVORITES -> bookRepository.getFavoriteBooks()
            filter == LibraryFilter.DOWNLOADED -> bookRepository.getDownloadedBooks()
            filter is LibraryFilter.ByFormat -> bookRepository.getBooksByFormat(filter.format)
            filter is LibraryFilter.ByCategory -> bookRepository.getBooksByCategory(filter.category)
            else -> bookRepository.getAllBooks()
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val recentBooks: StateFlow<List<Book>> = bookRepository.getRecentBooks(10)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilter(filter: LibraryFilter) {
        _selectedFilter.value = filter
    }

    fun toggleFavorite(bookId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            bookRepository.updateFavoriteStatus(bookId, isFavorite)
        }
    }

    fun deleteBook(book: Book) {
        viewModelScope.launch {
            bookRepository.deleteBook(book)
        }
    }

    fun addBook(book: Book) {
        viewModelScope.launch {
            bookRepository.insertBook(book)
        }
    }
}

sealed class LibraryFilter {
    object ALL : LibraryFilter()
    object FAVORITES : LibraryFilter()
    object DOWNLOADED : LibraryFilter()
    data class ByFormat(val format: BookFormat) : LibraryFilter()
    data class ByCategory(val category: String) : LibraryFilter()
}
