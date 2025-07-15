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

class NotesDb(app: Context, val name: String = DATABASE_NAME) :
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