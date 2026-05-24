package us.serif.ffsync.work

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import androidx.core.app.NotificationCompat
import androidx.work.*
import androidx.work.workDataOf
import androidx.room.Room
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import us.serif.ffsync.R
import us.serif.ffsync.data.AppDatabase
import us.serif.ffsync.data.DownloadedEpub
import java.io.File
import java.io.IOException
import java.io.InputStream

class DownloadEpubWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    companion object {
        const val KEY_URL = "url"                    // required: remote content URL (use the direct EPUB link)
        const val KEY_IF_NONE_MATCH = "if_none_match" // optional: etag to send
        const val KEY_IF_MODIFIED_SINCE = "if_modified_since" // optional

        const val PROGRESS_BYTES_WRITTEN = "bytes_written"
        const val PROGRESS_TOTAL_BYTES = "total_bytes"

        const val CHANNEL_ID = "download_channel"
        const val NOTIFICATION_ID = 1001

        // helper to build input data
        fun buildInput(url: String, etag: String? = null, lastModified: String? = null) =
            workDataOf(
                KEY_URL to url,
                KEY_IF_NONE_MATCH to (etag ?: ""),
                KEY_IF_MODIFIED_SINCE to (lastModified ?: "")
            )
    }

    private val okClient = OkHttpClient()

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val url = inputData.getString(KEY_URL) ?: return@withContext Result.failure()
        val ifNoneMatch = inputData.getString(KEY_IF_NONE_MATCH).takeIf { it?.isNotEmpty() == true }
        val ifModifiedSince = inputData.getString(KEY_IF_MODIFIED_SINCE).takeIf { it?.isNotEmpty() == true }

        // Create foreground notification for long-running transfers
        setForegroundAsync(createForegroundInfo("Downloading…"))

        // Prepare destination file: use app-specific external downloads
        val destDir = applicationContext.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: applicationContext.filesDir
        val filename = sanitizeFileName(Uri.parse(url).lastPathSegment ?: "downloaded.epub")
        val destFile = File(destDir, filename)

        // Build request, include conditional headers if provided
        val requestBuilder = Request.Builder().url(url)
        if (ifNoneMatch != null) requestBuilder.header("If-None-Match", ifNoneMatch)
        if (ifModifiedSince != null) requestBuilder.header("If-Modified-Since", ifModifiedSince)
        val request = requestBuilder.build()

        try {
            okClient.newCall(request).execute().use { resp ->
                // If server responds 304 Not Modified, nothing to do
                if (resp.code == 304) {
                    // Optionally update DB timestamp of lastCheckedAt later
                    return@withContext Result.success()
                }

                if (!resp.isSuccessful) {
                    // Retry for transient server errors (5xx), fail for 4xx except 429 maybe
                    return@withContext when {
                        resp.code in 500..599 -> Result.retry()
                        else -> Result.failure()
                    }
                }

                val body = resp.body ?: return@withContext Result.failure()
                val contentLength = body.contentLength().takeIf { it > 0 } ?: -1L

                // stream to file
                destFile.outputStream().use { out ->
                    val input: InputStream = body.byteStream()
                    val buffer = ByteArray(8 * 1024)
                    var read: Int
                    var total = 0L
                    while (input.read(buffer).also { read = it } != -1) {
                        out.write(buffer, 0, read)
                        total += read
                        // report progress
                        setProgressAsync(workDataOf(PROGRESS_BYTES_WRITTEN to total, PROGRESS_TOTAL_BYTES to contentLength))
                    }
                    out.flush()
                }

                // Save metadata to DB
                val lastModifiedHeader = resp.header("Last-Modified")
                val etagHeader = resp.header("ETag")

                // create or update the DownloadedEpub record.
                val db = getDatabase()
                val dao = db.downloadedEpubDao()
                val record = DownloadedEpub(
                    url = url,
                    localPath = destFile.absolutePath,
                    lastModified = lastModifiedHeader ?: etagHeader
                )
                dao.insert(record)

                return@withContext Result.success()
            }
        } catch (ioe: IOException) {
            // network interrupted; ask WorkManager to retry
            return@withContext Result.retry()
        } catch (t: Throwable) {
            return@withContext Result.failure()
        }
    }

    // Create simple foreground notification + channel
    private fun createForegroundInfo(contentText: String): ForegroundInfo {
        val channelId = CHANNEL_ID
        val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val chan = NotificationChannel(channelId, "Downloads", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(chan)
        }
        val notification: Notification = NotificationCompat.Builder(applicationContext, channelId)
            .setContentTitle(applicationContext.getString(R.string.app_name))
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_download) // add a small icon resource or use existing one
            .setOngoing(true)
            .build()
        return ForegroundInfo(NOTIFICATION_ID, notification)
    }

    private fun sanitizeFileName(name: String): String {
        return name.replace(Regex("[\\\\/:*?\"<>|]"), "_")
    }

    // Simple database getter; uses the AppDatabase in your project. See DatabaseProvider snippet if you prefer.
    private fun getDatabase(): AppDatabase {
        // IMPORTANT: Provide a singleton DB in your app; this example creates one if necessary.
        return Room.databaseBuilder(applicationContext, AppDatabase::class.java, "ffsync-db")
            // You probably want to provide proper migrations. For quick testing you can use:
            .fallbackToDestructiveMigration()
            .build()
    }
}