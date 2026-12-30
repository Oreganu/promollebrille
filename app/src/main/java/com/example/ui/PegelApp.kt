package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.DrinkCategory
import com.example.ui.components.AddEditDrinkSheet
import com.example.ui.components.DrinkSheetSeed
import com.example.ui.components.OnboardingDialog
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DrinksScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.MintCyan
import com.example.ui.theme.MintCyanContainer
import com.example.ui.theme.NightSlateSurface
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

enum class PegelTab(
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    PEGEL(R.string.nav_pegel, Icons.Rounded.Speed, Icons.Outlined.Speed, "nav_pegel"),
    DRINKS(R.string.nav_drinks, Icons.Rounded.LocalBar, Icons.Outlined.LocalBar, "nav_drinks"),
    HISTORY(R.string.nav_history, Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_history"),
    PROFILE(R.string.nav_profile, Icons.Rounded.Person, Icons.Outlined.Person, "nav_profile")
}

@Composable
fun PegelApp(viewModel: PegelViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var currentTab by remember { mutableStateOf(PegelTab.PEGEL) }
    var drinkSheetSeed by remember { mutableStateOf<DrinkSheetSeed?>(null) }

    // Allow system Back from secondary tabs to return cleanly to Pegel home tab
    if (currentTab != PegelTab.PEGEL) {
        BackHandler { currentTab = PegelTab.PEGEL }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is PegelEvent.SnackbarMessage -> {
                    val result = snackbarHostState.showSnackbar(
                        message = event.message,
                        actionLabel = if (event.undoDrink != null) "Rückgängig" else null,
                        duration = SnackbarDuration.Short
                    )
                    if (result == SnackbarResult.ActionPerformed && event.undoDrink != null) {
                        viewModel.undoDeleteDrink(event.undoDrink)
                    }
                }
            }
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianBackground,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (currentTab == PegelTab.PEGEL || currentTab == PegelTab.DRINKS) {
                    FloatingActionButton(
                        onClick = {
                            drinkSheetSeed = DrinkSheetSeed(
                                name = DrinkCategory.BEER.label,
                                category = DrinkCategory.BEER,
                                volumeMl = DrinkCategory.BEER.defaultVolumeMl,
                                alcoholPercent = DrinkCategory.BEER.defaultAbv,
                                priceEuro = 4.50,
                                timestampMillis = System.currentTimeMillis(),
                                stomachState = uiState.profile.defaultStomachState
                            )
                        },
                        containerColor = MintCyan,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier.testTag("fab_add_drink")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.cd_add_drink),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = NightSlateSurface,
                        windowInsets = WindowInsets.navigationBars,
                        tonalElevation = 0.dp
                    ) {
                        PegelTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MintCyan,
                                    selectedTextColor = MintCyan,
                                    indicatorColor = MintCyanContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = NightSlateSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        PegelTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MintCyan,
                                    selectedTextColor = MintCyan,
                                    indicatorColor = MintCyanContainer,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            PegelTab.PEGEL -> DashboardScreen(
                                uiState = uiState,
                                onQuickAddInstant = { fav ->
                                    viewModel.addDrink(
                                        name = fav.name,
                                        category = fav.category,
                                        volumeMl = fav.volumeMl,
                                        alcoholPercent = fav.alcoholPercent,
                                        priceEuro = fav.defaultPriceEuro,
                                        timestampMillis = System.currentTimeMillis(),
                                        stomachState = uiState.profile.defaultStomachState
                                    )
                                },
                                onQuickAddCustomize = { fav ->
                                    drinkSheetSeed = DrinkSheetSeed.fromFavorite(
                                        fav = fav,
                                        stomachState = uiState.profile.defaultStomachState,
                                        nowMillis = System.currentTimeMillis()
                                    )
                                },
                                onChangeStomachDefault = { state ->
                                    viewModel.updateProfile(defaultStomachState = state)
                                },
                                onOpenDrinksTab = { currentTab = PegelTab.DRINKS }
                            )

                            PegelTab.DRINKS -> DrinksScreen(
                                uiState = uiState,
                                onEditDrink = { entry ->
                                    drinkSheetSeed = DrinkSheetSeed.fromEntry(entry)
                                },
                                onDeleteDrink = { entry -> viewModel.deleteDrink(entry) },
                                onAddFromFavorite = { fav ->
                                    viewModel.addDrink(
                                        name = fav.name,
                                        category = fav.category,
                                        volumeMl = fav.volumeMl,
                                        alcoholPercent = fav.alcoholPercent,
                                        priceEuro = fav.defaultPriceEuro,
                                        timestampMillis = System.currentTimeMillis(),
                                        stomachState = uiState.profile.defaultStomachState
                                    )
                                },
                                onCreateFavorite = { name, cat, ml, abv, price ->
                                    viewModel.addFavorite(name, cat, ml, abv, price)
                                },
                                onUpdateFavorite = { fav -> viewModel.updateFavorite(fav) },
                                onDeleteFavorite = { fav -> viewModel.deleteFavorite(fav) }
                            )

                            PegelTab.HISTORY -> HistoryScreen(
                                uiState = uiState,
                                onSelectMetric = { viewModel.setStatMetric(it) }
                            )

                            PegelTab.PROFILE -> ProfileScreen(
                                profile = uiState.profile,
                                onUpdateProfile = { w, h, s, a, st, el, n05, n00 ->
                                    viewModel.updateProfile(
                                        weightKg = w,
                                        heightCm = h,
                                        sex = s,
                                        ageYears = a,
                                        defaultStomachState = st,
                                        eliminationRatePerHour = el,
                                        notifyAt05 = n05,
                                        notifyAt00 = n00
                                    )
                                },
                                onDeleteAllData = { viewModel.deleteAllData() }
                            )
                        }
                    }
                }
            }
        }
    }

    // Add/Edit Drink Bottom Sheet
    drinkSheetSeed?.let { seed ->
        AddEditDrinkSheet(
            seed = seed,
            onDismiss = { drinkSheetSeed = null },
            onSave = { name, cat, ml, abv, price, ts, stomach, saveFav ->
                val existing = seed.existingEntry
                if (existing != null) {
                    viewModel.updateDrink(
                        existing.copy(
                            name = name,
                            category = cat,
                            volumeMl = ml,
                            alcoholPercent = abv,
                            priceEuro = price,
                            timestampMillis = ts,
                            stomachState = stomach
                        )
                    )
                } else {
                    viewModel.addDrink(
                        name = name,
                        category = cat,
                        volumeMl = ml,
                        alcoholPercent = abv,
                        priceEuro = price,
                        timestampMillis = ts,
                        stomachState = stomach
                    )
                    if (saveFav) {
                        viewModel.addFavorite(name, cat, ml, abv, price)
                    }
                }
                drinkSheetSeed = null
            }
        )
    }

    // First-launch Onboarding setup dialog
    if (!uiState.isLoading && !uiState.profile.onboardingDone) {
        OnboardingDialog(
            initialProfile = uiState.profile,
            onComplete = { weight, height, sex, age, stomach ->
                viewModel.updateProfile(
                    weightKg = weight,
                    heightCm = height,
                    sex = sex,
                    ageYears = age,
                    defaultStomachState = stomach,
                    onboardingDone = true
                )
            },
            onSkip = {
                viewModel.updateProfile(onboardingDone = true)
            }
        )
    }
}
