package com.travelmate.domain

import com.travelmate.domain.model.PlaceType
import com.travelmate.domain.model.TripRequest
import com.travelmate.domain.usecase.TripField
import com.travelmate.domain.usecase.ValidateTripInputUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ValidateTripInputUseCaseTest {

    private val validate = ValidateTripInputUseCase()
    private val today = LocalDate.of(2026, 10, 14)
    private val valid = TripRequest(
        destinationId = "sample-a",
        startDate = today,
        days = 3,
        travelers = 2,
        budgetSar = 3_000,
        interests = setOf(PlaceType.ATTRACTION),
    )

    @Test
    fun validInput_hasNoErrors() {
        assertTrue(validate(valid, today).isEmpty())
        assertTrue(validate(valid.copy(days = 14, travelers = 10, budgetSar = 1_000_000), today).isEmpty())
    }

    @Test
    fun missingDestination() {
        assertEquals(setOf(TripField.DESTINATION), validate(valid.copy(destinationId = null), today))
    }

    @Test
    fun startDate_missingOrInThePast() {
        val expected = setOf(TripField.START_DATE)
        assertEquals(expected, validate(valid.copy(startDate = null), today))
        assertEquals(expected, validate(valid.copy(startDate = today.minusDays(1)), today))
    }

    @Test
    fun days_outsideOneToFourteen() {
        val expected = setOf(TripField.DAYS)
        assertEquals(expected, validate(valid.copy(days = 0), today))
        assertEquals(expected, validate(valid.copy(days = 15), today))
    }

    @Test
    fun travelers_outsideOneToTen() {
        val expected = setOf(TripField.TRAVELERS)
        assertEquals(expected, validate(valid.copy(travelers = 0), today))
        assertEquals(expected, validate(valid.copy(travelers = 11), today))
    }

    @Test
    fun budget_missingZeroOrTooHigh() {
        val expected = setOf(TripField.BUDGET)
        assertEquals(expected, validate(valid.copy(budgetSar = null), today))
        assertEquals(expected, validate(valid.copy(budgetSar = 0), today))
        assertEquals(expected, validate(valid.copy(budgetSar = 1_000_001), today))
    }

    @Test
    fun interests_empty() {
        assertEquals(setOf(TripField.INTERESTS), validate(valid.copy(interests = emptySet()), today))
    }
}
