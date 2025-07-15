package cu.karellgz.notik.utils

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import androidx.core.database.getIntOrNull
import androidx.core.database.getLongOrNull
import androidx.core.database.getStringOrNull
import kotlinx.coroutines.CoroutineScope
import java.util.Date


/**
 * To make the column query/assignment less painful
 */
interface DbColumnHelper<Val, IdTy> {
    fun update(id: IdTy, newVal: Val)

    fun lookup(id: IdTy): Val?
}

class IntColumnWithLongKey(
    val db: SQLiteDatabase,
    val table: String,
    val name: String,
    val idColName: String = "id",
    val onUpdate: (Long)->Unit,
) : DbColumnHelper<Int, Long> {
    override fun update(id: Long, newVal: Int) {
        val cv = ContentValues()
        cv.put(name, newVal)
        db.update(table, cv, "$idColName=$id", emptyArray())
        onUpdate(id)
    }

    override fun lookup(id: Long): Int? {
        val curs = db.rawQuery("SELECT $name FROM $table WHERE $idColName=$id", emptyArray())
        var res: Int? = null
        if (curs.moveToFirst()) {
            res = curs.getIntOrNull(0)
        }
        curs.close()
        return res
    }
}

class LongColumnWithLongKey(
    val db: SQLiteDatabase,
    val table: String,
    val name: String,
    val idColName: String = "id",
    val onUpdate: (Long)->Unit,
) : DbColumnHelper<Long, Long> {
    override fun update(id: Long, newVal: Long) {
        val cv = ContentValues()
        cv.put(name, newVal)
        db.update(table, cv, "$idColName=$id", emptyArray())
        onUpdate(id)
    }

    override fun lookup(id: Long): Long? {
        val curs = db.rawQuery("SELECT $name FROM $table WHERE $idColName=$id", emptyArray())
        var res: Long? = null
        if (curs.moveToFirst()) {
            res = curs.getLongOrNull(0)
        }
        curs.close()
        return res
    }
}

class StringColumnWithLongKey(
    val db: SQLiteDatabase,
    val table: String,
    val name: String,
    val idColName: String = "id",
    val onUpdate: (Long)->Unit,
) : DbColumnHelper<String, Long> {
    override fun update(id: Long, newVal: String) {
        val cv = ContentValues()
        cv.put(name, newVal)
        db.update(table, cv, "$idColName=$id", emptyArray())
        onUpdate(id)
    }

    override fun lookup(id: Long): String? {
        val curs = db.rawQuery("SELECT $name FROM $table WHERE $idColName=$id", emptyArray())
        var res: String? = null
        if (curs.moveToFirst()) {
            res = curs.getStringOrNull(0)
        }
        curs.close()
        return res
    }
}

class DateColumnWithLongKey(
    val db: SQLiteDatabase,
    val table: String,
    val name: String,
    val idColName: String = "id",
    val onUpdate: (Long)->Unit,
) : DbColumnHelper<Date, Long> {
    override fun update(id: Long, newVal: Date) {
        val cv = ContentValues()
        cv.put(name, newVal.time)
        db.update(table, cv, "$idColName=$id", emptyArray())
        onUpdate(id)
    }

    override fun lookup(id: Long): Date? {
        val curs = db.rawQuery("SELECT $name FROM $table WHERE $idColName=$id", emptyArray())
        var res: Date? = null
        if (curs.moveToFirst()) {
            res = curs.getLongOrNull(0)?.let { Date(it) }
        }
        curs.close()
        return res
    }
}