package com.example.notepad.domain

class DeleteNoteUseCase(
    private val repository: NotesRepository
) {
    operator fun invoke(noteId: Int){
        repository.deleteNote(noteId)
    }
}