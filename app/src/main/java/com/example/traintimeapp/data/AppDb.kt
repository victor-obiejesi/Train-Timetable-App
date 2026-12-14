package com.example.traintimeapp.data

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

data class TripLeg(
    val tripId: String,
    val departure: Int,
    val arrival: Int,
    val headsign: String
)

data class StopOnTrip(
    val stopId: String,
    val stopName: String,
    val arrival: Int,
    val departure: Int
)

data class MapStop(
    val name: String,
    val lat: Double,
    val lon: Double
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

    @Query("""
        SELECT o.tripId AS tripId, o.departure AS departure, d.arrival AS arrival, t.headsign AS headsign
        FROM stop_times o
        JOIN stop_times d ON o.tripId = d.tripId
        JOIN trips t ON t.tripId = o.tripId
        WHERE o.stopId = :originId AND d.stopId = :destId
          AND o.stopSequence < d.stopSequence
          AND (
            (
              t.serviceId IN (
                SELECT c.serviceId FROM calendar c
                WHERE c.startDate <= :date AND c.endDate >= :date
                  AND (CASE :dayOfWeek
                        WHEN 1 THEN c.monday WHEN 2 THEN c.tuesday WHEN 3 THEN c.wednesday
                        WHEN 4 THEN c.thursday WHEN 5 THEN c.friday WHEN 6 THEN c.saturday
                        ELSE c.sunday END) = 1
              )
              AND t.serviceId NOT IN (
                SELECT serviceId FROM calendar_dates WHERE date = :date AND exceptionType = 2
              )
            )
            OR t.serviceId IN (
              SELECT serviceId FROM calendar_dates WHERE date = :date AND exceptionType = 1
            )
          )
        ORDER BY o.departure ASC
    """)
    suspend fun findTrips(originId: String, destId: String, date: String, dayOfWeek: Int): List<TripLeg>

    @Query("""
        SELECT s.stopId AS stopId, s.stopName AS stopName, st.arrival AS arrival, st.departure AS departure
        FROM stop_times st
        JOIN stops s ON s.stopId = st.stopId
        WHERE st.tripId = :tripId
          AND st.stopSequence >= (SELECT stopSequence FROM stop_times WHERE tripId = :tripId AND stopId = :originId)
          AND st.stopSequence <= (SELECT stopSequence FROM stop_times WHERE tripId = :tripId AND stopId = :destId)
        ORDER BY st.stopSequence ASC
    """)
    suspend fun getStopsBetween(tripId: String, originId: String, destId: String): List<StopOnTrip>

    @Query("SELECT stopName FROM stops WHERE stopId = :stopId")
    suspend fun getStopName(stopId: String): String?

    @Query("SELECT * FROM routes ORDER BY longName ASC")
    fun getAllRoutes(): Flow<List<TrainRoute>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSaved(item: SavedJourney)

    @Query("DELETE FROM saved WHERE originStopId = :originId AND destinationStopId = :destId")
    suspend fun deleteSaved(originId: String, destId: String)

    @Query("SELECT * FROM saved ORDER BY savedId DESC")
    fun getAllSaved(): Flow<List<SavedJourney>>

    @Query("SELECT EXISTS(SELECT 1 FROM saved WHERE originStopId = :originId AND destinationStopId = :destId)")
    fun isSaved(originId: String, destId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecent(item: RecentSearch)

    @Query("SELECT * FROM recent ORDER BY searchedAt DESC LIMIT 20")
    fun getRecent(): Flow<List<RecentSearch>>

    @Query("DELETE FROM recent WHERE recentId NOT IN (SELECT recentId FROM recent ORDER BY searchedAt DESC LIMIT 20)")
    suspend fun trimRecent()

    @Query("""
        SELECT o.tripId FROM stop_times o
        JOIN stop_times d ON o.tripId = d.tripId
        WHERE o.stopId = :originId AND d.stopId = :destId AND o.stopSequence < d.stopSequence
        ORDER BY (d.stopSequence - o.stopSequence) DESC
        LIMIT 1
    """)
    suspend fun findLongestTripId(originId: String, destId: String): String?

    @Query("""
        SELECT s.stopName AS name, s.stopLat AS lat, s.stopLon AS lon
        FROM stop_times st
        JOIN stops s ON s.stopId = st.stopId
        WHERE st.tripId = :tripId
          AND st.stopSequence >= (SELECT stopSequence FROM stop_times WHERE tripId = :tripId AND stopId = :originId)
          AND st.stopSequence <= (SELECT stopSequence FROM stop_times WHERE tripId = :tripId AND stopId = :destId)
        ORDER BY st.stopSequence ASC
    """)
        suspend fun getMapStops(tripId: String, originId: String, destId: String): List<MapStop>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettings)

    @Query("SELECT * FROM settings WHERE id = 1")
    fun getSettings(): Flow<AppSettings?>

    @Query("SELECT * FROM settings WHERE id = 1")
    suspend fun getSettingsOnce(): AppSettings?
}

@Database(
    entities = [Stop::class, TrainRoute::class, Trip::class, StopTime::class,
        ServiceCalendar::class, ServiceException::class, SavedJourney::class,
        RecentSearch::class, AppSettings::class],
    version = 4,
    exportSchema = false
)

abstract class AppDb : RoomDatabase() {
    abstract fun gtfsDao(): GtfsDao

    companion object {
        @Volatile private var INSTANCE: AppDb? = null

        fun get(context: Context): AppDb =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(context.applicationContext, AppDb::class.java, "traintime.db")
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}