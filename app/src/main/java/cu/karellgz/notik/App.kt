package cu.karellgz.notik

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import cu.karellgz.notik.db.NotesDb

class App: Application() {

    lateinit var db: NotesDb;
    lateinit var writableDatabase: SQLiteDatabase

    override fun onCreate() {
        super.onCreate()
        db = NotesDb(this)
        writableDatabase = db.writableDatabase
    }

    override fun onTerminate() {
        writableDatabase.close()
        db.close()
        super.onTerminate()
    }
}