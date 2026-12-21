package com.example.pokedex.widget

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalContext
import androidx.glance.LocalSize
import androidx.glance.action.ActionParameters
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.state.GlanceStateDefinition
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import coil.Coil
import coil.request.ImageRequest
import com.example.pokedex.R
import com.example.pokedex.common.database.AppDataBase
import com.example.pokedex.common.model.TypeColoursEnum
import com.example.pokedex.common.retrofit.RetrofitConfig
import com.example.pokedex.details.view.screen.PokemonDetailsActivity
import com.example.pokedex.list.data.api.service.PokemonListService
import com.example.pokedex.list.data.database.entity.PokemonEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale

val POKEMON_ID_KEY = intPreferencesKey("widget_pokemon_id")
val IS_LOADING_KEY = booleanPreferencesKey("widget_is_loading")

sealed interface WidgetEntityState {
    object Loading : WidgetEntityState
    data class Success(val entity: PokemonEntity) : WidgetEntityState
    object Error : WidgetEntityState
}

sealed interface WidgetImageState {
    object Loading : WidgetImageState
    data class Success(val bitmap: Bitmap) : WidgetImageState
    object Error : WidgetImageState
}

class PokedexWidget : GlanceAppWidget() {

    override val stateDefinition: GlanceStateDefinition<Preferences> = PreferencesGlanceStateDefinition
    override val sizeMode: SizeMode = SizeMode.Exact

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            val glanceContext = LocalContext.current
            val widgetSize = LocalSize.current
            val widgetWidth = widgetSize.width
            val widgetHeight = widgetSize.height

            val imageBoxSize = when {
                widgetWidth >= 280.dp || widgetHeight >= 200.dp -> 92.dp
                widgetWidth >= 200.dp || widgetHeight >= 150.dp -> 80.dp
                else -> 68.dp
            }

            val imageIconSize = when {
                widgetWidth >= 280.dp || widgetHeight >= 200.dp -> 80.dp
                widgetWidth >= 200.dp || widgetHeight >= 150.dp -> 68.dp
                else -> 54.dp
            }

            val placeholderIconSize = when {
                widgetWidth >= 280.dp || widgetHeight >= 200.dp -> 60.dp
                widgetWidth >= 200.dp || widgetHeight >= 150.dp -> 50.dp
                else -> 42.dp
            }

            val nameFontSize = when {
                widgetWidth >= 280.dp -> 17.sp
                widgetWidth >= 200.dp -> 15.sp
                else -> 13.sp
            }

            val headerFontSize = when {
                widgetWidth >= 280.dp -> 15.sp
                widgetWidth >= 200.dp -> 13.sp
                else -> 12.sp
            }

            val buttonFontSize = when {
                widgetWidth >= 280.dp -> 13.sp
                widgetWidth >= 200.dp -> 11.sp
                else -> 10.sp
            }

            val typeFontSize = when {
                widgetWidth >= 280.dp -> 10.sp
                else -> 8.sp
            }

            val prefs = currentState<Preferences>()
            val pokemonId = prefs[POKEMON_ID_KEY] ?: 25
            val isLoadingPref = prefs[IS_LOADING_KEY] ?: false

            val entityState by produceState<WidgetEntityState>(initialValue = WidgetEntityState.Loading, key1 = pokemonId) {
                value = WidgetEntityState.Loading
                value = withContext(Dispatchers.IO) {
                    val dao = AppDataBase.getDatabase(glanceContext).pokemonDao()
                    val local = try {
                        dao.getPokemonById(pokemonId)
                    } catch (_: Exception) {
                        null
                    }

                    if (local != null) {
                        WidgetEntityState.Success(local)
                    } else {
                        try {
                            val service = RetrofitConfig.instance.create(PokemonListService::class.java)
                            val response = service.getDetailsPokemon(pokemonId)
                            val entity = PokemonEntity(
                                id = response.id,
                                name = response.name,
                                image = response.image.other.officialImage.imageDefault,
                                imageShiny = response.image.other.officialImage.imageShiny ?: "",
                                height = response.height,
                                weight = response.weight,
                                type = response.types.map { it.type.typeName },
                                stats = response.stats.map {
                                    com.example.pokedex.list.data.database.entity.PokemonStats(
                                        baseStat = it.baseStat,
                                        stat = com.example.pokedex.list.data.database.entity.Stat(it.stat.statName)
                                    )
                                },
                                abilities = response.abilities.map { it.ability.abilityName }
                            )
                            dao.insertAll(listOf(entity))
                            WidgetEntityState.Success(entity)
                        } catch (_: Exception) {
                            WidgetEntityState.Error
                        }
                    }
                }
            }

            val pokemonEntity = (entityState as? WidgetEntityState.Success)?.entity

            val imageUrl = pokemonEntity?.image?.ifEmpty { null }
                ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$pokemonId.png"

            val imageState by produceState<WidgetImageState>(initialValue = WidgetImageState.Loading, key1 = imageUrl) {
                if (entityState is WidgetEntityState.Error) {
                    value = WidgetImageState.Error
                } else {
                    value = WidgetImageState.Loading
                    val loadedBitmap = loadBitmapFromUrl(glanceContext, imageUrl)
                    value = if (loadedBitmap != null) {
                        WidgetImageState.Success(loadedBitmap)
                    } else {
                        WidgetImageState.Error
                    }
                }
            }

            LaunchedEffect(entityState, imageState, pokemonId) {
                val isEntityFinished = entityState !is WidgetEntityState.Loading
                val isImageFinished = imageState !is WidgetImageState.Loading
                if (isEntityFinished && isImageFinished && isLoadingPref) {
                    updateAppWidgetState(glanceContext, PreferencesGlanceStateDefinition, id) { currentPrefs ->
                        currentPrefs.toMutablePreferences().apply {
                            this[IS_LOADING_KEY] = false
                        }
                    }
                    PokedexWidget().update(glanceContext, id)
                }
            }

            val isLoading = isLoadingPref || entityState is WidgetEntityState.Loading || (entityState is WidgetEntityState.Success && imageState is WidgetImageState.Loading)
            val isError = entityState is WidgetEntityState.Error

            val displayName = when {
                isLoading -> "⏳ Sorteando.."
                isError -> "⚠️ Erro"
                else -> {
                    val rawName = pokemonEntity?.name ?: getPopularName(pokemonId)
                    rawName.substringBefore("-").replaceFirstChar { it.titlecase(Locale.getDefault()) }
                }
            }

            val formattedId = if (isLoading) "#???" else String.format(Locale.getDefault(), "#%03d", pokemonId)
            val buttonText = when {
                isLoading -> "⏳ Sorteando.."
                isError -> "⚠️ Repetir"
                else -> "🎲 Sortear"
            }

            val typesList: List<String> = when {
                isLoading -> listOf("...")
                isError -> listOf("erro")
                pokemonEntity?.type?.isNotEmpty() == true -> pokemonEntity.type
                else -> getPopularTypes(pokemonId)
            }

            val openDetailsIntent = Intent(glanceContext, PokemonDetailsActivity::class.java).apply {
                putExtra("pokemon_id", pokemonId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }

            GlanceTheme {
                Column(
                    modifier = GlanceModifier
                        .fillMaxSize()
                        .background(Color(0xFF1E1E2C))
                        .cornerRadius(16.dp)
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header Bar
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            provider = ImageProvider(R.drawable.pokebola),
                            contentDescription = "Pokébola",
                            modifier = GlanceModifier.size(20.dp)
                        )
                        Spacer(modifier = GlanceModifier.width(6.dp))
                        Text(
                            text = "Pokédex",
                            style = TextStyle(
                                color = ColorProvider(Color.White),
                                fontSize = headerFontSize,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = GlanceModifier.defaultWeight())
                        Text(
                            text = formattedId,
                            style = TextStyle(
                                color = ColorProvider(Color(0xFFFFCC00)),
                                fontSize = headerFontSize,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Spacer(modifier = GlanceModifier.height(8.dp))

                    // Center Content: Artwork + Info
                    Row(
                        modifier = GlanceModifier
                            .fillMaxWidth()
                            .defaultWeight(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .size(imageBoxSize)
                                .background(Color(0xFF2D2D44))
                                .cornerRadius(12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (!isLoading && imageState is WidgetImageState.Success) {
                                val bitmap = (imageState as WidgetImageState.Success).bitmap
                                Image(
                                    provider = ImageProvider(bitmap),
                                    contentDescription = displayName,
                                    modifier = GlanceModifier.size(imageIconSize)
                                )
                            } else {
                                Image(
                                    provider = ImageProvider(R.drawable.pokebola),
                                    contentDescription = displayName,
                                    modifier = GlanceModifier.size(placeholderIconSize)
                                )
                            }
                        }

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        Column(
                            modifier = GlanceModifier.defaultWeight()
                        ) {
                            Text(
                                text = displayName,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = nameFontSize,
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1
                            )

                            Spacer(modifier = GlanceModifier.height(4.dp))

                            // Types column (empilhados um abaixo do outro)
                            Column {
                                typesList.forEachIndexed { index, typeName ->
                                    if (index > 0) {
                                        Spacer(modifier = GlanceModifier.height(3.dp))
                                    }
                                    val typeEnum = TypeColoursEnum.entries.firstOrNull {
                                        it.typeName.equals(typeName, ignoreCase = true)
                                    }
                                    val typeBgColor = typeEnum?.let {
                                        Color(android.graphics.Color.parseColor(it.codColor))
                                    } ?: Color(0xFFEE8130)

                                    Box(
                                        modifier = GlanceModifier
                                            .background(typeBgColor)
                                            .cornerRadius(6.dp)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = typeName.uppercase(Locale.getDefault()),
                                            style = TextStyle(
                                                color = ColorProvider(Color.White),
                                                fontSize = typeFontSize,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = GlanceModifier.height(6.dp))

                    // Actions Row
                    Row(
                        modifier = GlanceModifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .background(Color(0xFF3B3B58))
                                .cornerRadius(8.dp)
                                .padding(vertical = 6.dp)
                                .clickable(actionRunCallback<RefreshPokemonAction>()),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = buttonText,
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = buttonFontSize,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }

                        Spacer(modifier = GlanceModifier.width(8.dp))

                        Box(
                            modifier = GlanceModifier
                                .defaultWeight()
                                .background(Color(0xFFE53935))
                                .cornerRadius(8.dp)
                                .padding(vertical = 6.dp)
                                .clickable(actionStartActivity(openDetailsIntent)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🔍 Detalhes",
                                style = TextStyle(
                                    color = ColorProvider(Color.White),
                                    fontSize = buttonFontSize,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun loadBitmapFromUrl(context: Context, url: String): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val request = ImageRequest.Builder(context)
                    .data(url)
                    .size(200, 200)
                    .allowHardware(false)
                    .build()
                val drawable = Coil.imageLoader(context).execute(request).drawable
                (drawable as? BitmapDrawable)?.bitmap
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun getPopularName(id: Int): String {
        return when (id) {
            1 -> "Bulbasaur"
            4 -> "Charmander"
            7 -> "Squirtle"
            25 -> "Pikachu"
            39 -> "Jigglypuff"
            52 -> "Meowth"
            94 -> "Gengar"
            133 -> "Eevee"
            143 -> "Snorlax"
            150 -> "Mewtwo"
            151 -> "Mew"
            197 -> "Umbreon"
            252 -> "Treecko"
            282 -> "Gardevoir"
            384 -> "Rayquaza"
            448 -> "Lucario"
            658 -> "Greninja"
            700 -> "Sylveon"
            else -> "Pokémon #$id"
        }
    }

    private fun getPopularTypes(id: Int): List<String> {
        return when (id) {
            1 -> listOf("grass", "poison")
            4 -> listOf("fire")
            7 -> listOf("water")
            25 -> listOf("electric")
            39 -> listOf("normal", "fairy")
            52, 133, 143 -> listOf("normal")
            94 -> listOf("ghost", "poison")
            150, 151 -> listOf("psychic")
            197 -> listOf("dark")
            252 -> listOf("grass")
            282 -> listOf("psychic", "fairy")
            384 -> listOf("dragon", "flying")
            448 -> listOf("fighting", "steel")
            658 -> listOf("water", "dark")
            700 -> listOf("fairy")
            else -> listOf("normal")
        }
    }
}

class RefreshPokemonAction : ActionCallback {
    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {
        updateAppWidgetState(context, PreferencesGlanceStateDefinition, glanceId) { prefs ->
            val currentId = prefs[POKEMON_ID_KEY] ?: 25

            val maxIdFromDb = withContext(Dispatchers.IO) {
                try {
                    AppDataBase.getDatabase(context).pokemonDao().getMaxPokemonId()
                } catch (_: Exception) {
                    null
                }
            } ?: 1025

            val maxPokemonId = if (maxIdFromDb >= 1025) maxIdFromDb else 1025

            var nextId: Int
            do {
                nextId = kotlin.random.Random.nextInt(1, maxPokemonId + 1)
            } while (nextId == currentId && maxPokemonId > 1)

            prefs.toMutablePreferences().apply {
                this[POKEMON_ID_KEY] = nextId
                this[IS_LOADING_KEY] = true
            }
        }

        PokedexWidget().update(context, glanceId)
    }
}
