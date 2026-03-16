package com.ebookreader.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebookreader.app.data.model.Book
import com.ebookreader.app.data.repository.BookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val bookRepository: BookRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    
    val books: StateFlow<List<Book>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isEmpty()) {
                bookRepository.getAllBooks()
            } else {
                bookRepository.searchBooks(query)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val genres: StateFlow<List<String>> = bookRepository.getAllGenres()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun searchBooks(query: String) {
        _searchQuery.value = query
    }

    fun filterByGenre(genre: String) {
        viewModelScope.launch {
            bookRepository.getBooksByGenre(genre)
        }
    }
}
