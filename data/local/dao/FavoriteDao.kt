package com.example.onlinemusem.data.local.dao

import androidx.room.*
import com.example.onlinemusem.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites")
    fun getFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToFavorites(favorite: FavoriteEntity)

    @Delete
    suspend fun removeFromFavorites(favorite: FavoriteEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE artworkId = :artworkId)")
    suspend fun isFavorite(artworkId: Int): Boolean

    @Query("DELETE FROM favorites")
    suspend fun clearFavorites()
}