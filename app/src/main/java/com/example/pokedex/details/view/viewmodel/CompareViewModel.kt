package com.example.pokedex.details.view.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokedex.details.domain.usecase.ComparePokemonsUseCase
import com.example.pokedex.details.view.factory.PokemonDetailsFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class CompareViewModel(
    private var id1: Int,
    private var id2: Int,
    private val compareUseCase: ComparePokemonsUseCase,
    private val factory: PokemonDetailsFactory
) : ViewModel() {

    private val _uiState = MutableStateFlow<CompareUiState>(CompareUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        loadComparison(id1, id2)
    }

    fun loadComparison(newId1: Int = id1, newId2: Int = id2) {
        val lastValidId1 = id1
        val lastValidId2 = id2

        id1 = newId1
        id2 = newId2

        val previousSuccess = _uiState.value as? CompareUiState.Success
        if (previousSuccess != null) {
            _uiState.value = previousSuccess.copy(isReloading = true, showErrorDialog = false)
        } else {
            _uiState.value = CompareUiState.Loading
        }

        viewModelScope.launch {
            compareUseCase(id1, id2)
                .catch {
                    if (previousSuccess != null) {
                        id1 = lastValidId1
                        id2 = lastValidId2
                        _uiState.value = previousSuccess.copy(
                            isReloading = false,
                            showErrorDialog = true
                        )
                    } else {
                        _uiState.value = CompareUiState.Error
                    }
                }
                .collect { result ->
                    val ui1 = factory(result.pokemon1)
                    val ui2 = factory(result.pokemon2)
                    _uiState.value = CompareUiState.Success(
                        pokemon1 = ui1,
                        pokemon2 = ui2,
                        totalStats1 = result.totalStats1,
                        totalStats2 = result.totalStats2,
                        pokemon1WeakAgainst2 = result.pokemon1WeakAgainst2,
                        pokemon2WeakAgainst1 = result.pokemon2WeakAgainst1,
                        isReloading = false,
                        showErrorDialog = false
                    )
                }
        }
    }

    fun dismissErrorDialog() {
        val currentState = _uiState.value
        if (currentState is CompareUiState.Success) {
            _uiState.value = currentState.copy(showErrorDialog = false)
        }
    }

    fun onPokemon1Changed(newId: Int) {
        if (newId != id1 && newId > 0) {
            loadComparison(newId1 = newId, newId2 = id2)
        }
    }

    fun onPokemon2Changed(newId: Int) {
        if (newId != id2 && newId > 0) {
            loadComparison(newId1 = id1, newId2 = newId)
        }
    }
}
