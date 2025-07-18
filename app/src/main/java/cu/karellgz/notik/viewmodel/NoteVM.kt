package cu.karellgz.notik.viewmodel

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import cu.karellgz.notik.App
import cu.karellgz.notik.db.NoteEntry
import cu.karellgz.notik.db.NotesDb
import cu.karellgz.notik.db.NotesRepository
import cu.karellgz.notik.db.TreeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import org.commonmark.parser.Parser
import org.commonmark.renderer.html.HtmlRenderer
import java.time.LocalDate
import java.util.Date
import javax.inject.Inject

@HiltViewModel
class NoteVM @Inject constructor(val notes: NotesRepository, val tree: TreeRepository) :
    ViewModel() {
    val updateIdx = mutableStateOf(0)
    var noteId: Long = 0
    val content = mutableStateOf("")
    var editCnt = 0

    init {
        notes.onUpdate = { _, _ ->
            triggerRevalidation()
        }
        tree.onUpdate = { _, _ ->
            triggerRevalidation()
        }
    }

    fun updateContent(upd: String) {
        content.value = upd
        editCnt += 1
        triggerRevalidation()
        if(editCnt>=10){
            syncContent()
        }
    }

    fun syncContent() {
        if(editCnt>0) {
            notes.content.update(noteId, content.value)
            notes.modifyDate.update(noteId, Date())
            editCnt = 0
        }
    }

    fun triggerRevalidation() {
        updateIdx.value += 1
    }

    fun convertToHtml(noteId: Long, dark: Boolean): String {
        // This is actually pretty fast, no need to over engineer it
        val processed =
            content.value.replace("\\(", "<span class=\"math-inline\">").replace("\\)", "</span>")
                .replace("\\[", "<span class=\"math-display\">").replace("\\]", "</span>")

        val parser = Parser.builder().build()
        val doc = parser.parse(processed)
        val rend = HtmlRenderer.builder().build()
        val res = """
            <!DOCTYPE html>
            <html>
                <head>
                    <!-- HighlightJS -->
                    <link rel="stylesheet" href="highlight.js/default.min.css">
                    <script src="file:///android_asset/highlight.js/highlight.min.js"></script>
                    <script>hljs.highlightAll();</script>
                    <link rel="stylesheet" href="highlight.js/a11y-${if (dark) "dark" else "light"}.min.css">
                    <link rel="stylesheet" href="preview-${if (dark) "dark" else "light"}.css">
                    
                    <!-- KaTeX -->
                    <link rel="stylesheet" href="katex/katex.min.css" >
                    <script src="katex/katex.min.js"></script>
                </head>
                <body>
                    ${rend.render(doc)}
                    
                    <script>
                        function renderSpan(span, display) {
                          var text = span.textContent;
                          span.children = [];
                          span.textContent = "";
                          try{
                            katex.render(text, span, {displayMode: display});
                          }catch(err){console.log(err);
                            span.textContent = text;
                            span.style["color"]="red";
                          }
                        }
                        var inlineSpans = document.querySelectorAll("span.math-inline");
                        for(i=0; i<inlineSpans.length; i++){
                            console.log(inlineSpans[i]);
                            renderSpan(inlineSpans[i], false);
                        }
                        var displaySpans = document.querySelectorAll("span.math-display");
                        for(i=0; i<displaySpans.length; i++){
                            console.log(displaySpans[i]);
                            renderSpan(displaySpans[i], true);
                        }                                    
                    </script>
                </body>
            </html>
        """.trimIndent()
        return res
    }

    override fun onCleared() {
        super.onCleared()
        syncContent()
    }
}