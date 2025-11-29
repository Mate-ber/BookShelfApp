package com.example.bookshelf.data.model

data class BooksResponse(
    val items: List<BookItem>? = emptyList()
)