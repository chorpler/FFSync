package us.serif.ffsync.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [DownloadedEpub::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun downloadedEpubDao(): DownloadedEpubDao
}
