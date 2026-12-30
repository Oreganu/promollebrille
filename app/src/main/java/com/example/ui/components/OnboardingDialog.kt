package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.BiologicalSex
import com.example.data.StomachState
import com.example.data.UserProfile
import com.example.ui.PegelFormatters
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.MintCyan
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.NightSlateVariant
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingDialog(
    initialProfile: UserProfile,
    onComplete: (weightKg: Double, heightCm: Int, sex: BiologicalSex, ageYears: Int, stomach: StomachState) -> Unit,
    onSkip: () -> Unit
) {
    var weightText by remember { mutableStateOf(initialProfile.weightKg.toInt().toString()) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.toString()) }
    var ageText by remember { mutableStateOf(initialProfile.ageYears.toString()) }
    var sex by remember { mutableStateOf(initialProfile.sex) }
    var stomach by remember { mutableStateOf(initialProfile.defaultStomachState) }

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_night_wave_1798648660340)
    } else {
        null
    }

    Dialog(
        onDismissRequest = onSkip,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            shape = RoundedCornerShape(26.dp),
            color = NightSlateSurface,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f)
                        .clip(RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp))
                ) {
                    AsyncImage(
                        model = R.drawable.img_night_wave_1798648660340,
                        contentDescription = stringResource(R.string.cd_night_wave_banner),
                        placeholder = previewPainter,
                        error = previewPainter,
                        modifier = Modifier.fillMaxWidth(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        ObsidianBackground.copy(alpha = 0.1f),
                                        NightSlateSurface
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(horizontal = 20.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Willkommen bei Pegel",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "100 % lokal auf deinem Gerät — kein Konto nötig",
                            style = MaterialTheme.typography.bodySmall,
                            color = MintCyan
                        )
                    }
                }

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Für die genaue Watson-Berechnung brauchen wir kurz deine Eckdaten (jederzeit im Profil änderbar).",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    // Sex selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BiologicalSex.entries.forEach { option ->
                            val selected = option == sex
                            Surface(
                                onClick = { sex = option },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MintCyan.copy(alpha = 0.18f) else NightSlateVariant,
                                border = BorderStroke(1.dp, if (selected) MintCyan else HairlineBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = option.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MintCyan else TextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = { weightText = it },
                            label = { Text("Gewicht (kg)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_weight_input")
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = { heightText = it.filter { ch -> ch.isDigit() } },
                            label = { Text("Größe (cm)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_height_input")
                        )
                    }

                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { ageText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Alter (optional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StomachState.entries.forEach { st ->
                            val selected = st == stomach
                            Surface(
                                onClick = { stomach = st },
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) MintCyan.copy(alpha = 0.16f) else NightSlateVariant,
                                border = BorderStroke(1.dp, if (selected) MintCyan else HairlineBorder),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier.padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = st.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) MintCyan else TextSecondary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = stringResource(R.string.disclaimer_short),
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onSkip,
                            modifier = Modifier.testTag("onboarding_skip_button")
                        ) {
                            Text("Später")
                        }
                        Button(
                            onClick = {
                                val w = PegelFormatters.parseLocalizedDouble(weightText) ?: 75.0
                                val h = heightText.toIntOrNull() ?: 176
                                val a = ageText.toIntOrNull() ?: 26
                                onComplete(
                                    w.coerceIn(35.0, 220.0),
                                    h.coerceIn(120, 230),
                                    sex,
                                    a.coerceIn(16, 100),
                                    stomach
                                )
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MintCyan,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("onboarding_start_button")
                        ) {
                            Text(
                                text = "Los geht’s",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }
    }
}
