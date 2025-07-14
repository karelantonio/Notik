package cu.karellgz.notik.db

import android.database.sqlite.SQLiteDatabase
import android.util.Log


/**
 * Status: Not stable yet
 */
fun migration_v1(db: SQLiteDatabase) {
    Log.i("DB", "Applying migration v1...")
    // At this point we have no database, we must create all the tables from 0

    db.execSQL(
        """CREATE TABLE ${Contract.Tree.TABLENAME}(
        ${Contract.Tree.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
        ${Contract.Tree.PARENT} INTEGER,
        ${Contract.Tree.NAME} TEXT,
        ${Contract.Tree.DATE} INTEGER,
        ${Contract.Tree.LAST_UPDATE} INTEGER,
        ${Contract.Tree.SEQ} INTEGER
    )"""
    )
    db.execSQL(
        """CREATE TABLE ${Contract.Note.TABLENAME}(
        ${Contract.Note.ID} INTEGER PRIMARY KEY AUTOINCREMENT,
        ${Contract.Note.PARENT_DIR} INTEGER,
        ${Contract.Note.NAME} TEXT,
        ${Contract.Note.CONTENT} TEXT,
        ${Contract.Note.DATE} INTEGER,
        ${Contract.Note.LAST_UPDATE} INTEGER,
        ${Contract.Note.COLOR} INTEGER,
        ${Contract.Note.SEQ} INTEGER
    )""".trimMargin()
    )

    // Create the dir 0 (root)
    db.execSQL(
        """INSERT INTO ${Contract.Tree.TABLENAME}(
        ${Contract.Tree.ID},
        ${Contract.Tree.PARENT},
        ${Contract.Tree.NAME},
        ${Contract.Tree.DATE},
        ${Contract.Tree.LAST_UPDATE},
        ${Contract.Tree.SEQ}
    ) VALUES (0, 0, '/', strftime('%s', 'now'), strftime('%s', 'now'), 0)"""
    )
}
