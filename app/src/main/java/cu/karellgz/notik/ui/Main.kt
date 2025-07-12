package cu.karellgz.notik.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.activity
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cu.karellgz.notik.NoteActivity
import cu.karellgz.notik.viewmodel.MainVM

@Composable
fun Main(vm: MainVM = viewModel()) {
    AppTheme {
        Surface {
            val ctl = rememberNavController()
            NavHost(navController = ctl, startDestination = "directory/0") {

                composable(
                    "directory/{dirId}",
                    arguments = listOf(navArgument("dirId") { type = NavType.LongType })
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0

                    val dirname = remember { vm.dirname(dirId) ?: "" }
                    val items = remember { vm.listDir(dirId) }
                    DirScreen(
                        dirId = dirId,
                        dir = dirname,
                        items = items,
                        modifier = Modifier.fillMaxSize(),
                        ctl = ctl,
                    )
                }

                activity("") {
                    
                }

                dialog("firstTime") {

                }

                dialog(
                    "newdir/{parent}",
                    arguments = listOf(navArgument("parent") { type = NavType.LongType })
                ) {
                    val parent = it.arguments?.getLong("parent") ?: 0
                    NewDirScreen(parent, ctl = ctl, modifier = Modifier.fillMaxSize(), vm = vm)
                }
            }
        }
    }
}