package com.ebookreader.data.local

import androidx.room.*
import com.ebookreader.data.model.Bookmark
import com.ebookreader.data.model.Highlight
import com.ebookreader.data.model.Note
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    // Bookmarks
    @Query("SELECT * FROM bookmarks WHERE bookId = :bookId ORDER BY page ASC")
    fun getBookmarksByBook(bookId: String): Flow<List<Bookmark>>

    @Query("SELECT * FROM bookmarks WHERE id = :bookmarkId")
    fun getBookmarkById(bookmarkId: Long): Flow<Bookmark?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBookmark(bookmark: Bookmark): Long

    @Update
    suspend fun updateBookmark(bookmark: Bookmark)

    @Delete
    suspend fun deleteBookmark(bookmark: Bookmark)

    @Query("DELETE FROM bookmarks WHERE bookId = :bookId")
    suspend fun deleteBookmarksByBook(bookId: String)

    // Highlights
    @Query("SELECT * FROM highlights WHERE bookId = :bookId ORDER BY page ASC")
    fun getHighlightsByBook(bookId: String): Flow<List<Highlight>>

    @Query("SELECT * FROM highlights WHERE id = :highlightId")
    fun getHighlightById(highlightId: Long): Flow<Highlight?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHighlight(highlight: Highlight): Long

    @Update
    suspend fun updateHighlight(highlight: Highlight)

    @Delete
    suspend fun deleteHighlight(highlight: Highlight)

    @Query("DELETE FROM highlights WHERE bookId = :bookId")
    suspend fun deleteHighlightsByBook(bookId: String)

    // Notes
    @Query("SELECT * FROM notes WHERE bookId = :bookId ORDER BY page ASC")
    fun getNotesByBook(bookId: String): Flow<List<Note>>

    @Query("SELECT * FROM notes WHERE id = :noteId")
    fun getNoteById(noteId: Long): Flow<Note?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: Note): Long

    @Update
    suspend fun updateNote(note: Note)

    @Delete
    suspend fun deleteNote(note: Note)

    @Query("DELETE FROM notes WHERE bookId = :bookId")
    suspend fun deleteNotesByBook(bookId: String)
}
