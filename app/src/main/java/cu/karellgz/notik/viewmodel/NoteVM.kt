package cu.karellgz.notik.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import cu.karellgz.notik.db.NotesDb

class NoteVM(app: Application): AndroidViewModel(app) {
    val db = NotesDb(app)


}