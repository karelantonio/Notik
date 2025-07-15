package cu.karellgz.notik

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import cu.karellgz.notik.ui.note.NoteScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoteActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val note = intent.extras?.getLong("noteId")

        if (note == null) {
            finish()
            return
        }

        enableEdgeToEdge()
        setContent { NoteScreen(noteId = note, vm = viewModel()) { finish() } }
    }
}