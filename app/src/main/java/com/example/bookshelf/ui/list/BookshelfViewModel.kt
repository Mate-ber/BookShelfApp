package com.example.bookshelf.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.network.BookshelfService
import com.example.bookshelf.data.repository.BooksRepository
import com.example.bookshelf.data.repository.NetworkBooksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import java.io.IOException
import retrofit2.HttpException

sealed class BookshelfUiState {
    object Loading : BookshelfUiState()
    data class Success(val books: List<Book>) : BookshelfUiState()
    data class Error(val message: String) : BookshelfUiState()
}

class BookshelfViewModel(
    private val repository: BooksRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("kotlin")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _uiState = MutableStateFlow<BookshelfUiState>(BookshelfUiState.Loading)
    val uiState: StateFlow<BookshelfUiState> = _uiState.asStateFlow()

    init {
        setupSearchFlow()
    }

    fun updateQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun retrySearch() {
        getBooks()
    }

    private fun setupSearchFlow() {
        _searchQuery
            .debounce(500)
            .distinctUntilChanged()
            .filter { it.isNotBlank() && it.length >= 3 }
            .onEach {
                getBooks()
            }
            .launchIn(viewModelScope)

        getBooks()
    }

    private fun getBooks(maxResults: Int = 40) {
        val query = _searchQuery.value

        _uiState.value = BookshelfUiState.Loading
        viewModelScope.launch {
            try {
                val books = repository.getBooks(query, maxResults)
                _uiState.value = BookshelfUiState.Success(books)
            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is IOException -> "Network Error: Please check your internet connection and try again."
                    is HttpException -> "Server Error: Could not reach the book service. (${e.code()})"
                    else -> "An unexpected error occurred: ${e.localizedMessage}"
                }
                _uiState.value = BookshelfUiState.Error(errorMessage)
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val apiService = BookshelfService.apiService
                val repository = NetworkBooksRepository(apiService)
                return BookshelfViewModel(repository) as T
            }
        }
    }
}