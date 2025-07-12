package cu.karellgz.notik.ui

import android.content.Intent
import android.content.res.Configuration
import android.widget.Toast
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollable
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
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.material3.PlainTooltipBox
import androidx.compose.material3.PlainTooltipState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.rememberNavController
import cu.karellgz.notik.NoteActivity
import cu.karellgz.notik.R
import cu.karellgz.notik.utils.LightCardColors
import cu.karellgz.notik.viewmodel.DirItem
import cu.karellgz.notik.viewmodel.MainVM
import java.util.Date

@Composable
fun DirScreen(
    dir: String,
    dirId: Long,
    items: List<DirItem>,
    modifier: Modifier = Modifier,
    ctl: NavHostController = rememberNavController(),
    vm: MainVM? = null,
    onNewFile: () -> Unit,
) {
    val ctx = LocalContext.current

    AppTheme {
        Scaffold(floatingActionButton = {
            FloatingActionButton(onClick = {
                onNewFile()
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
                modifier = Modifier.fillMaxWidth()
            )
        }, modifier = modifier) {
            DirScreenContent(
                items, modifier = Modifier
                    .fillMaxSize()
                    .padding(it),
                onDirClicked = { dirClicked ->
                    ctl.navigate("directory/$dirClicked")
                },
                onFileClicked = { noteId ->

                    val intent = Intent(ctx, NoteActivity::class.java)
                    intent.putExtra("noteId", noteId)
                    ctx.startActivity(intent)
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
    onNavigateBack: () -> Unit,
    onNewDir: () -> Unit
) {
    val dropdownExpanded = remember { mutableStateOf(false) }

    CenterAlignedTopAppBar(title = { Text(text = "Notas") }, navigationIcon = {
        if (!isRoot) {
            IconButton(onClick = onNavigateBack) {
                Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Volver")
            }
        }
    }, modifier = modifier, actions = {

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

        }
    })
}

@Composable
fun DirScreenContent(
    items: List<DirItem>,
    modifier: Modifier = Modifier,
    onFileClicked: (Long) -> Unit = {},
    onDirClicked: (Long) -> Unit = {},
) {

    val scroll = rememberScrollState()

    if (items.isEmpty()) {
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
        Box(modifier = modifier) {
            NoteChoose(
                items = items,
                modifier = Modifier
                    .fillMaxSize()
                    .scrollable(state = scroll, Orientation.Vertical),
                onFileClicked = onFileClicked,
                onDirClicked = onDirClicked,
            )
        }
    }
}

@Preview
@Composable
fun EmptyMainDir() {
    DirScreen(dir = "/", dirId = 0, items = emptyList()) {}
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_UNDEFINED)
@Composable
fun EmptyDarkMainDir() {
    DirScreen(dir = "/", dirId = 0, items = emptyList()) {}
}

@Preview
@Composable
fun OnlyOnePreview() {
    DirScreen(dir = "/", dirId = 0, items = listOf(DirItem.Dir(name = "candela", id = 1))) {}
}

@Preview
@Composable
fun ManyPreview() {
    DirScreen(
        dir = "/", dirId = 0, items = listOf(
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(
                name = "yijau",
                id = 1,
                color = 0,
                updDate = Date(),
                content = "example candela",
            ),
            DirItem.Note(
                name = "yijau segudna patre",
                id = 1,
                color = 3,
                updDate = Date(),
                content = ""
            ),
        )
    ) {}
}

@Preview
@Composable
fun TooManyPreview() {
    DirScreen(
        dir = "/", dirId = 0, items = listOf(
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
            DirItem.Dir(name = "candela", id = 1),
            DirItem.Dir(name = "waos", id = 1),
            DirItem.Dir(name = "elDiavlo", id = 1),
            DirItem.Note(name = "yijau", id = 1, color = 0, updDate = Date(), content = "ejemplo"),
        )
    ) {}
}