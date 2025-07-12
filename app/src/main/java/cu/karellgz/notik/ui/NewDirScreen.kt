package cu.karellgz.notik.ui

import android.widget.Space
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import cu.karellgz.notik.viewmodel.MainVM

@Composable
fun NewDirScreen(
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

                        Text(text = "NOTA: A pesar de que puedes crear varios directorios con el mismo nombre, luego puede resultarte confuso.")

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

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.End,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(onClick = {
                                if (vm != null) {
                                    // Create the dir and navigate there
                                    val newId = vm.newDir(text.value.trim(), parent)
                                    ctl.popBackStack()
                                    ctl.navigate("directory/$newId")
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
fun PreviewNewDirScreen() {
    NewDirScreen(parent = 0, modifier = Modifier.fillMaxSize())
}