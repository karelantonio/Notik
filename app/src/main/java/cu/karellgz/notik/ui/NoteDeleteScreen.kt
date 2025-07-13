package cu.karellgz.notik.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.viewmodel.NoteVM


@Preview
@Composable
fun NoteDeleteScreen(
    noteId: Long = 0,
    ctl: NavHostController = rememberNavController(),
    vm: NoteVM? = null,
    onExit: () -> Unit = {}
) {

    AppTheme {
        BasicDialog(onDismissRequest = { ctl.popBackStack() }) {
            Text(
                "¿Seguro que deseas eliminar la nota?",
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Esta acción no se puede deshacer",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = {
                    vm?.removeNote(noteId)
                    onExit()
                }) {
                    Text("Eliminar")
                }
            }
        }
    }
}