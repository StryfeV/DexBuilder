package com.example.finalprojectgroup1.features.teamspage

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalprojectgroup1.R

// last time i ever do two full files in a day, my brain hurts
// to whoever is doing navigation - everything is set up u just gotta connect the team pages and the clicks
// i think
// please remove these comments if you see them in the word doc unless its me who is pasting it - marianne
// // TODO: (nav) add TeamScreen() as the "teams" route in NavHost (bottom bar Teams tab)
////  pass onBackClick = { navController.popBackStack() }
@Composable
fun TeamRow(
    name: String,
    members: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
){
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = name,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit_team)
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(R.string.delete_team)
                )
            }
        }
        Text(
            members
        )
    }
}


@Composable
fun TeamScreen(
    modifier: Modifier = Modifier,
    viewModel: TeamsViewModel = viewModel()
){
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = {viewModel.openCreateDialog()}
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.add_team)
                )
            }
        }
    ) {
        innerPadding ->
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .padding(8.dp)
        ) {
            items(viewModel.teams) { team ->
                TeamRow(
                    name = team.name,
                    members = team.members.joinToString(", ") { "${it.name} - Lvl ${it.level}" },
                    onEditClick = { viewModel.openRenameDialog(team) },
                    onDeleteClick = { viewModel.deleteTeam(team) }
                )
            }
        }
        if (viewModel.showTeamDialog) {
            TeamNameDialogue(
                isRenaming = viewModel.editingTeam != null,
                name = viewModel.teamNameInput,
                errorRes = viewModel.teamNameError,
                onNameChange = viewModel::onTeamNameChanged,
                onSave = viewModel::saveTeam,
                onDismiss = viewModel::dismissTeamDialog
            )
        }
    }
}