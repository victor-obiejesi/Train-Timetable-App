package com.example.traintimeapp.components

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import com.example.traintimeapp.data.NextDeparture
import com.example.traintimeapp.pages.DepartureCountdown
import com.example.traintimeapp.pages.formatTime
import com.example.traintimeapp.pages.rememberNow
import java.time.format.TextStyle

@Composable
fun JourneyRow(
    navController: NavController,
    viewModel: MyViewModel,
    originId: String,
    destId: String
) {
    val now = rememberNow()
    val locale = LocalConfiguration.current.locales[0]

    val originName by produceState(originId, originId) {
        value = viewModel.stopName(originId) ?: originId
    }
    val destName by produceState(destId, destId) {
        value = viewModel.stopName(destId) ?: destId
    }

    val result by produceState<Pair<Boolean, NextDeparture?>>(Pair(false, null), originId, destId, now) {
        value = Pair(true, viewModel.nextDeparture(originId, destId, now))
    }
    val (loaded, next) = result

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                navController.navigate(
                    "times?originId=${Uri.encode(originId)}&destId=${Uri.encode(destId)}"
                ) { launchSingleTop = true }
            }
            .padding(16.dp)
    ) {
        Text("$originName to $destName")
        when {
            !loaded -> {}
            next == null -> Text("No upcoming trains")
            else -> {
                val day = if (next.date == now.toLocalDate()) ""
                else " (${next.date.dayOfWeek.getDisplayName(TextStyle.FULL, locale)})"
                Text("Next: ${formatTime(next.trip.departure)}$day")
                DepartureCountdown(next.trip.departure, next.date)
            }
        }
    }
    HorizontalDivider()
}