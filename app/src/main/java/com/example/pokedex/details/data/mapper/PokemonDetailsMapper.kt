package com.example.pokedex.details.data.mapper

import com.example.pokedex.list.data.api.model.PokemonDetailsResponse
import com.example.pokedex.list.data.database.entity.PokemonEntity
import com.example.pokedex.list.data.database.entity.PokemonStats as EntityPokemonStats
import com.example.pokedex.list.data.database.entity.Stat as EntityStat
import com.example.pokedex.details.data.api.model.ChainResponse
import com.example.pokedex.details.data.api.model.EvolutionsResponse
import com.example.pokedex.details.data.api.model.GeneraResponse
import com.example.pokedex.details.data.api.model.PokemonSpecieResponse
import com.example.pokedex.details.data.database.entity.EvolutionsEntity
import com.example.pokedex.details.data.database.entity.PokemonEvolutionEntity
import com.example.pokedex.details.data.database.entity.PokemonSpecieEntity
import com.example.pokedex.details.domain.model.Evolutions
import com.example.pokedex.details.domain.model.Features
import com.example.pokedex.details.domain.model.PokemonDetails
import com.example.pokedex.details.domain.model.PokemonStats
import com.example.pokedex.details.domain.model.Stat

private const val LANGUAGE_ENGLISH = "en"

class PokemonDetailsMapper {

    fun mapDetailsResponseToPokemonEntity(response: PokemonDetailsResponse): PokemonEntity {
        val shinyImage = response.image.other.officialImage.imageShiny
            ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/shiny/${response.id}.png"
        return PokemonEntity(
            id = response.id,
            name = response.name,
            image = response.image.other.officialImage.imageDefault,
            imageShiny = shinyImage,
            height = response.height,
            weight = response.weight,
            type = response.types.map { it.type.typeName },
            stats = response.stats.map {
                EntityPokemonStats(
                    baseStat = it.baseStat,
                    stat = EntityStat(it.stat.statName)
                )
            },
            abilities = response.abilities.map { it.ability.abilityName },
            criesUrl = response.cries?.latest
                ?: "https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/latest/${response.id}.ogg"
        )
    }

    fun mapToSpecieEntity(
        response: PokemonSpecieResponse,
        id: Int,
        damageRelations: Pair<List<String>, List<String>>,
        translatedDescription: String? = null
    ): PokemonSpecieEntity {

        val flavorTextEntry = translatedDescription ?: extractEnglishFlavorText(response)
        val genus = response.genera.findEnglishGenus()
        val evolutionId = extractIdFromUrl(response.chainResponse.url)

        return response.run {
            PokemonSpecieEntity(
                id = id,
                description = flavorTextEntry,
                evolutionId = evolutionId,
                doubleDamage = damageRelations.first,
                noDamage = damageRelations.second,
                gender = response.gender,
                category = genus
            )
        }
    }

    fun extractEnglishFlavorText(response: PokemonSpecieResponse): String {
        return response.flavorTextEntries
            .firstOrNull { it.language.name == LANGUAGE_ENGLISH }?.flavorText.orEmpty()
    }

    private fun List<GeneraResponse>.findEnglishGenus(): String {
        return firstOrNull { it.language.name == LANGUAGE_ENGLISH }?.genus.orEmpty()
    }

    fun mapToDomain(
        specieEntity: PokemonSpecieEntity,
        pokemonEntity: PokemonEntity,
        evolutionEntity: PokemonEvolutionEntity
    ): PokemonDetails {
        val shinyImage = if (pokemonEntity.imageShiny.isNotBlank()) {
            pokemonEntity.imageShiny
        } else {
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/shiny/${pokemonEntity.id}.png"
        }
        val criesUrl = if (pokemonEntity.criesUrl.isNotBlank()) {
            pokemonEntity.criesUrl
        } else {
            "https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/latest/${pokemonEntity.id}.ogg"
        }
        return PokemonDetails(
            id = specieEntity.id,
            description = specieEntity.description,
            name = pokemonEntity.name,
            image = pokemonEntity.image,
            imageShiny = shinyImage,
            type = pokemonEntity.type,
            stats = pokemonEntity.stats.map {
                PokemonStats(baseStat = it.baseStat, stat = Stat(it.stat.name))
            },
            evolutions = evolutionEntity.evolutions.map {
                Evolutions(name = it.name, pokemonId = it.pokemonId)
            },
            doubleDamage = specieEntity.doubleDamage,
            noDamage = specieEntity.noDamage,
            features = Features(
                height = pokemonEntity.height,
                weight = pokemonEntity.weight,
                gender = specieEntity.gender,
                category = specieEntity.category,
                ability = pokemonEntity.abilities
            ),
            criesUrl = criesUrl
        )
    }

    fun mapperToEvolutionsEntity(
        chainResponse: ChainResponse,
        url: String
    ): PokemonEvolutionEntity {

        val evolutions = extractSpecies(chainResponse)
        val evolutionId = extractIdFromUrl(url)

        val evolutionsEntity = evolutions.map { evolution ->
            val pokemonId = extractIdFromUrl(evolution.url)
            EvolutionsEntity(
                pokemonId = pokemonId,
                name = evolution.name
            )
        }

        return PokemonEvolutionEntity(evolutions = evolutionsEntity, evolutionId = evolutionId)
    }

    private fun extractSpecies(chainResponse: ChainResponse): List<EvolutionsResponse> {
        val evolutionsList = mutableListOf<EvolutionsResponse>()

        fun traverse(currentChain: ChainResponse) {
            evolutionsList.add(currentChain.evolutionsResponse)
            currentChain.evolvesTo.forEach {
                traverse(it)
            }
        }

        traverse(chainResponse)
        return evolutionsList
    }

    private fun extractIdFromUrl(url: String): Int {
        val removeEndBar = url.substringBeforeLast("/")
        val idString = removeEndBar.substringAfterLast("/")
        return idString.toInt()
    }
}