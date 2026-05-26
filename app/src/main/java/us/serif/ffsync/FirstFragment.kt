package us.serif.ffsync

import android.os.Bundle
import android.util.Log
import com.google.android.material.snackbar.Snackbar
import androidx.fragment.app.Fragment
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import androidx.work.OneTimeWorkRequest
import androidx.work.WorkInfo
import us.serif.ffsync.databinding.FragmentFirstBinding
import us.serif.ffsync.work.DownloadEpubWorker

/**
 * A simple [Fragment] subclass as the default destination in the navigation.
 */
class FirstFragment : Fragment() {

    private var _binding: FragmentFirstBinding? = null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = FragmentFirstBinding.inflate(inflater, container, false)
//        _binding?.fabDownload?.setOnClickListener { view ->
//            enqueueDownloadWorker()
//            Snackbar.make(view, "Downloading queued", Snackbar.LENGTH_LONG)
//                .setAction("Action", null)
//                .setAnchorView(R.id.fab).show()
//        }
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonFirst.setOnClickListener {
            findNavController().navigate(R.id.action_FirstFragment_to_SecondFragment)
        }
        binding.fabDownload.setOnClickListener { view ->
            Log.i("FirstFragment", "FAB clicked, enqueueing download worker")
            val request = enqueueDownloadWorker()
            WorkManager.getInstance(requireContext()).getWorkInfoByIdLiveData(request.id)
                .observe(viewLifecycleOwner) { workInfo ->
                    if (workInfo == null) return@observe
                    when (workInfo.state) {
                        WorkInfo.State.RUNNING -> {
                            val bytes = workInfo.progress.getLong(DownloadEpubWorker.PROGRESS_BYTES_WRITTEN, 0L)
                            val total = workInfo.progress.getLong(DownloadEpubWorker.PROGRESS_TOTAL_BYTES, -1L)
                            // update progress bar
                            Log.i("FirstFragment", "Download progress: $bytes / $total")
                        }
                        WorkInfo.State.SUCCEEDED -> {
                            // download finished successfully
                            Log.i("FirstFragment", "Download succeeded :)")
                            Snackbar.make(view, "Downloading succeeded", Snackbar.LENGTH_LONG)
                                .setAction("Action", null)
                                .setAnchorView(R.id.fab_download).show()

                        }
                        WorkInfo.State.FAILED -> {
                            // error
                            Log.i("FirstFragment", "Download failed :(")
                            Snackbar.make(view, "Downloading failed", Snackbar.LENGTH_LONG)
                                .setAction("Action", null)
                                .setAnchorView(R.id.fab_download).show()
                        }
                        else -> { /* ENQUEUED, BLOCKED, CANCELLED */ }
                    }
                }
            Snackbar.make(view, "Downloading queued", Snackbar.LENGTH_LONG)
                .setAction("Action", null)
                .setAnchorView(R.id.fab_download).show()
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    fun enqueueDownloadWorker(): OneTimeWorkRequest {
        Log.i("FirstFragment", "Enqueueing download worker")
        // prepare input
//        val url = "http://localhost:18087/get/EPUB/7972/Neo"
//        val url = "http://10.0.0.184:18087/get/EPUB/7972/Neo"
        val url = "http://10.0.0.184:8000/in_pale_blood_anthology.epub"
        val input = DownloadEpubWorker.buildInput(url, etag = null, lastModified = null)
        val request = OneTimeWorkRequestBuilder<DownloadEpubWorker>()
            .setInputData(input)
            .build()

        WorkManager.getInstance(requireContext()).enqueue(request)

        return request

//        WorkManager.getInstance(requireContext()).getWorkInfoByIdLiveData(request.id)
//            .observe(viewLifecycleOwner) { workInfo ->
//                if (workInfo == null) return@observe
//                when (workInfo.state) {
//                    WorkInfo.State.RUNNING -> {
//                        val bytes = workInfo.progress.getLong(DownloadEpubWorker.PROGRESS_BYTES_WRITTEN, 0L)
//                        val total = workInfo.progress.getLong(DownloadEpubWorker.PROGRESS_TOTAL_BYTES, -1L)
//                        // update progress bar
//                    }
//                    WorkInfo.State.SUCCEEDED -> {
//                        // download finished successfully
//
//                        Snackbar.make(view, "Downloading queued", Snackbar.LENGTH_LONG)
//                            .setAction("Action", null)
//                            .setAnchorView(R.id.fab).show()
//
//                    }
//                    WorkInfo.State.FAILED -> {
//                        // error
//                    }
//                    else -> { /* ENQUEUED, BLOCKED, CANCELLED */ }
//                }
//            }

//        val downloadWorkRequest = OneTimeWorkRequestBuilder<DownloadEpubWorker>().build()
//        WorkManager.getInstance(requireContext()).enqueueUniqueWork(
//            "download_work",
//            ExistingWorkPolicy.KEEP,
//            downloadWorkRequest
//        )
    }

}