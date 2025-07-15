package cu.karellgz.notik.viewmodel

import androidx.lifecycle.ViewModel
import cu.karellgz.notik.db.TreeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PickFolderVM @Inject constructor(val dirs: TreeRepository) : ViewModel() {
}