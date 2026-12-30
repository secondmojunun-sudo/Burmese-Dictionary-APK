package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.google.firebase.FirebaseApp
import com.google.firebase.appcheck.FirebaseAppCheck
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory
import com.google.firebase.appcheck.recaptcha.RecaptchaAppCheckProviderFactory
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AiViewModel
import com.example.ui.viewmodel.DictionaryViewModel

private const val TAG = "AppCheckInit"
private const val DEBUG_TOKEN_EXTRA = "FIREBASE_APPCHECK_DEBUG_TOKEN"
private const val DEBUG_STORE_PREFIX = "com.google.firebase.appcheck.debug.store."
private const val DEBUG_SECRET_KEY = "com.google.firebase.appcheck.debug.DEBUG_SECRET"
private const val RECAPTCHA_SITE_KEY_RES = "recaptcha_site_key"

fun configureAppCheck(context: Context, intent: Intent?) {
    try {
        if (FirebaseApp.getApps(context).isEmpty()) {
            FirebaseApp.initializeApp(context)
        }

        if (BuildConfig.DEBUG) {
            val debugToken = intent?.getStringExtra(DEBUG_TOKEN_EXTRA)
            if (!debugToken.isNullOrEmpty()) {
                val persistenceKey = FirebaseApp.getInstance().persistenceKey
                val prefs = context.getSharedPreferences(
                    "$DEBUG_STORE_PREFIX$persistenceKey",
                    Context.MODE_PRIVATE
                )
                prefs.edit()
                    .putString(DEBUG_SECRET_KEY, debugToken)
                    .commit()
                Log.d(TAG, "App Check debug secret configured successfully.")
            } else {
                Log.w(TAG, "No debug token found in Intent extra.")
            }

            FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                DebugAppCheckProviderFactory.getInstance()
            )
            Log.d(TAG, "DebugAppCheckProviderFactory installed.")
        } else {
            val resId = context.resources.getIdentifier(RECAPTCHA_SITE_KEY_RES, "string", context.packageName)
            if (resId != 0) {
                val siteKey = context.getString(resId)
                if (siteKey.isNotBlank()) {
                    FirebaseAppCheck.getInstance().installAppCheckProviderFactory(
                        RecaptchaAppCheckProviderFactory.getInstance(siteKey)
                    )
                    Log.d(TAG, "RecaptchaAppCheckProviderFactory installed.")
                }
            }
        }
    } catch (e: Exception) {
        Log.e(TAG, "Failed to initialize Firebase App Check", e)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // CRITICAL: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainAppScaffold()
                }
            }
        }
    }
}

@Composable
fun MainAppScaffold() {
    val navController = rememberNavController()
    val dictionaryViewModel: DictionaryViewModel = viewModel()
    val aiViewModel: AiViewModel = viewModel()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    var aiInitialPrompt by remember { mutableStateOf<String?>(null) }

    Scaffold(
        bottomBar = {
            if (currentRoute == "home" || currentRoute == "favorites" || currentRoute == "flashcards" || currentRoute == "ai_assistant") {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "home",
                        onClick = { navController.navigate("home") { popUpTo("home") { saveState = true; inclusive = false } } },
                        icon = { Icon(Icons.Default.Book, contentDescription = "Dictionary") },
                        label = { Text("Dictionary") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "favorites",
                        onClick = { navController.navigate("favorites") { popUpTo("home") { saveState = true; inclusive = false } } },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "flashcards",
                        onClick = { navController.navigate("flashcards") { popUpTo("home") { saveState = true; inclusive = false } } },
                        icon = { Icon(Icons.Default.School, contentDescription = "Flashcards") },
                        label = { Text("Flashcards") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "ai_assistant",
                        onClick = {
                            aiInitialPrompt = null
                            navController.navigate("ai_assistant") { popUpTo("home") { saveState = true; inclusive = false } }
                        },
                        icon = { Icon(Icons.Default.Psychology, contentDescription = "AI Tutor") },
                        label = { Text("AI Tutor") }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = "home",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("home") {
                HomeScreen(
                    viewModel = dictionaryViewModel,
                    onWordClick = { wordId ->
                        navController.navigate("detail/$wordId")
                    }
                )
            }
            composable(
                route = "detail/{wordId}",
                arguments = listOf(navArgument("wordId") { type = NavType.LongType })
            ) { backStackEntry ->
                val wordId = backStackEntry.arguments?.getLong("wordId") ?: 0L
                WordDetailScreen(
                    wordId = wordId,
                    viewModel = dictionaryViewModel,
                    onBack = { navController.popBackStack() },
                    onAskAi = { prompt ->
                        aiInitialPrompt = prompt
                        aiViewModel.askAiAssistant(prompt)
                        navController.navigate("ai_assistant")
                    }
                )
            }
            composable("favorites") {
                FavoritesScreen(
                    viewModel = dictionaryViewModel,
                    onWordClick = { wordId ->
                        navController.navigate("detail/$wordId")
                    }
                )
            }
            composable("flashcards") {
                FlashcardScreen(
                    viewModel = dictionaryViewModel
                )
            }
            composable("ai_assistant") {
                AiAssistantScreen(
                    aiViewModel = aiViewModel,
                    initialPrompt = aiInitialPrompt
                )
            }
        }
    }
}
