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


    fun triggerRevalidation() {
        updateIdx.value += 1
    }


    fun note(id: Long): NoteEntry? {
        return db.queryNote(id)
    }

    fun noteContent(id: Long): String? {
        return db.queryNote(id)?.content
    }

    fun noteName(id: Long): String? {
        return db.queryNoteName(id)
    }

    fun noteColor(id: Long): Long? {
        return db.queryNoteColor(id)
    }

    fun updateNoteColor(id: Long, color: Long) {
        db.updateNoteColor(id, color)
    }

    fun updateName(id: Long, new: String) {
        db.updateNoteName(id, new)
        triggerRevalidation()
    }

    fun updateContent(id: Long, content: String) {
        // This should not trigger revalidation
        db.updateNoteContent(id, content)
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

    fun convertToHtml(noteId: Long, dark: Boolean): String {
        // This is actually pretty fast, no need to over engineer it
        val data = noteContent(noteId)?:""
        val processed = data.replace("\\(", "<span class=\"math-inline\">").replace("\\)", "</span>")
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
}