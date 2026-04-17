package com.soundsnap.feature.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soundsnap.domain.model.AudioClip
import com.soundsnap.domain.usecase.GetFavoritesUseCase
import com.soundsnap.domain.usecase.RemoveFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single-user app — no `userId` plumbing; the Favorites use-cases act on
 * the singleton library directly.
 */
@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val getFavoritesUseCase: GetFavoritesUseCase,
    private val removeFavoriteUseCase: RemoveFavoriteUseCase,
) : ViewModel() {

    val favorites: StateFlow<List<AudioClip>> = getFavoritesUseCase()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    fun removeFavorite(audioClipId: Long) {
        viewModelScope.launch {
            removeFavoriteUseCase(audioClipId)
        }
    }
}
