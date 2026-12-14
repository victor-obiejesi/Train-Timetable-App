package com.example.traintimeapp.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "stops")
data class Stop(
    @PrimaryKey val stopId: String,
    val stopName: String,
    val stopLat: Double,
    val stopLon: Double
)

@Entity(tableName = "routes")
data class TrainRoute(
    @PrimaryKey val routeId: String,
    val shortName: String,
    val longName: String
)

@Entity(tableName = "trips", indices = [Index("serviceId")])
data class Trip(
    @PrimaryKey val tripId: String,
    val routeId: String,
    val serviceId: String,
    val headsign: String
)

@Entity(
    tableName = "stop_times", primaryKeys = ["tripId", "stopSequence"],
    indices = [Index("stopId")]
)
data class StopTime(
    val tripId: String,
    val stopSequence: Int,
    val stopId: String,
    val arrival: Int,
    val departure: Int
)

@Entity(tableName = "calendar")
data class ServiceCalendar(
    @PrimaryKey val serviceId: String,
    val monday: Int, val tuesday: Int, val wednesday: Int, val thursday: Int,
    val friday: Int, val saturday: Int, val sunday: Int,
    val startDate: String,   // yyyyMMdd
    val endDate: String
)

@Entity(tableName = "calendar_dates", primaryKeys = ["serviceId", "date"])
data class ServiceException(
    val serviceId: String,
    val date: String,        // yyyyMMdd
    val exceptionType: Int   // 1 = added, 2 = removed
)

@Entity(
    tableName = "saved",
    indices = [Index(value = ["originStopId", "destinationStopId"], unique = true)]
)
data class SavedJourney(
    @PrimaryKey(autoGenerate = true) val savedId: Int = 0,
    val originStopId: String,
    val destinationStopId: String
)

@Entity(
    tableName = "recent",
    indices = [Index(value = ["originStopId", "destinationStopId"], unique = true)]
)
data class RecentSearch(
    @PrimaryKey(autoGenerate = true) val recentId: Int = 0,
    val originStopId: String,
    val destinationStopId: String,
    val searchedAt: Long
)

@Entity(tableName = "settings")
data class AppSettings(
    @PrimaryKey val id: Int = 1,
    val entriesPerPage: Int = 20,
    val isDarkMode: Boolean = false,
    val accentColour: String = "#3F51B5"
)