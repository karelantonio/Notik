package cu.karellgz.notik

import android.app.Application
import android.database.sqlite.SQLiteDatabase
import cu.karellgz.notik.db.NotesDb
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class App: Application() {
    var whenTerminated: ()->Unit = {}

    override fun onTerminate() {
        super.onTerminate()
        whenTerminated()
    }
}