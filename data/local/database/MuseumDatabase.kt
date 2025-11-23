package com.example.onlinemusem.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import android.content.Context
import com.example.onlinemusem.data.local.entity.ArtworkEntity
import com.example.onlinemusem.data.local.entity.FavoriteEntity
import com.example.onlinemusem.data.local.dao.ArtworkDao
import com.example.onlinemusem.data.local.dao.FavoriteDao

@Database(
    entities = [ArtworkEntity::class, FavoriteEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MuseumDatabase : RoomDatabase() {
    abstract fun artworkDao(): ArtworkDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: MuseumDatabase? = null

        fun getInstance(context: Context): MuseumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MuseumDatabase::class.java,
                    "museum_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}