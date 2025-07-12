package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.R
import cu.karellgz.notik.viewmodel.DirItem

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun PreviewNoteChoose() {
    AppTheme {
        Surface {
            NoteChoose(
                items = listOf(
                    DirItem.Dir("Important", 1),
                    DirItem.Dir("My stuff", 2),
                    DirItem.Note("My First", 0),
                    DirItem.Note("NoteScreen", 0)
                ),
            )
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
    AppTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            NoteChoose(
                items = listOf(
                    DirItem.Dir("Important", 1),
                    DirItem.Dir("My stuff", 2),
                    DirItem.Note("My First", 0),
                    DirItem.Note("NoteScreen", 1)
                ),
            )
        }
    }
}

@Composable
fun NoteChoose(
    items: List<DirItem>,
    modifier: Modifier = Modifier,
    onFileClicked: (Long) -> Unit = {},
    onDirClicked: (Long) -> Unit = {}
) {

    LazyColumn(
        modifier = modifier
    ) {
        items(items) { item ->
            when (item) {
                is DirItem.Note -> {
                    FileItem(
                        title = item.name,
                        onClick = { onFileClicked(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                is DirItem.Dir -> {
                    DirItem(
                        title = item.name,
                        onClick = { onDirClicked(item.id) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Preview(showSystemUi = true, showBackground = true)
@Composable
fun FileItemPreview() {
    AppTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            FileItem(title = "Waos", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
            FileItem(title = "XD", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
            FileItem(title = "Naranja", onClick = { /*TODO*/ }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun FileItem(title: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TextButton(modifier = modifier, onClick = onClick, shape = RectangleShape) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.note_outline),
                contentDescription = "NoteScreen icon",
                modifier = Modifier
                    .size(16.dp)
            )
            Text(
                title,
                modifier = Modifier.padding(8.dp, 0.dp, 0.dp, 0.dp),
                style = MaterialTheme.typography.titleMedium
            )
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
            modifier = Modifier.fillMaxWidth().padding(8.dp),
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