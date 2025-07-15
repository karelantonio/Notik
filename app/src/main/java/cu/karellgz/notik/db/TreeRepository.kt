package cu.karellgz.notik.db

import android.database.sqlite.SQLiteDatabase
import cu.karellgz.notik.db.Contract.Tree
import cu.karellgz.notik.utils.DateColumnWithLongKey
import cu.karellgz.notik.utils.LongColumnWithLongKey
import cu.karellgz.notik.utils.StringColumnWithLongKey

class TreeRepository(db: SQLiteDatabase, onUpdate: (id: Long, col: String) -> Unit) {
    val parent = LongColumnWithLongKey(db, Tree.TABLENAME, Tree.PARENT) { id ->
        onUpdate(id, Tree.PARENT)
    }
    val name = StringColumnWithLongKey(db, Tree.TABLENAME, Tree.NAME) { id ->
        onUpdate(id, Tree.NAME)
    }
    val creationDate = DateColumnWithLongKey(db, Tree.TABLENAME, Tree.DATE) { id ->
        onUpdate(id, Tree.DATE)
    }
    val modifyDate = DateColumnWithLongKey(db, Tree.TABLENAME, Tree.LAST_UPDATE) { id ->
        onUpdate(id, Tree.LAST_UPDATE)
    }
    val seq = LongColumnWithLongKey(db, Tree.TABLENAME, Tree.SEQ) { id ->
        onUpdate(id, Tree.SEQ)
    }
}