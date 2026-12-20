package com.example.pokedex.details.view.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pokedex.common.components.PokemonType
import com.example.pokedex.details.view.model.PokemonDetailsUi
import com.example.pokedex.details.view.model.PokemonStats
import com.example.pokedex.details.view.viewmodel.CompareUiState
import com.example.pokedex.list.view.components.LoadingAnimation
import com.example.pokedex.utils.duplicateIfSingle

private const val MAX_STAT_VALUE = 255f

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompareScreen(
    uiState: CompareUiState,
    onBackClick: () -> Unit = {},
    onPokemon1Changed: (Int) -> Unit = {},
    onPokemon2Changed: (Int) -> Unit = {}
) {
    Scaffold(
        contentWindowInsets = WindowInsets.ime,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.CompareArrows,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Text(
                            text = "Comparador de Pokémons",
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Voltar"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (uiState) {
                is CompareUiState.Loading -> {
                    LoadingAnimation(isCentered = true)
                }

                is CompareUiState.Error -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Erro ao carregar os Pokémons para comparação.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }

                is CompareUiState.Success -> {
                    CompareSuccessContent(
                        successState = uiState,
                        onPokemon1Changed = onPokemon1Changed,
                        onPokemon2Changed = onPokemon2Changed
                    )
                }
            }
        }
    }
}

@Composable
private fun CompareSuccessContent(
    successState: CompareUiState.Success,
    onPokemon1Changed: (Int) -> Unit,
    onPokemon2Changed: (Int) -> Unit
) {
    val scrollState = rememberScrollState()

    val contentAlpha by animateFloatAsState(
        targetValue = if (successState.isReloading) 0.4f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        label = "compareContentAlpha"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = contentAlpha }
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Card comparing Pokemon 1 vs Pokemon 2 Header
            CompareHeaderCard(
                pokemon1 = successState.pokemon1,
                pokemon2 = successState.pokemon2,
                onPokemon1Changed = onPokemon1Changed,
                onPokemon2Changed = onPokemon2Changed
            )

            // Type Advantage Warning Card
            TypeAdvantageCard(
                pokemon1 = successState.pokemon1,
                pokemon2 = successState.pokemon2,
                p1WeakAgainst2 = successState.pokemon1WeakAgainst2,
                p2WeakAgainst1 = successState.pokemon2WeakAgainst1
            )

            // Stats Comparison Card
            StatsComparisonCard(
                pokemon1 = successState.pokemon1,
                pokemon2 = successState.pokemon2,
                totalStats1 = successState.totalStats1,
                totalStats2 = successState.totalStats2
            )
        }

        if (successState.isReloading) {
            Box(
                modifier = Modifier.matchParentSize(),
                contentAlignment = Alignment.Center
            ) {
                LoadingAnimation(isCentered = true)
            }
        }
    }
}

@Composable
private fun CompareHeaderCard(
    pokemon1: PokemonDetailsUi,
    pokemon2: PokemonDetailsUi,
    onPokemon1Changed: (Int) -> Unit,
    onPokemon2Changed: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            // Pokemon 1 Column
            PokemonHeaderColumn(
                pokemon = pokemon1,
                onIdSubmit = onPokemon1Changed,
                modifier = Modifier.weight(1f)
            )

            // VS Badge in Center (alinhado verticalmente com o centro da foto de 100dp)
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .padding(top = 28.dp)
                    .size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "VS",
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            // Pokemon 2 Column
            PokemonHeaderColumn(
                pokemon = pokemon2,
                onIdSubmit = onPokemon2Changed,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun PokemonHeaderColumn(
    pokemon: PokemonDetailsUi,
    onIdSubmit: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEditing by remember { mutableStateOf(false) }
    var inputIdText by remember(pokemon.id) { mutableStateOf(pokemon.id.toString()) }

    val typeColors = pokemon.colours.map { it.getColor() }.ifEmpty {
        listOf(MaterialTheme.colorScheme.primary)
    }
    val gradientColors = typeColors.duplicateIfSingle()
    val borderBrush = Brush.linearGradient(colors = gradientColors)
    val bgBrush = Brush.linearGradient(colors = gradientColors.map { it.copy(alpha = 0.2f) })
    val textBrush = Brush.linearGradient(colors = gradientColors)

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(CircleShape)
                    .background(brush = bgBrush, shape = CircleShape)
                    .border(width = 3.dp, brush = borderBrush, shape = CircleShape)
            )
            PokemonDetailsImage(
                imageUrl = if (pokemon.isShowingShiny && pokemon.imageShiny.isNotBlank()) pokemon.imageShiny else pokemon.image,
                size = 90
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = pokemon.name,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(brush = textBrush),
            textAlign = TextAlign.Center
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.clickable { isEditing = !isEditing }
        ) {
            Text(
                text = "#${pokemon.id.toString().padStart(3, '0')}",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                style = TextStyle(brush = textBrush)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.Default.Edit,
                contentDescription = "Trocar ID",
                tint = typeColors.firstOrNull() ?: MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp)
            )
        }

        if (isEditing) {
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = inputIdText,
                onValueChange = { inputIdText = it.filter { char -> char.isDigit() } },
                label = { Text("ID", fontSize = 10.sp) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        val parsed = inputIdText.toIntOrNull()
                        if (parsed != null && parsed > 0) {
                            onIdSubmit(parsed)
                        }
                        isEditing = false
                    }
                ),
                modifier = Modifier.width(90.dp)
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            pokemon.colours.forEach { type ->
                PokemonType(typeColoursEnum = type)
            }
        }
    }
}

@Composable
private fun TypeAdvantageCard(
    pokemon1: PokemonDetailsUi,
    pokemon2: PokemonDetailsUi,
    p1WeakAgainst2: Boolean,
    p2WeakAgainst1: Boolean
) {
    val isNeutral = !p1WeakAgainst2 && !p2WeakAgainst1

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = if (isNeutral) "🛡️ Confronto Elemental Neutro" else "⚔️ Vantagem Elemental de Tipo",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )

            if (isNeutral) {
                Text(
                    text = "• Nenhum dos dois Pokémons possui vantagem elemental de ataque super efetivo sobre o outro.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            } else {
                if (p2WeakAgainst1) {
                    Text(
                        text = "• ${pokemon1.name} possui ataques Super Efetivos contra ${pokemon2.name}!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
                if (p1WeakAgainst2) {
                    Text(
                        text = "• ${pokemon2.name} possui ataques Super Efetivos contra ${pokemon1.name}!",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }
        }
    }
}

@Composable
private fun StatsComparisonCard(
    pokemon1: PokemonDetailsUi,
    pokemon2: PokemonDetailsUi,
    totalStats1: Int,
    totalStats2: Int
) {
    val color1 = pokemon1.colours.firstOrNull()?.getColor() ?: MaterialTheme.colorScheme.primary
    val color2 = pokemon2.colours.firstOrNull()?.getColor() ?: MaterialTheme.colorScheme.secondary

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "📊 Comparativo de Atributos",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            // Compare each stat row
            val statNames = listOf("hp", "attack", "defense", "special-attack", "special-defense", "speed")
            val statLabels = mapOf(
                "hp" to "HP",
                "attack" to "Ataque",
                "defense" to "Defesa",
                "special-attack" to "Sp. Atk",
                "special-defense" to "Sp. Def",
                "speed" to "Velocidade"
            )

            statNames.forEach { statKey ->
                val label = statLabels[statKey] ?: statKey
                val stat1 = pokemon1.stats.findStat(statKey)
                val stat2 = pokemon2.stats.findStat(statKey)

                CompareStatRow(
                    label = label,
                    val1 = stat1,
                    val2 = stat2,
                    color1 = color1,
                    color2 = color2,
                    pokemon1Id = pokemon1.id,
                    pokemon2Id = pokemon2.id
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Total Base Stats Row
            CompareStatRow(
                label = "TOTAL BASE",
                val1 = totalStats1,
                val2 = totalStats2,
                color1 = color1,
                color2 = color2,
                pokemon1Id = pokemon1.id,
                pokemon2Id = pokemon2.id,
                isTotalRow = true
            )
        }
    }
}

@Composable
private fun CompareStatRow(
    label: String,
    val1: Int,
    val2: Int,
    color1: Color,
    color2: Color,
    pokemon1Id: Int,
    pokemon2Id: Int,
    isTotalRow: Boolean = false
) {
    val p1Winner = val1 > val2
    val p2Winner = val2 > val1

    val maxVal = if (isTotalRow) 720f else MAX_STAT_VALUE

    val progress1 = remember(pokemon1Id, val1) { Animatable(0f) }
    val progress2 = remember(pokemon2Id, val2) { Animatable(0f) }

    LaunchedEffect(pokemon1Id, val1) {
        progress1.animateTo(
            targetValue = (val1 / maxVal).coerceIn(0f, 1f),
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            )
        )
    }

    LaunchedEffect(pokemon2Id, val2) {
        progress2.animateTo(
            targetValue = (val2 / maxVal).coerceIn(0f, 1f),
            animationSpec = tween(
                durationMillis = 800,
                easing = FastOutSlowInEasing
            )
        )
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // P1 Value & Winner badge (Alinhado à esquerda)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (p1Winner) Text("🏆 ", fontSize = 12.sp)
                Text(
                    text = val1.toString(),
                    fontWeight = if (p1Winner || isTotalRow) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = if (isTotalRow) 16.sp else 14.sp,
                    color = if (p1Winner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }

            // Stat Name Label (Sempre 100% no Centro da Tela)
            Text(
                text = label,
                fontSize = if (isTotalRow) 14.sp else 12.sp,
                fontWeight = if (isTotalRow) FontWeight.Bold else FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            // P2 Value & Winner badge (Alinhado à direita)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = val2.toString(),
                    fontWeight = if (p2Winner || isTotalRow) FontWeight.ExtraBold else FontWeight.Medium,
                    fontSize = if (isTotalRow) 16.sp else 14.sp,
                    color = if (p2Winner) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
                if (p2Winner) Text(" 🏆", fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Progress bars facing each other or parallel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinearProgressIndicator(
                progress = { progress1.value },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (p1Winner) color1 else color1.copy(alpha = 0.5f),
                trackColor = MaterialTheme.colorScheme.surfaceContainer
            )

            LinearProgressIndicator(
                progress = { progress2.value },
                modifier = Modifier
                    .weight(1f)
                    .height(8.dp)
                    .clip(CircleShape),
                color = if (p2Winner) color2 else color2.copy(alpha = 0.5f),
                trackColor = MaterialTheme.colorScheme.surfaceContainer
            )
        }
    }
}

private fun List<PokemonStats>.findStat(statName: String): Int {
    return firstOrNull { it.stat.name.equals(statName, ignoreCase = true) }?.baseStat ?: 0
}
