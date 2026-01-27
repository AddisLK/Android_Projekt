package com.example.projekt_fin

import androidx.lifecycle.ViewModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow

// pole editedtimestamp bedzie puste dla nowej notatki
data class Note(
    val id: String = "",
    val text: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val editedTimestamp: Long? = null // Nowe pole: czas ostatniej edycji
)

class NoteViewModel : ViewModel() {
    private val db = FirebaseFirestore.getInstance()
    val notes = MutableStateFlow<List<Note>>(emptyList())

    init {
        loadNotes()
    }

    private fun loadNotes() {
        db.collection("notes")
            .orderBy("timestamp") // sortowanie od najstarszych
            .addSnapshotListener { snapshot, _ ->
                snapshot?.let {
                    val noteList = it.documents.map { doc ->
                        Note(
                            id = doc.id,
                            text = doc.getString("text") ?: "",
                            timestamp = doc.getLong("timestamp") ?: 0L,
                            // czas edycji zaciaganie
                            editedTimestamp = doc.getLong("editedTimestamp")
                        )
                    }
                    notes.value = noteList
                }
            }
    }

    fun addNote(text: String) {
        if (text.isNotBlank()) {
            val newNote = hashMapOf(
                "text" to text,
                "timestamp" to System.currentTimeMillis(),
                "editedTimestamp" to null // domyslnie nie edytowano jeszcze
            )
            db.collection("notes").add(newNote)
        }
    }

    fun deleteNote(noteId: String) {
        db.collection("notes").document(noteId).delete()
    }

    // oprocz tekstu aktualizowany jest czas edycji notatki
    fun updateNote(noteId: String, newText: String) {
        val updates = mapOf(
            "text" to newText,
            "editedTimestamp" to System.currentTimeMillis() // zapis timestampu przy edycji
        )
        db.collection("notes").document(noteId).update(updates)
    }
}