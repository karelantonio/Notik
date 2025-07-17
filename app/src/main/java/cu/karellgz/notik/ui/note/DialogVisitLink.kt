package cu.karellgz.notik.ui.note

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.BasicDialog

@Composable
fun DialogVisitLink(url: String, onAccepted: ()->Unit = {}, onDismissRequest: ()->Unit) {
    AppTheme {
        BasicDialog(onDismissRequest = onDismissRequest) {
            Text(text = "¿Deseas visitar el enlace?", style = MaterialTheme.typography.titleLarge)
            
            Spacer(modifier = Modifier.height(16.dp))

            Text(text = url, color = Color.Cyan)

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onAccepted) {
                    Icon(painter = painterResource(id = R.drawable.export), contentDescription = "Open external app")

                    Spacer(modifier = Modifier.width(4.dp))

                    Text(text = "Visitar")
                }
            }

        }
    }
}