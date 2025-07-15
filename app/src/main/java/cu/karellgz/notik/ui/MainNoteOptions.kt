package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuItemColors
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.R
import cu.karellgz.notik.viewmodel.MainVM
import kotlinx.coroutines.launch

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
                onClick = { },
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
                onClick = { },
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
                onClick = { },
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