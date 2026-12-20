package com.example.pokedex.details.view.screen

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.view.WindowCompat
import com.example.pokedex.details.view.components.CompareScreen
import com.example.pokedex.details.view.viewmodel.CompareViewModel
import com.example.pokedex.ui.theme.PokedexTheme
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

private const val COMPARE_ID_1 = "compare_id_1"
private const val COMPARE_ID_2 = "compare_id_2"

class CompareActivity : ComponentActivity() {

    private val viewModel: CompareViewModel by viewModel {
        parametersOf(
            intent.getIntExtra(COMPARE_ID_1, 1),
            intent.getIntExtra(COMPARE_ID_2, 4)
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent {
            PokedexTheme {
                Surface {
                    CompareScreenContent()
                }
            }
        }
    }

    @Composable
    private fun CompareScreenContent() {
        val uiState by viewModel.uiState.collectAsState()

        CompareScreen(
            uiState = uiState,
            onBackClick = { finish() },
            onPokemon1Changed = { id -> viewModel.onPokemon1Changed(id) },
            onPokemon2Changed = { id -> viewModel.onPokemon2Changed(id) },
            onDismissErrorDialog = { viewModel.dismissErrorDialog() }
        )
    }

    companion object {
        fun newInstance(context: Context, id1: Int = 1, id2: Int = 4): Intent {
            return Intent(context, CompareActivity::class.java).apply {
                putExtra(COMPARE_ID_1, id1)
                putExtra(COMPARE_ID_2, id2)
            }
        }
    }
}
