package cu.karellgz.notik.ui.pickdir

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cu.karellgz.notik.PickDirectoryActivity
import cu.karellgz.notik.R
import cu.karellgz.notik.db.DirEntry
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.main.DirItem
import cu.karellgz.notik.viewmodel.PickFolderVM
import java.util.Date

@Composable
fun PickDir(
    forbid: Long = -1,
    ctl: NavHostController = rememberNavController(),
    vm: PickFolderVM = viewModel(),
    onSelectedDir: (Long) -> Unit
) {

    AppTheme {
        Surface {
            NavHost(navController = ctl, startDestination = "dir/0",
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(400)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = tween(400)
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(400)
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = tween(400)
                    )
                }) {

                composable(
                    "dir/{dirId}",
                    arguments = listOf(navArgument("dirId", { type = NavType.LongType }))
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0
                    val childs =
                        remember(key1 = dirId) { mutableStateOf(vm.dirs.listWithParent(dirId)) }

                    DirSelect(dirId = dirId, forbid = forbid, items = childs, ctl = ctl, onSelect = onSelectedDir)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DirSelect(
    dirId: Long,
    forbid: Long,
    items: State<List<DirEntry>>,
    ctl: NavHostController,
    onSelect: (Long) -> Unit
) {
    Scaffold(topBar = {
        CenterAlignedTopAppBar(
            navigationIcon = {
                if (dirId != 0L) {
                    IconButton(onClick = { ctl.popBackStack() }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            },
            title = { Text(text = "Selecciona un directorio") }
        )
    },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { onSelect(dirId) }) {
                Icon(
                    painter = painterResource(id = R.drawable.check_outline),
                    contentDescription = "Select directory"
                )

                Spacer(modifier = Modifier.width(4.dp))

                Text("Seleccionar")
            }
        }
    ) {

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(it)
        ) {
            items(items = items.value) { item ->
                DirItem(id = item.id, enabled = item.id != forbid, title = item.name, onClick = {
                    ctl.navigate("dir/${item.id}")
                }, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}

@Preview
@Composable
fun PreviewDirSelect() {
    DirSelect(
        dirId = 0,
        forbid = 0,
        items = remember { mutableStateOf(listOf(DirEntry(0, 0, "directorio1", Date(), Date(), 0))) },
        ctl = rememberNavController()
    ) {

    }
}