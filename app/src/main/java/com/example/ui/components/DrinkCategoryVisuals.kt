package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.Liquor
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.SportsBar
import androidx.compose.material.icons.rounded.WineBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.DrinkCategory
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.IndigoAccent
import com.example.ui.theme.MintCyan
import com.example.ui.theme.TextSecondary

fun DrinkCategory.icon(): ImageVector = when (this) {
    DrinkCategory.BEER -> Icons.Rounded.SportsBar
    DrinkCategory.WINE -> Icons.Rounded.WineBar
    DrinkCategory.SHOT -> Icons.Rounded.Liquor
    DrinkCategory.LONGDRINK -> Icons.Rounded.LocalBar
    DrinkCategory.OTHER -> Icons.Rounded.Nightlife
}

@Composable
fun DrinkCategory.accentColor(): Color = when (this) {
    DrinkCategory.BEER -> AmberGold
    DrinkCategory.WINE -> CoralRed
    DrinkCategory.SHOT -> IndigoAccent
    DrinkCategory.LONGDRINK -> MintCyan
    DrinkCategory.OTHER -> TextSecondary
}
