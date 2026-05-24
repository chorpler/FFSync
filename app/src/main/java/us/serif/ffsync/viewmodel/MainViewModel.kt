package us.serif.ffsync.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import us.serif.ffsync.data.DownloadedEpub
import us.serif.ffsync.repository.OpdsRepository
import kotlinx.coroutines.launch

class MainViewModel(private val repository: OpdsRepository) : ViewModel() {
    fun loadDownloads(onResult: (List<DownloadedEpub>) -> Unit) {
        viewModelScope.launch {
            onResult(repository.getAllDownloads())
        }
    }
    // Add more functions for updating and downloading as needed
}
