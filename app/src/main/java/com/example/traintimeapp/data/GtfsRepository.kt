package com.example.traintimeapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.map

class GtfsRepository(private val context: Context, private val db: AppDb) {
    private val dao = db.gtfsDao()

    val routes: Flow<List<TrainRoute>> = dao.getAllRoutes()
    val stops: Flow<List<Stop>> = dao.getAllStops()

    suspend fun loadDataIfNeeded() = GtfsLoader.loadIfNeeded(context, db)
    suspend fun stopTimeCount() = dao.stopTimeCount()

    suspend fun tripsFor(originId: String, destId: String, date: LocalDate): List<TripLeg> =
        dao.findTrips(
            originId, destId,
            date.format(DateTimeFormatter.BASIC_ISO_DATE),  // yyyyMMdd
            date.dayOfWeek.value                            // Monday = 1
        )

    suspend fun stopsBetween(tripId: String, originId: String, destId: String): List<StopOnTrip> =
        dao.getStopsBetween(tripId, originId, destId)

    suspend fun stopName(stopId: String): String? = dao.getStopName(stopId)

    val saved: Flow<List<SavedJourney>> = dao.getAllSaved()

    fun isSaved(originId: String, destId: String): Flow<Boolean> = dao.isSaved(originId, destId)

    suspend fun save(originId: String, destId: String) =
        dao.insertSaved(SavedJourney(originStopId = originId, destinationStopId = destId))

    suspend fun unsave(originId: String, destId: String) = dao.deleteSaved(originId, destId)

    suspend fun nextDeparture(originId: String, destId: String, now: LocalDateTime): NextDeparture? {
        val nowSeconds = now.toLocalTime().toSecondOfDay()
        for (offset in 0..7) {
            val date = now.toLocalDate().plusDays(offset.toLong())
            val trips = tripsFor(originId, destId, date)   // already sorted by departure
            val next = if (offset == 0) trips.firstOrNull { it.departure >= nowSeconds }
            else trips.firstOrNull()
            if (next != null) return NextDeparture(date, next)
        }
        return null
    }

    val recent: Flow<List<RecentSearch>> = dao.getRecent()

    suspend fun addRecent(originId: String, destId: String) {
        dao.insertRecent(
            RecentSearch(
                originStopId = originId,
                destinationStopId = destId,
                searchedAt = System.currentTimeMillis()
            )
        )
        dao.trimRecent()
    }

    suspend fun mapStops(originId: String, destId: String): List<MapStop> {
        val tripId = dao.findLongestTripId(originId, destId) ?: return emptyList()
        return dao.getMapStops(tripId, originId, destId)
    }

    val settings: Flow<AppSettings> = dao.getSettings().map { it ?: AppSettings() }

    suspend fun updateSettings(change: (AppSettings) -> AppSettings) {
        dao.saveSettings(change(dao.getSettingsOnce() ?: AppSettings()))
    }
}

data class NextDeparture(val date: LocalDate, val trip: TripLeg)