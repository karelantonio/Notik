package cu.karellgz.notik.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Card
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableFloatState
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import kotlin.math.abs


data class ReorderableLazyColumnState(
    val stateList: LazyListState,
    val draggedItem: MutableIntState,
    val delta: MutableFloatState,
    val totalDelta: MutableFloatState
)

@Composable
fun rememberReorderableLazyColumnState(key: Any = Unit): ReorderableLazyColumnState {
    return remember {
        ReorderableLazyColumnState(
            stateList = LazyListState(),
            draggedItem = mutableIntStateOf(-1),
            delta = mutableFloatStateOf(0f),
            totalDelta = mutableFloatStateOf(0f)
        )
    }
}

@Composable
fun <T> ReorderableLazyColumn(
    list: State<List<T>>,
    modifier: Modifier = Modifier,
    state: ReorderableLazyColumnState = rememberReorderableLazyColumnState(),
    onMoveTo: (Int, Int, T, T) -> Boolean,
    content: @Composable (T, Modifier) -> Unit
) {

    // Source: artemsi93@medium.com
    LazyColumn(modifier = modifier.pointerInput(key1 = list) {
        detectDragGesturesAfterLongPress(onDragStart = { offset ->
            val idx = state.stateList.layoutInfo.visibleItemsInfo.asIterable()
                .firstOrNull { item -> offset.y.toInt() in item.offset..(item.offset + item.size) }?.index
            if (idx == null) {
                // No item?
                return@detectDragGesturesAfterLongPress
            }
            state.draggedItem.intValue = idx
        }, onDragEnd = {
            // Done

            //if (state.totalDelta.floatValue < 5) {
            //    val idx = state.draggedItem.intValue
            //    onLongClick(idx, list.value[idx])
            //}

            state.draggedItem.intValue = -1
            state.delta.floatValue = 0f
            state.totalDelta.floatValue = 0f
        }, onDrag = { pInput, amt ->
            pInput.consume()
            state.delta.floatValue += amt.y
            state.totalDelta.floatValue += abs(amt.y)

            if (state.draggedItem.intValue < 0) return@detectDragGesturesAfterLongPress

            val focusedItem =
                state.stateList.layoutInfo.visibleItemsInfo.firstOrNull { it.index == state.draggedItem.intValue }
                    ?: return@detectDragGesturesAfterLongPress
            val mid = focusedItem.offset + state.delta.floatValue + focusedItem.size / 2

            for (other in state.stateList.layoutInfo.visibleItemsInfo) {
                // Emulate items swapped
                if (mid.toInt() in other.offset..(other.offset + other.size)) {
                    if (other.index == state.draggedItem.intValue) {
                        break
                    }

                    val D = focusedItem.offset + state.delta.floatValue
                    // Check is left or right
                    if (focusedItem.offset <= other.offset) {
                        // Focused element is left
                        val rbound = other.offset + other.size - focusedItem.size

                        if (mid > rbound) {
                            if (onMoveTo(
                                    state.draggedItem.intValue,
                                    other.index,
                                    list.value[state.draggedItem.intValue],
                                    list.value[other.index]
                                )
                            ) {
                                state.delta.floatValue =
                                    D - other.offset - other.size + focusedItem.size
                                state.draggedItem.intValue = other.index
                            }
                            return@detectDragGesturesAfterLongPress
                        }
                    } else {
                        // Right
                        val lbound = other.offset + focusedItem.size

                        if (mid < lbound) {
                            if (onMoveTo(
                                    state.draggedItem.intValue,
                                    other.index,
                                    list.value[state.draggedItem.intValue],
                                    list.value[other.index]
                                )
                            ) {
                                state.delta.floatValue = D - other.offset
                                state.draggedItem.intValue = other.index
                            }
                            return@detectDragGesturesAfterLongPress
                        }
                    }
                }
            }

        }, onDragCancel = {
            state.draggedItem.intValue = -1
            state.delta.floatValue = 0f
            state.totalDelta.floatValue = 0f
        })
    }, state = state.stateList) {
        itemsIndexed(list.value, key = { idx, value ->
            when (value) {
                is DirItem.Note -> value.id * 2
                is DirItem.Dir -> value.id * 2 + 1
                else -> 0
            }
        }) { idx, item ->

            val mod = if (idx == state.draggedItem.intValue) {
                Modifier
                    .zIndex(1f)
                    .graphicsLayer(translationY = state.delta.floatValue)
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