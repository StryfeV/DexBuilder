package com.example.finalprojectgroup1.features.pokemondetails

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.finalprojectgroup1.util.typeColors

// one colored pill showing a pokemon type
@Composable
fun TypeChip(typeName: String) {
    Surface(
        color = typeColors[typeName] ?: Color.Gray,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = typeName.uppercase(),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
}