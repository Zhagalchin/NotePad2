package com.example.notepad.domain

class SwitchPinnedStatus(
    private val repository: NotesRepository
) {
    operator fun invoke(noteId: Int){
        repository.switchPinnedStatus(noteId)
    }
}