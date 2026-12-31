package com.example

import com.example.data.BacTrend
import com.example.data.BiologicalSex
import com.example.data.DrinkCategory
import com.example.data.DrinkEntry
import com.example.data.StomachState
import com.example.data.UserProfile
import com.example.domain.BacCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BacCalculatorTest {

    private val maleProfile = UserProfile(
        weightKg = 80.0,
        heightCm = 180,
        sex = BiologicalSex.MALE,
        ageYears = 26,
        eliminationRatePerHour = 0.12
    )

    private val femaleProfile = UserProfile(
        weightKg = 62.0,
        heightCm = 168,
        sex = BiologicalSex.FEMALE,
        ageYears = 26,
        eliminationRatePerHour = 0.12
    )

    @Test
    fun `watson distribution factor sits in realistic physiological bounds`() {
        val rMale = BacCalculator.computeDistributionFactorR(maleProfile)
        val rFemale = BacCalculator.computeDistributionFactorR(femaleProfile)

        assertTrue("Expected male r around 0.68, got $rMale", rMale in 0.62..0.75)
        assertTrue("Expected female r around 0.60, got $rFemale", rFemale in 0.54..0.66)
        assertTrue("Expected male r > female r", rMale > rFemale)
    }

    @Test
    fun `single beer on empty stomach rises faster and higher than on full stomach`() {
        val base = 1_700_000_000_000L
        val emptyBeer = DrinkEntry(
            id = 1,
            name = "Bier",
            category = DrinkCategory.BEER,
            volumeMl = 500,
            alcoholPercent = 5.0,
            priceEuro = 4.5,
            timestampMillis = base,
            stomachState = StomachState.EMPTY
        )
        val fullBeer = emptyBeer.copy(stomachState = StomachState.FULL)

        val snapEmpty = BacCalculator.calculateLiveSnapshot(listOf(emptyBeer), maleProfile, base)
        val snapFull = BacCalculator.calculateLiveSnapshot(listOf(fullBeer), maleProfile, base)

        assertEquals(BacTrend.RISING, snapEmpty.trend)
        assertEquals(BacTrend.RISING, snapFull.trend)
        assertTrue("Empty stomach peak should exceed full stomach peak", snapEmpty.peakBac > snapFull.peakBac)
        assertTrue(
            "Empty stomach should peak earlier than full stomach",
            (snapEmpty.peakTimeMillis ?: Long.MAX_VALUE) < (snapFull.peakTimeMillis ?: 0L)
        )
        assertNull("Single beer for 80kg male should stay below 0.5", snapEmpty.fallsUnder05Millis)
        assertNotNull("Should provide 0.0 time", snapEmpty.reaches00Millis)
    }

    @Test
    fun `multiple drinks exceed 0_5 and yield ordered milestones`() {
        val base = 1_700_000_000_000L
        val drinks = listOf(
            DrinkEntry(1, "Bier 1", DrinkCategory.BEER, 500, 5.0, 4.5, base, StomachState.NORMAL),
            DrinkEntry(2, "Bier 2", DrinkCategory.BEER, 500, 5.0, 4.5, base + 25 * 60_000L, StomachState.NORMAL),
            DrinkEntry(3, "Shot", DrinkCategory.SHOT, 40, 40.0, 5.0, base + 40 * 60_000L, StomachState.NORMAL)
        )

        val snap = BacCalculator.calculateLiveSnapshot(drinks, maleProfile, base + 45 * 60_000L)
        assertTrue("Expected peak > 0.5, got ${snap.peakBac}", snap.peakBac > 0.5)
        assertNotNull("Expected peakTimeMillis", snap.peakTimeMillis)
        assertNotNull("Expected fallsUnder05Millis", snap.fallsUnder05Millis)
        assertNotNull("Expected reaches00Millis", snap.reaches00Millis)
        assertTrue(
            "Expected fallsUnder05 < reaches00",
            snap.fallsUnder05Millis!! < snap.reaches00Millis!!
        )
        assertEquals(14.0, snap.totalEveningCost, 0.001)
    }

    @Test
    fun `default profile uses conservative elimination rate and groups stacked drinks`() {
        val defaults = UserProfile()
        assertEquals(0.10, defaults.eliminationRatePerHour, 0.0001)

        val base = 1_700_000_000_000L
        val drinks = listOf(
            DrinkEntry(1, "Bier 1", DrinkCategory.BEER, 500, 5.0, 4.5, base, StomachState.NORMAL),
            DrinkEntry(2, "Bier 2", DrinkCategory.BEER, 500, 5.0, 4.5, base + 2 * 60 * 60_000L, StomachState.NORMAL),
            DrinkEntry(3, "Nächster Abend", DrinkCategory.WINE, 200, 12.0, 6.0, base + 24 * 60 * 60_000L, StomachState.NORMAL)
        )

        val sessions = BacCalculator.groupIntoSessions(drinks, defaults)
        assertEquals("Expected 2 separate evenings", 2, sessions.size)
        val snap = BacCalculator.calculateLiveSnapshot(
            allDrinks = drinks,
            profile = defaults,
            nowMillis = base + 24 * 60 * 60_000L + 10 * 60_000L,
            precomputedSessions = sessions
        )
        assertEquals(1, snap.activeDrinkCount)
    }
}
