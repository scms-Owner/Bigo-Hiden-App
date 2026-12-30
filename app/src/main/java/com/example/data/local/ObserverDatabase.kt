package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [SearchHistoryEntity::class, FavoriteRoomEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class ObserverDatabase : RoomDatabase() {
    abstract fun observerDao(): ObserverDao

    companion object {
        @Volatile
        private var INSTANCE: ObserverDatabase? = null

        fun getInstance(context: Context): ObserverDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ObserverDatabase::class.java,
                    "sohan_bigo_observer.db",
                ).build().also { INSTANCE = it }
            }
        }
    }
}
