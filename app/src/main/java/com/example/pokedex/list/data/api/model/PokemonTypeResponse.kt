package com.example.pokedex.list.data.api.model

import com.google.gson.annotations.SerializedName

data class PokemonTypeResponse(
    @SerializedName("pokemon") val pokemon: List<TypePokemonSlotResponse> = emptyList()
)

data class TypePokemonSlotResponse(
    @SerializedName("pokemon") val pokemon: PokemonResponse
)
