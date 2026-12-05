package com.example.traintimeapp.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import com.example.traintimeapp.MyViewModel
import com.example.traintimeapp.components.JourneyRow

@Composable
fun Saved(navController: NavController, viewModel: MyViewModel) {
    val saved by viewModel.saved.collectAsState()

    if (saved.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No saved journeys. Save one from the Times page.")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(saved, key = { it.savedId }) { item ->
                JourneyRow(navController, viewModel, item.originStopId, item.destinationStopId)
            }
        }
    }
}