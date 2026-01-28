package com.mynote.mynote.data

import androidx.lifecycle.LiveData

class NoteRepository(private val noteDao: NoteDao) {
    
    val allNotes: LiveData<List<Note>> = noteDao.getAllNotes()
    val favoriteNotes: LiveData<List<Note>> = noteDao.getFavoriteNotes()
    
    suspend fun getAllNotesSync(): List<Note> {
        return noteDao.getAllNotesSync()
    }
    
    suspend fun getNoteById(noteId: Int): Note? {
        return noteDao.getNoteById(noteId)
    }
    
    fun searchNotes(query: String): LiveData<List<Note>> {
        return noteDao.searchNotes(query)
    }
    
    fun getNotesByTag(tag: String): LiveData<List<Note>> {
        return noteDao.getNotesByTag(tag)
    }
    
    suspend fun getAllTags(): List<String> {
        return noteDao.getAllTags()
    }
    
    suspend fun insert(note: Note): Long {
        return noteDao.insertNote(note)
    }
    
    suspend fun update(note: Note) {
        noteDao.updateNote(note)
    }
    
    suspend fun delete(note: Note) {
        noteDao.deleteNote(note)
    }
    
    suspend fun deleteById(noteId: Int) {
        noteDao.deleteNoteById(noteId)
    }
}
