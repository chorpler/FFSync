package us.serif.ffsync.data

import androidx.room.*

@Dao
interface DownloadedEpubDao {
    @Query("SELECT * FROM downloads")
    suspend fun getAll(): List<DownloadedEpub>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(epub: DownloadedEpub)

    @Delete
    suspend fun delete(epub: DownloadedEpub)
}
