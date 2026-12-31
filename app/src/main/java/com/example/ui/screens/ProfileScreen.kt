package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.BiologicalSex
import com.example.data.StomachState
import com.example.data.UserProfile
import com.example.domain.BacCalculator
import com.example.ui.PegelFormatters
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
import kotlin.math.roundToInt

@Composable
fun ProfileScreen(
    profile: UserProfile,
    onUpdateProfile: (
        weightKg: Double?,
        heightCm: Int?,
        sex: BiologicalSex?,
        ageYears: Int?,
        defaultStomachState: StomachState?,
        eliminationRatePerHour: Double?,
        notifyAt05: Boolean?,
        notifyAt00: Boolean?
    ) -> Unit,
    onDeleteAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    var weightText by remember(profile.weightKg) {
        mutableStateOf(
            if (profile.weightKg % 1.0 == 0.0) profile.weightKg.toInt().toString()
            else profile.weightKg.toString().replace('.', ',')
        )
    }
    var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
    var ageText by remember(profile.ageYears) { mutableStateOf(profile.ageYears.toString()) }
    var pendingNotificationKey by remember { mutableStateOf<String?>(null) }
    var permissionDeniedHint by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedHint = false
            when (pendingNotificationKey) {
                "05" -> onUpdateProfile(null, null, null, null, null, null, true, null)
                "00" -> onUpdateProfile(null, null, null, null, null, null, null, true)
            }
        } else {
            permissionDeniedHint = true
        }
        pendingNotificationKey = null
    }

    fun requestOrToggleNotification(key: String, enable: Boolean) {
        if (!enable) {
            if (key == "05") onUpdateProfile(null, null, null, null, null, null, false, null)
            else onUpdateProfile(null, null, null, null, null, null, null, false)
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                pendingNotificationKey = key
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                return
            }
        }
        permissionDeniedHint = false
        if (key == "05") onUpdateProfile(null, null, null, null, null, null, true, null)
        else onUpdateProfile(null, null, null, null, null, null, null, true)
    }

    val tbw = BacCalculator.computeTotalBodyWaterLiters(profile)
    val factorR = BacCalculator.computeDistributionFactorR(profile)

    LaunchedEffect(Unit) {
        // Keep hint reset on entry
        permissionDeniedHint = false
    }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Profil & Alarme",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary
                    )
                    Text(
                        text = "Erweiterte Watson-Parameter & lokale Erinnerungen",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // Live Watson parameters summary card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, MintCyan.copy(alpha = 0.30f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Körperwasser (Watson)",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "${"%.1f".format(tbw).replace('.', ',')} Liter",
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = MintCyan
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Reduktionsfaktor r",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                            Text(
                                text = "%.2f".format(factorR).replace('.', ','),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary
                            )
                        }
                    }
                }
            }

            // Body Profile inputs
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Körperdaten",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BiologicalSex.entries.forEach { sex ->
                                val selected = sex == profile.sex
                                Surface(
                                    onClick = { onUpdateProfile(null, null, sex, null, null, null, null, null) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) MintCyan.copy(alpha = 0.16f) else NightSlateVariant,
                                    border = BorderStroke(1.dp, if (selected) MintCyan else HairlineBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_sex_${sex.name.lowercase()}")
                                ) {
                                    Box(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = sex.label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) MintCyan else TextSecondary
                                        )
                                    }
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = weightText,
                                onValueChange = { raw ->
                                    weightText = raw
                                    val v = PegelFormatters.parseLocalizedDouble(raw)
                                    if (v != null && v in 35.0..220.0) {
                                        onUpdateProfile(v, null, null, null, null, null, null, null)
                                    }
                                },
                                label = { Text("Gewicht (kg)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_weight_input")
                            )
                            OutlinedTextField(
                                value = heightText,
                                onValueChange = { raw ->
                                    val digits = raw.filter { it.isDigit() }
                                    heightText = digits
                                    val v = digits.toIntOrNull()
                                    if (v != null && v in 120..230) {
                                        onUpdateProfile(null, v, null, null, null, null, null, null)
                                    }
                                },
                                label = { Text("Größe (cm)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("profile_height_input")
                            )
                        }

                        OutlinedTextField(
                            value = ageText,
                            onValueChange = { raw ->
                                val digits = raw.filter { it.isDigit() }
                                ageText = digits
                                val v = digits.toIntOrNull()
                                if (v != null && v in 16..100) {
                                    onUpdateProfile(null, null, null, v, null, null, null, null)
                                }
                            },
                            label = { Text("Alter (Jahre)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("profile_age_input")
                        )

                        // Elimination rate slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Abbaurate pro Stunde",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${PegelFormatters.formatBac(profile.eliminationRatePerHour)} ‰/h",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MintCyan
                                )
                            }
                            Slider(
                                value = profile.eliminationRatePerHour.toFloat().coerceIn(0.08f, 0.15f),
                                onValueChange = { raw ->
                                    val rounded = (raw * 100.0).roundToInt() / 100.0
                                    onUpdateProfile(null, null, null, null, null, rounded, null, null)
                                },
                                valueRange = 0.08f..0.15f,
                                steps = 6,
                                colors = SliderDefaults.colors(
                                    thumbColor = MintCyan,
                                    activeTrackColor = MintCyan
                                ),
                                modifier = Modifier.testTag("profile_elim_rate_slider")
                            )
                            Text(
                                text = "Konservativ & empfohlen: 0,10 ‰/h · Höhere Werte können zu optimistisch sein.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }

            // Notifications card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.NotificationsActive,
                                contentDescription = null,
                                tint = AmberGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Benachrichtigungen",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hinweis bei 0,5 ‰",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Erinnert dich, sobald dein Wert wieder unter 0,5 ‰ sinkt.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = profile.notifyAt05,
                                onCheckedChange = { requestOrToggleNotification("05", it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = AmberGold),
                                modifier = Modifier.testTag("toggle_notify_05")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Hinweis bei 0,0 ‰",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Erinnert dich, sobald du rechnerisch nüchtern bist.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            Switch(
                                checked = profile.notifyAt00,
                                onCheckedChange = { requestOrToggleNotification("00", it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = MintCyan),
                                modifier = Modifier.testTag("toggle_notify_00")
                            )
                        }

                        if (permissionDeniedHint) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(CoralRed.copy(alpha = 0.14f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = CoralRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Bitte Benachrichtigungen in den Android-App-Einstellungen erlauben.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CoralRed
                                )
                            }
                        }
                    }
                }
            }

            // Privacy & Disclaimer Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = NightSlateSurface,
                    border = BorderStroke(1.dp, HairlineBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Security,
                                contentDescription = null,
                                tint = MintCyan,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "100 % Lokal & Privat",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                        }
                        Text(
                            text = stringResource(R.string.disclaimer_full),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Reset Data Action
            item {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, CoralRed.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CoralRed),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("delete_all_data_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteForever,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Alle Drink-Einträge löschen")
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = NightSlateElevated,
            title = { Text("Alle Einträge löschen?", color = TextPrimary) },
            text = {
                Text(
                    "Dein gesamter Drink-Verlauf und geplante Erinnerungen werden unwiderruflich entfernt. Deine Favoriten bleiben erhalten.",
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteAllData()
                        showDeleteConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CoralRed)
                ) {
                    Text("Löschen")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Abbrechen")
                }
            }
        )
    }
}
