package com.example.traintimeapp.pages

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import kotlinx.coroutines.delay
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit
import androidx.compose.ui.graphics.Color

/** The current time, refreshed at the start of every minute. */
@Composable
fun rememberNow(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L - (System.currentTimeMillis() % 60_000L))
            now = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES)
        }
    }
    return now
}

/**
 * "Gone" if the departure has passed, otherwise the time remaining.
 * @param departureSeconds seconds after midnight, as stored in StopTime
 * @param date the service date of that departure
 */
@Composable
fun DepartureCountdown(
    departureSeconds: Int,
    date: LocalDate,
    modifier: Modifier = Modifier
) {
    val now = rememberNow()
    // plusSeconds handles GTFS times past 24:00:00
    val departure = date.atStartOfDay().plusSeconds(departureSeconds.toLong())
    val minutes = Duration.between(now, departure).toMinutes()

    val text = when {
        minutes < 0 -> "Gone"
        minutes == 0L -> "Now"
        minutes < 60 -> "In $minutes min"
        else -> "In ${minutes / 60}h ${minutes % 60}m"
    }
    Text(
        text = text,
        color = if (minutes < 0) Color.Gray else Color.Unspecified,
        modifier = modifier
    )
}