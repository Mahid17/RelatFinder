package com.sunkar.relatfinder

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.sunkar.relatfinder.data.FirebaseRepository
import com.sunkar.relatfinder.model.SearchPost
import com.sunkar.relatfinder.ui.screens.AboutScreen
import com.sunkar.relatfinder.ui.screens.AuthScreen
import com.sunkar.relatfinder.ui.screens.CreatePostScreen
import com.sunkar.relatfinder.ui.screens.FeedScreen
import com.sunkar.relatfinder.ui.theme.RelatFinderTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RelatFinderTheme {
                val repo = remember { FirebaseRepository() }
                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                val startDestination = if (repo.currentUserId() != null) "feed" else "auth"

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = startDestination
                        ) {
                            composable("auth") {
                                AuthScreen(
                                    onLogin = { email, pass, onResult ->
                                        scope.launch {
                                            val res = repo.signIn(email, pass)
                                            if (res.isSuccess) {
                                                onResult(null)
                                                navController.navigate("feed") {
                                                    popUpTo("auth") { inclusive = true }
                                                }
                                            } else {
                                                onResult(res.exceptionOrNull()?.localizedMessage ?: "Ошибка входа")
                                            }
                                        }
                                    },
                                    onRegister = { email, pass, onResult ->
                                        scope.launch {
                                            val res = repo.signUp(email, pass)
                                            if (res.isSuccess) {
                                                onResult(null)
                                                navController.navigate("feed") {
                                                    popUpTo("auth") { inclusive = true }
                                                }
                                            } else {
                                                onResult(res.exceptionOrNull()?.localizedMessage ?: "Ошибка регистрации")
                                            }
                                        }
                                    }
                                )
                            }

                            composable("feed") {
                                var posts by remember { mutableStateOf<List<SearchPost>>(emptyList()) }
                                var category by remember { mutableStateOf("Все") }
                                var query by remember { mutableStateOf("") }

                                LaunchedEffect(category) {
                                    repo.getPosts(category).onSuccess { posts = it }
                                }

                                FeedScreen(
                                    posts = posts,
                                    selectedCategory = category,
                                    searchQuery = query,
                                    onCategorySelect = { category = it },
                                    onSearchChange = { query = it },
                                    onOpenCreate = { navController.navigate("create") },
                                    onOpenAbout = { navController.navigate("about") },
                                    onSendResponse = { post, msg, onDone ->
                                        scope.launch {
                                            val res = repo.sendResponse(post, msg)
                                            onDone(res.exceptionOrNull()?.localizedMessage)
                                        }
                                    },
                                    onLogout = {
                                        repo.signOut()
                                        navController.navigate("auth") {
                                            popUpTo("feed") { inclusive = true }
                                        }
                                    }
                                )
                            }

                            composable("create") {
                                CreatePostScreen(
                                    onBack = { navController.popBackStack() },
                                    onSubmit = { title, cat, fmt, desc, onDone ->
                                        scope.launch {
                                            val res = repo.addPost(title, cat, fmt, desc)
                                            onDone(res.exceptionOrNull()?.localizedMessage)
                                        }
                                    }
                                )
                            }

                            composable("about") {
                                AboutScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}