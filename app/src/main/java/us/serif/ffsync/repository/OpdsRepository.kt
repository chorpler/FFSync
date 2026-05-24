package us.serif.ffsync.repository

import us.serif.ffsync.data.DownloadedEpub
import us.serif.ffsync.data.DownloadedEpubDao
import us.serif.ffsync.network.OpdsService

class OpdsRepository(
    private val dao: DownloadedEpubDao,
    private val service: OpdsService
) {
    suspend fun getAllDownloads() = dao.getAll()
    suspend fun insertDownload(epub: DownloadedEpub) = dao.insert(epub)
    suspend fun fetchOpdsFeed(url: String) = service.getFeed(url)
}
