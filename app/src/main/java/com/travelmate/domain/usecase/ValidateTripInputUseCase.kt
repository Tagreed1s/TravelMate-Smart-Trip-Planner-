package com.travelmate.domain.usecase

import com.travelmate.domain.model.TripRequest
import java.time.LocalDate

enum class TripField { DESTINATION, START_DATE, DAYS, TRAVELERS, BUDGET, INTERESTS }

/**
 * Checks the Create Trip input. Returns the fields that are not valid; an empty set means the input is valid.
 * The messages for each field are in strings.xml and are picked by the screen, so this class has no UI text.
 */
class ValidateTripInputUseCase {

    /** [today] is passed in (not read from the clock) so tests are deterministic. */
    operator fun invoke(request: TripRequest, today: LocalDate): Set<TripField> = buildSet {
        if (request.destinationId == null) add(TripField.DESTINATION)
        if (request.startDate == null || request.startDate.isBefore(today)) add(TripField.START_DATE)
        if (request.days !in PlanningRules.MIN_DAYS..PlanningRules.MAX_DAYS) add(TripField.DAYS)
        if (request.travelers !in PlanningRules.MIN_TRAVELERS..PlanningRules.MAX_TRAVELERS) add(TripField.TRAVELERS)
        val budget = request.budgetSar
        if (budget == null || budget <= 0 || budget > PlanningRules.MAX_BUDGET_SAR) add(TripField.BUDGET)
        if (request.interests.isEmpty()) add(TripField.INTERESTS)
    }
}
