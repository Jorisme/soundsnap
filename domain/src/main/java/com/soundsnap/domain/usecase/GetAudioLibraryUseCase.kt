package com.soundsnap.domain.usecase

import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.repository.AudioRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAudioLibraryUseCase @Inject constructor(
    private val audioRepository: AudioRepository,
) {
    operator fun invoke(): Flow<List<AudioClip>> = audioRepository.observeAll()
}
