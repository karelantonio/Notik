package cu.karellgz.notik.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import cu.karellgz.notik.db.NotesDb
import java.util.Date
import kotlin.math.min

class MainVM(app: Application) : AndroidViewModel(app) {
    private val db = NotesDb(app)
    val updateIdx = mutableStateOf(0.toLong())

    fun wrap_to_40_chars(s: String): String {
        val trimmed = s.trim()
        return trimmed.substring(0..<min(trimmed.length, 40))
    }

    /**
     * Increments the updateIdx
     */
    fun triggerRevalidation() {
        updateIdx.value += 1
    }

    /**
     * List all the items inside the given directory
     */
    fun listDir(dir: Long): List<DirItem> {
        val dirs = db.listDirs(dir).map { DirItem.Dir(it.name, it.id, it.seq) }
        val notes = db.listNotes(dir).map {
            DirItem.Note(
                it.name,
                it.id,
                it.color,
                it.modifyDate,
                wrap_to_40_chars(it.content),
                it.seq
            )
        }
        return dirs + notes
    }

    fun dirname(dirid: Long): String? {
        return db.queryDir(dirid)?.name
    }

    fun newDir(name: String, parent: Long): Long {
        val newId = db.newDir(parent, name)
        triggerRevalidation()
        return newId
    }

    /**
     * Create a new note and return the new ID
     */
    fun newNote(name: String, color: Long, parent: Long, content: String = ""): Long {
        val new = db.newNote(name = name, content = content, color = color, parent = parent)
        triggerRevalidation()
        return new
    }

    /**
     * Update the note seq ID, should not trigger anything
     */
    fun updateNoteSeq(noteId: Long, seq: Long) {
        db.updateNoteSeq(noteId = noteId, seq = seq)
    }

    /**
     * Update the dir seq ID, should not trigger anything
     */
    fun updateDirSeq(noteId: Long, seq: Long) {
        db.updateNoteSeq(noteId = noteId, seq = seq)
    }

    fun noteColor(noteId: Long): Long? {
        return db.queryNoteColor(noteId)
    }

    fun updateNoteColor(noteId: Long, color: Long) {
        db.updateNoteColor(noteId, color)
        triggerRevalidation()
    }

    fun noteName(noteId: Long): String? {
        return db.queryNoteName(noteId)
    }

    fun updateNoteName(noteId: Long, new: String) {
        db.updateNoteName(noteId, new)
        triggerRevalidation()
    }

    fun deleteNote(noteId: Long) {
        db.removeNote(noteId)
        triggerRevalidation()
    }
}

sealed class DirItem {
    data class Note(
        val name: String,
        val id: Long,
        val color: Long,
        val updDate: Date,
        val content: String,
        var seq: Long,
    ) : DirItem()

    data class Dir(val name: String, val id: Long, var seq: Long) : DirItem()
}