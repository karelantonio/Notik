package cu.karellgz.notik.ui

import android.content.res.Configuration
import android.graphics.drawable.shapes.Shape
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import androidx.lifecycle.LifecycleObserver
import cu.karellgz.notik.viewmodel.NoteVM

@Preview(
    uiMode = Configuration.UI_MODE_NIGHT_YES or Configuration.UI_MODE_TYPE_NORMAL,
    wallpaper = Wallpapers.YELLOW_DOMINATED_EXAMPLE
)
@Composable
fun PreviewDarkNoteScreen() {
    NoteScreen(0)
}

@Composable
fun NoteScreen(noteId: Long, vm: NoteVM? = null) {
    AppTheme {
        Surface {

            val editing = rememberSaveable { mutableStateOf(false) }
            val content = rememberSaveable { mutableStateOf(vm?.noteContent(noteId) ?: "") }

            DisposableEffect(Unit) {
                onDispose {
                    // Save
                    vm?.updateContent(noteId, content.value)
                }
            }

            Scaffold(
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
                bottomBar = {
                    AnimatedVisibility(visible = editing.value) {
                        ElevatedCard(shape = RoundedCornerShape(16.dp, 16.dp, 0.dp, 0.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                if (editing.value) {
                    NoteEdit(content = content.value,
                        modifier = Modifier
                            .padding(it),
                        onTextChanged = {
                            content.value = it
                        }
                    )
                } else {
                    NotePreview(
                        content = content.value,
                        modifier = Modifier
                            .padding(it)
                    )
                }
            }
        }
    }
}

@Composable
fun NoteEdit(content: String, modifier: Modifier = Modifier, onTextChanged: (String) -> Unit) {
    Column(modifier = modifier) {
        TextField(
            value = content,
            textStyle = TextStyle(fontFamily = FontFamily.Monospace),
            shape = RectangleShape,
            onValueChange = onTextChanged,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )
        Column {

        }
    }
}

@Composable
fun NotePreview(content: String, modifier: Modifier = Modifier) {
    Text(text = content, modifier = modifier)
}