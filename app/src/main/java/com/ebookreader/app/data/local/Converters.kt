package com.ebookreader.app.data.local

import androidx.room.TypeConverter
import com.ebookreader.app.data.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromBookmarkList(value: List<Bookmark>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toBookmarkList(value: String): List<Bookmark> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromHighlightList(value: List<Highlight>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toHighlightList(value: String): List<Highlight> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromNoteList(value: List<Note>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toNoteList(value: String): List<Note> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromAchievementList(value: List<Achievement>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toAchievementList(value: String): List<Achievement> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromStringList(value: List<String>): String {
        return json.encodeToString(value)
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return try {
            json.decodeFromString(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromReadingGoal(value: ReadingGoal?): String? {
        return value?.let { json.encodeToString(it) }
    }

    @TypeConverter
    fun toReadingGoal(value: String?): ReadingGoal? {
        return value?.let {
            try {
                json.decodeFromString(it)
            } catch (e: Exception) {
                null
            }
        }
    }
}
