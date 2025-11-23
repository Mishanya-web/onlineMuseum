package com.example.onlinemusem.data.mapper

import com.example.onlinemusem.data.remote.dto.ArtworkDto
import com.example.onlinemusem.data.local.entity.ArtworkEntity
import com.example.onlinemusem.domain.model.Artwork

object ArtworkMapper {

    fun dtoToEntity(dto: ArtworkDto): ArtworkEntity {
        return ArtworkEntity(
            objectID = dto.objectID,
            title = dto.title,
            artistDisplayName = dto.artistDisplayName,
            department = dto.department,
            objectDate = dto.objectDate,
            medium = dto.medium,
            isHighlight = dto.isHighlight,
            primaryImage = dto.primaryImage,
            objectURL = dto.objectURL,
            isPublicDomain = dto.isPublicDomain,
            isOnView = dto.isOnView
        )
    }

    fun entityToDomain(entity: ArtworkEntity): Artwork {
        return Artwork(
            id = entity.objectID,
            title = entity.title,
            artist = entity.artistDisplayName,
            department = entity.department,
            date = entity.objectDate,
            medium = entity.medium,
            isHighlight = entity.isHighlight,
            imageUrl = entity.primaryImage,
            objectUrl = entity.objectURL,
            isPublicDomain = entity.isPublicDomain,
            isOnView = entity.isOnView
        )
    }

    fun dtoToDomain(dto: ArtworkDto): Artwork {
        return Artwork(
            id = dto.objectID,
            title = dto.title,
            artist = dto.artistDisplayName,
            department = dto.department,
            date = dto.objectDate,
            medium = dto.medium,
            isHighlight = dto.isHighlight,
            imageUrl = dto.primaryImage,
            objectUrl = dto.objectURL,
            isPublicDomain = dto.isPublicDomain,
            isOnView = dto.isOnView
        )
    }
}