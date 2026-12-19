package com.example.pokedex.details.view.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import com.example.pokedex.common.model.TypeColoursEnum
import com.example.pokedex.details.view.model.FeaturesUi
import com.example.pokedex.details.view.model.PokemonDetailsUi
import com.example.pokedex.list.view.components.LoadingAnimation
import com.example.pokedex.ui.theme.PokedexTheme
import kotlinx.coroutines.launch

@Composable
fun DetailsScreen(
    pokemonDetailsUi: PokemonDetailsUi,
    onClickEvolution: (id: Int) -> Unit = {},
    onToggleFavorite: () -> Unit = {},
    onToggleShiny: () -> Unit = {},
    onCompareClick: () -> Unit = {}
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()

    // 1. Auto-Scroll Animado para o topo sempre que o ID do Pokémon mudar
    LaunchedEffect(pokemonDetailsUi.id) {
        if (pokemonDetailsUi.id != 0) {
            scrollState.animateScrollTo(0)
        }
    }

    // 2. Animação de transição suave das cores de fundo (primeira e segunda cor do tipo)
    val firstColor = pokemonDetailsUi.colours.firstOrNull()?.getColor() ?: Color.Transparent
    val secondColor = pokemonDetailsUi.colours.getOrNull(1)?.getColor() ?: firstColor

    val animatedFirstColor by animateColorAsState(
        targetValue = firstColor,
        animationSpec = tween(durationMillis = 400),
        label = "animatedFirstColor"
    )
    val animatedSecondColor by animateColorAsState(
        targetValue = secondColor,
        animationSpec = tween(durationMillis = 400),
        label = "animatedSecondColor"
    )

    // 3. Esmaecimento do conteúdo antigo durante o carregamento (alpha = 0.4f quando isLoaded = true)
    val contentAlpha by animateFloatAsState(
        targetValue = if (pokemonDetailsUi.isLoaded) 0.4f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "contentAlpha"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState),
        verticalArrangement = Arrangement.Top
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(animatedFirstColor, animatedSecondColor, Color.Transparent)
                    )
                )
        ) {
            // 4. Transição Suave de Conteúdo (vinculada exclusivamente a pokemonDetailsUi.id)
            AnimatedContent(
                targetState = pokemonDetailsUi.id,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(300)) + slideInVertically(animationSpec = tween(300)) { it / 8 })
                        .togetherWith(fadeOut(animationSpec = tween(300)))
                },
                label = "pokemonDetailsTransition"
            ) { targetId ->
                if (targetId >= 0) {
                    Box(modifier = Modifier.graphicsLayer { alpha = contentAlpha }) {
                        PokemonDetails(
                            pokemonDetailsUi = pokemonDetailsUi,
                            onToggleFavorite = onToggleFavorite,
                            onToggleShiny = onToggleShiny,
                            onCompareClick = onCompareClick
                        )
                    }
                }
            }

            if (pokemonDetailsUi.isLoaded) {
                Box(
                    modifier = Modifier.matchParentSize(),
                    contentAlignment = Alignment.Center,
                ) {
                    LoadingAnimation(isCentered = true)
                }
            }
        }

        val typeColors = pokemonDetailsUi.colours.map { it.getColor() }.ifEmpty {
            listOf(MaterialTheme.colorScheme.primary)
        }

        PokemonEvolutions(
            evolutions = pokemonDetailsUi.evolutions,
            currentPokemonId = pokemonDetailsUi.id,
            highlightColors = typeColors,
            onClickEvolution = { id ->
                coroutineScope.launch {
                    scrollState.animateScrollTo(0)
                }
                onClickEvolution(id)
            }
        )
    }
}

@Preview(showBackground = true, showSystemUi = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun DetailsScreenPreview() {
    PokedexTheme {
        Surface {
            DetailsScreen(
                PokemonDetailsUi(
                    id = 0,
                    name = "Bulbasaur",
                    description = "This Pokémon is vulnerable while its shell is soft, exposing its weak and tender body.",
                    colours = listOf(
                        TypeColoursEnum.DRAGON,
                        TypeColoursEnum.ELECTRIC
                    ),
                    featuresUi = FeaturesUi(
                        height = "0.7 m",
                        weight = "6.9 kg",
                        gender = 0,
                        category = "Seed Pokémon",
                        ability = listOf("Overgrow", "Chlorophyll")
                    )
                )
            )
        }
    }
}
