package cu.karellgz.notik.ui.main

import android.app.Activity
import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cu.karellgz.notik.NoteActivity
import cu.karellgz.notik.ui.AppTheme
import cu.karellgz.notik.ui.common.DialogChooseColor
import cu.karellgz.notik.ui.common.DialogDeleteDir
import cu.karellgz.notik.ui.common.DialogDeleteNote
import cu.karellgz.notik.ui.common.DialogRename
import cu.karellgz.notik.utils.LightCardColors
import cu.karellgz.notik.viewmodel.DirItem
import cu.karellgz.notik.viewmodel.MainVM
import org.json.JSONObject
import java.io.IOException
import java.lang.Exception
import java.util.Collections
import java.util.Date

@Composable
fun Main(vm: MainVM = viewModel()) {

    AppTheme {
        Surface {
            val ctl = rememberNavController()
            NavHost(
                navController = ctl,
                startDestination = "directory/0",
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
                    "directory/{dirId}",
                    arguments = listOf(navArgument("dirId") { type = NavType.LongType })
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0

                    val dirname = remember { vm.dirs.name.lookup(dirId) ?: "" }
                    // Using the update idx as the key ensures that whenever a change in the database
                    // occurs (potentially in the Tree table) triggers recomposition
                    val items = remember(key1 = dirId) {
                        // The value is not used             v
                        derivedStateOf { vm.updateIdx.value.let { vm.listDir(dirId) } }
                    }
                    val ctx = LocalContext.current

                    val exportLauncher =
                        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
                            val data = it.data?.data
                            if (it.resultCode == Activity.RESULT_OK && data != null) {
                                val out = ctx.contentResolver.openOutputStream(data!!)

                                try {
                                    out?.apply {
                                        val bytes = vm.exportDir(dirId)
                                        write(bytes)
                                        close()
                                    }
                                    Toast.makeText(
                                        ctx,
                                        "Exportado correctamente",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                } catch (e: IOException) {
                                    Log.e("NOTIK", "Error exportando", e)
                                    Toast.makeText(
                                        ctx,
                                        "Ocurrió un error exportando",
                                        Toast.LENGTH_SHORT
                                    )
                                        .show()
                                }
                            }
                        }

                    val importLauncher =
                        rememberLauncherForActivityResult(contract = ActivityResultContracts.StartActivityForResult()) {
                            val data = it.data?.data
                            if (it.resultCode == Activity.RESULT_OK && data != null) {
                                val inp = ctx.contentResolver.openInputStream(data)
                                try {
                                    inp?.apply {
                                        val data = inp.readBytes()
                                        val obj = JSONObject(data.decodeToString())
                                        vm.importBackup(dirId, obj)
                                        close()
                                    }
                                } catch (err: Exception) {
                                    Log.e("NOTIK", "Error exportando", err)
                                    Toast.makeText(
                                        ctx,
                                        "Error importando las notas",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }

                    val launcher = rememberLauncherForActivityResult(
                        contract = ActivityResultContracts.StartActivityForResult()
                    ) {
                        vm.triggerRevalidation()
                    }

                    DirScreen(
                        dirId = dirId,
                        dir = dirname,
                        items = items,
                        modifier = Modifier.fillMaxSize(),
                        ctl = ctl,
                        vm = vm,
                        onExportDir = {
                            val intent = Intent(Intent.ACTION_CREATE_DOCUMENT)
                            intent.type = "application/json"
                            intent.addCategory(Intent.CATEGORY_OPENABLE)
                            intent.putExtra(Intent.EXTRA_TITLE, "notes.json")

                            exportLauncher.launch(
                                Intent.createChooser(
                                    intent,
                                    "Selecciona donde guardar"
                                )
                            )
                        },
                        onImportDir = {
                            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
                            intent.type = "application/json"
                            intent.addCategory(Intent.CATEGORY_OPENABLE)

                            importLauncher.launch(
                                Intent.createChooser(
                                    intent,
                                    "Selecciona el archivo"
                                )
                            )
                        },
                        onNewNote = {
                            val nId = vm.newNote(
                                name = "Nueva Nota",
                                color = Date().time % LightCardColors.size,
                                parent = dirId
                            )
                            val intent = Intent(ctx, NoteActivity::class.java)
                            intent.putExtra("noteId", nId)
                            launcher.launch(intent)
                        },
                        onNoteClicked = { noteId ->
                            val intent = Intent(ctx, NoteActivity::class.java)
                            intent.putExtra("noteId", noteId)
                            launcher.launch(intent)
                        },
                        onSwapped = { idxA, idxB ->

                            val ditems = items.value

                            // Swap
                            Collections.swap(ditems, idxA, idxB)

                            val itemA = ditems[idxA]
                            val itemB = ditems[idxB]

                            if (itemA is DirItem.Note && itemB is DirItem.Note) {
                                vm.notes.seq.update(itemA.id, itemB.seq)
                                vm.notes.seq.update(itemB.id, itemA.seq)

                                val t = itemA.seq
                                itemA.seq = itemB.seq
                                itemB.seq = t
                            } else if (itemA is DirItem.Dir && itemB is DirItem.Dir) {
                                vm.dirs.seq.update(itemA.id, itemB.seq)
                                vm.dirs.seq.update(itemB.id, itemA.seq)

                                val t = itemA.seq
                                itemA.seq = itemB.seq
                                itemB.seq = t
                            }
                        }
                    )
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

                dialog(
                    "noteoptions/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                ) {
                    val noteId = it.arguments?.getLong("noteId") ?: 0
                    MainNoteOptions(noteId = noteId, vm = vm, ctl = ctl)
                }

                dialog(
                    "diroptions/{dirId}",
                    arguments = listOf(navArgument("dirId") { type = NavType.LongType })
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0
                    MainDirOptions(dirId = dirId, vm = vm, ctl = ctl)
                }

                dialog(
                    "changeNoteColor/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                ) {
                    val noteId = it.arguments?.getLong("noteId") ?: 0
                    val color = remember { vm.notes.color.lookup(noteId) ?: 0 }

                    DialogChooseColor(
                        default = color,
                        onAbort = { ctl.popBackStack() },
                        onSelected = { new ->
                            vm.notes.color.update(noteId, new)
                            ctl.popBackStack()
                        }
                    )
                }

                dialog(
                    "renameNote/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                ) {
                    val noteId = it.arguments?.getLong("noteId") ?: 0
                    val name = remember { mutableStateOf(vm.notes.name.lookup(noteId) ?: "") }

                    DialogRename(
                        name = name.value,
                        onNameValueChanged = { new -> name.value = new },
                        onAccepted = { new ->
                            vm.notes.name.update(noteId, new)
                            ctl.popBackStack()
                        },
                        onAbortRequest = {
                            ctl.popBackStack()
                        }
                    )
                }

                dialog(
                    "deleteNote/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.LongType })
                ) {
                    val noteId = it.arguments?.getLong("noteId") ?: 0
                    val name = remember { vm.notes.name.lookup(noteId) ?: "" }

                    DialogDeleteNote(
                        name = name,
                        onApproved = {
                            vm.notes.remove(noteId)
                            ctl.popBackStack()
                        },
                        onRejected = { ctl.popBackStack() }
                    )
                }

                dialog(
                    "renameDir/{dirId}",
                    arguments = listOf(navArgument("dirId") { type = NavType.LongType })
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0
                    val name = remember { mutableStateOf(vm.dirs.name.lookup(dirId) ?: "") }

                    DialogRename(
                        name = name.value,
                        onNameValueChanged = { name.value = it },
                        onAccepted = {
                            vm.dirs.name.update(dirId, it)
                            ctl.popBackStack()
                        },
                        onAbortRequest = { ctl.popBackStack() })
                }

                dialog(
                    "deleteDir/{dirId}",
                    arguments = listOf(navArgument("dirId") { type = NavType.LongType })
                ) {
                    val dirId = it.arguments?.getLong("dirId") ?: 0
                    val name = remember { vm.dirs.name.lookup(dirId) ?: "" }

                    DialogDeleteDir(
                        name = name,
                        onApproved = {
                            vm.dirs.removeRecursive(dirId)
                            ctl.popBackStack()
                        },
                        onRejected = { ctl.popBackStack() }
                    )
                }
            }
        }
    }
}