package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.data.DrinkCategory
import com.example.data.DrinkEntry
import com.example.data.FavoriteDrink
import com.example.data.StomachState
import com.example.ui.PegelFormatters
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateElevated
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.NightSlateVariant
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Calendar

data class DrinkSheetSeed(
    val existingEntry: DrinkEntry? = null,
    val name: String = "Bier 0,5 l",
    val category: DrinkCategory = DrinkCategory.BEER,
    val volumeMl: Int = 500,
    val alcoholPercent: Double = 5.0,
    val priceEuro: Double = 4.50,
    val timestampMillis: Long = System.currentTimeMillis(),
    val stomachState: StomachState = StomachState.NORMAL
) {
    companion object {
        fun fromFavorite(fav: FavoriteDrink, stomachState: StomachState, nowMillis: Long) =
            DrinkSheetSeed(
                name = fav.name,
                category = fav.category,
                volumeMl = fav.volumeMl,
                alcoholPercent = fav.alcoholPercent,
                priceEuro = fav.defaultPriceEuro,
                timestampMillis = nowMillis,
                stomachState = stomachState
            )

        fun fromEntry(entry: DrinkEntry) = DrinkSheetSeed(
            existingEntry = entry,
            name = entry.name,
            category = entry.category,
            volumeMl = entry.volumeMl,
            alcoholPercent = entry.alcoholPercent,
            priceEuro = entry.priceEuro,
            timestampMillis = entry.timestampMillis,
            stomachState = entry.stomachState
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditDrinkSheet(
    seed: DrinkSheetSeed,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        category: DrinkCategory,
        volumeMl: Int,
        alcoholPercent: Double,
        priceEuro: Double,
        timestampMillis: Long,
        stomachState: StomachState,
        saveAsFavorite: Boolean
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditing = seed.existingEntry != null

    var name by remember { mutableStateOf(seed.name) }
    var category by remember { mutableStateOf(seed.category) }
    var volumeText by remember { mutableStateOf(seed.volumeMl.toString()) }
    var abvText by remember {
        mutableStateOf(
            if (seed.alcoholPercent % 1.0 == 0.0) seed.alcoholPercent.toInt().toString()
            else seed.alcoholPercent.toString().replace('.', ',')
        )
    }
    var priceText by remember {
        mutableStateOf(
            if (seed.priceEuro <= 0.0) "" else "%.2f".format(seed.priceEuro).replace('.', ',')
        )
    }
    var stomach by remember { mutableStateOf(seed.stomachState) }
    var timestampMillis by remember { mutableLongStateOf(seed.timestampMillis) }
    var saveAsFavorite by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val quickVolumes = when (category) {
        DrinkCategory.BEER -> listOf(330, 500, 1000)
        DrinkCategory.WINE -> listOf(100, 200, 250)
        DrinkCategory.SHOT -> listOf(20, 40)
        DrinkCategory.LONGDRINK -> listOf(250, 300, 400)
        DrinkCategory.OTHER -> listOf(200, 330, 500)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = NightSlateSurface,
        contentColor = TextPrimary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (isEditing) "Drink bearbeiten" else "Drink eintragen",
                style = MaterialTheme.typography.headlineSmall,
                color = TextPrimary
            )

            // Category chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DrinkCategory.entries.forEach { cat ->
                    val selected = cat == category
                    FilterChip(
                        selected = selected,
                        onClick = {
                            category = cat
                            if (!isEditing && name == seed.name) {
                                name = cat.label
                            }
                            volumeText = cat.defaultVolumeMl.toString()
                            abvText = cat.defaultAbv.toInt().toString()
                        },
                        label = { Text(cat.label) },
                        leadingIcon = {
                            Icon(
                                imageVector = cat.icon(),
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = cat.accentColor().copy(alpha = 0.2f),
                            selectedLabelColor = cat.accentColor(),
                            selectedLeadingIconColor = cat.accentColor()
                        ),
                        modifier = Modifier.testTag("drink_category_chip_${cat.name.lowercase()}")
                    )
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Bezeichnung") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drink_name_input")
            )

            // Volume & ABV row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = volumeText,
                    onValueChange = { volumeText = it.filter { ch -> ch.isDigit() } },
                    label = { Text("Menge (ml)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drink_volume_input")
                )
                OutlinedTextField(
                    value = abvText,
                    onValueChange = { abvText = it },
                    label = { Text("Alkohol (Vol.-%)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drink_abv_input")
                )
            }

            // Quick volume preset pills
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                quickVolumes.forEach { ml ->
                    val isSelected = volumeText == ml.toString()
                    Surface(
                        onClick = { volumeText = ml.toString() },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) MintCyan.copy(alpha = 0.18f) else NightSlateVariant,
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) MintCyan else HairlineBorder
                        )
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = PegelFormatters.formatVolume(ml),
                                style = MaterialTheme.typography.labelMedium,
                                color = if (isSelected) MintCyan else TextSecondary
                            )
                        }
                    }
                }
            }

            // Price & Time row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("Preis (€)") },
                    placeholder = { Text("0,00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("drink_price_input")
                )
                OutlinedButton(
                    onClick = { showTimePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("drink_time_picker_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = PegelFormatters.formatTimeCompact(timestampMillis),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            // Quick relative time adjustments
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(0 to "Jetzt", -15 to "-15 Min.", -30 to "-30 Min.", -60 to "-1 Std.").forEach { (offsetMin, label) ->
                    Surface(
                        onClick = {
                            timestampMillis = if (offsetMin == 0) {
                                System.currentTimeMillis()
                            } else {
                                timestampMillis + offsetMin * 60_000L
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = NightSlateVariant,
                        border = BorderStroke(1.dp, HairlineBorder)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // Stomach fullness selector
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Magenfüllung (beeinflusst Anstieg & Peak)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StomachState.entries.forEach { state ->
                        val selected = state == stomach
                        Surface(
                            onClick = { stomach = state },
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MintCyan.copy(alpha = 0.16f) else NightSlateVariant,
                            border = BorderStroke(1.dp, if (selected) MintCyan else HairlineBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("sheet_stomach_${state.name.lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = state.shortLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) MintCyan else TextPrimary
                                )
                                Text(
                                    text = "~${state.absorptionMinutes.toInt()} min",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                }
            }

            if (!isEditing) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { saveAsFavorite = !saveAsFavorite }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = saveAsFavorite,
                        onCheckedChange = { saveAsFavorite = it },
                        modifier = Modifier.testTag("drink_save_favorite_checkbox")
                    )
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Auch als eigenen Favoriten speichern",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary
                    )
                }
            }

            errorMessage?.let { msg ->
                Text(
                    text = msg,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = {
                    val ml = volumeText.toIntOrNull()
                    val abv = PegelFormatters.parseLocalizedDouble(abvText)
                    val price = if (priceText.isBlank()) 0.0 else PegelFormatters.parseLocalizedDouble(priceText)

                    when {
                        ml == null || ml <= 0 || ml > 5000 ->
                            errorMessage = "Bitte eine gültige Menge zwischen 1 und 5000 ml eingeben."
                        abv == null || abv < 0.0 || abv > 96.0 ->
                            errorMessage = "Bitte einen gültigen Alkoholgehalt (0–96 %) eingeben."
                        price == null || price < 0.0 ->
                            errorMessage = "Bitte einen gültigen Preis eingeben."
                        else -> onSave(
                            name.trim().ifEmpty { category.label },
                            category,
                            ml,
                            abv,
                            price,
                            timestampMillis,
                            stomach,
                            saveAsFavorite
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MintCyan,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_drink_button")
            ) {
                Text(
                    text = if (isEditing) "Änderungen speichern" else "Drink speichern",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }

    if (showTimePicker) {
        val cal = remember(timestampMillis) {
            Calendar.getInstance().apply { timeInMillis = timestampMillis }
        }
        val pickerState = rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = NightSlateElevated
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Uhrzeit wählen",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    TimePicker(state = pickerState)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("Abbrechen")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val updated = Calendar.getInstance().apply {
                                    timeInMillis = System.currentTimeMillis()
                                    set(Calendar.HOUR_OF_DAY, pickerState.hour)
                                    set(Calendar.MINUTE, pickerState.minute)
                                    set(Calendar.SECOND, 0)
                                    set(Calendar.MILLISECOND, 0)
                                    // If chosen time is more than 2 hours in future, assume last night
                                    if (timeInMillis > System.currentTimeMillis() + 2 * 60 * 60 * 1000L) {
                                        add(Calendar.DAY_OF_YEAR, -1)
                                    }
                                }
                                timestampMillis = updated.timeInMillis
                                showTimePicker = false
                            }
                        ) {
                            Text("Übernehmen")
                        }
                    }
                }
            }
        }
    }
}
