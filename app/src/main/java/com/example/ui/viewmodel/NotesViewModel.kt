package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.NoteEntity
import com.example.data.repository.NotesRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val notesRepository: NotesRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory = _selectedCategory.asStateFlow()

    val notes: StateFlow<List<NoteEntity>> = notesRepository.allNotes
        .combine(_searchQuery) { list, query ->
            if (query.isBlank()) list else {
                list.filter {
                    it.title.contains(query, ignoreCase = true) ||
                            it.content.contains(query, ignoreCase = true) ||
                            it.tags.contains(query, ignoreCase = true)
                }
            }
        }
        .combine(_selectedCategory) { list, category ->
            if (category == "All") list else {
                list.filter { it.category == category }
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateCategoryFilter(category: String) {
        _selectedCategory.value = category
    }

    fun addNote(title: String, content: String, category: String, tags: String, isChecklist: Boolean) {
        viewModelScope.launch {
            val freshNote = NoteEntity(
                title = title,
                content = content,
                category = category,
                tags = tags,
                isChecklist = isChecklist
            )
            notesRepository.insert(freshNote)
        }
    }

    fun togglePin(note: NoteEntity) {
        viewModelScope.launch {
            notesRepository.update(note.copy(isPinned = !note.isPinned))
        }
    }

    fun toggleFavorite(note: NoteEntity) {
        viewModelScope.launch {
            notesRepository.update(note.copy(isFavorite = !note.isFavorite))
        }
    }

    fun updateNoteContent(note: NoteEntity, newContent: String) {
        viewModelScope.launch {
            notesRepository.update(note.copy(content = newContent))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            notesRepository.delete(note)
        }
    }
}
