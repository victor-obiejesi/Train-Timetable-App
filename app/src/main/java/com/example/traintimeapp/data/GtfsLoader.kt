package com.example.traintimeapp.data

import android.content.Context
import androidx.room.withTransaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GtfsLoader {

    suspend fun loadIfNeeded(context: Context, db: AppDb) = withContext(Dispatchers.IO) {
        val dao = db.gtfsDao()
        if (dao.stopTimeCount() > 0) return@withContext

        db.withTransaction {
            dao.insertStops(read(context, "stops.txt") {
                Stop(it["stop_id"]!!, it["stop_name"]!!,
                    it["stop_lat"]!!.toDouble(), it["stop_lon"]!!.toDouble())
            })
            dao.insertRoutes(read(context, "routes.txt") {
                TrainRoute(it["route_id"]!!, it["route_short_name"].orEmpty(), it["route_long_name"].orEmpty())
            })
            dao.insertTrips(read(context, "trips.txt") {
                Trip(it["trip_id"]!!, it["route_id"]!!, it["service_id"]!!, it["trip_headsign"].orEmpty())
            })
            dao.insertCalendar(read(context, "calendar.txt") {
                ServiceCalendar(
                    it["service_id"]!!,
                    it["monday"]!!.toInt(), it["tuesday"]!!.toInt(), it["wednesday"]!!.toInt(),
                    it["thursday"]!!.toInt(), it["friday"]!!.toInt(), it["saturday"]!!.toInt(),
                    it["sunday"]!!.toInt(), it["start_date"]!!, it["end_date"]!!
                )
            })
            dao.insertExceptions(read(context, "calendar_dates.txt") {
                ServiceException(it["service_id"]!!, it["date"]!!, it["exception_type"]!!.toInt())
            })
            dao.insertStopTimes(read(context, "stop_times.txt") {
                val dep = toSeconds(it["departure_time"])
                val arr = toSeconds(it["arrival_time"])
                StopTime(
                    it["trip_id"]!!, it["stop_sequence"]!!.toInt(), it["stop_id"]!!,
                    arr ?: dep ?: 0, dep ?: arr ?: 0
                )
            })
        }
    }

    // "HH:MM:SS" -> seconds. Hours can be 24 or more for after-midnight trips.
    private fun toSeconds(value: String?): Int? {
        if (value.isNullOrBlank()) return null
        val p = value.trim().split(":")
        return p[0].toInt() * 3600 + p[1].toInt() * 60 + p[2].toInt()
    }

    private fun <T> read(context: Context, file: String, build: (Map<String, String>) -> T): List<T> {
        context.assets.open("gtfs/$file").bufferedReader().use { reader ->
            val header = parseLine(reader.readLine().removePrefix("\uFEFF"))
            val result = mutableListOf<T>()
            reader.forEachLine { line ->
                if (line.isNotBlank()) {
                    val values = parseLine(line)
                    result.add(build(header.zip(values).toMap()))
                }
            }
            return result
        }
    }

    // Handles quoted fields containing commas
    private fun parseLine(line: String): List<String> {
        val out = mutableListOf<String>()
        val sb = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                if (inQuotes && i + 1 < line.length && line[i + 1] == '"') {
                    sb.append('"'); i++
                } else {
                    inQuotes = !inQuotes
                }
            } else if (c == ',' && !inQuotes) {
                out.add(sb.toString()); sb.clear()
            } else {
                sb.append(c)
            }
            i++
        }
        out.add(sb.toString())
        return out
    }
}