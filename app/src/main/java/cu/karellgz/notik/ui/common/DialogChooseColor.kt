package cu.karellgz.notik.ui.common

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.utils.DarkCardColors
import cu.karellgz.notik.utils.LightCardColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DialogChooseColor(default: Long, onAbort: () -> Unit, onSelected: (Long) -> Unit) {
    AppTheme {
        BasicDialog(onDismissRequest = { onAbort() }) {
            Text(text = "Selecciona un color", style = MaterialTheme.typography.titleLarge)

            Spacer(modifier = Modifier.height(16.dp))

            FlowRow {
                for ((idx, color) in (if (isSystemInDarkTheme()) DarkCardColors else LightCardColors).withIndex()) {
                    Surface(
                        color = color, modifier = Modifier
                            .padding(4.dp)
                            .size(24.dp),
                        shape = CircleShape,
                        onClick = {
                            onSelected(idx.toLong())
                        }
                    ) {
                        if (default == idx.toLong()) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Color selected",
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewDialogChooseColor() {
    DialogChooseColor(default = 0, onAbort = { }, onSelected = {})
}