package cu.karellgz.notik.ui.common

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
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.ui.AppTheme


@Preview
@Composable
fun PreviewDialogRename() {
    val name = remember { mutableStateOf("Candela") }
    DialogRename(
        name.value,
        onNameValueChanged = { name.value = it },
        onAccepted = {},
        onAbortRequest = {})
}

@Composable
fun DialogRename(
    name: String,
    onNameValueChanged: (String) -> Unit,
    onAccepted: (String) -> Unit,
    onAbortRequest: () -> Unit
) {

    AppTheme {
        BasicDialog(onDismissRequest = onAbortRequest) {
            Text("Cambiar nombre a", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = name,
                onValueChange = onNameValueChanged,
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
                    onAccepted(name.trim())
                }, enabled = name.isNotBlank()) {
                    Text("Cambiar")
                }
            }
        }
    }
}