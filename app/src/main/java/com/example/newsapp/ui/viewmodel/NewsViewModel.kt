package com.example.newsapp.ui.viewmodel

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.newsapp.data.model.Article
import com.example.newsapp.data.repository.NewsRepository
import kotlinx.coroutines.launch

sealed class NewsUiState {
    object Loading : NewsUiState()
    data class Success(val articles: List<Article>) : NewsUiState()
    data class Error(val message: String) : NewsUiState()
}

class NewsViewModel(private val repository: NewsRepository) : ViewModel() {

    private val _uiState = mutableStateOf<NewsUiState>(NewsUiState.Loading)
    val uiState: State<NewsUiState> = _uiState

    // Ganti dengan API Key dari newsapi.org
    private val apiKey = "1808acf2f5a34ba797bffc316fcf4de1"

    init {
        fetchTopHeadlines()
    }

    fun fetchTopHeadlines() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val response = repository.getTopHeadlines(apiKey)
                _uiState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }

    fun searchNews(query: String) {
        if (query.isEmpty()) {
            fetchTopHeadlines()
            return
        }
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading
            try {
                val response = repository.searchNews(query, apiKey)
                _uiState.value = NewsUiState.Success(response.articles)
            } catch (e: Exception) {
                _uiState.value = NewsUiState.Error(e.message ?: "Unknown Error")
            }
        }
    }
}
