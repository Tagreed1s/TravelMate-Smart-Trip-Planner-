package com.travelmate.data

import com.travelmate.data.local.entity.DestinationEntity
import com.travelmate.data.local.entity.ExpenseEntity
import com.travelmate.data.local.entity.ItemWithPlace
import com.travelmate.data.local.entity.ItineraryItemEntity
import com.travelmate.data.local.entity.PlaceEntity
import com.travelmate.data.local.entity.TripEntity
import com.travelmate.data.local.entity.TripInterestEntity
import com.travelmate.data.local.entity.TripWithDetails
import com.travelmate.data.local.toDomain
import com.travelmate.data.local.toItemEntities
import com.travelmate.domain.model.ItineraryItem
import com.travelmate.domain.model.PlaceType
import com.travelmate.domain.usecase.CalculateTripCostUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

/** Checks the conversion between the Room rows and the models the screens use. */
class LocalMappersTest {

    private val destination = DestinationEntity(
        id = "alula", name = "AlUla", country = "Saudi Arabia", summary = "", description = "",
        heroImageUrl = "hero.jpg", rating = 4.8, reviewCount = 10, bestTimeToVisit = "", weatherRange = "",
        dailySpendMinSar = 200, dailySpendMaxSar = 400, accommodationPerNightSar = 500, transportPerDaySar = 100,
        lat = 26.6, lng = 37.9, sortOrder = 1,
    )

    private fun place(id: String, type: PlaceType, price: Int) = PlaceEntity(
        id = id, destinationId = "alula", type = type.name, name = id, description = "", imageUrl = "",
        rating = 4.5, priceSar = price, durationMin = 60, lat = 0.0, lng = 0.0, openingHours = "", schedule = null,
    )

    private fun item(id: String, placeId: String, day: Int, order: Int, price: Int) = ItineraryItemEntity(
        id = id, tripId = "t1", placeId = placeId, day = day, visitOrder = order, startMin = 540, endMin = 600, priceSar = price,
    )

    @Test
    fun tripWithDetails_toDomain_joinsDestinationAndCalculatesTotal() {
        val row = TripWithDetails(
            trip = TripEntity("t1", "u1", "alula", "Weekend", "2026-12-10", days = 2, travelers = 2, budgetSar = 3000, createdAt = 1, updatedAt = 2),
            destination = destination,
            interests = listOf(TripInterestEntity("t1", "ATTRACTION")),
            items = listOf(
                ItemWithPlace(item("i1", "p1", 1, 0, 100), place("p1", PlaceType.ATTRACTION, 100)),
                ItemWithPlace(item("i2", "p2", 1, 1, 50), place("p2", PlaceType.RESTAURANT, 50)),
            ),
            expenses = listOf(ExpenseEntity("e1", "t1", "FLIGHTS", "", 800, 5)),
        )

        val trip = row.toDomain(CalculateTripCostUseCase())!!

        assertEquals("AlUla", trip.destinationName)
        assertEquals("hero.jpg", trip.heroImageUrl)
        assertEquals(LocalDate.of(2026, 12, 10), trip.startDate)
        assertEquals(setOf(PlaceType.ATTRACTION), trip.interests)
        assertEquals(PlaceType.RESTAURANT, trip.items[1].type)
        assertEquals(2, trip.placesCount)
        // stay 500 x 1 night x 1 room + transport 100 x 2 days + places (100 + 50) x 2 travelers + flights 800
        assertEquals(500 + 200 + 300 + 800, trip.totalCostSar)
    }

    @Test
    fun tripWithDetails_withoutDestination_isNull() {
        val row = TripWithDetails(
            trip = TripEntity("t1", "u1", "gone", "Old", "2026-12-10", 1, 1, 0, 1, 1),
            destination = null,
            interests = emptyList(),
            items = emptyList(),
            expenses = emptyList(),
        )
        assertNull(row.toDomain(CalculateTripCostUseCase()))
    }

    @Test
    fun toItemEntities_renumbersPositionsPerDay() {
        val items = listOf(
            ItineraryItem("a", "p1", PlaceType.ATTRACTION, day = 1, order = 4, startMin = 0, endMin = 0, priceSar = 0),
            ItineraryItem("b", "p2", PlaceType.ATTRACTION, day = 1, order = 2, startMin = 0, endMin = 0, priceSar = 0),
            ItineraryItem("c", "p3", PlaceType.ATTRACTION, day = 2, order = 7, startMin = 0, endMin = 0, priceSar = 0),
        )

        val rows = items.toItemEntities("t1").associateBy { it.id }

        assertEquals(1, rows.getValue("a").visitOrder)
        assertEquals(0, rows.getValue("b").visitOrder)
        assertEquals(0, rows.getValue("c").visitOrder)
    }
}
