package cu.karellgz.notik.viewmodel

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import cu.karellgz.notik.db.NoteEntry
import cu.karellgz.notik.db.NotesDb
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import java.time.LocalDate
import java.util.Date

class NoteVM(app: Application) : AndroidViewModel(app) {
    private val db = NotesDb(app)
    val updateIdx = mutableStateOf(0)
    val parseState = mutableStateOf<ToHtmlState>(ToHtmlState.Done(""))


    fun triggerRevalidation() {
        updateIdx.value += 1
    }


    fun note(id: Long): NoteEntry? {
        return db.queryNote(id)
    }

    fun noteContent(id: Long): String? {
        return db.queryNote(id)?.content
    }

    fun updateContent(id: Long, content: String) {
        // This should not trigger revalidation
        db.updateNoteContent(id, content)
        convertToHtml(content)
    }

    fun updateColor(id: Long, newColor: Long) {
        db.updateColor(id, newColor)
        triggerRevalidation()
    }

    fun updateTitle(id: Long, newTitle: String) {
        db.updateTitle(id, newTitle)
        triggerRevalidation()
    }

    fun removeNote(id: Long) {
        db.removeNote(id)
        triggerRevalidation()
    }

    fun convertToHtml(data: String) {
        parseState.value = ToHtmlState.Loading
        val parser = Parser.builder().build()
        val doc = parser.parse(
            data.replace("\\\\(", "<span class=\"math-inline\">").replace("\\\\)", "</span>")
                .replace("\\\\[", "<span class=\"math-display\">").replace("\\\\]", "</span>")
        )
        val rend = HtmlRenderer.builder().build()
        val res = rend.render(doc)
        parseState.value = ToHtmlState.Done(res)
    }
}

sealed class ToHtmlState {
    data object Loading : ToHtmlState();

    data class Done(val result: String) : ToHtmlState()
}