package com.example.newsapp.data.repository

import com.example.newsapp.data.api.NewsApiService
import com.example.newsapp.data.model.NewsResponse

class NewsRepository(private val apiService: NewsApiService) {
    suspend fun getTopHeadlines(apiKey: String): NewsResponse {
        return apiService.getTopHeadlines(apiKey = apiKey)
    }

    suspend fun searchNews(query: String, apiKey: String): NewsResponse {
        return apiService.searchNews(query = query, apiKey = apiKey)
    }
}
