package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DrinkCategory
import com.example.data.DrinkEntry
import com.example.data.FavoriteDrink
import com.example.ui.PegelFormatters
import com.example.ui.PegelUiState
import com.example.ui.components.accentColor
import com.example.ui.components.icon
import com.example.ui.theme.AmberGold
import com.example.ui.theme.CoralRed
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateElevated
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.NightSlateVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun DrinksScreen(
    uiState: PegelUiState,
    onEditDrink: (DrinkEntry) -> Unit,
    onDeleteDrink: (DrinkEntry) -> Unit,
    onAddFromFavorite: (FavoriteDrink) -> Unit,
    onCreateFavorite: (String, DrinkCategory, Int, Double, Double) -> Unit,
    onUpdateFavorite: (FavoriteDrink) -> Unit,
    onDeleteFavorite: (FavoriteDrink) -> Unit,
    modifier: Modifier = Modifier
) {
    val eveningDrinks = uiState.currentSessionDrinks
    val eveningCost = eveningDrinks.sumOf { it.priceEuro }
    val eveningAlcohol = eveningDrinks.sumOf { it.pureAlcoholGrams }

    var showFavoriteDialog by remember { mutableStateOf(false) }
    var editingFavorite by remember { mutableStateOf<FavoriteDrink?>(null) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Drinks & Favoriten",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Aktueller Abend & deine eigenen Schnellvorlagen",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Evening summary bar
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 12.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MiniSummaryCell(label = "Drinks", value = eveningDrinks.size.toString(), color = MintCyan)
                        MiniSummaryCell(label = "Alkohol", value = PegelFormatters.formatGrams(eveningAlcohol), color = TextPrimary)
                        MiniSummaryCell(label = "Kosten", value = PegelFormatters.formatEuro(eveningCost), color = AmberGold)
                    }
                }
            }

            // Current evening entries
            item {
                Text(
                    text = "Aktueller Abend",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (eveningDrinks.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NightSlateSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalBar,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Noch keine Drinks heute",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tippe unten auf + oder nutze einen Favoriten.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            } else {
                items(items = eveningDrinks, key = { "drink_${it.id}" }) { drink ->
                    DrinkRowCard(
                        drink = drink,
                        onEdit = { onEditDrink(drink) },
                        onDelete = { onDeleteDrink(drink) }
                    )
                }
            }

            // Favorites management section
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = AmberGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Favoriten",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            editingFavorite = null
                            showFavoriteDialog = true
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("add_favorite_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.BookmarkAdd,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Neu")
                    }
                }
            }

            items(items = uiState.favorites, key = { "fav_${it.id}" }) { fav ->
                FavoriteRowCard(
                    favorite = fav,
                    onQuickAdd = { onAddFromFavorite(fav) },
                    onEdit = {
                        editingFavorite = fav
                        showFavoriteDialog = true
                    },
                    onDelete = { onDeleteFavorite(fav) }
                )
            }
        }
    }

    if (showFavoriteDialog) {
        FavoriteDrinkDialog(
            existing = editingFavorite,
            onDismiss = { showFavoriteDialog = false },
            onConfirm = { name, cat, ml, abv, price ->
                val current = editingFavorite
                if (current == null) {
                    onCreateFavorite(name, cat, ml, abv, price)
                } else {
                    onUpdateFavorite(
                        current.copy(
                            name = name,
                            category = cat,
                            volumeMl = ml,
                            alcoholPercent = abv,
                            defaultPriceEuro = price
                        )
                    )
                }
                showFavoriteDialog = false
            }
        )
    }
}

@Composable
private fun MiniSummaryCell(
    label: String,
    value: String,
    color: androidx.compose.ui.graphics.Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = color
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary
        )
    }
}

@Composable
private fun DrinkRowCard(
    drink: DrinkEntry,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = drink.category.accentColor()
    Surface(
        onClick = onEdit,
        shape = RoundedCornerShape(16.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("drink_row_${drink.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = drink.category.icon(),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = drink.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PegelFormatters.formatTimeCompact(drink.timestampMillis)} · ${PegelFormatters.formatVolume(drink.volumeMl)} · ${PegelFormatters.formatAbv(drink.alcoholPercent)} · Magen: ${drink.stomachState.shortLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (drink.priceEuro > 0.0) {
                Text(
                    text = PegelFormatters.formatEuro(drink.priceEuro),
                    style = MaterialTheme.typography.labelMedium,
                    color = AmberGold,
                    modifier = Modifier.padding(end = 2.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_drink_${drink.id}")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = stringResource(R.string.cd_delete_drink),
                    tint = CoralRed.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun FavoriteRowCard(
    favorite: FavoriteDrink,
    onQuickAdd: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val accent = favorite.category.accentColor()
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = NightSlateSurface,
        border = BorderStroke(1.dp, HairlineBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("favorite_row_${favorite.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = favorite.category.icon(),
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = favorite.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${PegelFormatters.formatVolume(favorite.volumeMl)} · ${PegelFormatters.formatAbv(favorite.alcoholPercent)} · ${PegelFormatters.formatEuro(favorite.defaultPriceEuro)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = stringResource(R.string.cd_edit_drink),
                    tint = TextSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (!favorite.isBuiltIn) {
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete_drink),
                        tint = CoralRed.copy(alpha = 0.8f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            IconButton(
                onClick = onQuickAdd,
                modifier = Modifier.testTag("fav_quick_add_${favorite.id}")
            ) {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(MintCyan.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.cd_add_drink),
                        tint = MintCyan,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FavoriteDrinkDialog(
    existing: FavoriteDrink?,
    onDismiss: () -> Unit,
    onConfirm: (String, DrinkCategory, Int, Double, Double) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: DrinkCategory.LONGDRINK) }
    var volumeText by remember { mutableStateOf((existing?.volumeMl ?: 300).toString()) }
    var abvText by remember {
        mutableStateOf(
            (existing?.alcoholPercent ?: 10.0).toString().replace('.', ',')
        )
    }
    var priceText by remember {
        mutableStateOf(
            if (existing == null || existing.defaultPriceEuro <= 0.0) "7,50"
            else "%.2f".format(existing.defaultPriceEuro).replace('.', ',')
        )
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSlateElevated,
        title = {
            Text(
                text = if (existing == null) "Neuer Favorit" else "Favorit bearbeiten",
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DrinkCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = cat == category,
                            onClick = { category = cat },
                            label = { Text(cat.label) }
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name (z. B. Gin Tonic)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = volumeText,
                        onValueChange = { volumeText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("ml") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = abvText,
                        onValueChange = { abvText = it },
                        label = { Text("Vol.-%") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Standard-Preis (€)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val ml = volumeText.toIntOrNull()
                    val abv = PegelFormatters.parseLocalizedDouble(abvText)
                    val price = if (priceText.isBlank()) 0.0 else PegelFormatters.parseLocalizedDouble(priceText)
                    when {
                        ml == null || ml <= 0 || ml > 5000 -> error = "Ungültige Menge"
                        abv == null || abv < 0.0 || abv > 96.0 -> error = "Ungültiger Alkoholgehalt"
                        price == null || price < 0.0 -> error = "Ungültiger Preis"
                        else -> onConfirm(
                            name.trim().ifEmpty { category.label },
                            category,
                            ml,
                            abv,
                            price
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                Text("Speichern")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Abbrechen")
            }
        }
    )
}
