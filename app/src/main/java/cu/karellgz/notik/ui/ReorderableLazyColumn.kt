package cu.karellgz.notik.ui

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import cu.karellgz.notik.viewmodel.DirItem
import java.util.Collections

@Composable
fun <T> ReorderableLazyColumn(
    list: State<List<T>>,
    modifier: Modifier = Modifier,
    stateList: LazyListState = rememberLazyListState(),
    draggedItem: MutableState<Int> = remember { mutableStateOf(-1) },
    delta: MutableState<Float> = remember { mutableStateOf(0f) },
    onMoveTo: (Int, Int, T, T) -> Boolean,
    content: @Composable (T, Modifier) -> Unit
) {

    // Source: artemsi93@medium.com
    LazyColumn(modifier = modifier.pointerInput(key1 = list) {
        detectDragGesturesAfterLongPress(onDragStart = { offset ->
            val idx = stateList.layoutInfo.visibleItemsInfo.asIterable()
                .firstOrNull { item -> offset.y.toInt() in item.offset..(item.offset + item.size) }?.index
            if (idx == null) {
                // No item?
                return@detectDragGesturesAfterLongPress
            }
            draggedItem.value = idx
        }, onDragEnd = {
            // Done
            draggedItem.value = -1
            delta.value = 0f
        }, onDrag = { pInput, amt ->
            pInput.consume()
            delta.value += amt.y

            if (draggedItem.value < 0) return@detectDragGesturesAfterLongPress

            val focusedItem = stateList.layoutInfo.visibleItemsInfo.firstOrNull { it.index == draggedItem.value }
                ?: return@detectDragGesturesAfterLongPress
            val mid = focusedItem.offset + delta.value + focusedItem.size / 2

            for (other in stateList.layoutInfo.visibleItemsInfo) {
                // Emulate items swapped
                if (mid.toInt() in other.offset..(other.offset + other.size)) {
                    if (other.index == draggedItem.value) {
                        break
                    }

                    val D = focusedItem.offset + delta.value
                    // Check is left or right
                    if (focusedItem.offset <= other.offset) {
                        // Focused element is left
                        val rbound = other.offset + other.size - focusedItem.size

                        if (mid > rbound) {
                            if (onMoveTo(
                                    draggedItem.value,
                                    other.index,
                                    list.value[draggedItem.value],
                                    list.value[other.index]
                                )
                            ) {
                                delta.value = D - other.offset - other.size + focusedItem.size
                                draggedItem.value = other.index
                            }
                            return@detectDragGesturesAfterLongPress
                        }
                    } else {
                        // Right
                        val lbound = other.offset + focusedItem.size

                        if (mid < lbound) {
                            if (onMoveTo(
                                    draggedItem.value,
                                    other.index,
                                    list.value[draggedItem.value],
                                    list.value[other.index]
                                )
                            ) {
                                delta.value = D - other.offset
                                draggedItem.value = other.index
                            }
                            return@detectDragGesturesAfterLongPress
                        }
                    }
                }
            }

        }, onDragCancel = {
            draggedItem.value = -1
            delta.value = 0f
        })
    }, state = stateList) {
        itemsIndexed(list.value, key = { idx, value ->
            when (value) {
                is DirItem.Note -> value.id * 2
                is DirItem.Dir -> value.id * 2 + 1
                else -> 0
            }
        }) { idx, item ->

            val mod = if (idx == draggedItem.value) {
                Modifier
                    .zIndex(1f)
                    .graphicsLayer(translationY = delta.value)
            } else {
                Modifier
            }

            content(item, mod)
        }
    }
}

@Preview
@Composable
fun PreviewReorderableLazyColumn() {

    val list = remember { mutableStateOf(mutableListOf(1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12, 13)) }

    ReorderableLazyColumn(list = list, onMoveTo = { from, to, _, _ ->
        //Collections.swap(list, from, to)
        false
    }) { it, mod ->
        ElevatedCard(modifier = mod) {
            Text("Pos $it", modifier = Modifier.padding(24.dp))
        }
    }
}