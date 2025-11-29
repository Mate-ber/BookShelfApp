package com.example.bookshelf

import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.repository.BooksRepository
import java.io.IOException


class FakeBooksRepository : BooksRepository {

    var shouldReturnError = false
    var bookListToReturn: List<Book> = emptyList()

    private val fakeBooks = listOf(
        Book("id1", "Test Book 1", "A great story.", "http://image1.jpg"),
        Book("id2", "Test Book 2", "Another book.", "http://image2.jpg")
    )

    init {
        bookListToReturn = fakeBooks
    }

    override suspend fun getBooks(query: String, maxResults: Int): List<Book> {
        if (shouldReturnError) {
            throw IOException("Simulated network error")
        }

        return if (query.equals("kotlin", ignoreCase = true) || query.equals("Test", ignoreCase = true)) {
            bookListToReturn
        } else if (query.isNotEmpty() && query.length >= 3) {
            bookListToReturn.filter { it.title.contains(query, ignoreCase = true) }
        } else {
            emptyList()
        }
    }

    override suspend fun getBook(bookId: String): Book {
        if (shouldReturnError) {
            throw IOException("Simulated network error")
        }
        return fakeBooks.first { it.id == bookId }
    }
}