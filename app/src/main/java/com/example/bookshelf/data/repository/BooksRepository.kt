package com.example.bookshelf.data.repository

import com.example.bookshelf.data.model.Book
import com.example.bookshelf.data.network.BooksApiService

interface BooksRepository {
    suspend fun getBooks(query: String, maxResults: Int = 40): List<Book>
    suspend fun getBook(bookId: String): Book
}

class NetworkBooksRepository(
    private val apiService: BooksApiService
) : BooksRepository {

    override suspend fun getBooks(query: String, maxResults: Int): List<Book> {
        val searchResponse = apiService.searchBooks(query, maxResults)
        val bookIds = searchResponse.items?.map { it.id } ?: emptyList()

        if (bookIds.isEmpty()) return emptyList()

        return bookIds.mapNotNull { id ->
            try {
                val bookItem = apiService.getBookInfo(id)
                val volumeInfo = bookItem.volumeInfo

                val title = volumeInfo?.title
                val description = volumeInfo?.description ?: ""
                val rawImageUrl = volumeInfo?.imageLinks?.thumbnail

                if (title != null) {
                    val secureImageUrl = if (rawImageUrl != null) {
                        rawImageUrl.replace("http://", "https://")
                    } else {
                        ""
                    }
                    Book(
                        id = bookItem.id,
                        title = title,
                        description = description,
                        imageUrl = secureImageUrl
                    )
                } else {
                    null
                }
            } catch (e: Exception) {
                println("Error fetching details for book ID $id: ${e.message}")
                null
            }
        }
    }

    override suspend fun getBook(bookId: String): Book {
        val bookItem = apiService.getBookInfo(bookId)

        val volumeInfo = bookItem.volumeInfo
        val title = volumeInfo?.title ?: "Unknown Title"
        val description = volumeInfo?.description ?: ""
        val rawImageUrl = volumeInfo?.imageLinks?.thumbnail

        val secureImageUrl = if (rawImageUrl != null) {
            rawImageUrl.replace("http://", "https://")
        } else {
            ""
        }

        return Book(
            id = bookItem.id,
            title = title,
            description = description,
            imageUrl = secureImageUrl
        )
    }
}