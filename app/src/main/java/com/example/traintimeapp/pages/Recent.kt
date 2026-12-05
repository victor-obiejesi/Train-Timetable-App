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
fun Recent(navController: NavController, viewModel: MyViewModel) {
    val recent by viewModel.recent.collectAsState()

    if (recent.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No recent searches yet.")
        }
    } else {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(recent, key = { it.recentId }) { item ->
                JourneyRow(navController, viewModel, item.originStopId, item.destinationStopId)
            }
        }
    }
}