package com.soundsnap.domain.usecase

import com.soundsnap.domain.repository.FavoriteRepository
import javax.inject.Inject

class RemoveFavoriteUseCase @Inject constructor(
    private val favoriteRepository: FavoriteRepository,
) {
    suspend operator fun invoke(audioClipId: Long) {
        favoriteRepository.removeFavorite(audioClipId)
    }
}
