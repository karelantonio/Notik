package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.R
import cu.karellgz.notik.utils.DarkCardColors
import cu.karellgz.notik.utils.LightCardColors
import cu.karellgz.notik.viewmodel.DirItem
import java.text.DateFormat
import java.time.LocalDate
import java.time.ZoneId
import java.util.Collections
import java.util.Date
import kotlin.math.abs

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewNoteChoose() {
    val items = remember {
        mutableStateOf(
            mutableListOf(
                DirItem.Dir("Important", 1, 1),
                DirItem.Dir("My stuff", 2, 2),
                DirItem.Note("My First", 0, 3, Date(), "1no", 4),
                DirItem.Note("NoteScreen", 1, 2, Date(), "do2", 5)
            )
        )
    }
    AppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NoteChoose(
                items = items,
            ) { idxA, idxB ->
                val ref = items.value
                Collections.swap(ref, idxA, idxB)
                items.value = ref
            }
        }
    }
}

@Preview(
    showSystemUi = true, showBackground = false,
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    wallpaper = Wallpapers.GREEN_DOMINATED_EXAMPLE
)
@Composable
fun PreviewDarkNoteChoose() {
    val items = remember {
        mutableStateOf(
            mutableListOf(
                DirItem.Dir("Important", 1, 90),
                DirItem.Dir("My stuff", 2, 1),
                DirItem.Note("My First", 0, 0, Date(), content = "", 32),
                DirItem.Note(
                    "NoteScreen",
                    1,
                    2,
                    Date(),
                    content = "Candela contenido asdasdasd", 12
                )
            )
        )
    }

    AppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NoteChoose(
                items = items,
            ) { idxA, idxB ->
                val ref = items.value
                Collections.swap(ref, idxA, idxB)
                items.value = ref
            }
        }
    }
}

@Composable
fun NoteChoose(
    items: State<List<DirItem>>,
    modifier: Modifier = Modifier,
    onNoteClicked: (Long) -> Unit = {},
    onDirClicked: (Long) -> Unit = {},
    onSwapped: (idxA: Int, idxB: Int) -> Unit // Mandatory handle the case
) {

    val state = remember(key1 = items) { LazyListState() }

    val dragged = remember(key1 = items) { mutableStateOf(-1) }

    val delta = remember(key1 = items) { mutableStateOf(0f) }

    ReorderableLazyColumn(
        list = items,
        stateList = state,
        delta = delta,
        draggedItem = dragged,
        modifier = modifier,
        onMoveTo = { idxA, idxB, itemA, itemB ->
            println("onMoveTo: $idxA $idxB $itemA $itemB")

            if (abs(idxA - idxB) > 1) {
                return@ReorderableLazyColumn false
            }
            if (itemA is DirItem.Dir && itemB is DirItem.Dir) {
                onSwapped(idxA, idxB)
                return@ReorderableLazyColumn true
            } else if (itemA is DirItem.Note && itemB is DirItem.Note) {
                onSwapped(idxA, idxB)
                return@ReorderableLazyColumn true
            }
            return@ReorderableLazyColumn false
        }
    ) { item, mod ->
        when (item) {
            is DirItem.Note -> {
                FileItem(
                    title = item.name,
                    color = item.color,
                    content = item.content,
                    upd = item.updDate,
                    onClick = { onNoteClicked(item.id) },
                    modifier = mod.fillMaxWidth()
                )
            }

            is DirItem.Dir -> {
                DirItem(
                    title = item.name,
                    onClick = { onDirClicked(item.id) },
                    modifier = mod.fillMaxWidth()
                )
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun FileItemPreview() {
    AppTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            FileItem(
                title = "Waos",
                content = "I would like to interject for a second",
                color = 0,
                upd = Date(),
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            FileItem(
                title = "XD",
                color = 1,
                content = "What youre referring to as Linus, is in fact, GNU/Linux\nor as i have recenlty started calling it: GNU+Linux",
                upd = Date(),
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            FileItem(
                title = "Naranja",
                content = "",
                color = 2,
                upd = Date(),
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FileItem(
    title: String,
    content: String,
    upd: Date,
    color: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(modifier = modifier.padding(16.dp, 16.dp, 16.dp, 0.dp), onClick = onClick) {
        Surface(
            shadowElevation = 8.dp,
            color = if (isSystemInDarkTheme()) DarkCardColors[color.toInt()] else LightCardColors[color.toInt()]
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.Top,
                horizontalAlignment = Alignment.Start
            ) {

                if (title.isNotEmpty()) {
                    Text(
                        title,
                        style = MaterialTheme.typography.titleLarge,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        color = Color.Black,
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (content.isNotEmpty()) {
                    Text(
                        content,
                        style = MaterialTheme.typography.bodyMedium,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2,
                        color = Color.Black
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                val inst = upd.toInstant()
                val local = inst.atZone(ZoneId.systemDefault())

                Text(
                    text = "${local.dayOfMonth}/${local.monthValue}/${local.year}",
                    style = MaterialTheme.typography.labelSmall,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    color = Color.Black,
                )
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun DirItemPreview() {
    AppTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            DirItem(title = "Waos", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
            DirItem(title = "XD", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
            DirItem(title = "Naranja", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun DirItem(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(modifier = modifier, onClick = onClick, shape = RectangleShape) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.folder_outline),
                contentDescription = "Dir icon",
                modifier = Modifier
                    .size(24.dp)
            )
            Text(
                title,
                modifier = Modifier.padding(8.dp, 0.dp, 0.dp, 0.dp),
                style = MaterialTheme.typography.titleMedium,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}