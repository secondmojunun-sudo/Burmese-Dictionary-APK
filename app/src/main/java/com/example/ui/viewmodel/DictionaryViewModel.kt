package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DictionaryRepository
import com.example.data.WordEntity
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DictionaryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: DictionaryRepository

    init {
        val wordDao = AppDatabase.getDatabase(application).wordDao()
        repository = DictionaryRepository(wordDao)
    }

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    // Combined filtered words flow
    val words: StateFlow<List<WordEntity>> = combine(
        repository.allWords,
        _searchQuery,
        _selectedCategory
    ) { allWords, query, category ->
        allWords.filter { word ->
            val matchesCategory = category == "All" || word.category.equals(category, ignoreCase = true)
            val matchesQuery = query.isBlank() ||
                word.english.contains(query, ignoreCase = true) ||
                word.bangla.contains(query, ignoreCase = true) ||
                word.burmese.contains(query, ignoreCase = true) ||
                word.pronunciation.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val favorites: StateFlow<List<WordEntity>> = repository.favoriteWords
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSelectedCategory(category: String) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(word: WordEntity) {
        viewModelScope.launch {
            repository.updateFavorite(word.id, !word.isFavorite)
        }
    }

    fun addWord(word: WordEntity) {
        viewModelScope.launch {
            repository.insertWord(word)
        }
    }
}
