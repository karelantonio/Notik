package cu.karellgz.notik.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import cu.karellgz.notik.db.NotesDb
import java.util.Date

class MainVM(app: Application) : AndroidViewModel(app) {
    private val db = NotesDb(app)

    /**
     * List all the items inside the given directory
     */
    fun listDir(dir: Long): List<DirItem> {
        val dirs = db.listDirs(dir).map { DirItem.Dir(it.name, it.id) }
        val notes = db.listNotes(dir).map { DirItem.Note(it.name, it.id, it.color, it.modifyDate) }

        return dirs + notes
    }

    fun dirname(dirid: Long): String? {
        return db.queryDir(dirid)?.name
    }

    fun newDir(name: String, parent: Long): Long {
        val newId = db.newDir(parent, name)
        return newId
    }
}

sealed class DirItem {
    data class Note(val name: String, val id: Long, val color: Long, val updDate: Date) : DirItem()
    data class Dir(val name: String, val id: Long) : DirItem()
}