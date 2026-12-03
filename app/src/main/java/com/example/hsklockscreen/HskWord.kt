package com.example.hsklockscreen

import android.content.Context
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken

data class HskWord(
    @SerializedName("level") val level: Int,
    @SerializedName("hanzi") val hanzi: String,
    @SerializedName("pinyin") val pinyin: String,
    @SerializedName("pos") val pos: String = "",
    @SerializedName("meaning") val meaning: String,
    @SerializedName("example") val example: String = ""
)

object VocabRepository {
    private const val ASSET_FILE_NAME = "hsk_vocab.json"
    private val gson = Gson()
    private val wordListType = object : TypeToken<List<HskWord>>() {}.type

    fun loadWords(context: Context, allowedLevels: Set<Int>): List<HskWord> {
        if (allowedLevels.isEmpty()) return emptyList()
        val json = context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return parseWords(json, allowedLevels)
    }

    internal fun parseWords(json: String, allowedLevels: Set<Int>): List<HskWord> {
        if (allowedLevels.isEmpty()) return emptyList()
        val allWords: List<HskWord> = gson.fromJson(json, wordListType) ?: emptyList()
        return allWords.filter { it.level in allowedLevels }
    }
}
