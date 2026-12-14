package com.example.traintimeapp.pages

import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import androidx.compose.material3.HorizontalDivider

private enum class Field { ORIGIN, DESTINATION }

@Composable
fun Search(navController: NavController, viewModel: MyViewModel) {
    val settings by viewModel.settings.collectAsState()
    val originQuery by viewModel.originQuery.collectAsState()
    val destQuery by viewModel.destQuery.collectAsState()
    val origin by viewModel.origin.collectAsState()
    val destination by viewModel.destination.collectAsState()
    val originMatches by viewModel.originMatches.collectAsState()
    val destMatches by viewModel.destMatches.collectAsState()

    var activeField by rememberSaveable { mutableStateOf<Field?>(null) }
    val focusManager = LocalFocusManager.current

    val suggestions = when {
        activeField == Field.ORIGIN && origin == null -> originMatches
        activeField == Field.DESTINATION && destination == null -> destMatches
        else -> emptyList()
    }

    val chosenOrigin = origin
    val chosenDestination = destination
    val canSearch = chosenOrigin != null && chosenDestination != null &&
            chosenOrigin.stopId != chosenDestination.stopId

    Column {
        OutlinedTextField(
            value = originQuery,
            onValueChange = viewModel::onOriginQueryChange,
            label = { Text("From") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .onFocusChanged { if (it.isFocused) activeField = Field.ORIGIN }
        )
        OutlinedTextField(
            value = destQuery,
            onValueChange = viewModel::onDestQueryChange,
            label = { Text("To") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .onFocusChanged { if (it.isFocused) activeField = Field.DESTINATION }
        )

        Button(
            enabled = canSearch,
            onClick = {
                if (chosenOrigin != null && chosenDestination != null) {
                    viewModel.recordSearch(chosenOrigin.stopId, chosenDestination.stopId)
                    val o = Uri.encode(chosenOrigin.stopId)
                    val d = Uri.encode(chosenDestination.stopId)
                    navController.navigate("times?originId=$o&destId=$d") {
                        launchSingleTop = true
                    }
                }
            },
            modifier = Modifier.padding(8.dp)
        ) {
            Text("Show times")
        }

        if (chosenOrigin != null && chosenDestination != null && !canSearch) {
            Text("Choose two different stations", modifier = Modifier.padding(8.dp))
        }

        HorizontalDivider()

        LazyColumn {
            items(suggestions.take(settings.entriesPerPage), key = { it.stopId }) { stop ->
                Column {
                    Text(
                        text = stop.stopName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (activeField == Field.ORIGIN)
                                    viewModel.selectOrigin(stop)
                                else
                                    viewModel.selectDestination(stop)

                                focusManager.clearFocus()
                            }
                            .padding(16.dp)
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}