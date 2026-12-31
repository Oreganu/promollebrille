package com.example.domain

import com.example.data.BacCurvePoint
import com.example.data.BacSnapshot
import com.example.data.BacTrend
import com.example.data.BiologicalSex
import com.example.data.DailyStatPoint
import com.example.data.DrinkEntry
import com.example.data.EveningSessionSummary
import com.example.data.UserProfile
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max

/**
 * Pure Kotlin BAC engine combining:
 * - Watson Total Body Water (TBW) formula for personalized distribution volume (weight, height, sex, age)
 * - Raised-cosine absorption kinetics scaled by stomach fullness per drink
 * - Linear elimination starting whenever BAC > 0
 */
object BacCalculator {

    private const val MINUTE_MS = 60_000L
    private const val SIM_STEP_MIN = 2.0
    private const val CHART_SAMPLE_EVERY_STEPS = 3 // every 6 minutes for crisp smooth curve
    private const val THRESHOLD_LEGAL = 0.5
    private const val THRESHOLD_ZERO = 0.005

    /** Computes personalized Total Body Water in liters using Watson formula. */
    fun computeTotalBodyWaterLiters(profile: UserProfile): Double {
        val maleTbw = 2.447 - 0.09156 * profile.ageYears +
            0.1074 * profile.heightCm + 0.3362 * profile.weightKg
        val femaleTbw = -2.097 + 0.1069 * profile.heightCm + 0.2466 * profile.weightKg
        return when (profile.sex) {
            BiologicalSex.MALE -> maleTbw
            BiologicalSex.FEMALE -> femaleTbw
            BiologicalSex.DIVERSE -> (maleTbw + femaleTbw) / 2.0
        }.coerceAtLeast(15.0)
    }

    /** Widmark-compatible distribution volume (r * weightKg) derived from Watson TBW. */
    fun computeDistributionVolumeKg(profile: UserProfile): Double {
        val tbw = computeTotalBodyWaterLiters(profile)
        val rawVolume = tbw / 0.84
        return rawVolume.coerceIn(profile.weightKg * 0.45, profile.weightKg * 0.85)
    }

    /** Equivalent Widmark reduction factor r (typically ~0.55–0.73). */
    fun computeDistributionFactorR(profile: UserProfile): Double {
        return computeDistributionVolumeKg(profile) / profile.weightKg.coerceAtLeast(1.0)
    }

    /** Raised-cosine cumulative absorption fraction for normalized progress u in [0, 1]. */
    private fun absorptionFraction(u: Double): Double {
        val clamped = u.coerceIn(0.0, 1.0)
        return 0.5 * (1.0 - cos(PI * clamped))
    }

    private data class SimDrink(
        val drink: DrinkEntry,
        val startMin: Double,
        val endMin: Double,
        val peakContribution: Double
    )

    private fun prepareSimDrinks(
        drinks: List<DrinkEntry>,
        originMillis: Long,
        distributionVolumeKg: Double
    ): List<SimDrink> {
        return drinks.map { drink ->
            val startMin = (drink.timestampMillis - originMillis) / MINUTE_MS.toDouble()
            val durationMin = drink.stomachState.absorptionMinutes
            val effectiveGrams = drink.pureAlcoholGrams * drink.stomachState.resorptionFactor
            SimDrink(
                drink = drink,
                startMin = startMin,
                endMin = startMin + durationMin,
                peakContribution = effectiveGrams / distributionVolumeKg
            )
        }
    }

    /**
     * Groups all logged drinks into coherent evening sessions.
     * Drinks belong to the same session as long as BAC has not dropped back to 0.0‰
     * with no remaining unabsorbed alcohol.
     */
    fun groupIntoSessions(
        allDrinks: List<DrinkEntry>,
        profile: UserProfile
    ): List<EveningSessionSummary> {
        if (allDrinks.isEmpty()) return emptyList()
        val sorted = allDrinks.sortedBy { it.timestampMillis }
        val distVol = computeDistributionVolumeKg(profile)
        val elimPerMin = profile.eliminationRatePerHour / 60.0

        val rawGroups = mutableListOf<MutableList<DrinkEntry>>()
        var currentGroup = mutableListOf<DrinkEntry>()
        var currentGroupEnd = 0L

        for (drink in sorted) {
            if (currentGroup.isEmpty()) {
                currentGroup.add(drink)
                currentGroupEnd = estimateGroupZeroMillis(currentGroup, distVol, elimPerMin)
                continue
            }
            // Fast path: more than 36h after the last drink is guaranteed to be a new session
            val lastDrinkTs = currentGroup.last().timestampMillis
            if (drink.timestampMillis > lastDrinkTs + 36 * 60 * MINUTE_MS ||
                drink.timestampMillis > currentGroupEnd + 60 * MINUTE_MS
            ) {
                rawGroups.add(currentGroup)
                currentGroup = mutableListOf(drink)
                currentGroupEnd = estimateGroupZeroMillis(currentGroup, distVol, elimPerMin)
            } else {
                currentGroup.add(drink)
                // Stack added elimination time conservatively (O(1) per drink) so consecutive drinks stay grouped
                val addedElimMs = ((drink.pureAlcoholGrams * drink.stomachState.resorptionFactor / distVol) / elimPerMin * MINUTE_MS).toLong()
                val baseEnd = max(currentGroupEnd, drink.timestampMillis)
                val absEnd = drink.timestampMillis + (drink.stomachState.absorptionMinutes * MINUTE_MS).toLong()
                currentGroupEnd = max(baseEnd + addedElimMs, absEnd)
            }
        }
        if (currentGroup.isNotEmpty()) rawGroups.add(currentGroup)

        return rawGroups.mapIndexed { idx, group ->
            val origin = group.first().timestampMillis
            val sim = simulateDrinks(group, origin, distVol, elimPerMin)
            EveningSessionSummary(
                id = origin + idx,
                startTimeMillis = origin,
                endTimeMillis = sim.zeroTimeMillis ?: group.last().timestampMillis,
                drinks = group.sortedByDescending { it.timestampMillis },
                peakBac = sim.peakBac,
                peakTimeMillis = sim.peakTimeMillis,
                totalCostEuro = group.sumOf { it.priceEuro },
                totalPureAlcoholGrams = group.sumOf { it.pureAlcoholGrams }
            )
        }.sortedByDescending { it.startTimeMillis }
    }

    private data class GroupSimulation(
        val points: List<BacCurvePoint>,
        val peakBac: Double,
        val peakTimeMillis: Long,
        val zeroTimeMillis: Long?
    )

    private fun estimateGroupZeroMillis(
        group: List<DrinkEntry>,
        distVol: Double,
        elimPerMin: Double
    ): Long {
        val origin = group.first().timestampMillis
        val sim = simulateDrinks(group, origin, distVol, elimPerMin)
        return sim.zeroTimeMillis ?: group.last().timestampMillis
    }

    private fun simulateDrinks(
        drinks: List<DrinkEntry>,
        originMillis: Long,
        distVol: Double,
        elimPerMin: Double
    ): GroupSimulation {
        if (drinks.isEmpty()) {
            return GroupSimulation(emptyList(), 0.0, originMillis, originMillis)
        }
        val simDrinks = prepareSimDrinks(drinks, originMillis, distVol)
        val lastAbsorptionEndMin = simDrinks.maxOf { it.endMin }
        val maxMinutes = (lastAbsorptionEndMin + 48 * 60.0).coerceAtLeast(180.0)

        val points = mutableListOf<BacCurvePoint>()
        // Baseline point 15 minutes before first drink
        points.add(BacCurvePoint(originMillis - 15 * MINUTE_MS, 0.0))
        points.add(BacCurvePoint(originMillis, 0.0))

        var bac = 0.0
        var peakBac = 0.0
        var peakTimeMillis = originMillis
        var zeroTimeMillis: Long? = null
        var stepIndex = 0
        var t = 0.0

        while (t < maxMinutes) {
            val nextT = t + SIM_STEP_MIN
            var absorbed = 0.0
            for (sd in simDrinks) {
                if (nextT >= sd.startMin && t <= sd.endMin) {
                    val dur = sd.endMin - sd.startMin
                    val fPrev = absorptionFraction((t - sd.startMin) / dur)
                    val fNext = absorptionFraction((nextT - sd.startMin) / dur)
                    absorbed += sd.peakContribution * (fNext - fPrev)
                }
            }
            val nextBac = max(0.0, bac + absorbed - elimPerMin * SIM_STEP_MIN)
            val ts = originMillis + (nextT * MINUTE_MS).toLong()

            if (nextBac > peakBac) {
                peakBac = nextBac
                peakTimeMillis = ts
            }

            stepIndex++
            if (stepIndex % CHART_SAMPLE_EVERY_STEPS == 0 || (bac > 0.0 && nextBac <= 0.0001)) {
                points.add(BacCurvePoint(ts, nextBac))
            }

            bac = nextBac
            t = nextT

            if (t > lastAbsorptionEndMin && bac <= 0.0001) {
                zeroTimeMillis = ts
                // Add calm 18-minute tail at 0.0‰ for visual readability
                points.add(BacCurvePoint(ts + 18 * MINUTE_MS, 0.0))
                break
            }
        }

        return GroupSimulation(
            points = points,
            peakBac = peakBac,
            peakTimeMillis = peakTimeMillis,
            zeroTimeMillis = zeroTimeMillis
        )
    }

    /**
     * Calculates the live snapshot at [nowMillis] for the active drinking session (if any).
     * Accepts optional [precomputedSessions] to avoid re-grouping the full history on every tick.
     */
    fun calculateLiveSnapshot(
        allDrinks: List<DrinkEntry>,
        profile: UserProfile,
        nowMillis: Long,
        precomputedSessions: List<EveningSessionSummary>? = null
    ): BacSnapshot {
        val factorR = computeDistributionFactorR(profile)
        if (allDrinks.isEmpty()) return BacSnapshot.sober(nowMillis, factorR)

        val distVol = computeDistributionVolumeKg(profile)
        val elimPerMin = profile.eliminationRatePerHour / 60.0
        val sessions = precomputedSessions ?: groupIntoSessions(allDrinks, profile)

        // Active session: either still above 0 at nowMillis, has drinks within last 30 min after 0,
        // or contains a drink in the very near future/just logged
        val activeSession = sessions.firstOrNull { session ->
            val maxDrinkTs = session.drinks.maxOf { it.timestampMillis }
            nowMillis <= session.endTimeMillis + 15 * MINUTE_MS || nowMillis - maxDrinkTs <= 30 * MINUTE_MS
        } ?: return BacSnapshot.sober(nowMillis, factorR)

        val sortedDrinks = activeSession.drinks.sortedBy { it.timestampMillis }
        val originMillis = sortedDrinks.first().timestampMillis
        val simDrinks = prepareSimDrinks(sortedDrinks, originMillis, distVol)
        val lastAbsorptionEndMin = simDrinks.maxOf { it.endMin }
        val maxMinutes = (lastAbsorptionEndMin + 48 * 60.0).coerceAtLeast(180.0)

        var bac = 0.0
        var prevBac = 0.0
        var t = 0.0
        var stepIndex = 0
        var currentBac = 0.0
        var slopeAtNow = 0.0
        var capturedNow = nowMillis <= originMillis

        var overallPeak = 0.0
        var overallPeakTs = originMillis
        var futurePeak = 0.0
        var futurePeakTs = nowMillis

        var crosses05UpTs: Long? = null
        var fallsUnder05Ts: Long? = null
        var reaches00Ts: Long? = null

        val curvePoints = mutableListOf<BacCurvePoint>()
        curvePoints.add(BacCurvePoint(originMillis - 12 * MINUTE_MS, 0.0))
        curvePoints.add(BacCurvePoint(originMillis, 0.0))

        val drinkMarkerMap = mutableMapOf<Long, Double>()
        for (d in sortedDrinks) {
            if (d.timestampMillis <= originMillis) drinkMarkerMap[d.timestampMillis] = 0.0
        }

        while (t < maxMinutes) {
            val prevT = t
            val nextT = t + SIM_STEP_MIN
            val prevTs = originMillis + (prevT * MINUTE_MS).toLong()
            val nextTs = originMillis + (nextT * MINUTE_MS).toLong()

            var absorbed = 0.0
            for (sd in simDrinks) {
                if (nextT >= sd.startMin && prevT <= sd.endMin) {
                    val dur = sd.endMin - sd.startMin
                    val fPrev = absorptionFraction((prevT - sd.startMin) / dur)
                    val fNext = absorptionFraction((nextT - sd.startMin) / dur)
                    absorbed += sd.peakContribution * (fNext - fPrev)
                }
            }

            prevBac = bac
            val nextBac = max(0.0, bac + absorbed - elimPerMin * SIM_STEP_MIN)

            // Capture exact interpolated drink markers on the curve
            for (d in sortedDrinks) {
                if (d.timestampMillis in (prevTs + 1)..nextTs) {
                    val ratio = (d.timestampMillis - prevTs).toDouble() / (nextTs - prevTs).coerceAtLeast(1L)
                    drinkMarkerMap[d.timestampMillis] = prevBac + (nextBac - prevBac) * ratio
                }
            }

            // Capture interpolated current value at nowMillis
            if (!capturedNow && nowMillis in prevTs..nextTs) {
                val ratio = (nowMillis - prevTs).toDouble() / (nextTs - prevTs).coerceAtLeast(1L)
                currentBac = prevBac + (nextBac - prevBac) * ratio
                slopeAtNow = (nextBac - prevBac) / SIM_STEP_MIN
                futurePeak = currentBac
                futurePeakTs = nowMillis
                capturedNow = true
            }

            if (nextBac > overallPeak) {
                overallPeak = nextBac
                overallPeakTs = nextTs
            }

            if (nextTs >= nowMillis && nextBac > futurePeak) {
                futurePeak = nextBac
                futurePeakTs = nextTs
            }

            // Detect 0,5‰ crossings
            if (prevBac < THRESHOLD_LEGAL && nextBac >= THRESHOLD_LEGAL && nextTs >= nowMillis && crosses05UpTs == null) {
                crosses05UpTs = interpolateCrossingTime(prevTs, prevBac, nextTs, nextBac, THRESHOLD_LEGAL)
            }
            if (prevBac >= THRESHOLD_LEGAL && nextBac < THRESHOLD_LEGAL && nextTs >= nowMillis) {
                fallsUnder05Ts = interpolateCrossingTime(prevTs, prevBac, nextTs, nextBac, THRESHOLD_LEGAL)
            }

            stepIndex++
            if (stepIndex % CHART_SAMPLE_EVERY_STEPS == 0 || (prevBac > 0.0 && nextBac <= 0.0001)) {
                curvePoints.add(BacCurvePoint(nextTs, nextBac))
            }

            bac = nextBac
            t = nextT

            if (t > lastAbsorptionEndMin && bac <= THRESHOLD_ZERO) {
                reaches00Ts = nextTs
                curvePoints.add(BacCurvePoint(nextTs + 16 * MINUTE_MS, 0.0))
                break
            }
        }

        if (!capturedNow) {
            currentBac = 0.0
        }

        val isPeakInFuture = futurePeak > currentBac + 0.008
        val displayPeak = if (isPeakInFuture) futurePeak else overallPeak
        val displayPeakTs = if (isPeakInFuture) futurePeakTs else overallPeakTs
        val deltaToPeak = max(0.0, futurePeak - currentBac)

        val trend = when {
            currentBac <= THRESHOLD_ZERO && futurePeak <= THRESHOLD_ZERO -> BacTrend.SOBER
            slopeAtNow > 0.00035 || isPeakInFuture -> BacTrend.RISING
            abs(slopeAtNow) <= 0.00035 && currentBac > THRESHOLD_ZERO -> BacTrend.PEAK
            currentBac > THRESHOLD_ZERO -> BacTrend.FALLING
            else -> BacTrend.SOBER
        }

        // Only keep fallsUnder05Ts if peak/current actually hits or exceeds 0,5‰
        val validFallsUnder05 = if (max(currentBac, futurePeak) >= THRESHOLD_LEGAL) fallsUnder05Ts else null

        val markers = sortedDrinks.map { d ->
            BacCurvePoint(d.timestampMillis, drinkMarkerMap[d.timestampMillis] ?: 0.0)
        }

        return BacSnapshot(
            nowMillis = nowMillis,
            currentBac = currentBac,
            peakBac = displayPeak,
            peakTimeMillis = displayPeakTs,
            isPeakInFuture = isPeakInFuture,
            deltaToPeak = deltaToPeak,
            trend = trend,
            crosses05UpMillis = if (currentBac < THRESHOLD_LEGAL) crosses05UpTs else null,
            fallsUnder05Millis = validFallsUnder05,
            reaches00Millis = if (max(currentBac, futurePeak) > THRESHOLD_ZERO) reaches00Ts else null,
            curvePoints = curvePoints,
            activeDrinkMarkers = markers,
            activeDrinkCount = activeSession.drinks.size,
            totalEveningCost = activeSession.totalCostEuro,
            totalPureAlcoholGrams = activeSession.totalPureAlcoholGrams,
            sessionStartMillis = activeSession.startTimeMillis,
            distributionFactorR = factorR
        )
    }

    private fun interpolateCrossingTime(
        t1: Long,
        v1: Double,
        t2: Long,
        v2: Double,
        target: Double
    ): Long {
        val denom = v2 - v1
        if (abs(denom) < 1e-9) return t2
        val frac = ((target - v1) / denom).coerceIn(0.0, 1.0)
        return t1 + ((t2 - t1) * frac).toLong()
    }

    /** Builds rolling 7-day statistics for the Verlauf tab bar chart. */
    fun buildLast7DaysStats(
        allDrinks: List<DrinkEntry>,
        sessions: List<EveningSessionSummary>,
        nowMillis: Long
    ): List<DailyStatPoint> {
        val dayFormat = SimpleDateFormat("EE", Locale.GERMAN)
        val result = mutableListOf<DailyStatPoint>()
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        for (daysAgo in 6 downTo 0) {
            val dayCal = (cal.clone() as Calendar).apply {
                add(Calendar.DAY_OF_YEAR, -daysAgo)
            }
            val start = dayCal.timeInMillis
            val end = start + 24 * 60 * 60 * 1000L

            val dayDrinks = allDrinks.filter { it.timestampMillis in start until end }
            val dayPeak = sessions
                .filter { it.startTimeMillis in start until end || it.peakTimeMillis in start until end }
                .maxOfOrNull { it.peakBac } ?: 0.0

            val label = dayFormat.format(Date(start)).replace(".", "").take(2)
            result.add(
                DailyStatPoint(
                    dayLabel = label,
                    dayStartMillis = start,
                    drinkCount = dayDrinks.size,
                    totalCostEuro = dayDrinks.sumOf { it.priceEuro },
                    maxPeakBac = dayPeak,
                    totalAlcoholGrams = dayDrinks.sumOf { it.pureAlcoholGrams }
                )
            )
        }
        return result
    }
}
