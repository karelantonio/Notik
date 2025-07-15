package cu.karellgz.notik.di

import android.app.Application
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.util.Log
import cu.karellgz.notik.App
import cu.karellgz.notik.db.NotesDb
import cu.karellgz.notik.db.NotesRepository
import cu.karellgz.notik.db.TreeRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object DbModule {

    @Singleton
    @Provides
    fun provideNoteVM(@ApplicationContext app: Context): NotesDb {
        val db = NotesDb(app)
        (app as App).whenTerminated = {
            Log.i("NOTIK", "Terminating...")
            //db.close()
        }
        return db
    }

    @Singleton
    @Provides
    fun provideWritableDatabase(db: NotesDb): SQLiteDatabase {
        return db.writableDatabase
    }
}