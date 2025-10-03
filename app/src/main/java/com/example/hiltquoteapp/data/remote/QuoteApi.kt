package com.example.hiltquoteapp.data.remote

import com.example.hiltquoteapp.data.model.QuotesResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface QuoteApi {

    @GET("quotes")
    suspend fun getQuotes(
        @Query("limit") limit: Int = 8,
        @Query("skip") skip: Int = 0
    ): QuotesResponseDto
}