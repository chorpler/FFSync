package us.serif.ffsync.data

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun get(context: Context): AppDatabase {
        return INSTANCE ?: synchronized(this) {
            INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "ffsync-db")
                // change this for real migrations:
                .fallbackToDestructiveMigration()
                .build().also { INSTANCE = it }
        }
    }
}