package com.example.pokedex.details.view.viewmodel

import com.example.pokedex.details.view.model.PokemonDetailsUi

sealed interface CompareUiState {
    object Loading : CompareUiState
    data class Success(
        val pokemon1: PokemonDetailsUi,
        val pokemon2: PokemonDetailsUi,
        val totalStats1: Int,
        val totalStats2: Int,
        val pokemon1WeakAgainst2: Boolean,
        val pokemon2WeakAgainst1: Boolean,
        val isReloading: Boolean = false,
        val showErrorDialog: Boolean = false
    ) : CompareUiState
    object Error : CompareUiState
}
