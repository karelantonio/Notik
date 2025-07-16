package cu.karellgz.notik.db

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import cu.karellgz.notik.utils.DateColumnWithLongKey
import cu.karellgz.notik.utils.LongColumnWithLongKey
import cu.karellgz.notik.utils.StringColumnWithLongKey
import cu.karellgz.notik.db.Contract.Note
import java.util.Date
import javax.inject.Inject

class NotesRepository @Inject constructor(private val db: SQLiteDatabase) {

    companion object {
        const val DELETED = "__deleted"
        const val ADDED = "__added"
    }

    var onUpdate: (id: Long, col: String) -> Unit = { _, _ -> }
    val parentDir =
        LongColumnWithLongKey(db, Note.TABLENAME, Note.PARENT_DIR) { id ->
            onUpdate(id, Note.PARENT_DIR)
        }
    val name = StringColumnWithLongKey(db, Note.TABLENAME, Note.NAME) { id ->
        onUpdate(id, Note.NAME)
    }
    val content = StringColumnWithLongKey(db, Note.TABLENAME, Note.CONTENT) { id ->
        onUpdate(id, Note.CONTENT)
    }
    val creationDate = DateColumnWithLongKey(db, Note.TABLENAME, Note.DATE) { id ->
        onUpdate(id, Note.DATE)
    }
    val modifyDate = DateColumnWithLongKey(db, Note.TABLENAME, Note.LAST_UPDATE) { id ->
        onUpdate(id, Note.LAST_UPDATE)
    }
    val color = LongColumnWithLongKey(db, Note.TABLENAME, Note.COLOR) { id ->
        onUpdate(id, Note.COLOR)
    }
    val seq = LongColumnWithLongKey(db, Note.TABLENAME, Note.SEQ) { id ->
        onUpdate(id, Note.SEQ)
    }


    /**
     * Utility to extract a note entry from a cursor
     */
    private fun noteEntryFrom(cursor: Cursor): NoteEntry? {
        return NoteEntry(
            id = cursor.getLongOrNull(0) ?: return null,
            parentDir = cursor.getLongOrNull(1) ?: return null,
            name = cursor.getStringOrNull(2) ?: return null,
            content = cursor.getStringOrNull(3) ?: return null,
            creationDate = Date(cursor.getLongOrNull(4) ?: return null),
            modifyDate = Date(cursor.getLongOrNull(5) ?: return null),
            color = cursor.getLongOrNull(6) ?: return null,
            seq = cursor.getLongOrNull(7) ?: return null
        )
    }


    /**
     * Remove the given note (TODO: Add a trashcan)
     */
    fun remove(note: Long) {
        db.delete(Note.TABLENAME, "id=$note", emptyArray())
        onUpdate(note, DELETED)
    }


    /**
     * Create a new note and get the new ID back to the caller
     */
    fun newNote(parent: Long, name: String, content: String, color: Long): Long {
        val values = ContentValues()
        values.put(Note.PARENT_DIR, parent)
        values.put(Note.NAME, name)
        values.put(Note.CONTENT, content)
        values.put(Note.DATE, Date().time)
        values.put(Note.LAST_UPDATE, Date().time)
        values.put(Note.COLOR, color)

        val newId = db.insert(Note.TABLENAME, null, values)

        seq.update(newId, newId)

        onUpdate(newId, ADDED)

        return newId
    }


    /**
     * List all notes
     */
    fun listWithParent(parent: Long): List<NoteEntry> {
        val curs = db.rawQuery(
            "SELECT * FROM ${Note.TABLENAME} WHERE ${Note.PARENT_DIR}=$parent ORDER BY -${Note.SEQ}",
            emptyArray()
        )
        val res = mutableListOf<NoteEntry>()

        if (curs.moveToFirst()) {
            do {
                res.add(noteEntryFrom(curs) ?: continue)
            } while (curs.moveToNext())
        }

        curs.close()

        return res
    }

    /**
     * Lookup a single note
     */
    fun lookup(id: Long): NoteEntry? {
        val curs = db.rawQuery(
            "SELECT * FROM ${Note.TABLENAME} WHERE id=?",
            arrayOf(id.toString())
        )

        var de: NoteEntry? = null
        if (curs.moveToFirst()) {
            de = noteEntryFrom(curs)
        }

        curs.close()

        return de
    }
}


data class NoteEntry(
    val id: Long,
    val parentDir: Long,
    val name: String,
    val content: String,
    val creationDate: Date,
    val modifyDate: Date,
    val color: Long,
    val seq: Long
)