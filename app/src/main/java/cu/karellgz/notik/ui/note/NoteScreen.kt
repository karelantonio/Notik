package cu.karellgz.notik.ui.note

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.DialogChooseColor
import cu.karellgz.notik.ui.common.DialogDeleteNote
import cu.karellgz.notik.ui.common.DialogRename
import cu.karellgz.notik.ui.common.WebView
import cu.karellgz.notik.viewmodel.NoteVM
import java.io.File
import java.net.URL
import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Date

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    wallpaper = Wallpapers.YELLOW_DOMINATED_EXAMPLE
)
@Composable
fun PreviewDarkNoteScreen() {
    NoteScreen(0, onExit = {}, editingWhenOpened = true)
}

@Composable
fun NoteScreen(
    noteId: Long,
    vm: NoteVM? = null,
    editingWhenOpened: Boolean = false,
    onExit: () -> Unit
) {
    
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) { }
    
    AppTheme {
        Surface {
            val ctl = rememberNavController()
            NavHost(navController = ctl, startDestination = "main") {

                composable("main") {
                    MainNoteScreen(
                        vm = vm,
                        noteId = noteId,
                        ctl = ctl,
                        onExit = onExit,
                        editingWhenOpened = editingWhenOpened
                    )
                }

                dialog("rename") {
                    val name =
                        rememberSaveable { mutableStateOf(vm?.notes?.name?.lookup(noteId) ?: "") }
                    DialogRename(
                        name = name.value,
                        onNameValueChanged = { name.value = it },
                        onAccepted = {
                            vm?.notes?.name?.update(noteId, it)
                            ctl.popBackStack()
                        },
                        onAbortRequest = {
                            ctl.popBackStack()
                        })
                }

                dialog("delete") {
                    val name = remember { vm?.notes?.name?.lookup(noteId) ?: "" }
                    DialogDeleteNote(
                        name = name,
                        onApproved = {
                            vm?.notes?.remove(noteId)
                            onExit()
                        },
                        onRejected = {
                            ctl.popBackStack()
                        }
                    )
                }

                dialog("changeColor") {
                    val color = remember { vm?.notes?.color?.lookup(noteId) ?: 0 }
                    DialogChooseColor(
                        default = color,
                        onAbort = { ctl.popBackStack() },
                        onSelected = {
                            vm?.notes?.color?.update(noteId, it)
                            ctl.popBackStack()
                        }
                    )
                }

                dialog(
                    "link/{link}",
                    arguments = listOf(navArgument("link") { type = NavType.StringType })
                ) {
                    val link = URLDecoder.decode(it.arguments?.getString("link") ?: "", "utf-8")?:""

                    DialogVisitLink(
                        url = link,
                        onAccepted = {
                            val uri: Uri? = Uri.parse(link)
                            uri?.let { nnuri ->
                                val intent = Intent(Intent.ACTION_VIEW)
                                intent.data = nnuri
                                try {
                                    launcher.launch(intent)
                                } catch (e: Exception) {
                                    Log.e("NOTIK", "Error launching link: $link", e)
                                }
                            }
                            ctl.popBackStack()
                        },
                        onDismissRequest = { ctl.popBackStack() })
                }
            }
        }
    }
}

@Composable
fun MainNoteScreen(
    noteId: Long,
    vm: NoteVM? = null,
    ctl: NavHostController,
    editingWhenOpened: Boolean = false,
    onExit: () -> Unit
) {
    val content = rememberSaveable { mutableStateOf(vm?.notes?.content?.lookup(noteId) ?: "") }
    val editing = rememberSaveable { mutableStateOf(editingWhenOpened || content.value.isEmpty()) }
    val shareImageClicked = remember { mutableStateOf(false) }
    val launcher =
        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
            // Nothing
        }

    DisposableEffect(Unit) {
        onDispose {
            // Save
            vm?.apply {
                notes.content.update(noteId, content.value)
                notes.modifyDate.update(noteId, Date())
            }
        }
    }

    val noteTitle = remember(vm?.updateIdx?.value ?: 0) { vm?.notes?.name?.lookup(noteId) ?: "" }

    Scaffold(
        topBar = {
            MainNoteScreenTopBar(
                noteTitle = noteTitle,
                editing = editing.value,
                ctl = ctl,
                onExit = onExit,
                onShareImageClicked = { shareImageClicked.value = true },
                onShareClicked = {
                    val intent = Intent(Intent.ACTION_SEND)
                    intent.type = "text/markdown"
                    intent.putExtra(Intent.EXTRA_TEXT, content.value)
                    launcher.launch(Intent.createChooser(intent, "Selecciona a quien enviar"))
                }
            )
        },
        floatingActionButton = {

            FloatingActionButton(onClick = {
                if (editing.value) {
                    vm?.apply {
                        notes.content.update(noteId, content.value)
                        notes.modifyDate.update(noteId, Date())
                    }

                    editing.value = false
                } else {
                    editing.value = true
                }
            }) {
                Icon(
                    painter = painterResource(id = if (editing.value) R.drawable.check_outline else R.drawable.pencil_outline),
                    contentDescription = if (editing.value) "Done" else "Edit"
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .imePadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(it),
            contentAlignment = Alignment.TopCenter,
        ) {

            if (editing.value) {
                NoteEdit(content = content.value,
                    modifier = Modifier
                        .fillMaxSize(),
                    onTextChanged = {
                        content.value = it
                    }
                )
            } else {
                val ctx = LocalContext.current
                val scroll = rememberScrollState()

                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (isSystemInDarkTheme()) Color.Black else Color.White
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(scroll)
                    ) {
                        NotePreview(
                            noteId = noteId,
                            vm = vm,
                            save = shareImageClicked.value,
                            modifier = Modifier
                                .fillMaxWidth(),
                            onSaved = { path ->
                                shareImageClicked.value = false

                                val uri = FileProvider.getUriForFile(
                                    ctx,
                                    "${ctx.packageName}.fileprovider",
                                    File(path)
                                )
                                val intent = Intent(Intent.ACTION_SEND)
                                intent.type = "image/png"
                                intent.putExtra(Intent.EXTRA_STREAM, uri)
                                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                launcher.launch(
                                    Intent.createChooser(
                                        intent,
                                        "Elige a quien enviar"
                                    )
                                )
                            },
                            onLinkClicked = { url ->
                                val encoded = URLEncoder.encode(url.toString(), "utf-8")
                                ctl.navigate("link/$encoded")
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNoteScreenTopBar(
    noteTitle: String,
    editing: Boolean,
    ctl: NavHostController,
    onShareImageClicked: () -> Unit,
    onShareClicked: () -> Unit,
    onExit: () -> Unit
) {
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
                    painter = painterResource(id = R.drawable.image_outline),
                    contentDescription = "Share image"
                )
            }, text = { Text(text = "Compartir como imagen") }, onClick = {
                dropDownVis.value = false
                onShareImageClicked()
            }, enabled = !editing)


            DropdownMenuItem(leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.share_outline),
                    contentDescription = "Share"
                )
            }, text = { Text(text = "Compartir") }, onClick = {
                dropDownVis.value = false
                onShareClicked()
            }, enabled = !editing)


            DropdownMenuItem(leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.palette_outline),
                    contentDescription = "Change color"
                )
            }, text = { Text(text = "Cambiar color") }, onClick = {
                dropDownVis.value = false
                ctl.navigate("changeColor")
            })

            DropdownMenuItem(leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.pencil_outline),
                    contentDescription = "Rename"
                )
            }, text = { Text(text = "Renombrar") }, onClick = {
                dropDownVis.value = false
                ctl.navigate("rename")
            })

            DropdownMenuItem(leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.delete_outline),
                    contentDescription = "Delete"
                )
            }, text = { Text(text = "Eliminar") }, onClick = {
                dropDownVis.value = false
                ctl.navigate("delete")
            })
        }
    })
}

@Composable
fun NoteEdit(content: String, modifier: Modifier = Modifier, onTextChanged: (String) -> Unit) {

    val focus = remember { FocusRequester() }

    LaunchedEffect(key1 = Unit) {
        focus.requestFocus()
    }

    BasicTextField(
        value = content,
        textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            color = if (isSystemInDarkTheme()) Color.White else Color.Black
        ),
        cursorBrush = SolidColor(if (isSystemInDarkTheme()) Color.White else Color.Black),
        onValueChange = onTextChanged,
        modifier = modifier
            .padding(16.dp)
            .focusRequester(focus)
    )
}

@Composable
fun NotePreview(
    noteId: Long,
    modifier: Modifier = Modifier,
    save: Boolean = false,
    vm: NoteVM? = null,
    onSaved: (String) -> Unit,
    onLinkClicked: (Uri) -> Unit,
) {
    val darkMode = isSystemInDarkTheme()
    val webViewState = remember {
        derivedStateOf {
            vm?.convertToHtml(noteId, dark = darkMode) ?: ""
        }
    }

    WebView(
        content = webViewState,
        save = save,
        modifier = modifier,
        onSaved = onSaved,
        onInterceptLink = {
            it.url?.let { url ->
                onLinkClicked(url)
            }
            return@WebView true
        }
    )
}