package com.example.pokedex.details.view.components

import android.media.AudioAttributes
import android.media.MediaPlayer
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pokedex.details.view.model.PokemonDetailsUi

@Composable
fun PokemonDetails(
    pokemonDetailsUi: PokemonDetailsUi,
    onToggleFavorite: () -> Unit = {},
    onToggleShiny: () -> Unit = {},
    onCompareClick: () -> Unit = {}
) {
    val currentImage = if (pokemonDetailsUi.isShowingShiny && pokemonDetailsUi.imageShiny.isNotBlank()) {
        pokemonDetailsUi.imageShiny
    } else {
        pokemonDetailsUi.image
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = CenterHorizontally
    ) {
        PokemonDetailsHeader(
            name = pokemonDetailsUi.name,
            id = pokemonDetailsUi.id
        )
        PokemonDetailsImage(currentImage)

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
        ) {
            FilterChip(
                selected = pokemonDetailsUi.isShowingShiny,
                onClick = onToggleShiny,
                label = {
                    Text(
                        text = if (pokemonDetailsUi.isShowingShiny) "Shiny ✨" else "Normal",
                        fontWeight = if (pokemonDetailsUi.isShowingShiny) FontWeight.Bold else FontWeight.Normal
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Alternar para Shiny",
                        tint = if (pokemonDetailsUi.isShowingShiny) Color(0xFFFFD700) else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                modifier = Modifier.align(Alignment.CenterStart)
            )

            Row(
                modifier = Modifier.align(Alignment.CenterEnd),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PokemonCryButton(
                    criesUrl = pokemonDetailsUi.criesUrl,
                    pokemonId = pokemonDetailsUi.id
                )

                SmallFloatingActionButton(
                    onClick = onCompareClick,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                        contentDescription = "Comparar"
                    )
                }

                SmallFloatingActionButton(
                    onClick = onToggleFavorite,
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = if (pokemonDetailsUi.isFavorite) Color.Red else MaterialTheme.colorScheme.onSurfaceVariant
                ) {
                    Icon(
                        imageVector = if (pokemonDetailsUi.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorito"
                    )
                }
            }
        }

        Text(
            text = pokemonDetailsUi.description,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        PokemonStat(
            stats = pokemonDetailsUi.stats,
            colors = pokemonDetailsUi.colours.map { it.getColor() },
            pokemonId = pokemonDetailsUi.id
        )
        PokemonFeatures(
            featuresUi = pokemonDetailsUi.featuresUi,
            colours = pokemonDetailsUi.colours.map { it.getColor() }
        )
        PokemonDetailsType(typeColoursEnum = pokemonDetailsUi.colours)
        PokemonDetailsDamage(
            doubleDamage = pokemonDetailsUi.doubleDamage,
            noDamage = pokemonDetailsUi.noDamage
        )
    }
}

@Composable
fun PokemonCryButton(
    criesUrl: String,
    pokemonId: Int,
    modifier: Modifier = Modifier
) {
    var isPlaying by remember { mutableStateOf(false) }
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }

    DisposableEffect(pokemonId) {
        onDispose {
            mediaPlayer?.let { mp ->
                try {
                    if (mp.isPlaying) {
                        mp.stop()
                    }
                } catch (_: Exception) {}
                mp.release()
            }
            mediaPlayer = null
            isPlaying = false
        }
    }

    val audioUrl = criesUrl.ifBlank {
        "https://raw.githubusercontent.com/PokeAPI/cries/main/cries/pokemon/latest/$pokemonId.ogg"
    }

    val iconScale by animateFloatAsState(
        targetValue = if (isPlaying) 1.25f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "cryIconScale"
    )

    SmallFloatingActionButton(
        onClick = {
            if (isPlaying) {
                mediaPlayer?.let { mp ->
                    try {
                        if (mp.isPlaying) {
                            mp.stop()
                        }
                    } catch (_: Exception) {}
                    mp.release()
                }
                mediaPlayer = null
                isPlaying = false
            } else {
                mediaPlayer?.release()
                try {
                    val mp = MediaPlayer().apply {
                        setAudioAttributes(
                            AudioAttributes.Builder()
                                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                                .setUsage(AudioAttributes.USAGE_MEDIA)
                                .build()
                        )
                        setDataSource(audioUrl)
                        prepareAsync()
                        setOnPreparedListener {
                            start()
                            isPlaying = true
                        }
                        setOnCompletionListener {
                            isPlaying = false
                            release()
                            mediaPlayer = null
                        }
                        setOnErrorListener { player, _, _ ->
                            isPlaying = false
                            player.release()
                            mediaPlayer = null
                            true
                        }
                    }
                    mediaPlayer = mp
                } catch (_: Exception) {
                    isPlaying = false
                    mediaPlayer = null
                }
            }
        },
        shape = CircleShape,
        containerColor = if (isPlaying) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = if (isPlaying) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier.testTag("pokemon_cry_button")
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.VolumeUp,
            contentDescription = "Ouvir grito do Pokémon",
            modifier = Modifier.scale(iconScale)
        )
    }
}
