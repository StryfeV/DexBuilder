package com.example.finalprojectgroup1.features.pokemondetails

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.finalprojectgroup1.R
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.MaterialTheme


// TODO: (nav) add route "details/{name}" in NavHost -- pokedex rows should navigate here
// with the pokemon name, and onBackClick should call navController.popBackStack()
@Composable
fun PokemonDetailsScreen(
    name: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PokemonDetailViewModel = viewModel(),
    isFavourite: Boolean = false,
    onFavouriteClick: () -> Unit = {}
) {
    // load once the screen opens
    LaunchedEffect(name) {viewModel.loadPokemon(name)}

    val pokemon = viewModel.pokemon

    when {
        viewModel.isLoading -> {
            Box(
                modifier = modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        viewModel.errorMessage != null -> {
            Text(stringResource(viewModel.errorMessage!!))
        }
        pokemon != null -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .safeDrawingPadding()          // keeps it out from under the status bar
            ) {
                // header -- fixed at top
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.back))
                    }
                    Text(
                        text = stringResource(R.string.pokemon_details_title),
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = onFavouriteClick) {
                        Icon(
                            imageVector = if (isFavourite) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.favourite),
                            tint = Color.Red
                        )
                    }
                }

                // scrolling content -- takes all the space between header and button
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AsyncImage(
                        model = pokemon.sprites.other?.officialArtwork?.frontDefault,
                        contentDescription = pokemon.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(pokemon.name.replaceFirstChar { it.uppercase() })
                        Text("#%04d".format(pokemon.id))
                    }
                    // type pills -- each type has a fixed color from typeColors
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        pokemon.types.forEach { TypeChip(it.type.name) }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(stringResource(R.string.weight_value, pokemon.weight / 10.0))
                        Text(stringResource(R.string.height_value, pokemon.height / 10.0))
                        Text(stringResource(R.string.weak_to_label))
                        Text(stringResource(R.string.resistances_label))
                    }
                    Text(stringResource(R.string.moves_label))
                    pokemon.moves.forEach { moveSlot ->
                        Text(
                            moveSlot.move.name.split("-")
                                .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
                        )
                    }
                }

                // button -- fixed at bottom
                Button(
                    onClick = {viewModel.openAddDialog()},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.add_to_team))
                }
                if (viewModel.showAddDialog) {
                    AddToTeamDialog(
                        pokemonName = pokemon.name,
                        teams = viewModel.teams,
                        selectedTeamId = viewModel.selectedTeamId,
                        level = viewModel.levelInput,
                        error = viewModel.addError,
                        onTeamSelected = viewModel::selectTeam,
                        onLevelChange = viewModel::onLevelChanged,
                        onConfirm = { viewModel.confirmAdd(pokemon.name) },
                        onDismiss = viewModel::dismissAddDialog
                    )
                }
            }
        }
    }
}