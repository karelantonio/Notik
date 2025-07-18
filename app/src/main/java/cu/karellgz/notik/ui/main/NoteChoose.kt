package cu.karellgz.notik.ui.main

import android.content.res.Configuration
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.Wallpapers
import androidx.compose.ui.unit.dp
import cu.karellgz.notik.R
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.ReorderableLazyColumn
import cu.karellgz.notik.ui.common.rememberReorderableLazyColumnState
import cu.karellgz.notik.utils.DarkCardColors
import cu.karellgz.notik.utils.LightCardColors
import cu.karellgz.notik.viewmodel.DirItem
import cu.karellgz.notik.viewmodel.MainVM
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Collections
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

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
    onNoteLongClick: (Long) -> Unit = {},
    onDirLongClick: (Long) -> Unit = {},
    onSwapped: (idxA: Int, idxB: Int) -> Unit // Mandatory handle the case
) {

    ReorderableLazyColumn(
        list = items,
        state = rememberReorderableLazyColumnState(key = items.value),
        modifier = modifier,
        onMoveTo = { idxA, idxB, itemA, itemB ->
            //println("onMoveTo: $idxA $idxB $itemA $itemB")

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
                    id = item.id,
                    title = item.name,
                    color = item.color,
                    content = item.content,
                    upd = item.updDate,
                    onClick = { onNoteClicked(it) },
                    modifier = mod.fillMaxWidth(),
                    onLongClick = {
                        onNoteLongClick(it)
                    }
                )
            }

            is DirItem.Dir -> {
                DirItem(
                    id = item.id,
                    title = item.name,
                    onClick = { onDirClicked(it) },
                    modifier = mod.fillMaxWidth(),
                    onLongClick = {
                        onDirLongClick(it)
                    }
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
                id = 0,
                title = "Waos",
                content = "I would like to interject for a second",
                color = 0,
                upd = Date(),
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            FileItem(
                id = 1,
                title = "XD",
                color = 1,
                content = "What youre referring to as Linus, is in fact, GNU/Linux\nor as i have recenlty started calling it: GNU+Linux",
                upd = Date(),
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            FileItem(
                id = 2,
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun FileItem(
    id: Long,
    title: String,
    content: String,
    upd: Date,
    color: Long,
    onLongClick: (Long) -> Unit = {},
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {

    val interactionSource = remember(key1 = id) {
        MutableInteractionSource()
    }
    val isLongPressTriggered = remember(key1 = id) { mutableStateOf(false) }
    val isPressed = remember(key1 = id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = id) {
        interactionSource.interactions.collect {
            when (it) {
                is PressInteraction.Press -> {
                    isLongPressTriggered.value = false
                    isPressed.value = true
                    scope.launch {
                        delay(800)
                        if (isPressed.value) {
                            // On Long Clicked
                            onLongClick(id)
                            isLongPressTriggered.value = true
                        }
                    }
                }

                is PressInteraction.Cancel, is PressInteraction.Release -> isPressed.value = false
            }
        }
    }

    val scale = animateFloatAsState(
        targetValue = if (isPressed.value) 0.95f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "scaleTheCard"
    )

    Card(
        modifier = modifier
            .padding(16.dp, 16.dp, 16.dp, 0.dp)
            .scale(scale.value)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    if (isLongPressTriggered.value) {
                        isLongPressTriggered.value = false
                    } else {
                        onClick(id)
                    }
                }
            ),
    ) {
        Surface(
            shadowElevation = 8.dp,
            color = if (isSystemInDarkTheme()) DarkCardColors[color.toInt()] else LightCardColors[color.toInt()],
            modifier = Modifier.fillMaxWidth(),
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


                val dt = remember(key1 = id) {

                    val cal = Calendar.getInstance()
                    cal.time = upd
                    val day = cal.get(Calendar.DAY_OF_MONTH)
                    val month = cal.get(Calendar.MONTH) + 1
                    val year = cal.get(Calendar.YEAR)

                    val min = cal.get(Calendar.MINUTE)
                    val minF = java.lang.String.format(Locale.ENGLISH, "%02d", min)
                    val hour = (cal.get(Calendar.HOUR) + 11) % 12 + 1

                    val amPm = if (cal.get(Calendar.AM_PM) == 0) "AM" else "PM"

                    return@remember "$hour:$minF $amPm de $day/$month/$year"
                }

                Text(
                    text = dt,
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
            DirItem(
                id = 0,
                title = "Waos",
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            DirItem(
                id = 1,
                title = "XD",
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
            DirItem(
                id = 2,
                title = "Naranja",
                onClick = { /*TODO*/ },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun DirItem(
    id: Long,
    title: String,
    enabled: Boolean = true,
    onClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (Long) -> Unit = {}
) {

    val interactionSource = remember(key1 = id) {
        MutableInteractionSource()
    }
    val isLongPressTriggered = remember(key1 = id) { mutableStateOf(false) }
    val isPressed = remember(key1 = id) {
        mutableStateOf(false)
    }
    val scope = rememberCoroutineScope()

    LaunchedEffect(key1 = id) {
        interactionSource.interactions.collect {
            when (it) {
                is PressInteraction.Press -> {
                    isLongPressTriggered.value = false
                    isPressed.value = true
                    scope.launch {
                        delay(800)
                        if (isPressed.value) {
                            onLongClick(id)
                            isLongPressTriggered.value = true
                        }
                    }
                }

                is PressInteraction.Release, is PressInteraction.Cancel -> {
                    isPressed.value = false
                }
            }
        }
    }

    TextButton(
        modifier = modifier,
        interactionSource = interactionSource,
        onClick = {
            if (isLongPressTriggered.value) {
                isLongPressTriggered.value = false
            } else {
                onClick(id)
            }
        }, shape = RectangleShape,
        enabled = enabled,
    ) {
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