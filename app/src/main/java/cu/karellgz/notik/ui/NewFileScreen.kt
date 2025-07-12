package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.expandIn
import androidx.compose.animation.shrinkOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.utils.DarkCardColors
import cu.karellgz.notik.utils.LightCardColors
import cu.karellgz.notik.viewmodel.MainVM
import java.util.Date

@Composable
fun NewFileScreen(
    parent: Long,
    modifier: Modifier = Modifier,
    ctl: NavHostController = rememberNavController(),
    vm: MainVM? = null
) {
    AppTheme {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Dialog(onDismissRequest = { ctl.popBackStack() }) {
                ElevatedCard {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = "Dale un nombre",
                            style = MaterialTheme.typography.titleLarge
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(text = "NOTA: A pesar de que puedes crear varias notas con el mismo nombre, luego puede resultarte confuso.")

                        Spacer(modifier = Modifier.height(16.dp))

                        val text = rememberSaveable { mutableStateOf("") }

                        OutlinedTextField(
                            value = text.value,
                            onValueChange = { text.value = it },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            label = {
                                Text(text = "Nombre")
                            }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text("Tambien selecciona un color")

                        Spacer(modifier = Modifier.height(16.dp))

                        val color =
                            rememberSaveable { mutableStateOf(Date().time % LightCardColors.size) }

                        ColorChooser(sel = color.value) { color.value = it }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(onClick = {
                                if (vm != null) {
                                    // Create the dir and navigate there
                                    // TODO
                                }
                            }, enabled = text.value.trim().isNotEmpty()) {
                                Text(text = "Crear")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
fun PreviewNewFileScreen() {
    NewFileScreen(0)
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL)
@Composable
fun PreviewDarkNewFileScreen() {
    NewFileScreen(0)
}


@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ColorChooser(sel: Long, onColorSelected: (Long) -> Unit) {
    FlowRow {
        for (itm in (if (isSystemInDarkTheme()) DarkCardColors else LightCardColors).iterator()
            .withIndex()) {
            Surface(
                modifier = Modifier
                    .padding(4.dp)
                    .size(36.dp),
                color = itm.value,
                shape = CircleShape,
                onClick = { onColorSelected(itm.index.toLong()) }) {

                AnimatedVisibility(
                    visible = itm.index.toLong() == sel,
                    enter = expandIn(),
                    exit = shrinkOut()
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Selected item"
                        )
                    }
                }

            }
        }
    }
}
