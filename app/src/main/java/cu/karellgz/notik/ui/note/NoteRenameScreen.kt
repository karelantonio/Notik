package cu.karellgz.notik.ui.note

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.BasicDialog
import cu.karellgz.notik.viewmodel.NoteVM


@Preview
@Composable
fun PreviewRenameNote() {
    NoteRenameScreen(noteId = 0)
}

@Composable
fun NoteRenameScreen(noteId: Long, vm: NoteVM? = null, ctl: NavHostController = rememberNavController()) {
    val oldName = rememberSaveable(vm?.updateIdx?.value ?: 0) {
        mutableStateOf(
            vm?.noteName(noteId) ?: "".trim()
        )
    }

    AppTheme {
        BasicDialog(onDismissRequest = { ctl.popBackStack() }) {
            Text("Cambiar nombre a", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = oldName.value,
                onValueChange = { oldName.value = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                maxLines = 1,
                singleLine = true,
                label = {
                    Text("Nuevo nombre")
                }
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                TextButton(onClick = {
                    vm?.updateName(id = noteId, oldName.value.trim())
                    ctl.popBackStack()
                }, enabled = oldName.value.isNotBlank()) {
                    Text("Cambiar")
                }
            }
        }
    }
}