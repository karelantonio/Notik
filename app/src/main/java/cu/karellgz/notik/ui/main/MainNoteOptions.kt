package cu.karellgz.notik.ui.main

import android.app.Activity
import android.content.Intent
import android.content.res.Configuration
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNoteOptions(
    noteId: Long,
    vm: MainVM? = null,
    ctl: NavHostController = rememberNavController(),
) {
    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val dirId = result.data?.getLongExtra("dirId", 0) ?: 0
                if (dirId != null) {
                    vm?.notes?.parentDir?.update(noteId, dirId)
                }
            }
            ctl.popBackStack()
        }
    val shareLauncher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
            ctl.popBackStack()
        }

    AppTheme {
        BasicDialog(onDismissRequest = { ctl.popBackStack() }) {
            DropdownMenuItem(
                onClick = {
                    ctl.popBackStack()
                    ctl.navigate("renameNote/$noteId")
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
            DropdownMenuItem(
                onClick = { ctl.popBackStack(); ctl.navigate("changeNoteColor/$noteId") },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.palette_outline),
                        contentDescription = "Change color"
                    )
                },
                text = {
                    Text(text = "Cambiar color")
                }
            )
            DropdownMenuItem(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/markdown"
                    intent.putExtra(Intent.EXTRA_TEXT, vm?.notes?.content?.lookup(noteId) ?: "")
                    shareLauncher.launch(Intent.createChooser(intent, "Selecciona a quien enviar"))
                    ctl.popBackStack()
                },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.share_outline),
                        contentDescription = "Share",
                    )
                },
                text = {
                    Text(text = "Compartir")
                }
            )

            val ctx = LocalContext.current
            DropdownMenuItem(
                onClick = {
                    val intent = Intent(ctx, PickDirectoryActivity::class.java)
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
                onClick = { ctl.popBackStack(); ctl.navigate("deleteNote/$noteId") },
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
fun PreviewMainNoteOptions() {
    MainNoteOptions(noteId = 0)
}