package cu.karellgz.notik.ui.main

import android.content.res.Configuration
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.BasicDialog
import cu.karellgz.notik.viewmodel.MainVM

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNoteOptions(
    noteId: Long,
    vm: MainVM? = null,
    ctl: NavHostController = rememberNavController()
) {

    AppTheme {
        BasicDialog(onDismissRequest = { ctl.popBackStack() }) {
            DropdownMenuItem(
                onClick = { ctl.popBackStack(); ctl.navigate("renameNote/$noteId") },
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
                onClick = { },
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
            DropdownMenuItem(
                onClick = { },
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