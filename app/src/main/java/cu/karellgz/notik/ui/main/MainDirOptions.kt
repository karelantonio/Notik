package cu.karellgz.notik.ui.main

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.PickDirectoryActivity
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.BasicDialog
import cu.karellgz.notik.viewmodel.MainVM

@Composable
fun MainDirOptions(
    dirId: Long,
    vm: MainVM? = null,
    ctl: NavHostController = rememberNavController(),
) {
    
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
        if (it.resultCode == Activity.RESULT_OK) {
            val newDirId = it.data?.getLongExtra("dirId", 0) ?: 0
            vm?.dirs?.parent?.update(dirId, newDirId)
        }
        ctl.popBackStack()
    }
    
    AppTheme {
        BasicDialog(onDismissRequest = { ctl.popBackStack() }) {
            DropdownMenuItem(
                onClick = {
                    ctl.popBackStack()
                    ctl.navigate("renameDir/$dirId")
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.pencil_outline),
                        contentDescription = "Rename"
                    )
                },
                text = {
                    Text(text = "Renombrar")
                }
            )

            val ctx = LocalContext.current
            DropdownMenuItem(
                onClick = {
                    val intent = Intent(ctx, PickDirectoryActivity::class.java)
                    intent.putExtra("forbid", dirId)
                    launcher.launch(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.folder_move_outline),
                        contentDescription = "Move"
                    )
                },
                text = {
                    Text(text = "Mover")
                }
            )

            DropdownMenuItem(
                onClick = { ctl.popBackStack(); ctl.navigate("deleteDir/$dirId") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.delete_outline),
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.error
                    )
                },
                text = {
                    Text(text = "Eliminar", color = MaterialTheme.colorScheme.error)
                }
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Composable
fun PreviewMainDirOptions() {
    MainDirOptions(dirId = 0)
}