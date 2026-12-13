package com.example.finalprojectgroup1.features.pokemondetails

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import com.example.finalprojectgroup1.R
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.finalprojectgroup1.data.model.Team
import com.example.finalprojectgroup1.features.editteam.AddMemberValidation
import com.example.finalprojectgroup1.features.editteam.MAX_TEAM_SIZE
import com.example.finalprojectgroup1.features.editteam.addMemberErrorText

// pick a team + level, then add the pokemon being viewed
@Composable
fun AddToTeamDialog(
    pokemonName: String,
    teams: List<Team>,
    selectedTeamId: Long?,
    level: String,
    error: AddMemberValidation?,
    onTeamSelected: (Long) -> Unit,
    onLevelChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_to_team_title, pokemonName.replaceFirstChar { it.uppercase() })) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (teams.isEmpty()) {
                    Text(stringResource(R.string.no_teams_yet))
                } else {
                    teams.forEach { team ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTeamSelected(team.id) }
                        ) {
                            RadioButton(
                                selected = team.id == selectedTeamId,
                                onClick = { onTeamSelected(team.id) }
                            )
                            Text("${team.name} (${team.members.size}/$MAX_TEAM_SIZE)")
                        }
                    }
                    OutlinedTextField(
                        value = level,
                        onValueChange = onLevelChange,
                        label = { Text(stringResource(R.string.level_label)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    // same messages as Edit Team ("Can't add Lugia. Team is full")
                    addMemberErrorText(error)?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm, enabled = teams.isNotEmpty()) {
                Text(stringResource(R.string.add_member))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}