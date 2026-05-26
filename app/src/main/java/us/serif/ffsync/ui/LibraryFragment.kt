// app/src/main/java/us/serif/ffsync/ui/LibraryFragment.kt
package us.serif.ffsync.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.work.*
import us.serif.ffsync.R
import us.serif.ffsync.viewmodel.LibraryViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import android.widget.ImageButton
import android.widget.Spinner
import us.serif.ffsync.work.DownloadEpubWorker
import java.util.concurrent.TimeUnit

class LibraryFragment : Fragment() {

    private val vm: LibraryViewModel by viewModels()
    private lateinit var adapter: DownloadAdapter
    private var isGrid = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_library, container, false)

        val recycler = v.findViewById<RecyclerView>(R.id.recyclerView)
        adapter = DownloadAdapter { item ->
            // open with external viewer or show details; for now just a stub
            // you might use FileProvider to share local file
        }
        recycler.adapter = adapter
        recycler.layoutManager = LinearLayoutManager(requireContext())

        val fab = v.findViewById<FloatingActionButton>(R.id.fab)
        val toggleBtn = v.findViewById<ImageButton>(R.id.toggleLayoutBtn)
        val sortSpinner = v.findViewById<Spinner>(R.id.sortSpinner)

        // Optional: spinner setup (replace array with your resources)
        ArrayAdapter.createFromResource(requireContext(), R.array.sort_options, android.R.layout.simple_spinner_item)
            .also { it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); sortSpinner.adapter = it }

        toggleBtn.setOnClickListener {
            isGrid = !isGrid
            recycler.layoutManager = if (isGrid) GridLayoutManager(requireContext(), 2) else LinearLayoutManager(requireContext())
        }

        fab.setOnClickListener { showAddUrlDialog() }

        // Observe DB list
        vm.downloads.observe(viewLifecycleOwner, Observer { list ->
            adapter.submitList(list)
        })

        // Refresh once
        vm.refresh()

        return v
    }

    private fun showAddUrlDialog() {
        val edit = EditText(requireContext())
        edit.hint = "https://.../book.epub"
        AlertDialog.Builder(requireContext())
            .setTitle("Download EPUB")
            .setView(edit)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Download") { _, _ ->
                val url = edit.text.toString().trim()
                if (url.isNotEmpty()) enqueueDownload(url)
            }
            .show()
    }

    private fun enqueueDownload(url: String) {
        // Build input with no stored ETag/Last-Modified for new downloads
        val input = DownloadEpubWorker.buildInput(url, etag = null, lastModified = null)

        // optional constraints
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = OneTimeWorkRequestBuilder<DownloadEpubWorker>()
            .setConstraints(constraints)
            .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST) // try to run sooner if supported
            .setInputData(input)
            .build()

        WorkManager.getInstance(requireContext()).enqueueUniqueWork(
            "download_${url.hashCode()}",
            ExistingWorkPolicy.KEEP,
            request
        )

        // Observe progress & completion for this request
        WorkManager.getInstance(requireContext()).getWorkInfoByIdLiveData(request.id)
            .observe(viewLifecycleOwner) { info ->
                if (info == null) return@observe
                when (info.state) {
                    WorkInfo.State.RUNNING -> {
                        val bytes = info.progress.getLong(DownloadEpubWorker.PROGRESS_BYTES_WRITTEN, 0L)
                        val total = info.progress.getLong(DownloadEpubWorker.PROGRESS_TOTAL_BYTES, -1L)
                        adapter.updateProgress(url, bytes, total)
                    }
                    WorkInfo.State.SUCCEEDED -> {
                        // refresh DB so new file appears
                        vm.refresh()
                    }
                    WorkInfo.State.FAILED -> {
                        // optionally show an error
                    }
                    else -> {}
                }
            }
    }
}