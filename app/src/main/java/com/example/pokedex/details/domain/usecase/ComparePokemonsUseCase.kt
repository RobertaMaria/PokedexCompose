package com.example.pokedex.details.domain.usecase

import com.example.pokedex.details.domain.model.PokemonDetails
import com.example.pokedex.details.domain.repository.PokemonDetailsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class PokemonComparisonResult(
    val pokemon1: PokemonDetails,
    val pokemon2: PokemonDetails,
    val totalStats1: Int,
    val totalStats2: Int,
    val pokemon1WeakAgainst2: Boolean,
    val pokemon2WeakAgainst1: Boolean
)

class ComparePokemonsUseCase(private val repository: PokemonDetailsRepository) {

    operator fun invoke(id1: Int, id2: Int): Flow<PokemonComparisonResult> {
        return combine(
            repository.getPokemonDetail(id1),
            repository.getPokemonDetail(id2)
        ) { p1, p2 ->
            val total1 = p1.stats.sumOf { it.baseStat }
            val total2 = p2.stats.sumOf { it.baseStat }

            val p1WeakAgainst2 = p1.doubleDamage.any { p2.type.contains(it) }
            val p2WeakAgainst1 = p2.doubleDamage.any { p1.type.contains(it) }

            PokemonComparisonResult(
                pokemon1 = p1,
                pokemon2 = p2,
                totalStats1 = total1,
                totalStats2 = total2,
                pokemon1WeakAgainst2 = p1WeakAgainst2,
                pokemon2WeakAgainst1 = p2WeakAgainst1
            )
        }
    }
}
