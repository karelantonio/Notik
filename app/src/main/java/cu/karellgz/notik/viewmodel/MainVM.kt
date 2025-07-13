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
        return trimmed.substring(0..< min(trimmed.length, 40))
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
        val dirs = db.listDirs(dir).map { DirItem.Dir(it.name, it.id) }
        val notes = db.listNotes(dir).map { DirItem.Note(it.name, it.id, it.color, it.modifyDate, wrap_to_40_chars(it.content)) }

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
    fun newNote(name: String, color: Long, parent: Long, content:String="", ): Long {
        val new = db.newNote(name=name, content=content, color=color, parent=parent)
        triggerRevalidation()
        return new
    }
}

sealed class DirItem {
    data class Note(val name: String, val id: Long, val color: Long, val updDate: Date, val content: String) : DirItem()
    data class Dir(val name: String, val id: Long) : DirItem()
}