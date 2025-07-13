package cu.karellgz.notik.ui

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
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

            val editing = rememberSaveable { mutableStateOf(true) }
            val content = rememberSaveable { mutableStateOf(vm?.noteContent(noteId) ?: "") }

            DisposableEffect(Unit) {
                onDispose {
                    // Save
                    vm?.updateContent(noteId, content.value)
                }
            }

            Scaffold(
                floatingActionButton = {

                    Column {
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

                        AnimatedVisibility(visible = editing.value) {
                            Spacer(modifier = Modifier.height(72.dp))
                        }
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
                                .fillMaxSize()
                                .padding(0.dp, 0.dp, 0.dp, 72.dp),
                            onTextChanged = {
                                content.value = it
                            }
                        )
                    } else {
                        NotePreview(
                            content = content.value,
                            modifier = Modifier
                                .fillMaxSize()
                        )
                    }


                    AnimatedVisibility(visible = editing.value) {
                        Surface(
                            modifier = Modifier.height(72.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(24.dp, 24.dp, 0.dp, 0.dp),
                            shadowElevation = 8.dp
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp)
                            ) {
                                Text("Candela")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteEdit(content: String, modifier: Modifier = Modifier, onTextChanged: (String) -> Unit) {
    Box(modifier = modifier, contentAlignment = Alignment.BottomCenter) {
        BasicTextField(
            value = content,
            textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                color = if (isSystemInDarkTheme()) Color.White else Color.Black
            ),
            cursorBrush = SolidColor(if (isSystemInDarkTheme()) Color.White else Color.Black),
            onValueChange = onTextChanged,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
fun NotePreview(content: String, modifier: Modifier = Modifier) {
    Text(text = content, modifier = modifier)
}
