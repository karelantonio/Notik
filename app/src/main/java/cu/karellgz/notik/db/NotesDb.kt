package cu.karellgz.notik.db

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.util.Log
import androidx.core.database.getIntOrNull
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
            modifyDate = Date(cursor.getLongOrNull(4) ?: return null)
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

    fun listDirs(parent: Long): List<DirEntry> {
        val db = readableDatabase

        val curs = db.rawQuery("SELECT * FROM ${Contract.Tree.TABLENAME} WHERE ${Contract.Tree.PARENT}=$parent AND ${Contract.Tree.ID}!=0", emptyArray())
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
        return emptyList()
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
        db.close()
        return newId;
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
    }

    object Note {
        const val TABLENAME = "note"
        const val ID = "id"
        const val PARENT_DIR = "parent_dir"
        const val NAME = "name"
        const val CONTENT = "content"
        const val DATE = "creation_date"
        const val LAST_UPDATE = "update_date"
    }
}

data class DirEntry(
    val id: Long,
    val parent: Long,
    val name: String,
    val creationDate: Date,
    val modifyDate: Date
)

data class NoteEntry(
    val id: Long,
    val parentDir: Long,
    val name: String,
    val content: String,
    val creationDate: Date,
    val modifyDate: Date
)