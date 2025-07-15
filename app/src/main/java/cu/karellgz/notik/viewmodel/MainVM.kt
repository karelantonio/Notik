package cu.karellgz.notik.viewmodel

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import cu.karellgz.notik.App
import cu.karellgz.notik.db.Contract
import cu.karellgz.notik.db.NotesDb
import cu.karellgz.notik.db.NotesRepository
import cu.karellgz.notik.db.TreeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.util.Date
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class MainVM @Inject constructor(
    val notes: NotesRepository,
    val dirs: TreeRepository
) : ViewModel() {
    val updateIdx = mutableStateOf(0.toLong())

    init {
        notes.onUpdate = { _, col ->
            if(col!=Contract.Note.SEQ) {
                // Not necessary
                triggerRevalidation()
            }
        }
        dirs.onUpdate = { _, col ->
            if(col!=Contract.Note.SEQ) {
                // Not necessary
                triggerRevalidation()
            }
        }
    }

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
        val dirs = dirs.listWithParent(dir).map { DirItem.Dir(it.name, it.id, it.seq) }
        val notes = notes.listWithParent(dir).map {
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

    fun newDir(name: String, parent: Long): Long {
        val newId = dirs.newDir(parent, name)
        triggerRevalidation()
        return newId
    }

    /**
     * Create a new note and return the new ID
     */
    fun newNote(name: String, color: Long, parent: Long, content: String = ""): Long {
        val new = notes.newNote(name = name, content = content, color = color, parent = parent)
        triggerRevalidation()
        return new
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