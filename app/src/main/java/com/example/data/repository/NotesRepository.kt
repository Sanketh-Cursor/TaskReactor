package com.example.data.repository

import com.example.data.database.NotesDao
import com.example.data.model.NoteEntity
import kotlinx.coroutines.flow.Flow

class NotesRepository(private val notesDao: NotesDao) {
    val allNotes: Flow<List<NoteEntity>> = notesDao.getAllNotes()

    suspend fun getNoteById(id: Int): NoteEntity? = notesDao.getNoteById(id)

    suspend fun insert(note: NoteEntity): Long = notesDao.insert(note)

    suspend fun update(note: NoteEntity) = notesDao.update(note)

    suspend fun delete(note: NoteEntity) = notesDao.delete(note)

    suspend fun deleteById(id: Int) = notesDao.deleteById(id)
}
