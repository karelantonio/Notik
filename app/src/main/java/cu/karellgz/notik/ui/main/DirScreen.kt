package cu.karellgz.notik.ui.main

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.viewmodel.DirItem
import cu.karellgz.notik.viewmodel.MainVM
import java.util.Collections
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirScreen(
    dir: String,
    dirId: Long,
    items: State<List<DirItem>>,
    modifier: Modifier = Modifier,
    ctl: NavHostController = rememberNavController(),
    vm: MainVM? = null,
    onImportDir: () -> Unit = {},
    onExportDir: () -> Unit = {},
    onNewNote: () -> Unit = {},
    onNoteClicked: (Long) -> Unit = {},
    onSwapped: (idxA: Int, idxB: Int) -> Unit
) {
    val scrollBehaviour = TopAppBarDefaults.pinnedScrollBehavior()

    AppTheme {
        Scaffold(floatingActionButton = {
            FloatingActionButton(onClick = {
                onNewNote()
            }) {
                Icon(
                    painter = painterResource(id = R.drawable.note_plus_outline),
                    contentDescription = "Add note"
                )
            }
        }, topBar = {
            DirScreenBar(
                isRoot = ctl.previousBackStackEntry == null,
                onNavigateBack = { ctl.popBackStack() },
                onNewDir = { ctl.navigate("newdir/$dirId") },
                modifier = Modifier.fillMaxWidth(),
                scrollBehaviour = scrollBehaviour,
                onExportDir = onExportDir,
                onImportDir = onImportDir
            )
        }, modifier = modifier) {
            DirScreenContent(
                items,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .nestedScroll(connection = scrollBehaviour.nestedScrollConnection),
                onDirClicked = { dirClicked ->
                    ctl.navigate("directory/$dirClicked")
                },
                onNoteClicked = onNoteClicked,
                onSwapped = onSwapped,
                onNoteLongClicked = { item ->
                    ctl.navigate("noteoptions/${item}")
                },
                onDirLongClicked = { item ->
                    ctl.navigate("diroptions/${item}")
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirScreenBar(
    modifier: Modifier = Modifier,
    isRoot: Boolean = false,
    showElevation: Boolean = false,
    scrollBehaviour: TopAppBarScrollBehavior? = null,
    onNavigateBack: () -> Unit,
    onNewDir: () -> Unit,
    onExportDir: () -> Unit,
    onImportDir: () -> Unit,
) {
    val dropdownExpanded = remember { mutableStateOf(false) }

    Surface(modifier = modifier.shadow(if (showElevation) 4.dp else 0.dp)) {
        CenterAlignedTopAppBar(
            title = { Text(text = "Notas") },
            scrollBehavior = scrollBehaviour,
            navigationIcon = {
                if (!isRoot) {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            }, modifier = Modifier.fillMaxWidth(), actions = {

                IconButton(
                    onClick = { dropdownExpanded.value = true }
                ) {
                    Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Mas opciones")
                }


                DropdownMenu(
                    expanded = dropdownExpanded.value,
                    onDismissRequest = { dropdownExpanded.value = false }) {

                    DropdownMenuItem(text = {
                        Text(text = "Nuevo directorio")
                    }, leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.folder_plus_outline),
                            contentDescription = "Nuevo directorio"
                        )
                    }, onClick = {
                        dropdownExpanded.value = false
                        onNewDir()
                    })


                    DropdownMenuItem(text = {
                        Text(text = "Exportar directorio")
                    }, leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.file_export_outline),
                            contentDescription = "Exportar directorio"
                        )
                    }, onClick = {
                        dropdownExpanded.value = false
                        onExportDir()
                    })



                    DropdownMenuItem(text = {
                        Text(text = "Importar directorio")
                    }, leadingIcon = {
                        Icon(
                            painter = painterResource(id = R.drawable.file_import_outline),
                            contentDescription = "Importar directorio"
                        )
                    }, onClick = {
                        dropdownExpanded.value = false
                        onImportDir()
                    })

                }
            })
    }
}

@Composable
fun DirScreenContent(
    items: State<List<DirItem>>,
    modifier: Modifier = Modifier,
    onNoteClicked: (Long) -> Unit = {},
    onDirClicked: (Long) -> Unit = {},
    onNoteLongClicked: (Long) -> Unit = { },
    onDirLongClicked: (Long) -> Unit = { },
    onSwapped: (idxA: Int, idxB: Int) -> Unit,
) {

    if (items.value.isEmpty()) {
        Column(modifier = modifier) {

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f), contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay notas aquí.",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )

            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Image(
                    painter = painterResource(id = R.drawable.handdrawn_arrow),
                    contentDescription = "Hand-drawn arrow pointing to a button",
                    modifier = Modifier
                        .height(200.dp)
                        .offset(0.dp, 48.dp)
                        .padding(24.dp, 0.dp, 100.dp, 0.dp),
                    colorFilter = ColorFilter.tint(if (isSystemInDarkTheme()) Color.DarkGray else Color.LightGray)
                )
            }
        }
    } else {
        NoteChoose(
            items = items,
            modifier = modifier
                .fillMaxSize(),
            onNoteClicked = onNoteClicked,
            onDirClicked = onDirClicked,
            onSwapped = onSwapped,
            onDirLongClick = onDirLongClicked,
            onNoteLongClick = onNoteLongClicked,
        )
    }
}

@Preview
@Composable
fun EmptyMainDir() {
    DirScreen(dir = "/", dirId = 0, items = remember { mutableStateOf(emptyList()) }) { _, _ -> }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_UNDEFINED)
@Composable
fun EmptyDarkMainDir() {
    DirScreen(dir = "/", dirId = 0, items = remember { mutableStateOf(emptyList()) }) { _, _ -> }
}

@Preview
@Composable
fun OnlyOnePreview() {
    DirScreen(
        dir = "/",
        dirId = 0,
        items = remember { mutableStateOf(listOf(DirItem.Dir(name = "candela", id = 1, seq = 0))) }
    ) { _, _ -> }
}

@Preview
@Composable
fun ManyPreview() {

    val items = remember {
        mutableStateOf(
            mutableListOf(
                DirItem.Dir(name = "candela", id = 1, seq = 0),
                DirItem.Dir(name = "waos", id = 1, seq = 1),
                DirItem.Dir(name = "elDiavlo", id = 1, seq = 1),
                DirItem.Note(
                    name = "yijau",
                    id = 1,
                    color = 0,
                    updDate = Date(),
                    content = "example candela",
                    seq = 3
                ),
                DirItem.Note(
                    name = "yijau segudna patre",
                    id = 1,
                    color = 3,
                    updDate = Date(),
                    content = "",
                    seq = 4
                ),
            )
        )
    }

    DirScreen(
        dir = "/", dirId = 0, items = items
    ) { idxA, idxB ->
        val ref = items.value
        Collections.swap(ref, idxA, idxB)
        items.value = ref
    }
}