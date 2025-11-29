package com.example.bookshelf.data.network

import com.example.bookshelf.data.model.BookItem
import com.example.bookshelf.data.model.BooksResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface BooksApiService {

    @GET("volumes")
    suspend fun searchBooks(
        @Query("q") query: String,
        @Query("maxResults") maxResults: Int = 40
    ): BooksResponse

    @GET("volumes/{volumeId}")
    suspend fun getBookInfo(@Path("volumeId") volumeId: String): BookItem
}