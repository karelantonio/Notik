package cu.karellgz.notik.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import java.util.Date

class NotesDb(val app: Context, val name: String = DATABASE_NAME) :
    SQLiteOpenHelper(app, name, null, V1) {

    /**
     * Apply the migrations until current version is reached
     */
    fun applyMigrations(db: SQLiteDatabase, oldVersion: Int) {
        if (oldVersion < V1) {
            migration_v1(db)
        }

        // Done!
        Log.i("DB", "Done with migrations")
    }

    override fun onCreate(db: SQLiteDatabase?) {
        if (db == null) {
            return
        }

        applyMigrations(db, -1)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldver: Int, newver: Int) {
        if (db == null) {
            return
        }
        applyMigrations(db, oldver)
    }

    private fun dirEntryFrom(cursor: Cursor): DirEntry? {
        return DirEntry(
            id = cursor.getLongOrNull(0) ?: return null,
            parent = cursor.getLongOrNull(1) ?: return null,
            name = cursor.getStringOrNull(2) ?: return null,
            creationDate = Date(cursor.getLongOrNull(3) ?: return null),
            modifyDate = Date(cursor.getLongOrNull(4) ?: return null),
            seq = cursor.getLongOrNull(5) ?: return null
        )
    }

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

    fun queryDir(id: Long): DirEntry? {
        val db = readableDatabase
        val curs = db.rawQuery(
            "SELECT * FROM ${Contract.Tree.TABLENAME} WHERE id=?",
            arrayOf(id.toString())
        )

        var de: DirEntry? = null
        if (curs.moveToFirst()) {
            de = dirEntryFrom(curs)
        }

        curs.close()
        db.close()

        return de
    }

    fun queryNote(id: Long): NoteEntry? {
        val db = readableDatabase
        val curs = db.rawQuery(
            "SELECT * FROM ${Contract.Note.TABLENAME} WHERE id=?",
            arrayOf(id.toString())
        )

        var de: NoteEntry? = null
        if (curs.moveToFirst()) {
            de = noteEntryFrom(curs)
        }

        curs.close()
        db.close()

        return de
    }


    fun queryNoteName(id: Long): String? {
        val db = readableDatabase
        val curs = db.rawQuery(
            "SELECT ${Contract.Note.NAME} FROM ${Contract.Note.TABLENAME} WHERE id=$id",
            emptyArray()
        )

        var res: String? = null

        if (curs.moveToFirst()) {
            res = curs.getString(0)
        }

        curs.close()
        db.close()

        return res
    }

    fun queryNoteColor(id: Long): Long? {
        val db = readableDatabase
        val curs = db.rawQuery(
            "SELECT ${Contract.Note.COLOR} FROM ${Contract.Note.TABLENAME} WHERE id=$id",
            emptyArray()
        )
        var res: Long? = null
        if (curs.moveToFirst()) {
            res = curs.getLong(0)
        }
        curs.close()
        db.close()
        return res
    }

    fun updateNoteName(id: Long, new: String) {
        val db = writableDatabase

        val cv = ContentValues()
        cv.put(Contract.Note.NAME, new)

        db.update(Contract.Note.TABLENAME, cv, "id=$id", emptyArray())

        db.close()
    }

    fun updateTitle(note: Long, newTitle: String) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Note.NAME, newTitle)
        cv.put(Contract.Note.LAST_UPDATE, Date().time)
        db.update(Contract.Note.TABLENAME, cv, "id=$note", emptyArray())
        db.close()
    }


    fun updateColor(note: Long, newColor: Long) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Note.COLOR, newColor)
        cv.put(Contract.Note.LAST_UPDATE, Date().time)
        db.update(Contract.Note.TABLENAME, cv, "id=$note", emptyArray())
        db.close()
    }


    fun updateNoteContent(note: Long, content: String) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Note.CONTENT, content)
        cv.put(Contract.Note.LAST_UPDATE, Date().time)
        db.update(Contract.Note.TABLENAME, cv, "id=$note", emptyArray())
        db.close()
    }

    fun updateNoteColor(noteId: Long, color: Long) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Note.COLOR, color)
        db.update(Contract.Note.TABLENAME, cv, "id=$noteId", emptyArray())
        db.close()
    }

    fun updateNote(note: NoteEntry) {
        val db = writableDatabase

        val ct = ContentValues()
        ct.put(Contract.Note.PARENT_DIR, note.parentDir)
        ct.put(Contract.Note.NAME, note.name)
        ct.put(Contract.Note.LAST_UPDATE, note.modifyDate.time)
        ct.put(Contract.Note.DATE, note.creationDate.time)
        ct.put(Contract.Note.COLOR, note.color)

        val curs = db.rawQuery(
            "UPDATE ${Contract.Note.TABLENAME} SET ${Contract.Note.PARENT_DIR}=?, ${Contract.Note.NAME}=?, ${Contract.Note.CONTENT}=?, ${Contract.Note.LAST_UPDATE}=?, ${Contract.Note.DATE}=?, ${Contract.Note.COLOR}=? WHERE id=${note.id}",
            arrayOf(
                note.parentDir.toString(),
                note.name,
                note.content,
                note.modifyDate.time.toString(),
                note.creationDate.time.toString(),
                note.color.toString()
            )
        )
        curs.close()
        db.close()
    }

    fun listDirs(parent: Long): List<DirEntry> {
        val db = readableDatabase

        val curs = db.rawQuery(
            "SELECT * FROM ${Contract.Tree.TABLENAME} WHERE ${Contract.Tree.PARENT}=$parent AND ${Contract.Tree.ID}!=0 ORDER BY -${Contract.Tree.SEQ}",
            emptyArray()
        )
        val res = mutableListOf<DirEntry>()

        if (curs.moveToFirst()) {
            do {
                res.add(dirEntryFrom(curs) ?: continue)
            } while (curs.moveToNext())
        }

        curs.close()
        db.close()

        return res
    }

    /**
     * List all notes
     */
    fun listNotes(parent: Long): List<NoteEntry> {
        val db = readableDatabase

        val curs = db.rawQuery(
            "SELECT * FROM ${Contract.Note.TABLENAME} WHERE ${Contract.Note.PARENT_DIR}=$parent ORDER BY -${Contract.Note.SEQ}",
            emptyArray()
        )
        val res = mutableListOf<NoteEntry>()

        if (curs.moveToFirst()) {
            do {
                res.add(noteEntryFrom(curs) ?: continue)
            } while (curs.moveToNext())
        }

        curs.close()
        db.close()

        return res
    }

    /**
     * Create a new directory with the given name
     */
    fun newDir(parent: Long, name: String): Long {
        val db = writableDatabase
        val values = ContentValues()
        values.put(Contract.Tree.NAME, name)
        values.put(Contract.Tree.PARENT, parent)
        values.put(Contract.Tree.DATE, Date().time)
        values.put(Contract.Tree.LAST_UPDATE, Date().time)
        val newId = db.insert(Contract.Tree.TABLENAME, null, values)
        val cv = ContentValues()
        cv.put(Contract.Tree.SEQ, newId)
        db.update(Contract.Tree.TABLENAME, cv, "id=$newId", emptyArray())
        db.close()
        return newId;
    }

    /**
     * Create a new note and get the new ID back to the caller
     */
    fun newNote(parent: Long, name: String, content: String, color: Long): Long {
        val db = writableDatabase
        val values = ContentValues()
        values.put(Contract.Note.PARENT_DIR, parent)
        values.put(Contract.Note.NAME, name)
        values.put(Contract.Note.CONTENT, content)
        values.put(Contract.Note.DATE, Date().time)
        values.put(Contract.Note.LAST_UPDATE, Date().time)
        values.put(Contract.Note.COLOR, color)
        val newId = db.insert(Contract.Note.TABLENAME, null, values)
        val cv = ContentValues()
        cv.put(Contract.Note.SEQ, newId)
        db.update(Contract.Note.TABLENAME, cv, "id=$newId", emptyArray())
        db.close()
        return newId
    }

    /**
     * Remove the given note (TODO: Add a trashcan)
     */
    fun removeNote(note: Long) {
        val db = writableDatabase
        db.delete(Contract.Note.TABLENAME, "id=$note", emptyArray())
        db.close()
    }

    /**
     * Update the SEQ number in that dir
     */
    fun updateDirSeq(dirId: Long, seq: Long) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Tree.SEQ, seq)
        db.update(Contract.Tree.TABLENAME, cv, "id=$dirId", emptyArray())
        db.close()
    }

    /**
     * Update the SEQ number in that note
     */
    fun updateNoteSeq(noteId: Long, seq: Long) {
        val db = writableDatabase
        val cv = ContentValues()
        cv.put(Contract.Note.SEQ, seq)
        db.update(Contract.Note.TABLENAME, cv, "id=$noteId", emptyArray())
        db.close()
    }
}

const val DATABASE_NAME = "notes.db"
const val V1 = 1

internal sealed class Contract {
    object Tree {
        const val TABLENAME = "dir_tree"
        const val ID = "id"
        const val PARENT = "parent"
        const val NAME = "name"
        const val DATE = "creation_date"
        const val LAST_UPDATE = "update_date"

        // Used for ordering purposes
        const val SEQ = "seq"
    }

    object Note {
        const val TABLENAME = "note"
        const val ID = "id"
        const val PARENT_DIR = "parent_dir"
        const val NAME = "name"
        const val CONTENT = "content"
        const val DATE = "creation_date"
        const val LAST_UPDATE = "update_date"
        const val COLOR = "color"

        // Used for ordering purposes
        const val SEQ = "seq"
    }
}

data class DirEntry(
    val id: Long,
    val parent: Long,
    val name: String,
    val creationDate: Date,
    val modifyDate: Date,
    val seq: Long
)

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