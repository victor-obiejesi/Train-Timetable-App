package com.example.traintimeapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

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
}