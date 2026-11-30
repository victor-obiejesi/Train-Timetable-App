package com.example.traintimeapp.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class TripLeg(
    val tripId: String,
    val departure: Int,   // at the origin
    val arrival: Int      // at the destination
)

@Dao
interface GtfsDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStops(items: List<Stop>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertRoutes(items: List<TrainRoute>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertTrips(items: List<Trip>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertStopTimes(items: List<StopTime>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertCalendar(items: List<ServiceCalendar>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertExceptions(items: List<ServiceException>)

    @Query("SELECT COUNT(*) FROM stop_times")
    suspend fun stopTimeCount(): Int

    @Query("SELECT * FROM stops ORDER BY stopName ASC")
    fun getAllStops(): Flow<List<Stop>>

    // Trips that visit the origin before the destination (this ordering gives the direction).
    // Day-of-week filtering comes in the next step.
    @Query("""
        SELECT o.tripId AS tripId, o.departure AS departure, d.arrival AS arrival
        FROM stop_times o
        JOIN stop_times d ON o.tripId = d.tripId
        WHERE o.stopId = :originId AND d.stopId = :destId
          AND o.stopSequence < d.stopSequence
        ORDER BY o.departure ASC
    """)
    suspend fun findTrips(originId: String, destId: String): List<TripLeg>

    @Query("SELECT * FROM routes ORDER BY longName ASC")
    fun getAllRoutes(): Flow<List<TrainRoute>>
}

@Database(
    entities = [Stop::class, TrainRoute::class, Trip::class, StopTime::class,
        ServiceCalendar::class, ServiceException::class],
    version = 1,
    exportSchema = false
)
abstract class AppDb : RoomDatabase() {
    abstract fun gtfsDao(): GtfsDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null

        fun get(context: Context): AppDb =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDb::class.java, "traintime.db")
                    .build().also { INSTANCE = it }
            }
    }
}