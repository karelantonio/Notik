package cu.karellgz.notik

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cu.karellgz.notik.ui.pickdir.PickDir
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class PickDirectoryActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val forbid = intent.extras?.getLong("forbid", -1) ?: -1

        enableEdgeToEdge()

        setContent {
            PickDir(forbid = forbid) { dirId ->
                val res = Intent()
                res.putExtra("dirId", dirId)
                setResult(RESULT_OK, res)
                finish()
            }
        }
    }
}