package com.example.notepad.data

import com.example.notepad.domain.Note
import com.example.notepad.domain.NotesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

object TestNotesRepositoryImpl : NotesRepository {
    private val notesListFlow = MutableStateFlow<List<Note>>(listOf())





    override fun addNote(title: String, content: String) {
        notesListFlow.update {oldList ->
            val note = Note(
                id = oldList.size,
                title = title,
                content = content,
                updatedAt = System.currentTimeMillis(),
                isPinned = false,
            )
            oldList + note
        }

        //    тоже самое =    notesListFlow.update {
//            it.toMutableList().apply { add(note) }
//        }
    }

    override fun deleteNote(noteId: Int) {
        notesListFlow.update {oldList ->
            oldList.toMutableList().apply {
                removeIf { it.id == noteId }
            }
        }
    }

    override fun editNote(note: Note) {
        notesListFlow.update {oldList ->
            oldList.map {
                if (it.id == note.id){
                    note
                } else{
                    it
                }
            }
        }
    }

    override fun getAllNotes(): Flow<List<Note>> {
        return notesListFlow.asStateFlow()
    }

    override fun getNote(noteId: Int): Note {
        return notesListFlow.value.first { it.id == noteId }
    }

    override fun searchNote(query: String): Flow<List<Note>> {
        return notesListFlow.map {currentList ->
            currentList.filter {
                it.title.contains(query) || it.content.contains(query)
            }
        }
    }

    override fun switchPinnedStatus(noteId: Int) {
        notesListFlow.update {oldList ->
            oldList.map {
                if (it.id == noteId){
                    it.copy(isPinned = !it.isPinned)
                } else{
                    it
                }
            }
        }
    }
}