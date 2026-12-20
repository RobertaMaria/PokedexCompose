package com.example.pokedex.list.data.repository

import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.pokedex.list.data.database.entity.PokemonEntity
import com.example.pokedex.list.data.database.entity.PokemonStats
import com.example.pokedex.list.data.database.entity.Stat
import com.example.pokedex.list.data.datasource.local.PokemonListLocalDataSource
import com.example.pokedex.list.data.datasource.remote.PokemonListRemoteDataSource
import com.example.pokedex.list.data.mapper.PokemonListMapper
import com.example.pokedex.list.data.mediator.PokemonListRemoteMediator
import com.example.pokedex.list.domain.model.PokemonList
import com.example.pokedex.list.domain.repository.PokemonListRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PokemonListRepositoryImpl(
    private val pokemonListRemoteMediator: PokemonListRemoteMediator,
    private val localDataSource: PokemonListLocalDataSource,
    private val mapper: PokemonListMapper,
    private val remoteDataSource: PokemonListRemoteDataSource? = null
) : PokemonListRepository {

    @OptIn(ExperimentalPagingApi::class)
    override fun searchPokemonList(
        searchText: String,
        searchId: Int?,
        selectedTypes: List<String>,
        isInitialLoad: Boolean
    ): Flow<PagingData<PokemonList>> {
        val pagingSourceFactory = getPagingSourceFactory(searchId, searchText, selectedTypes)
        val remoteMediator = if (isInitialLoad) pokemonListRemoteMediator else null

        if (searchId != null || searchText.isNotBlank()) {
            val query = searchId?.toString() ?: searchText
            fetchRemotePokemonIfMissing(query)
        }
        if (selectedTypes.isNotEmpty()) {
            fetchRemotePokemonsByTypes(selectedTypes)
        }

        return Pager(
            config = PagingConfig(
                pageSize = 30,
                initialLoadSize = 60,
                prefetchDistance = 15,
                enablePlaceholders = true
            ),
            remoteMediator = remoteMediator,
            pagingSourceFactory = pagingSourceFactory
        ).flow.map(::mapPagingData)
    }

    private var searchJob: Job? = null
    private var typeSearchJob: Job? = null
    private var cachedAllPokemonSummary: List<com.example.pokedex.list.data.api.model.PokemonResponse>? = null
    private val cachedTypePokemonMap = mutableMapOf<String, List<com.example.pokedex.list.data.api.model.PokemonResponse>>()

    private fun fetchRemotePokemonIfMissing(query: String) {
        val remote = remoteDataSource ?: return
        val cleanQuery = query.trim().lowercase()
        if (cleanQuery.isBlank()) return

        searchJob?.cancel()
        searchJob = CoroutineScope(Dispatchers.IO).launch {
            try {
                val pokemon = remote.getDetailsPokemonByNameOrId(cleanQuery)
                savePokemonResponseToLocal(pokemon)
            } catch (_: Exception) {
                if (cleanQuery.toIntOrNull() == null) {
                    fetchMatchingPokemonsByPrefix(remote, cleanQuery)
                }
            }
        }
    }

    private fun fetchRemotePokemonsByTypes(types: List<String>) {
        val remote = remoteDataSource ?: return
        if (types.isEmpty()) return

        typeSearchJob?.cancel()
        typeSearchJob = CoroutineScope(Dispatchers.IO).launch {
            for (type in types) {
                val cleanType = type.trim().lowercase()
                try {
                    val pokemonSummaries = cachedTypePokemonMap.getOrPut(cleanType) {
                        val typeResponse = remote.getPokemonsByType(cleanType)
                        typeResponse.pokemon.map { it.pokemon }
                    }

                    coroutineScope {
                        pokemonSummaries.map { summary ->
                            async(Dispatchers.IO) {
                                val idList = mapper.mapToIdsPokemon(
                                    com.example.pokedex.list.data.api.model.PokemonListResponse(
                                        null, null, listOf(summary)
                                    )
                                )
                                val id = idList.firstOrNull() ?: return@async

                                if (localDataSource.getPokemonById(id) == null) {
                                    try {
                                        val pokemon = remote.getDetailsPokemon(id)
                                        savePokemonResponseToLocal(pokemon)
                                    } catch (_: Exception) {
                                    }
                                }
                            }
                        }.awaitAll()
                    }
                } catch (_: Exception) {
                }
            }
        }
    }

    private suspend fun fetchMatchingPokemonsByPrefix(
        remote: PokemonListRemoteDataSource,
        prefix: String
    ) {
        try {
            if (cachedAllPokemonSummary == null) {
                val listResponse = remote.getListPokemon(limit = 2000, offset = 0)
                cachedAllPokemonSummary = listResponse.results
            }

            val matchingSummaries = cachedAllPokemonSummary?.filter {
                it.name.lowercase().startsWith(prefix)
            }?.take(10) ?: emptyList()

            coroutineScope {
                matchingSummaries.map { summary ->
                    async(Dispatchers.IO) {
                        val idList = mapper.mapToIdsPokemon(
                            com.example.pokedex.list.data.api.model.PokemonListResponse(
                                null, null, listOf(summary)
                            )
                        )
                        val id = idList.firstOrNull() ?: return@async

                        if (localDataSource.getPokemonById(id) == null) {
                            try {
                                val pokemon = remote.getDetailsPokemon(id)
                                savePokemonResponseToLocal(pokemon)
                            } catch (_: Exception) {
                            }
                        }
                    }
                }.awaitAll()
            }
        } catch (_: Exception) {
        }
    }

    private suspend fun savePokemonResponseToLocal(pokemon: com.example.pokedex.list.data.api.model.PokemonDetailsResponse) {
        val existingPokemon = localDataSource.getPokemonById(pokemon.id)
        if (existingPokemon == null || existingPokemon.stats.isEmpty()) {
            val pokemonEntity = PokemonEntity(
                id = pokemon.id,
                name = pokemon.name,
                image = pokemon.image.other.officialImage.imageDefault,
                height = pokemon.height,
                weight = pokemon.weight,
                type = pokemon.types.map { it.type.typeName },
                stats = pokemon.stats.map { PokemonStats(it.baseStat, Stat(it.stat.statName)) },
                abilities = pokemon.abilities.map { it.ability.abilityName }
            )
            localDataSource.insertAll(listOf(pokemonEntity))
        }
    }

    private fun getPagingSourceFactory(
        searchId: Int?,
        searchText: String,
        selectedTypes: List<String>
    ) = when {
        searchId != null -> {
            {
                localDataSource.getTypeQueryWithId(
                    searchId = searchId,
                    selectedTypes = selectedTypes
                )
            }
        }

        searchText.isNotBlank() -> {
            {
                localDataSource.getTypeQueryWithName(
                    searchName = searchText,
                    selectedTypes = selectedTypes
                )

            }
        }

        selectedTypes.isNotEmpty() -> {
            { localDataSource.getByDynamicTypes(selectedTypes = selectedTypes) }
        }

        else -> {
            { localDataSource.getAllPokemon() }
        }
    }

    private fun mapPagingData(pagingData: PagingData<PokemonEntity>): PagingData<PokemonList> {
        return pagingData.map { mapper.mapToDomain(it) }
    }
}
