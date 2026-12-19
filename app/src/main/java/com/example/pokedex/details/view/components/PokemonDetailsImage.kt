package com.example.pokedex.details.view.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.pokedex.R

private const val SIZE_DEFAULT = 250

@Composable
fun PokemonDetailsImage(
    imageUrl: String,
    size: Int = SIZE_DEFAULT,
    modifier: Modifier = Modifier
) {
    var isImageLoaded by remember(imageUrl) { mutableStateOf(false) }

    val scale by animateFloatAsState(
        targetValue = if (isImageLoaded) 1f else 0.75f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "pokemonImageScale"
    )

    val alpha by animateFloatAsState(
        targetValue = if (isImageLoaded) 1f else 0.3f,
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "pokemonImageAlpha"
    )

    AsyncImage(
        model = imageUrl,
        contentDescription = null,
        onSuccess = {
            isImageLoaded = true
        },
        modifier = modifier
            .size(size.dp)
            .scale(scale)
            .alpha(alpha)
            .testTag("pokemon_image_tag"),
        contentScale = ContentScale.Fit,
        placeholder = painterResource(R.drawable.pokebola),
        error = painterResource(R.drawable.pokebola)
    )
}
