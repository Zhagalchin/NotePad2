package com.example.notepad.presentation.screens.notes

import androidx.lifecycle.ViewModel
import com.example.notepad.data.TestNotesRepositoryImpl
import com.example.notepad.domain.AddNoteUseCase
import com.example.notepad.domain.DeleteNoteUseCase
import com.example.notepad.domain.EditNoteUseCase
import com.example.notepad.domain.GetAllNotesUseCase
import com.example.notepad.domain.GetNoteUseCase
import com.example.notepad.domain.Note
import com.example.notepad.domain.SearchNotesUseCase
import com.example.notepad.domain.SwitchPinnedStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

@OptIn(ExperimentalCoroutinesApi::class)
class NotesViewModel: ViewModel() {

    private val addNoteUseCase = AddNoteUseCase(TestNotesRepositoryImpl)
    private val deleteNoteUseCase = DeleteNoteUseCase(TestNotesRepositoryImpl)
    private val editNoteUseCase = EditNoteUseCase(TestNotesRepositoryImpl)
    private val getAllNotesUseCase = GetAllNotesUseCase(TestNotesRepositoryImpl)

    private val getNoteUseCase = GetNoteUseCase(TestNotesRepositoryImpl)
    private val searchNotesUseCase = SearchNotesUseCase(TestNotesRepositoryImpl)
    private val switchPinnedStatus = SwitchPinnedStatus(TestNotesRepositoryImpl)

    private val _state = MutableStateFlow(NotesScreenState())
    val state = _state.asStateFlow()

    private val query = MutableStateFlow("")
    private val scope = CoroutineScope(Dispatchers.IO)

    init {
        addSomeNotes()
        query
            .onEach { input->
                _state.update { it.copy(query = input) } }
            .flatMapLatest {input->
                if (input.isBlank()){
                    getAllNotesUseCase()
                } else{
                    searchNotesUseCase(input)
                }
            }
            .onEach {noteList ->
                val pinnedNotes = noteList.filter { it.isPinned }
                val otherNotes = noteList.filter { !it.isPinned }
                _state.update { it.copy(pinnedNotes = pinnedNotes, otherNotes = otherNotes) }
            }
            .launchIn(scope)
    }

    // TODO: Dota forget to delete
    private fun addSomeNotes(){
        repeat(50){
            addNoteUseCase(
                title = "Title: $it",
                content = "Content: $it"
                )
        }
    }

    fun processCommand(command: NotesCommand){
        when(command){
            is NotesCommand.DeleteNote -> deleteNoteUseCase(command.noteId)

            is NotesCommand.EditNote -> {
                val note = getNoteUseCase(command.note.id)
                val title = note.title
                editNoteUseCase(command.note.copy(title = "$title edited"))
            }
            is NotesCommand.InputSearchQuery -> {
                query.update { command.query.trim() }
            }
            is NotesCommand.SwitchPinnedStatus -> switchPinnedStatus(command.noteId)
        }
    }
}


sealed interface NotesCommand{
    data class InputSearchQuery(val query: String) : NotesCommand

    data class SwitchPinnedStatus(val noteId: Int) : NotesCommand

    //Temp

    data class DeleteNote(val noteId: Int) : NotesCommand

    data class EditNote(val note: Note) : NotesCommand
}
data class NotesScreenState(
    val query: String = "",
    val pinnedNotes: List<Note> = listOf(),
    val otherNotes: List<Note> = listOf()
)