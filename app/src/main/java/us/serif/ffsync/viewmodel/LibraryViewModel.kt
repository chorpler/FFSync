// app/src/main/java/us/serif/ffsync/viewmodel/LibraryViewModel.kt
package us.serif.ffsync.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import us.serif.ffsync.data.DatabaseProvider
import us.serif.ffsync.data.DownloadedEpub
import kotlinx.coroutines.launch

class LibraryViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = DatabaseProvider.get(application).downloadedEpubDao()

    private val _downloads = MutableLiveData<List<DownloadedEpub>>(emptyList())
    val downloads: LiveData<List<DownloadedEpub>> = _downloads

    fun refresh() {
        viewModelScope.launch {
            try {
                val list = dao.getAll()
                _downloads.postValue(list)
            } catch (t: Throwable) {
                _downloads.postValue(emptyList())
            }
        }
    }
}