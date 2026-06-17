package com.example.newsapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.newsapp.data.api.NewsApiService
import com.example.newsapp.data.repository.NewsRepository
import com.example.newsapp.ui.screen.DetailScreen
import com.example.newsapp.ui.screen.NewsScreen
import com.example.newsapp.ui.theme.NewsAppTheme
import com.example.newsapp.ui.viewmodel.NewsViewModel
import java.net.URLEncoder
import java.nio.charset.StandardCharsets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Manual Dependency Injection for simplicity
        val apiService = NewsApiService.create()
        val repository = NewsRepository(apiService)
        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return NewsViewModel(repository) as T
            }
        }

        setContent {
            NewsAppTheme {
                NewsApp(viewModelFactory)
            }
        }
    }
}

@Composable
fun NewsApp(viewModelFactory: ViewModelProvider.Factory) {
    val navController = rememberNavController()
    val viewModel: NewsViewModel = viewModel(factory = viewModelFactory)

    NavHost(navController = navController, startDestination = "news_list") {
        composable("news_list") {
            NewsScreen(viewModel = viewModel) { article ->
                val encodedUrl = URLEncoder.encode(article.url, StandardCharsets.UTF_8.toString())
                navController.navigate("article_detail/$encodedUrl")
            }
        }
        composable(
            route = "article_detail/{url}",
            arguments = listOf(navArgument("url") { type = NavType.StringType })
        ) { backStackEntry ->
            val url = backStackEntry.arguments?.getString("url") ?: ""
            DetailScreen(url = url, onBackClick = { navController.popBackStack() })
        }
    }
}
