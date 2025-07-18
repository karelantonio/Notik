package cu.karellgz.notik

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.lifecycle.viewmodel.compose.viewModel
import cu.karellgz.notik.ui.note.NoteScreen
import cu.karellgz.notik.viewmodel.NoteVM
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NoteActivity : ComponentActivity() {
    val vm by viewModels<NoteVM>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val note = intent.extras?.getLong("noteId")

        if (note == null) {
            finish()
            return
        }

        vm.noteId = note
        vm.content.value = vm.notes.content.lookup(note) ?: ""

        enableEdgeToEdge()
        setContent { NoteScreen(noteId = note, vm = vm) { finish() } }
    }

    override fun onPause() {
        super.onPause()
        Log.d("NOTIK", "onPause()")
        vm.syncContent()
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d("NOTIK", "onDestroy()")
        vm.syncContent()
    }
}