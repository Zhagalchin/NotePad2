package com.example.notepad.domain

import kotlinx.coroutines.flow.Flow

class SearchNotesUseCase(
    private val repository: NotesRepository
) {
    operator fun invoke(query: String): Flow<List<Note>> = repository.searchNote(query)

}