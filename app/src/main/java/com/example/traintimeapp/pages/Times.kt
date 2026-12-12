package com.example.traintimeapp.pages

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import com.example.traintimeapp.components.NoJourneySelected
import com.example.traintimeapp.data.StopOnTrip
import com.example.traintimeapp.data.TripLeg
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.material3.Button
import androidx.compose.runtime.collectAsState
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement

private const val DAYS = 7
private const val START_PAGE = (Int.MAX_VALUE / 2) - ((Int.MAX_VALUE / 2) % DAYS)

@Composable
fun Times(navController: NavController, viewModel: MyViewModel, originId: String?, destId: String?) {
    if (originId == null || destId == null) {
        NoJourneySelected()
    } else {
        TimesContent(navController, viewModel, originId, destId)
    }
}

@Composable
private fun TimesContent(navController: NavController, viewModel: MyViewModel, originId: String, destId: String) {
    val today = remember { LocalDate.now() }
    val now = rememberNow()
    val nowSeconds = now.toLocalTime().toSecondOfDay()

    val originName by produceState(originId, originId) { value = viewModel.stopName(originId) ?: originId }
    val destName by produceState(destId, destId) { value = viewModel.stopName(destId) ?: destId }

    val pagerState = rememberPagerState(initialPage = START_PAGE) { Int.MAX_VALUE }
    val offset = pagerState.currentPage % DAYS

    val isSaved by remember(originId, destId) { viewModel.isSaved(originId, destId) }
        .collectAsState(initial = false)

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            modifier = Modifier
                .padding(start = 16.dp, top = 10.dp, end = 0.dp, bottom = 0.dp),
            text = "$originName to $destName",
            style = MaterialTheme.typography.titleLarge
        )
        Text(modifier = Modifier
            .padding(start = 16.dp, top = 5.dp, end = 0.dp, bottom = 0.dp),
            text = dayLabel(today.plusDays(offset.toLong()), offset),
            style = MaterialTheme.typography.titleSmall
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = {
                navController.navigate(
                    "map?originId=${Uri.encode(originId)}&destId=${Uri.encode(destId)}"
                ) {
                    launchSingleTop = true
                }
            }) {
                Text("Map")
            }

            Button(onClick = {
                viewModel.toggleSaved(originId, destId, isSaved)
            }) {
                Text(if (isSaved) "Unsave" else "Save")
            }
        }
        Text(modifier = Modifier
            .padding(start = 16.dp, top = 0.dp, end = 0.dp, bottom = 4.dp),
            text = "Swipe for other days",
            style = MaterialTheme.typography.bodySmall
        )

        HorizontalDivider()

        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            val dayOffset = page % DAYS
            DayPage(
                viewModel = viewModel,
                originId = originId,
                destId = destId,
                date = today.plusDays(dayOffset.toLong()),
                pastBefore = if (dayOffset == 0) nowSeconds else -1
            )
        }
    }
}

@Composable
private fun DayPage(
    viewModel: MyViewModel,
    originId: String,
    destId: String,
    date: LocalDate,
    pastBefore: Int
) {
    val trips by produceState<List<TripLeg>?>(null, originId, destId, date) {
        value = viewModel.tripsFor(originId, destId, date)
    }
    val list = trips

    when {
        list == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        list.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No trains on this day")
        }
        else -> LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(list) { trip ->
                TripRow(
                    viewModel, trip, originId, destId,
                    past = trip.departure < pastBefore,
                    countdownDate = if (pastBefore >= 0) date else null
                )
            }
        }
    }
}

@Composable
private fun TripRow(
    viewModel: MyViewModel,
    trip: TripLeg,
    originId: String,
    destId: String,
    past: Boolean,
    countdownDate: LocalDate?
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val color = if (past) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
    else MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "${formatTime(trip.departure)} → ${formatTime(trip.arrival)}",
                color = color,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Hide stops" else "Show stops",
                tint = color
            )
        }
        if (trip.headsign.isNotBlank()) {
            Text(trip.headsign, color = color, style = MaterialTheme.typography.bodySmall)
        }
        if (countdownDate != null) {
            DepartureCountdown(trip.departure, countdownDate)
        }
        if (expanded) {
            val stops by produceState<List<StopOnTrip>>(emptyList(), trip.tripId) {
                value = viewModel.stopsBetween(trip.tripId, originId, destId)
            }
            stops.forEach { stop ->
                Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(formatTime(stop.departure), color = color, modifier = Modifier.width(64.dp))
                    Text(stop.stopName, color = color)
                }
            }
        }
    }
    HorizontalDivider()
}

fun formatTime(seconds: Int): String {
    val hours = (seconds / 3600) % 24
    val minutes = (seconds % 3600) / 60
    return "%02d:%02d".format(hours, minutes)
}

private fun dayLabel(date: LocalDate, offset: Int): String {
    val formatted = date.format(DateTimeFormatter.ofPattern("EEEE d MMMM", Locale.getDefault()))
    return when (offset) {
        0 -> "Today · $formatted"
        1 -> "Tomorrow · $formatted"
        else -> formatted
    }
}