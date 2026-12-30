package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WordEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "burmese_dictionary.db"
                )
                    .addCallback(DatabaseCallback())
                    .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateInitialData(database.wordDao())
                    }
                }
            }

            private suspend fun populateInitialData(dao: WordDao) {
                val starterWords = listOf(
                    WordEntity(
                        english = "Book",
                        bangla = "বই",
                        burmese = "စာအုပ်",
                        pronunciation = "sə-ʔoup",
                        description = "A written or printed work consisting of pages glued together.",
                        category = "Education",
                        isFavorite = true
                    ),
                    WordEntity(
                        english = "Water",
                        bangla = "পানি",
                        burmese = "ရေ",
                        pronunciation = "jè",
                        description = "A colorless, transparent, odorless liquid that forms the seas, lakes, rivers, and rain.",
                        category = "Daily Life"
                    ),
                    WordEntity(
                        english = "Hello",
                        bangla = "হ্যালো / নমস্কার",
                        burmese = "မင်္ဂလာပါ",
                        pronunciation = "mɪ́ɴ-ɡə-là-bà",
                        description = "A polite greeting used when meeting someone.",
                        category = "Greetings"
                    ),
                    WordEntity(
                        english = "House",
                        bangla = "বাড়ি",
                        burmese = "အိမ်",
                        pronunciation = "ʔèɪɴ",
                        description = "A building for human habitation, especially one that consists of a family.",
                        category = "Daily Life"
                    ),
                    WordEntity(
                        english = "School",
                        bangla = "বিদ্যালয় / স্কুল",
                        burmese = "ကျောင်း",
                        pronunciation = "tɕáʊɴ",
                        description = "An institution for educating children or students.",
                        category = "Education"
                    ),
                    WordEntity(
                        english = "Thank You",
                        bangla = "ধন্যবাদ",
                        burmese = "ကျေးဇူးတင်ပါတယ်",
                        pronunciation = "tɕé-zù tɪ̀ɴ-bà-dɛ",
                        description = "A polite expression of gratitude.",
                        category = "Greetings",
                        isFavorite = true
                    ),
                    WordEntity(
                        english = "Friend",
                        bangla = "বন্ধু",
                        burmese = "သူငယ်ချင်း",
                        pronunciation = "θə-ɡɛ̀-dʑɪ́ɴ",
                        description = "A person whom one knows and with whom one has a bond of mutual affection.",
                        category = "Daily Life"
                    ),
                    WordEntity(
                        english = "Food",
                        bangla = "খাবার",
                        burmese = "ထမင်း / အစားအစာ",
                        pronunciation = "tʰə-mɪ́ɴ",
                        description = "Any nutritious substance that people or animals eat or drink.",
                        category = "Food"
                    ),
                    WordEntity(
                        english = "Love",
                        bangla = "ভালোবাসা",
                        burmese = "ချစ်ခြင်း",
                        pronunciation = "tɕʰɪ́",
                        description = "An intense feeling of deep affection.",
                        category = "Emotions"
                    ),
                    WordEntity(
                        english = "Beautiful",
                        bangla = "সুন্দর",
                        burmese = "လှပသော",
                        pronunciation = "l̥a-pa-ðɔ",
                        description = "Pleasing the senses or mind aesthetically.",
                        category = "Adjectives"
                    ),
                    WordEntity(
                        english = "Sun",
                        bangla = "সূর্য",
                        burmese = "နေ",
                        pronunciation = "nè",
                        description = "The star around which the earth orbits.",
                        category = "Nature"
                    ),
                    WordEntity(
                        english = "Rain",
                        bangla = "বৃষ্টি",
                        burmese = "မိုး",
                        pronunciation = "mó",
                        description = "Moisture condensed from the atmosphere that falls in separate drops.",
                        category = "Nature"
                    ),
                    WordEntity(
                        english = "Money",
                        bangla = "টাকা",
                        burmese = "ငွေ",
                        pronunciation = "ŋwè",
                        description = "A current medium of exchange in the form of coins and banknotes.",
                        category = "Daily Life"
                    ),
                    WordEntity(
                        english = "Car",
                        bangla = "গাড়ি",
                        burmese = "ကား",
                        pronunciation = "ká",
                        description = "A road vehicle, typically with four wheels, powered by an internal combustion engine.",
                        category = "Travel"
                    ),
                    WordEntity(
                        english = "Time",
                        bangla = "সময়",
                        burmese = "အချိန်",
                        pronunciation = "ə-dʑɪ́ɴ",
                        description = "The indefinite continued progress of existence and events.",
                        category = "General"
                    )
                )
                dao.insertAll(starterWords)
            }
        }
    }
}
