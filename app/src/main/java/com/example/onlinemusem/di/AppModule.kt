package com.example.onlinemusem.di

import android.content.Context
import com.example.onlinemusem.data.local.database.MuseumDatabase
import com.example.onlinemusem.data.remote.RetrofitInstance
import com.example.onlinemusem.data.remote.api.MetApi
import com.example.onlinemusem.data.repository.ArtworkRepositoryImpl
import com.example.onlinemusem.domain.repository.ArtworkRepository
import com.example.onlinemusem.domain.usecase.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideMetApi(): MetApi {
        return RetrofitInstance.metApi
    }

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MuseumDatabase {
        return MuseumDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideArtworkRepository(
        metApi: MetApi,
        database: MuseumDatabase
    ): ArtworkRepository {
        return ArtworkRepositoryImpl(
            metApi = metApi,
            artworkDao = database.artworkDao(),
            favoriteDao = database.favoriteDao()
        )
    }

    @Provides
    @Singleton
    fun provideGetArtworksUseCase(repository: ArtworkRepository): GetArtworksUseCase {
        return GetArtworksUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetArtworkDetailsUseCase(repository: ArtworkRepository): GetArtworkDetailsUseCase {
        return GetArtworkDetailsUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideToggleFavoriteUseCase(repository: ArtworkRepository): ToggleFavoriteUseCase {
        return ToggleFavoriteUseCase(repository)
    }

    @Provides
    @Singleton
    fun provideGetFavoritesUseCase(repository: ArtworkRepository): GetFavoritesUseCase {
        return GetFavoritesUseCase(repository)
    }
}