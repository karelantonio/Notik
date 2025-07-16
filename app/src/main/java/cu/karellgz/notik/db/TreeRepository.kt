package cu.karellgz.notik.db

import android.content.ContentValues
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import cu.karellgz.notik.db.Contract.Tree
import cu.karellgz.notik.utils.DateColumnWithLongKey
import cu.karellgz.notik.utils.LongColumnWithLongKey
import cu.karellgz.notik.utils.StringColumnWithLongKey
import java.util.Date
import javax.inject.Inject

class TreeRepository @Inject constructor(val db: SQLiteDatabase) {

    companion object {
        const val DELETED = "__deleted"
        const val ADDED = "__added"
    }

    var onUpdate: (id: Long, col: String) -> Unit = { _, _ -> }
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

    /**
     * Utility to extract a DirEntry from a cursor
     */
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


    /**
     * Create a new directory with the given name
     */
    fun newDir(parent: Long, name: String): Long {
        val values = ContentValues()
        values.put(Tree.NAME, name)
        values.put(Tree.PARENT, parent)
        values.put(Tree.DATE, Date().time)
        values.put(Tree.LAST_UPDATE, Date().time)

        val newId = db.insert(Tree.TABLENAME, null, values)

        seq.update(newId, newId)

        onUpdate(newId, ADDED)

        return newId
    }


    fun listWithParent(parent: Long): List<DirEntry> {
        val curs = db.rawQuery(
            "SELECT * FROM ${Tree.TABLENAME} WHERE ${Contract.Tree.PARENT}=$parent AND ${Contract.Tree.ID}!=0 ORDER BY -${Contract.Tree.SEQ}",
            emptyArray()
        )
        val res = mutableListOf<DirEntry>()

        if (curs.moveToFirst()) {
            do {
                res.add(dirEntryFrom(curs) ?: continue)
            } while (curs.moveToNext())
        }
        curs.close()

        return res
    }

    fun queryDir(id: Long): DirEntry? {
        val curs = db.rawQuery(
            "SELECT * FROM ${Tree.TABLENAME} WHERE id=?",
            arrayOf(id.toString())
        )

        var de: DirEntry? = null
        if (curs.moveToFirst()) {
            de = dirEntryFrom(curs)
        }

        curs.close()

        return de
    }

    fun removeRecursive(id: Long) {
        removeRecursiveChilds(id)
        db.delete(Tree.TABLENAME, "id=$id", emptyArray())
        onUpdate(id, DELETED)
    }

    internal fun removeRecursiveChilds(id: Long) {
        // Iter over leafs
        val curs = db.rawQuery("SELECT id FROM ${Tree.TABLENAME} WHERE ${Tree.PARENT}=$id", emptyArray())
        val childs = mutableListOf<Long>()
        if(curs.moveToFirst()){
            do{
                val childId = curs.getLongOrNull(0) ?: continue
                childs.add(childId)
            }while(curs.moveToNext())
        }
        curs.close()
        for(childId in childs){
            removeRecursiveChilds(childId)
        }
        db.delete(Tree.TABLENAME, "${Tree.PARENT}=$id", emptyArray())
        db.delete(Contract.Note.TABLENAME, "${Contract.Note.PARENT_DIR}=$id", emptyArray())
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