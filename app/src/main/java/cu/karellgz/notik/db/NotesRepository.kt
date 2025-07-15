package cu.karellgz.notik.db

import android.database.sqlite.SQLiteDatabase
import cu.karellgz.notik.utils.DateColumnWithLongKey
import cu.karellgz.notik.utils.LongColumnWithLongKey
import cu.karellgz.notik.utils.StringColumnWithLongKey
import cu.karellgz.notik.db.Contract.Note

class NotesRepository(db: SQLiteDatabase, onUpdate: (id: Long, col: String) -> Unit) {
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
}