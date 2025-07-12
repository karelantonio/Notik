package cu.karellgz.notik

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge

class NoteActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val note = intent.extras?.getLong("noteId")

        if(note==null){
            finish()
            return
        }

        enableEdgeToEdge()
        setContent {

        }
    }
}