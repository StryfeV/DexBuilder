package com.example.finalprojectgroup1.features.teamspage

import androidx.annotation.StringRes
import com.example.finalprojectgroup1.R

// result of validating a team name -- each failure carries its error message
sealed class TeamNameValidation(@StringRes val errorRes: Int?) {
    object Valid : TeamNameValidation(null)
    object Empty : TeamNameValidation(R.string.error_team_name_empty)
    object TooLong : TeamNameValidation(R.string.error_team_name_too_long)
    object Duplicate : TeamNameValidation(R.string.error_team_name_duplicate)
}