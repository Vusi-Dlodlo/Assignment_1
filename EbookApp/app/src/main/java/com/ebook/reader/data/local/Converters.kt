package com.ebook.reader.data.local

import androidx.room.TypeConverter
import com.ebook.reader.models.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return gson.toJson(value ?: emptyList<String>())
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        val listType = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromBookmarkList(value: List<Bookmark>?): String {
        return gson.toJson(value ?: emptyList<Bookmark>())
    }

    @TypeConverter
    fun toBookmarkList(value: String): List<Bookmark> {
        val listType = object : TypeToken<List<Bookmark>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromHighlightList(value: List<Highlight>?): String {
        return gson.toJson(value ?: emptyList<Highlight>())
    }

    @TypeConverter
    fun toHighlightList(value: String): List<Highlight> {
        val listType = object : TypeToken<List<Highlight>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromNoteList(value: List<Note>?): String {
        return gson.toJson(value ?: emptyList<Note>())
    }

    @TypeConverter
    fun toNoteList(value: String): List<Note> {
        val listType = object : TypeToken<List<Note>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromMilestoneList(value: List<Milestone>?): String {
        return gson.toJson(value ?: emptyList<Milestone>())
    }

    @TypeConverter
    fun toMilestoneList(value: String): List<Milestone> {
        val listType = object : TypeToken<List<Milestone>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromAchievementList(value: List<Achievement>?): String {
        return gson.toJson(value ?: emptyList<Achievement>())
    }

    @TypeConverter
    fun toAchievementList(value: String): List<Achievement> {
        val listType = object : TypeToken<List<Achievement>>() {}.type
        return gson.fromJson(value, listType)
    }

    @TypeConverter
    fun fromCommentList(value: List<Comment>?): String {
        return gson.toJson(value ?: emptyList<Comment>())
    }

    @TypeConverter
    fun toCommentList(value: String): List<Comment> {
        val listType = object : TypeToken<List<Comment>>() {}.type
        return gson.fromJson(value, listType)
    }
}
