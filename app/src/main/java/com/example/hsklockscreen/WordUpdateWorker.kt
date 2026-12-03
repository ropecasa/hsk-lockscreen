package com.example.hsklockscreen

import android.app.WallpaperManager
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WordUpdateWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val prefs = applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val rawLevels = prefs.getStringSet(KEY_LEVELS, setOf("1")) ?: setOf("1")
        val allowedLevels = rawLevels.mapNotNull { it.toIntOrNull() }.toSet()

        val words = VocabRepository.loadWords(applicationContext, allowedLevels)
        if (words.isEmpty()) {
            return@withContext Result.failure()
        }

        val lastHanzi = prefs.getString(KEY_LAST_HANZI, null)
        val candidates = if (words.size > 1 && lastHanzi != null) {
            words.filter { it.hanzi != lastHanzi }.ifEmpty { words }
        } else {
            words
        }
        val selectedWord = candidates.random()
        prefs.edit().putString(KEY_LAST_HANZI, selectedWord.hanzi).apply()

        val bitmap = WallpaperRenderer.render(applicationContext, selectedWord)
        return@withContext try {
            WallpaperManager.getInstance(applicationContext).setBitmap(
                bitmap,
                null,
                true,
                WallpaperManager.FLAG_LOCK
            )
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        } finally {
            bitmap.recycle()
        }
    }

    companion object {
        const val PREFS_NAME = "hsk_prefs"
        const val KEY_LEVELS = "levels"
        const val KEY_INTERVAL_MINUTES = "interval_minutes"
        const val KEY_LAST_HANZI = "last_hanzi"
        const val UNIQUE_WORK_NAME = "HSK_LOCKSCREEN_UPDATER"
        const val MIN_INTERVAL_MINUTES = 15L
        const val DEFAULT_INTERVAL_MINUTES = 30L
    }
}
