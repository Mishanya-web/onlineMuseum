package com.example.onlinemusem.data.local.dao

import androidx.room.*
import com.example.onlinemusem.data.local.entity.ArtworkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ArtworkDao {
    @Query("SELECT * FROM artworks")
    fun getAllArtworks(): Flow<List<ArtworkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtworks(artworks: List<ArtworkEntity>)

    @Query("SELECT * FROM artworks WHERE objectID = :id")
    suspend fun getArtworkById(id: Int): ArtworkEntity?

    @Query("DELETE FROM artworks")
    suspend fun clearArtworks()

    // Добавляем метод для получения нескольких artworks по ID
    @Query("SELECT * FROM artworks WHERE objectID IN (:ids)")
    suspend fun getArtworksByIds(ids: List<Int>): List<ArtworkEntity>
}