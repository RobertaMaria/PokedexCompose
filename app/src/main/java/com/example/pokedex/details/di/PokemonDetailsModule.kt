package com.example.pokedex.details.di

import com.example.pokedex.common.database.AppDataBase
import com.example.pokedex.details.data.api.service.PokemonDetailsService
import com.example.pokedex.details.data.datasource.local.PokemonDetailsLocalDataSource
import com.example.pokedex.details.data.datasource.local.PokemonDetailsLocalDataSourceImp
import com.example.pokedex.details.data.datasource.remote.PokemonDetailsRemoteDataSource
import com.example.pokedex.details.data.datasource.remote.PokemonDetailsRemoteDataSourceImp
import com.example.pokedex.details.data.mapper.PokemonDetailsMapper
import com.example.pokedex.details.data.repository.PokemonDetailsRepositoryImp
import com.example.pokedex.details.domain.repository.PokemonDetailsRepository
import com.example.pokedex.details.domain.usecase.GetPokemonDetailsUseCase
import com.example.pokedex.details.view.factory.PokemonDetailsFactory
import com.example.pokedex.details.view.viewmodel.PokemonDetailsViewModel
import com.example.pokedex.details.data.translator.PokemonTranslator
import com.example.pokedex.details.data.translator.PokemonTranslatorImpl
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit

val detailsModule = module {
    // Database
    factory { get<AppDataBase>().pokemonSpecieDao() }
    factory { get<AppDataBase>().pokemonEvolutionDao() }

    // Network
    single { get<Retrofit>().create(PokemonDetailsService::class.java) }

    // Data Sources
    factory<PokemonDetailsLocalDataSource> { PokemonDetailsLocalDataSourceImp(get(), get(), get()) }
    factory<PokemonDetailsRemoteDataSource> { PokemonDetailsRemoteDataSourceImp(get()) }

    // Mappers & Translators
    factory { PokemonDetailsMapper() }
    factory<PokemonTranslator> { PokemonTranslatorImpl() }

    // Repositories
    single<PokemonDetailsRepository> {
        PokemonDetailsRepositoryImp(get(), get(), get(), translator = get())
    }

    // Use Cases
    factory { GetPokemonDetailsUseCase(get()) }
    factory { com.example.pokedex.details.domain.usecase.ComparePokemonsUseCase(get()) }

    // Factories
    factory { PokemonDetailsFactory(androidContext()) }

    // ViewModels
    viewModel { (id: Int) ->
        PokemonDetailsViewModel(
            id = id,
            useCase = get(),
            factory = get(),
            favoriteDao = get()
        )
    }

    viewModel { (id1: Int, id2: Int) ->
        com.example.pokedex.details.view.viewmodel.CompareViewModel(
            id1 = id1,
            id2 = id2,
            compareUseCase = get(),
            factory = get()
        )
    }
}