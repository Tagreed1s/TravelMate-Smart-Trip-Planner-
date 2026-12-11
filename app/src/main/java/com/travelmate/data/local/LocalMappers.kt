package com.travelmate.data.local

import com.travelmate.data.dto.DestinationDto
import com.travelmate.data.dto.ExpenseDto
import com.travelmate.data.dto.ItemDto
import com.travelmate.data.dto.PlaceDto
import com.travelmate.data.dto.TripDto
import com.travelmate.data.dto.expenseCategoryOf
import com.travelmate.data.dto.placeTypeOf
import com.travelmate.data.local.entity.DestinationEntity
import com.travelmate.data.local.entity.DestinationImageEntity
import com.travelmate.data.local.entity.DestinationTipEntity
import com.travelmate.data.local.entity.DestinationWithDetails
import com.travelmate.data.local.entity.ExpenseEntity
import com.travelmate.data.local.entity.ItineraryItemEntity
import com.travelmate.data.local.entity.PlaceEntity
import com.travelmate.data.local.entity.TripEntity
import com.travelmate.data.local.entity.TripInterestEntity
import com.travelmate.data.local.entity.TripWithDetails
import com.travelmate.domain.model.Destination
import com.travelmate.domain.model.Expense
import com.travelmate.domain.model.ItineraryItem
import com.travelmate.domain.model.Place
import com.travelmate.domain.model.PlaceType
import com.travelmate.domain.model.Trip
import com.travelmate.domain.usecase.CalculateTripCostUseCase
import java.time.LocalDate

// ---------- Room rows -> domain models (what the screens use) ----------

fun DestinationWithDetails.toDomain() = Destination(
    id = destination.id,
    name = destination.name,
    country = destination.country,
    summary = destination.summary,
    description = destination.description,
    heroImageUrl = destination.heroImageUrl,
    imageUrls = images.sortedBy { it.position }.map { it.url },
    rating = destination.rating,
    reviewCount = destination.reviewCount,
    bestTimeToVisit = destination.bestTimeToVisit,
    weatherRange = destination.weatherRange,
    dailySpendMinSar = destination.dailySpendMinSar,
    dailySpendMaxSar = destination.dailySpendMaxSar,
    accommodationPerNightSar = destination.accommodationPerNightSar,
    transportPerDaySar = destination.transportPerDaySar,
    lat = destination.lat,
    lng = destination.lng,
    tips = tips.sortedBy { it.position }.map { it.text },
    sortOrder = destination.sortOrder,
)

fun PlaceEntity.toDomain() = Place(
    id = id,
    destinationId = destinationId,
    type = placeTypeOf(type),
    name = name,
    description = description,
    imageUrl = imageUrl,
    rating = rating,
    priceSar = priceSar,
    durationMin = durationMin,
    lat = lat,
    lng = lng,
    openingHours = openingHours,
    schedule = schedule,
)

/**
 * Builds the trip the screens show. The destination name, hero photo, place count and total cost are not
 * stored in Room (M3-A design); they come from the joined destination and are calculated here.
 * Returns null while the destination is not in the database yet.
 */
fun TripWithDetails.toDomain(calculateTripCost: CalculateTripCostUseCase): Trip? {
    val destinationRow = destination ?: return null
    val destinationModel = DestinationWithDetails(destinationRow, emptyList(), emptyList()).toDomain()
    val tripItems = items.mapNotNull { row ->
        val place = row.place ?: return@mapNotNull null
        ItineraryItem(
            id = row.item.id,
            placeId = row.item.placeId,
            type = placeTypeOf(place.type),
            day = row.item.day,
            order = row.item.visitOrder,
            startMin = row.item.startMin,
            endMin = row.item.endMin,
            priceSar = row.item.priceSar,
        )
    }
    val tripExpenses = expenses.map { it.toDomain() }.sortedBy { it.createdAt }
    val cost = calculateTripCost(destinationModel, trip.days, trip.travelers, tripItems, tripExpenses)
    return Trip(
        id = trip.id,
        destinationId = trip.destinationId,
        destinationName = destinationRow.name,
        heroImageUrl = destinationRow.heroImageUrl,
        name = trip.name,
        startDate = runCatching { LocalDate.parse(trip.startDate) }.getOrElse { LocalDate.now() },
        days = trip.days,
        travelers = trip.travelers,
        budgetSar = trip.budgetSar,
        interests = interests.map { placeTypeOf(it.type) }.toSet(),
        items = tripItems,
        totalCostSar = cost.totalSar,
        placesCount = tripItems.map { it.placeId }.distinct().size,
        createdAt = trip.createdAt,
        updatedAt = trip.updatedAt,
        expenses = tripExpenses,
    )
}

fun ExpenseEntity.toDomain() = Expense(
    id = id,
    category = expenseCategoryOf(category),
    title = title,
    amountSar = amountSar,
    createdAt = createdAt,
)

// ---------- Domain models -> Room rows (writes from the screens) ----------

fun Trip.toEntity(userId: String, now: Long) = TripEntity(
    id = id,
    userId = userId,
    destinationId = destinationId,
    name = name,
    startDate = startDate.toString(),
    days = days,
    travelers = travelers,
    budgetSar = budgetSar,
    createdAt = createdAt.takeIf { it > 0 } ?: now,
    updatedAt = now,
)

fun Set<PlaceType>.toInterestEntities(tripId: String) = map { TripInterestEntity(tripId, it.name) }

/** Positions are renumbered 0, 1, 2 per day so the unique (tripId, day, visitOrder) index always holds. */
fun List<ItineraryItem>.toItemEntities(tripId: String): List<ItineraryItemEntity> =
    groupBy { it.day }.flatMap { (_, dayItems) ->
        dayItems.sortedBy { it.order }.mapIndexed { index, item ->
            ItineraryItemEntity(
                id = item.id,
                tripId = tripId,
                placeId = item.placeId,
                day = item.day,
                visitOrder = index,
                startMin = item.startMin,
                endMin = item.endMin,
                priceSar = item.priceSar,
            )
        }
    }

fun Expense.toEntity(tripId: String, now: Long) = ExpenseEntity(
    id = id,
    tripId = tripId,
    category = category.name,
    title = title,
    amountSar = amountSar,
    createdAt = createdAt.takeIf { it > 0 } ?: now,
)

// ---------- Firebase DTOs -> Room rows (FirebaseSync) ----------

fun DestinationDto.toEntity(key: String) = DestinationEntity(
    id = id.ifBlank { key },
    name = name,
    country = country,
    summary = summary,
    description = description,
    heroImageUrl = heroImageUrl,
    rating = rating,
    reviewCount = reviewCount,
    bestTimeToVisit = bestTimeToVisit,
    weatherRange = weatherRange,
    dailySpendMinSar = dailySpendMinSar,
    dailySpendMaxSar = dailySpendMaxSar,
    accommodationPerNightSar = accommodationPerNightSar,
    transportPerDaySar = transportPerDaySar,
    lat = lat,
    lng = lng,
    sortOrder = sortOrder,
)

fun DestinationDto.imageEntities(destinationId: String) =
    imageUrls.filter { it.isNotBlank() }.mapIndexed { i, url -> DestinationImageEntity(destinationId, i, url) }

fun DestinationDto.tipEntities(destinationId: String) =
    tips.filter { it.isNotBlank() }.mapIndexed { i, text -> DestinationTipEntity(destinationId, i, text) }

fun PlaceDto.toEntity(key: String, parentDestinationId: String) = PlaceEntity(
    id = id.ifBlank { key },
    destinationId = destinationId.ifBlank { parentDestinationId },
    type = placeTypeOf(type).name,
    name = name,
    description = description,
    imageUrl = imageUrl,
    rating = rating,
    priceSar = priceSar,
    durationMin = durationMin,
    lat = lat,
    lng = lng,
    openingHours = openingHours,
    schedule = schedule?.takeIf { it.isNotBlank() },
)

fun TripDto.toEntity(key: String, userId: String, now: Long) = TripEntity(
    id = id.ifBlank { key },
    userId = userId,
    destinationId = destinationId,
    name = name,
    startDate = startDate,
    days = days,
    travelers = travelers,
    budgetSar = budgetSar,
    createdAt = createdAt.takeIf { it > 0 } ?: now,
    updatedAt = updatedAt.takeIf { it > 0 } ?: now,
)

fun TripDto.interestEntities(tripId: String) =
    interests.map { placeTypeOf(it).name }.distinct().map { TripInterestEntity(tripId, it) }

/** Items whose place is not in the catalog are skipped (the foreign key would refuse them). */
fun TripDto.itemEntities(tripId: String, knownPlaceIds: Set<String>): List<ItineraryItemEntity> =
    items.map { (key, dto) -> dto.toDomainItem(key) }
        .filter { it.placeId in knownPlaceIds }
        .toItemEntities(tripId)

private fun ItemDto.toDomainItem(key: String) = ItineraryItem(
    id = id.ifBlank { key },
    placeId = placeId,
    type = placeTypeOf(type),
    day = day,
    order = order,
    startMin = startMin,
    endMin = endMin,
    priceSar = priceSar,
)

fun TripDto.expenseEntities(tripId: String, now: Long) =
    expenses.map { (key, dto) -> dto.toEntity(key, tripId, now) }

private fun ExpenseDto.toEntity(key: String, tripId: String, now: Long) = ExpenseEntity(
    id = id.ifBlank { key },
    tripId = tripId,
    category = expenseCategoryOf(category).name,
    title = title,
    amountSar = amountSar,
    createdAt = createdAt.takeIf { it > 0 } ?: now,
)
