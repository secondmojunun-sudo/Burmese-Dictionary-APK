package com.example.data

import kotlinx.coroutines.flow.Flow

class DictionaryRepository(private val wordDao: WordDao) {
    val allWords: Flow<List<WordEntity>> = wordDao.getAllWords()
    val favoriteWords: Flow<List<WordEntity>> = wordDao.getFavoriteWords()

    fun searchWords(query: String): Flow<List<WordEntity>> {
        return if (query.isBlank()) {
            wordDao.getAllWords()
        } else {
            wordDao.searchWords(query.trim())
        }
    }

    fun getWordsByCategory(category: String): Flow<List<WordEntity>> {
        return if (category == "All" || category.isBlank()) {
            wordDao.getAllWords()
        } else {
            wordDao.getWordsByCategory(category)
        }
    }

    suspend fun getWordById(id: Long): WordEntity? {
        return wordDao.getWordById(id)
    }

    suspend fun insertWord(word: WordEntity): Long {
        return wordDao.insertWord(word)
    }

    suspend fun updateFavorite(wordId: Long, isFavorite: Boolean) {
        wordDao.updateFavorite(wordId, isFavorite)
    }

    suspend fun deleteWord(wordId: Long) {
        wordDao.deleteWord(wordId)
    }
}
