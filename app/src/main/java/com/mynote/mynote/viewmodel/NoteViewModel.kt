package com.mynote.mynote.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.mynote.mynote.data.Note
import com.mynote.mynote.data.NoteDatabase
import com.mynote.mynote.data.NoteRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoteViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository: NoteRepository
    val allNotes: LiveData<List<Note>>
    val favoriteNotes: LiveData<List<Note>>
    
    init {
        val noteDao = NoteDatabase.getDatabase(application).noteDao()
        repository = NoteRepository(noteDao)
        allNotes = repository.allNotes
        favoriteNotes = repository.favoriteNotes
    }
    
    fun searchNotes(query: String): LiveData<List<Note>> {
        return repository.searchNotes(query)
    }
    
    fun getNotesByTag(tag: String): LiveData<List<Note>> {
        return repository.getNotesByTag(tag)
    }
    
    fun getAllTags(callback: (List<String>) -> Unit) {
        viewModelScope.launch(Dispatchers.IO) {
            val tags = repository.getAllTags()
            val allTags = tags.flatMap { it.split(",") }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            callback(allTags)
        }
    }
    
    fun insertNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.insert(note)
    }
    
    fun updateNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(note)
    }
    
    fun deleteNote(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.delete(note)
    }
    
    fun deleteNoteById(noteId: Int) = viewModelScope.launch(Dispatchers.IO) {
        repository.deleteById(noteId)
    }
    
    suspend fun getNoteById(noteId: Int): Note? {
        return repository.getNoteById(noteId)
    }
    
    fun toggleFavorite(note: Note) = viewModelScope.launch(Dispatchers.IO) {
        repository.update(note.copy(isFavorite = !note.isFavorite))
    }
}
