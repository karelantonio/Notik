package cu.karellgz.notik.viewmodel

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import cu.karellgz.notik.App
import cu.karellgz.notik.db.Contract
import cu.karellgz.notik.db.DirEntry
import cu.karellgz.notik.db.NoteEntry
import cu.karellgz.notik.db.NotesDb
import cu.karellgz.notik.db.NotesRepository
import cu.karellgz.notik.db.TreeRepository
import cu.karellgz.notik.utils.LightCardColors
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.util.Date
import javax.inject.Inject
import kotlin.math.min

@HiltViewModel
class MainVM @Inject constructor(
    val notes: NotesRepository,
    val dirs: TreeRepository
) : ViewModel() {
    val updateIdx = mutableStateOf(0.toLong())
    val dirSelected = 0

    init {
        notes.onUpdate = { _, col ->
            if (col != Contract.Note.SEQ) {
                // Not necessary
                triggerRevalidation()
            }
        }
        dirs.onUpdate = { _, col ->
            if (col != Contract.Tree.SEQ) {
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
     * Export the given directory as JSON
     * To simplify the things, the format must be simple and will be stable from now on:
     * Two types of objectS:
     *    Dir object: contains 'name' (String), 'dirs' (Array of Dir objects), 'notes'
     *          (Array of Note objects)
     *    Note object: contains 'name' (String) and 'content' (String)
     */
    fun exportDir(dirId: Long): ByteArray {
        // Run in the main thread (will freeze)
        // to simplify things
        val obj = dirToJsonObject(dirs.queryDir(dirId) ?: return byteArrayOf())
        return obj.toString().toByteArray(Charsets.UTF_8)
    }

    /**
     * Import a backup
     */
    fun importBackup(intoDir: Long, data: JSONObject) {
        // Check if data is a dir or not
        if(data.has("content")){
            // Is a note
            importNote(intoDir, data)
        }else{
            // Is a dir
            importDir(intoDir, data)
        }
        triggerRevalidation()
    }

    /**
     * Import the given JSON as a note
     */
    private fun importNote(parent: Long, obj: JSONObject): Long? {
        val name = when (val field = obj.get("name")) {
            is String -> field.trim().apply { if (isEmpty()) return null }
            else -> return null
        }
        val content = when (val field = obj.get("content")) {
            is String -> field
            else -> return null
        }
        return notes.newNote(parent, name, content, Date().time % LightCardColors.size)
    }

    /**
     * Import the given JSON as a dir
     */
    private fun importDir(parent: Long, obj: JSONObject): Long? {
        val name = when (val field = obj.get("name")) {
            is String -> field.trim().apply { if (isEmpty()) return null }
            else -> return null
        }
        val dirs = when (val field = obj.get("dirs")) {
            is JSONArray -> field
            else -> return null
        }
        val notes = when (val field = obj.get("notes")) {
            is JSONArray -> field
            else -> return null
        }
        val id = this.dirs.newDir(parent, name)

        for (noteIdx in 0..<notes.length()) {
            val note = when (val itm = notes[noteIdx]) {
                is JSONObject -> itm
                else -> continue
            }
            importNote(id, note)
        }

        for (dirIdx in 0..<dirs.length()) {
            val dir = when (val itm = dirs[dirIdx]) {
                is JSONObject -> itm
                else -> continue
            }
            importDir(id, dir)
        }

        return id
    }

    fun dirToJsonObject(dir: DirEntry): JSONObject {
        val obj = JSONObject()
        obj.put("name", dir.name)

        val dirObjs = JSONArray()
        for (childDir in dirs.listWithParent(dir.id)) {
            dirObjs.put(dirToJsonObject(childDir))
        }
        obj.put("dirs", dirObjs)

        val noteObjs = JSONArray()
        for (childNote in notes.listWithParent(dir.id)) {
            noteObjs.put(noteToJsonObject(childNote))
        }
        obj.put("notes", noteObjs)

        return obj
    }

    fun noteToJsonObject(note: NoteEntry): JSONObject {
        val obj = JSONObject()
        obj.put("name", note.name)
        obj.put("content", note.content)
        return obj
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