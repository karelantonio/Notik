package cu.karellgz.notik.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cu.karellgz.notik.db.NoteEntry
import cu.karellgz.notik.db.NotesDb
import java.time.LocalDate
import java.util.Date

class NoteVM(app: Application) : AndroidViewModel(app) {
    private val db = NotesDb(app)

    fun noteContent(id: Long): String? {
        return db.queryNote(id)?.content
    }

    fun updateContent(id: Long, content: String) {
        db.updateNoteContent(id, content)
    }
}