package com.example.data

enum class DrinkCategory(val label: String, val defaultVolumeMl: Int, val defaultAbv: Double) {
    BEER("Bier", 500, 5.0),
    WINE("Wein", 200, 12.0),
    SHOT("Shot", 20, 40.0),
    LONGDRINK("Longdrink", 300, 10.0),
    OTHER("Sonstiges", 250, 7.0)
}

enum class StomachState(
    val label: String,
    val shortLabel: String,
    val absorptionMinutes: Double,
    val resorptionFactor: Double
) {
    EMPTY("Nüchtern (leer)", "Leer", 30.0, 0.90),
    NORMAL("Normal gegessen", "Normal", 60.0, 0.82),
    FULL("Reichlich gegessen", "Voll", 105.0, 0.72)
}

enum class BiologicalSex(val label: String) {
    MALE("Männlich"),
    FEMALE("Weiblich"),
    DIVERSE("Divers")
}

data class UserProfile(
    val weightKg: Double = 75.0,
    val heightCm: Int = 176,
    val sex: BiologicalSex = BiologicalSex.MALE,
    val ageYears: Int = 26,
    val defaultStomachState: StomachState = StomachState.NORMAL,
    val eliminationRatePerHour: Double = 0.12,
    val notifyAt05: Boolean = false,
    val notifyAt00: Boolean = false,
    val onboardingDone: Boolean = false
)

enum class BacTrend {
    SOBER,
    RISING,
    PEAK,
    FALLING
}

data class BacCurvePoint(
    val timestampMillis: Long,
    val bac: Double
)

data class BacSnapshot(
    val nowMillis: Long,
    val currentBac: Double,
    val peakBac: Double,
    val peakTimeMillis: Long?,
    val isPeakInFuture: Boolean,
    val deltaToPeak: Double,
    val trend: BacTrend,
    val crosses05UpMillis: Long?,
    val fallsUnder05Millis: Long?,
    val reaches00Millis: Long?,
    val curvePoints: List<BacCurvePoint>,
    val activeDrinkMarkers: List<BacCurvePoint>,
    val activeDrinkCount: Int,
    val totalEveningCost: Double,
    val totalPureAlcoholGrams: Double,
    val sessionStartMillis: Long?,
    val distributionFactorR: Double
) {
    companion object {
        fun sober(nowMillis: Long, r: Double = 0.68): BacSnapshot = BacSnapshot(
            nowMillis = nowMillis,
            currentBac = 0.0,
            peakBac = 0.0,
            peakTimeMillis = null,
            isPeakInFuture = false,
            deltaToPeak = 0.0,
            trend = BacTrend.SOBER,
            crosses05UpMillis = null,
            fallsUnder05Millis = null,
            reaches00Millis = null,
            curvePoints = emptyList(),
            activeDrinkMarkers = emptyList(),
            activeDrinkCount = 0,
            totalEveningCost = 0.0,
            totalPureAlcoholGrams = 0.0,
            sessionStartMillis = null,
            distributionFactorR = r
        )
    }
}

data class DrinkEntry(
    val id: Long = 0,
    val name: String,
    val category: DrinkCategory,
    val volumeMl: Int,
    val alcoholPercent: Double,
    val priceEuro: Double,
    val timestampMillis: Long,
    val stomachState: StomachState
) {
    val pureAlcoholGrams: Double
        get() = volumeMl * (alcoholPercent / 100.0) * 0.789
}

data class FavoriteDrink(
    val id: Long = 0,
    val name: String,
    val category: DrinkCategory,
    val volumeMl: Int,
    val alcoholPercent: Double,
    val defaultPriceEuro: Double,
    val isBuiltIn: Boolean = false,
    val sortOrder: Int = 100
)

data class EveningSessionSummary(
    val id: Long,
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val drinks: List<DrinkEntry>,
    val peakBac: Double,
    val peakTimeMillis: Long,
    val totalCostEuro: Double,
    val totalPureAlcoholGrams: Double
)

enum class StatMetric(val label: String) {
    DRINKS("Drinks"),
    COST("Kosten (€)"),
    PEAK("Peak (‰)")
}

data class DailyStatPoint(
    val dayLabel: String,
    val dayStartMillis: Long,
    val drinkCount: Int,
    val totalCostEuro: Double,
    val maxPeakBac: Double,
    val totalAlcoholGrams: Double
)
