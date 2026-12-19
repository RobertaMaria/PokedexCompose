package com.example.pokedex.details.domain.usecase

import com.example.pokedex.details.domain.model.Features
import com.example.pokedex.details.domain.model.PokemonDetails
import com.example.pokedex.details.domain.model.PokemonStats
import com.example.pokedex.details.domain.model.Stat
import com.example.pokedex.details.domain.repository.PokemonDetailsRepository
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@ExperimentalCoroutinesApi
class ComparePokemonsUseCaseTest {

    private val repository = mockk<PokemonDetailsRepository>()
    private val useCase = ComparePokemonsUseCase(repository)

    @Test
    fun `invoke SHOULD combine two pokemon details and calculate stats and type weakness`() = runTest {
        // Given
        val p1 = PokemonDetails(
            id = 1,
            name = "Bulbasaur",
            description = "Seed",
            image = "b.png",
            type = listOf("grass", "poison"),
            stats = listOf(PokemonStats(45, Stat("hp")), PokemonStats(49, Stat("attack"))),
            evolutions = emptyList(),
            doubleDamage = listOf("fire", "ice"),
            noDamage = emptyList(),
            features = Features(7, 69, 0, "Seed", emptyList())
        )

        val p2 = PokemonDetails(
            id = 4,
            name = "Charmander",
            description = "Lizard",
            image = "c.png",
            type = listOf("fire"),
            stats = listOf(PokemonStats(39, Stat("hp")), PokemonStats(52, Stat("attack"))),
            evolutions = emptyList(),
            doubleDamage = listOf("water", "ground"),
            noDamage = emptyList(),
            features = Features(6, 85, 0, "Lizard", emptyList())
        )

        every { repository.getPokemonDetail(1) } returns flowOf(p1)
        every { repository.getPokemonDetail(4) } returns flowOf(p2)

        // When
        val result = useCase(1, 4).first()

        // Then
        assertEquals(p1, result.pokemon1)
        assertEquals(p2, result.pokemon2)
        assertEquals(94, result.totalStats1)
        assertEquals(91, result.totalStats2)
        assertTrue(result.pokemon1WeakAgainst2)
        assertEquals(false, result.pokemon2WeakAgainst1)
    }
}
