package com.example.onlinemusem.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import android.content.Context
import com.example.onlinemusem.data.local.entity.ArtworkEntity
import com.example.onlinemusem.data.local.entity.FavoriteEntity
import com.example.onlinemusem.data.local.dao.ArtworkDao
import com.example.onlinemusem.data.local.dao.FavoriteDao

@Database(
    entities = [ArtworkEntity::class, FavoriteEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MuseumDatabase : RoomDatabase() {
    abstract fun artworkDao(): ArtworkDao
    abstract fun favoriteDao(): FavoriteDao

    companion object {
        @Volatile
        private var INSTANCE: MuseumDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(database: SupportSQLiteDatabase) {
                database.execSQL("ALTER TABLE artworks ADD COLUMN isOnView INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): MuseumDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MuseumDatabase::class.java,
                    "museum_database"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}