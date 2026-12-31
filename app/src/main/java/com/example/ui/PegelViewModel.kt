package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BacSnapshot
import com.example.data.BiologicalSex
import com.example.data.DailyStatPoint
import com.example.data.DrinkCategory
import com.example.data.DrinkEntry
import com.example.data.EveningSessionSummary
import com.example.data.FavoriteDrink
import com.example.data.PegelRepository
import com.example.data.StatMetric
import com.example.data.StomachState
import com.example.data.UserProfile
import com.example.domain.BacCalculator
import com.example.notifications.BacAlertScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class PegelUiState(
    val isLoading: Boolean = true,
    val nowMillis: Long = System.currentTimeMillis(),
    val profile: UserProfile = UserProfile(),
    val snapshot: BacSnapshot = BacSnapshot.sober(System.currentTimeMillis()),
    val allDrinks: List<DrinkEntry> = emptyList(),
    val currentSessionDrinks: List<DrinkEntry> = emptyList(),
    val favorites: List<FavoriteDrink> = emptyList(),
    val sessions: List<EveningSessionSummary> = emptyList(),
    val weeklyStats: List<DailyStatPoint> = emptyList(),
    val selectedStatMetric: StatMetric = StatMetric.DRINKS
) {
    val weeklyDrinkCount: Int get() = weeklyStats.sumOf { it.drinkCount }
    val weeklyCostEuro: Double get() = weeklyStats.sumOf { it.totalCostEuro }
    val weeklyMaxPeak: Double get() = weeklyStats.maxOfOrNull { it.maxPeakBac } ?: 0.0
}

sealed interface PegelEvent {
    data class SnackbarMessage(
        val message: String,
        val undoDrink: DrinkEntry? = null
    ) : PegelEvent
}

class PegelViewModel(
    private val repository: PegelRepository,
    private val alertScheduler: BacAlertScheduler
) : ViewModel() {

    private val nowTicker = MutableStateFlow(System.currentTimeMillis())
    private val selectedMetric = MutableStateFlow(StatMetric.DRINKS)

    private val _events = MutableSharedFlow<PegelEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    // Re-group historical sessions only when drinks or profile change (not on every 30s clock tick)
    private val sessionsFlow = combine(
        repository.allDrinks,
        repository.userProfile
    ) { drinks, profile ->
        Triple(drinks, profile, BacCalculator.groupIntoSessions(drinks, profile))
    }.flowOn(Dispatchers.Default)

    val uiState: StateFlow<PegelUiState> = combine(
        sessionsFlow,
        repository.allFavorites,
        nowTicker,
        selectedMetric
    ) { (drinks, profile, sessions), favorites, now, metric ->
        val snapshot = BacCalculator.calculateLiveSnapshot(
            allDrinks = drinks,
            profile = profile,
            nowMillis = now,
            precomputedSessions = sessions
        )
        val weeklyStats = BacCalculator.buildLast7DaysStats(drinks, sessions, now)

        val currentDrinks = if (snapshot.sessionStartMillis != null) {
            sessions.firstOrNull { it.startTimeMillis == snapshot.sessionStartMillis }?.drinks
                ?: emptyList()
        } else {
            // Show drinks from the last 12h so newly deleted/past items remain accessible if needed
            val cutoff = now - 12 * 60 * 60 * 1000L
            drinks.filter { it.timestampMillis >= cutoff }
        }

        PegelUiState(
            isLoading = false,
            nowMillis = now,
            profile = profile,
            snapshot = snapshot,
            allDrinks = drinks,
            currentSessionDrinks = currentDrinks,
            favorites = favorites,
            sessions = sessions,
            weeklyStats = weeklyStats,
            selectedStatMetric = metric
        )
    }.flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = PegelUiState()
        )

    init {
        viewModelScope.launch {
            repository.ensureDefaultFavorites()
        }

        // Minute ticker so current BAC, countdowns, and curve cursor stay live
        viewModelScope.launch {
            while (isActive) {
                delay(30_000L)
                nowTicker.value = System.currentTimeMillis()
            }
        }

        // Keep scheduled local notifications aligned with live curve & user preferences
        viewModelScope.launch {
            uiState.collect { state ->
                if (!state.isLoading) {
                    alertScheduler.syncAlerts(state.snapshot, state.profile)
                }
            }
        }
    }

    fun refreshNow() {
        nowTicker.value = System.currentTimeMillis()
    }

    fun setStatMetric(metric: StatMetric) {
        selectedMetric.value = metric
    }

    fun addDrink(
        name: String,
        category: DrinkCategory,
        volumeMl: Int,
        alcoholPercent: Double,
        priceEuro: Double,
        timestampMillis: Long,
        stomachState: StomachState
    ) {
        viewModelScope.launch {
            val entry = DrinkEntry(
                name = name.trim().ifEmpty { category.label },
                category = category,
                volumeMl = volumeMl.coerceIn(5, 5000),
                alcoholPercent = alcoholPercent.coerceIn(0.0, 96.0),
                priceEuro = priceEuro.coerceAtLeast(0.0),
                timestampMillis = timestampMillis,
                stomachState = stomachState
            )
            repository.addDrink(entry)
            nowTicker.value = System.currentTimeMillis()
            _events.tryEmit(
                PegelEvent.SnackbarMessage("${entry.name} eingetragen (${PegelFormatters.formatVolume(entry.volumeMl)})")
            )
        }
    }

    fun updateDrink(entry: DrinkEntry) {
        viewModelScope.launch {
            repository.updateDrink(entry)
            nowTicker.value = System.currentTimeMillis()
            _events.tryEmit(PegelEvent.SnackbarMessage("${entry.name} aktualisiert"))
        }
    }

    fun deleteDrink(entry: DrinkEntry) {
        viewModelScope.launch {
            repository.deleteDrinkById(entry.id)
            nowTicker.value = System.currentTimeMillis()
            _events.tryEmit(
                PegelEvent.SnackbarMessage(
                    message = "${entry.name} gelöscht",
                    undoDrink = entry
                )
            )
        }
    }

    fun undoDeleteDrink(entry: DrinkEntry) {
        viewModelScope.launch {
            repository.addDrink(entry.copy(id = 0))
            nowTicker.value = System.currentTimeMillis()
        }
    }

    fun addFavorite(
        name: String,
        category: DrinkCategory,
        volumeMl: Int,
        alcoholPercent: Double,
        defaultPriceEuro: Double
    ) {
        viewModelScope.launch {
            repository.addFavorite(
                FavoriteDrink(
                    name = name.trim().ifEmpty { category.label },
                    category = category,
                    volumeMl = volumeMl.coerceIn(5, 5000),
                    alcoholPercent = alcoholPercent.coerceIn(0.0, 96.0),
                    defaultPriceEuro = defaultPriceEuro.coerceAtLeast(0.0),
                    isBuiltIn = false,
                    sortOrder = 50
                )
            )
            _events.tryEmit(PegelEvent.SnackbarMessage("Favorit „${name.trim()}“ gespeichert"))
        }
    }

    fun updateFavorite(favorite: FavoriteDrink) {
        viewModelScope.launch {
            repository.updateFavorite(favorite)
            _events.tryEmit(PegelEvent.SnackbarMessage("Favorit „${favorite.name}“ aktualisiert"))
        }
    }

    fun deleteFavorite(favorite: FavoriteDrink) {
        viewModelScope.launch {
            repository.deleteFavoriteById(favorite.id)
            _events.tryEmit(PegelEvent.SnackbarMessage("Favorit „${favorite.name}“ entfernt"))
        }
    }

    fun updateProfile(
        weightKg: Double? = null,
        heightCm: Int? = null,
        sex: BiologicalSex? = null,
        ageYears: Int? = null,
        defaultStomachState: StomachState? = null,
        eliminationRatePerHour: Double? = null,
        notifyAt05: Boolean? = null,
        notifyAt00: Boolean? = null,
        onboardingDone: Boolean? = null
    ) {
        viewModelScope.launch {
            repository.updateProfile { current ->
                current.copy(
                    weightKg = weightKg ?: current.weightKg,
                    heightCm = heightCm ?: current.heightCm,
                    sex = sex ?: current.sex,
                    ageYears = ageYears ?: current.ageYears,
                    defaultStomachState = defaultStomachState ?: current.defaultStomachState,
                    eliminationRatePerHour = eliminationRatePerHour ?: current.eliminationRatePerHour,
                    notifyAt05 = notifyAt05 ?: current.notifyAt05,
                    notifyAt00 = notifyAt00 ?: current.notifyAt00,
                    onboardingDone = onboardingDone ?: current.onboardingDone
                )
            }
            nowTicker.value = System.currentTimeMillis()
        }
    }

    fun deleteAllData() {
        viewModelScope.launch {
            repository.deleteAllDrinks()
            alertScheduler.cancelAll()
            nowTicker.value = System.currentTimeMillis()
            _events.tryEmit(PegelEvent.SnackbarMessage("Alle Drink-Einträge gelöscht"))
        }
    }

    class Factory(
        private val repository: PegelRepository,
        private val alertScheduler: BacAlertScheduler
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return PegelViewModel(repository, alertScheduler) as T
        }
    }
}
