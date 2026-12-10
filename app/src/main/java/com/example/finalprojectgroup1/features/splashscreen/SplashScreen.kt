package com.example.finalprojectgroup1.features.splashscreen

//: to do splashscreen - Aaron
//: Have to update

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.finalprojectgroup1.R
import androidx.compose.ui.text.font.FontWeight

@Composable
fun SplashScreen(modifier: Modifier = Modifier) {

    //val dexFont = FontFamily(
        //Font(R.font.dexbuilder_font)

    //)
    val dexFont = FontFamily.Default   // TEMP until the font file is pushed

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(R.drawable.dexbuilder_logo),
                contentDescription = "DexBuilder Logo",
                modifier = Modifier.size(120.dp)
            )

            Text(
                text = "DexBuilder",
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp
            )
        }
    }
}
