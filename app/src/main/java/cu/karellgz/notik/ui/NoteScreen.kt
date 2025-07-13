package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.R
import cu.karellgz.notik.db.NoteEntry
import cu.karellgz.notik.viewmodel.NoteVM
import java.util.Date

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    wallpaper = Wallpapers.YELLOW_DOMINATED_EXAMPLE
)
@Composable
fun PreviewDarkNoteScreen() {
    NoteScreen(0) {}
}

@Composable
fun NoteScreen(noteId: Long, vm: NoteVM? = null, onExit: () -> Unit) {
    AppTheme {
        Surface {
            val ctl = rememberNavController()
            NavHost(navController = ctl, startDestination = "main") {

                composable("main") {
                    MainNoteScreen(vm = vm, noteId = noteId, ctl = ctl, onExit = onExit)
                }

                dialog("rename") {
                    RenameNote(noteId, ctl = ctl, vm = vm)
                }

                dialog("delete") {
                    DeleteNote(noteId, ctl, vm, onExit)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNoteScreen(noteId: Long, vm: NoteVM? = null, ctl: NavHostController, onExit: () -> Unit) {
    val editing = rememberSaveable { mutableStateOf(false) }
    val content = rememberSaveable { mutableStateOf(vm?.noteContent(noteId) ?: "") }

    DisposableEffect(Unit) {
        onDispose {
            // Save
            vm?.updateContent(noteId, content.value)
        }
    }

    val noteTitle = remember(vm?.updateIdx?.value ?: 0) { vm?.noteName(noteId) ?: "" }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(title = {
                Text(
                    text = noteTitle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.clickable(enabled = true) {
                        ctl.navigate("rename")
                    })
            }, navigationIcon = {
                IconButton(onClick = {
                    // Save and exit
                    onExit()
                }) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Navigate back"
                    )
                }
            }, actions = {
                val dropDownVis = remember { mutableStateOf(false) }

                IconButton(onClick = { dropDownVis.value = !dropDownVis.value }) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "More options")
                }

                DropdownMenu(
                    expanded = dropDownVis.value,
                    onDismissRequest = { dropDownVis.value = false }) {

                    DropdownMenuItem(leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete"
                        )
                    }, text = { Text(text = "Eliminar") }, onClick = {
                        dropDownVis.value = false
                        ctl.navigate("delete")
                    })

                    DropdownMenuItem(leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.pencil),
                            contentDescription = "Rename"
                        )
                    }, text = { Text(text = "Renombrar") }, onClick = {
                        dropDownVis.value = false
                        ctl.navigate("rename")
                    })
                }
            })
        },
        floatingActionButton = {

            FloatingActionButton(onClick = {
                if (editing.value) {
                    vm?.updateContent(noteId, content.value)
                    editing.value = false
                } else {
                    editing.value = true
                }
            }) {
                Icon(
                    imageVector = if (editing.value) Icons.Default.Done else Icons.Default.Edit,
                    contentDescription = if (editing.value) "Done" else "Edit"
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Box(modifier = Modifier.padding(it), contentAlignment = Alignment.BottomCenter) {
            if (editing.value) {
                NoteEdit(content = content.value,
                    modifier = Modifier
                        .fillMaxSize(),
                    onTextChanged = {
                        content.value = it
                    }
                )
            } else {
                NotePreview(
                    noteId = noteId,
                    vm = vm,
                    modifier = Modifier
                        .fillMaxSize()
                )
            }
        }
    }
}

@Composable
fun NoteEdit(content: String, modifier: Modifier = Modifier, onTextChanged: (String) -> Unit) {
    BasicTextField(
        value = content,
        textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            color = if (isSystemInDarkTheme()) Color.White else Color.Black
        ),
        cursorBrush = SolidColor(if (isSystemInDarkTheme()) Color.White else Color.Black),
        onValueChange = onTextChanged,
        modifier = modifier.padding(16.dp)
    )
}

@Composable
fun NotePreview(noteId: Long, modifier: Modifier = Modifier, vm: NoteVM? = null) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {

        val darkMode = isSystemInDarkTheme()
        val webViewState = remember {
            derivedStateOf {
                vm?.convertToHtml(noteId, dark = darkMode) ?: ""
            }
        }

        WebView(content = webViewState, modifier = Modifier.fillMaxSize())
    }
}

@Preview
@Composable
fun DeleteNote(
    noteId: Long = 0,
    ctl: NavHostController = rememberNavController(),
    vm: NoteVM? = null,
    onExit: () -> Unit = {}
) {
    AppTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Dialog(onDismissRequest = { ctl.popBackStack() }) {
                ElevatedCard {
                    Column(modifier = Modifier.padding(24.dp)) {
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
        }
    }
}


@Preview
@Composable
fun PreviewRenameNote() {
    RenameNote(noteId = 0)
}

@Composable
fun RenameNote(noteId: Long, vm: NoteVM? = null, ctl: NavHostController = rememberNavController()) {
    val oldName = rememberSaveable(vm?.updateIdx?.value ?: 0) {
        mutableStateOf(
            vm?.noteName(noteId) ?: "".trim()
        )
    }

    AppTheme {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Dialog(onDismissRequest = { ctl.popBackStack() }) {
                ElevatedCard {
                    Column(modifier = Modifier.padding(24.dp)) {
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
        }
    }
}