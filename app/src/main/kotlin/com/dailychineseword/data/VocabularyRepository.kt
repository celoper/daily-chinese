package com.dailychineseword.data

import android.annotation.SuppressLint
import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

/**
 * Loads the bundled HSK list once and keeps it in memory for the life of the process.
 * The file is ~2 MB, so it is parsed off the main thread and never re-read afterwards.
 */
class VocabularyRepository private constructor(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true }
    private val lock = Mutex()

    @Volatile
    private var cache: List<HskWord>? = null

    suspend fun words(): List<HskWord> {
        cache?.let { return it }
        return lock.withLock {
            cache ?: withContext(Dispatchers.IO) { read() }.also { cache = it }
        }
    }

    private fun read(): List<HskWord> {
        val text = context.assets.open(ASSET).bufferedReader().use { it.readText() }
        return json.decodeFromString<List<HskWord>>(text)
    }

    companion object {
        private const val ASSET = "hsk_vocab.json"

        // Application context only; the annotation is for lint, which cannot see that.
        @field:SuppressLint("StaticFieldLeak")
        @Volatile
        private var instance: VocabularyRepository? = null

        fun get(context: Context): VocabularyRepository =
            instance ?: synchronized(this) {
                instance ?: VocabularyRepository(context.applicationContext).also { instance = it }
            }
    }
}