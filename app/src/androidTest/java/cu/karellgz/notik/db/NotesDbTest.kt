package cu.karellgz.notik.db

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import cu.karellgz.notik.db.NotesDb
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class NotesDbTest {
    @Test
    fun testMigration1RanOK() {
        val db = NotesDb(InstrumentationRegistry.getInstrumentation().context, "t01.db")
        // The migration 1 should've ran OK
        with((db.readableDatabase)) {
            with(this.rawQuery("SELECT * FROM ${Contract.Tree.TABLENAME}", emptyArray())) {
                assert(this.moveToFirst()) {
                    System.err.println("Cursor contains something")
                }
                assert(count == 5) {
                    System.err.println("There should be 5 columns")
                }
                assert(getInt(0)==0) {
                    System.err.println("The ID must be 0")
                }
                assert(getInt(1)==0) {
                    System.err.println("The parent should also be 0")
                }
                close()
            }
            close()
        }
    }
}