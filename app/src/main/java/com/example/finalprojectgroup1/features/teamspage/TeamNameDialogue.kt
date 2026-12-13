package com.example.finalprojectgroup1.features.teamspage

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.finalprojectgroup1.R

@Composable
fun TeamNameDialogue(
    isRenaming: Boolean,
    name: String,
    errorRes: Int?,
    onNameChange: (String) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit
){
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(stringResource(if (isRenaming) R.string.rename_team_title else R.string.new_team_title))
        },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = onNameChange,
                label = { Text(stringResource(R.string.team_name_label)) },
                singleLine = true,
                isError = errorRes != null,
                supportingText = {
                    if (errorRes != null) Text(stringResource(errorRes))
                }
            )
        },
        confirmButton = {
            TextButton(onClick = onSave) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}