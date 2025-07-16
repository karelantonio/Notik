package cu.karellgz.notik.ui.common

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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.ui.AppTheme

@Preview
@Composable
fun PreviewDialogDeleteDir() {
    DialogDeleteDir("Candela", onApproved = {}, onRejected = {})
}

@Composable
fun DialogDeleteDir(
    name: String,
    onApproved: () -> Unit,
    onRejected: () -> Unit,
) {

    AppTheme {
        BasicDialog(onDismissRequest = onRejected) {
            Text(
                "¿Seguro que deseas eliminar: $name?",
                style = MaterialTheme.typography.titleLarge,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                "Se van a eliminar todas las notas dentro de este directorio (recursivamente.) Esta acción no se puede deshacer.",
                style = MaterialTheme.typography.bodyLarge
            )
            Spacer(modifier = Modifier.height(24.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onRejected) {
                    Text("Cancelar")
                }

                Spacer(modifier = Modifier.weight(1f))

                TextButton(onClick = onApproved) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}