package com.example.hiltquoteapp.data.remote

import com.example.hiltquoteapp.data.model.QuotesResponse
import retrofit2.http.GET

interface QuoteApi {

    @GET("quotes")
    suspend fun getQuotes(): QuotesResponse
}