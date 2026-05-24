package us.serif.ffsync.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "downloads")
data class DownloadedEpub(
    @PrimaryKey val url: String,
    val localPath: String,
    val lastModified: String?
)
